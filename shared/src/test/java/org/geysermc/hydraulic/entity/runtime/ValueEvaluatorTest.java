package org.geysermc.hydraulic.entity.runtime;

import org.geysermc.conduit.Value;
import org.geysermc.conduit.Value.Operator;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Evaluates values against a stand-in for an entity, as is done each tick for what Bedrock is sent.
 */
class ValueEvaluatorTest {
    private static final String TEST = "org/geysermc/hydraulic/entity/runtime/ValueEvaluatorTest$";
    private static final Value ENTITY = new Value.Parameter(0);

    // One for all of a test's values, as it remembers the methods and fields it found
    private final ValueEvaluator evaluator = new ValueEvaluator();
    private final Creature creature = new Creature();

    @Test
    void arithmeticMatchesJava() {
        assertEquals(9.0, operation(Operator.ADD, 7, 2));
        assertEquals(5.0, operation(Operator.SUBTRACT, 7, 2));
        assertEquals(14.0, operation(Operator.MULTIPLY, 7, 2));
        assertEquals(3.5, operation(Operator.DIVIDE, 7, 2));
        assertEquals(1.0, operation(Operator.REMAINDER, 7, 2));
        assertEquals(-7.0, operation(Operator.NEGATE, 7));
        assertEquals(-3.0, operation(Operator.TRUNCATE, -3.7));
    }

    @Test
    void comparisonsMatchJava() {
        int[][] pairs = {{1, 2}, {2, 2}, {3, 2}};
        for (int[] pair : pairs) {
            int a = pair[0];
            int b = pair[1];
            assertEquals(a == b, operation(Operator.EQUAL, a, b), a + " == " + b);
            assertEquals(a != b, operation(Operator.NOT_EQUAL, a, b), a + " != " + b);
            assertEquals(a < b, operation(Operator.LESS, a, b), a + " < " + b);
            assertEquals(a <= b, operation(Operator.LESS_OR_EQUAL, a, b), a + " <= " + b);
            assertEquals(a > b, operation(Operator.GREATER, a, b), a + " > " + b);
            assertEquals(a >= b, operation(Operator.GREATER_OR_EQUAL, a, b), a + " >= " + b);
        }
    }

    @Test
    void numbersOfDifferentTypesAreComparedByValue() {
        assertEquals(true, operation(Operator.EQUAL, 1, 1f));
        assertEquals(true, operation(Operator.EQUAL, true, 1));
        assertEquals(true, operation(Operator.EQUAL, 'a', 97));
    }

    @Test
    void objectsAreComparedByIdentity() {
        Value mood = field("mood");
        Value angry = new Value.Constructed(TEST + "Mood", List.of(Value.literal("ANGRY"), Value.literal(1)));
        assertEquals(true, evaluate(new Value.Operation(Operator.EQUAL, List.of(mood, angry))));
        assertEquals(false, evaluate(new Value.Operation(Operator.NOT_EQUAL, List.of(mood, angry))));
        assertEquals(false, evaluate(new Value.Operation(Operator.EQUAL, List.of(mood, Value.literal(null)))));
        assertEquals(true, evaluate(new Value.Operation(Operator.NOT_EQUAL, List.of(mood, Value.literal(null)))));
    }

    @Test
    void logicStopsAtTheFirstOperandThatDecides() {
        boolean[] both = {false, true};
        for (boolean a : both) {
            for (boolean b : both) {
                assertEquals(a && b, operation(Operator.LOGICAL_AND, a, b), a + " && " + b);
                assertEquals(a || b, operation(Operator.LOGICAL_OR, a, b), a + " || " + b);
            }
            assertEquals(!a, operation(Operator.LOGICAL_NOT, a));
        }

        // Such as a null check guarding the read after it
        Value fails = new Value.InstanceField(Value.literal(null), "", "missing");
        assertEquals(false, evaluate(new Value.Operation(Operator.LOGICAL_AND, List.of(Value.literal(false), fails))));
        assertEquals(true, evaluate(new Value.Operation(Operator.LOGICAL_OR, List.of(Value.literal(true), fails))));
    }

    @Test
    void onlyTheChosenBranchIsEvaluated() {
        Value fails = new Value.InstanceField(Value.literal(null), "", "missing");
        assertEquals("a", evaluate(new Value.Conditional(Value.literal(true), Value.literal("a"), fails)));
        assertEquals("b", evaluate(new Value.Conditional(Value.literal(false), fails, Value.literal("b"))));
    }

    @Test
    void stringsAreJoinedInOrder() {
        assertEquals("mod:cow_2", evaluate(new Value.Operation(Operator.CONCAT, List.of(Value.literal("mod:"), Value.literal("cow_"), Value.literal(2)))));
    }

    @Test
    void privateAndInheritedFieldsAreRead() {
        assertEquals(12, evaluate(field("age")));
        assertEquals(20f, evaluate(field("health")));
        assertThrows(UnsupportedOperationException.class, () -> evaluate(field("missing")));
    }

    @Test
    void arrayElementsAreRead() {
        assertEquals(2.5f, evaluate(new Value.Operation(Operator.INDEX, List.of(field("legs"), Value.literal(1)))));
        // Computed indices are doubles
        Value computed = new Value.Operation(Operator.SUBTRACT, List.of(Value.literal(2), Value.literal(1)));
        assertEquals("tail", evaluate(new Value.Operation(Operator.INDEX, List.of(field("parts"), computed))));
    }

    @Test
    void privateAndInheritedMethodsAreCalled() {
        assertEquals(24, evaluate(call("doubleAge")));
        assertEquals(20f, evaluate(call("getHealth")));
        assertEquals(6, evaluate(new Value.StaticCall(TEST + "Creature", "triple", List.of(Value.literal(2)))));
        assertThrows(UnsupportedOperationException.class, () -> evaluate(call("missing")));
    }

    @Test
    void overloadsArePickedByTheArguments() {
        assertEquals("int", evaluate(call("kind", Value.literal(1))));
        assertEquals("float", evaluate(call("kind", Value.literal(1f))));
        assertEquals("string", evaluate(call("kind", Value.literal("a"))));
    }

    @Test
    void computedArgumentsAreNarrowedToTheParameter() {
        Value computed = new Value.Operation(Operator.ADD, List.of(Value.literal(1), Value.literal(1.75)));
        assertEquals(2, evaluate(call("takesInt", computed)));
        assertEquals(2.75f, evaluate(call("takesFloat", computed)));
        assertEquals(2L, evaluate(call("takesLong", computed)));
        assertEquals(true, evaluate(call("takesBoolean", computed)));
    }

    @Test
    void enumConstantsAndObjectsAreFoundFromTheirConstruction() {
        assertSame(Mood.CALM, evaluate(new Value.Constructed(TEST + "Mood", List.of(Value.literal("CALM"), Value.literal(0)))));
        assertEquals(new Size(3), evaluate(new Value.Constructed(TEST + "Size", List.of(Value.literal(3)))));
    }

    @Test
    void clientClassesAreNeverLoaded() {
        Value client = new Value.StaticCall("net/minecraft/client/Minecraft", "getInstance", List.of());
        assertThrows(UnsupportedOperationException.class, () -> evaluate(client));
    }

    private Object evaluate(Value value) {
        return this.evaluator.evaluate(value, this.creature);
    }

    private Object operation(Operator operator, Object... operands) {
        return this.evaluate(new Value.Operation(operator, Arrays.stream(operands).map(Value::literal).toList()));
    }

    private static Value field(String name) {
        return new Value.InstanceField(ENTITY, TEST + "Creature", name);
    }

    private static Value call(String name, Value... args) {
        return new Value.InstanceCall(TEST + "Creature", name, ENTITY, List.of(args));
    }

    enum Mood {
        CALM,
        ANGRY
    }

    record Size(int width) {
    }

    static class Living {
        private final float health = Float.parseFloat("20");

        private float getHealth() {
            return this.health;
        }
    }

    static final class Creature extends Living {
        private final int age = Integer.parseInt("12");
        private final Mood mood = Mood.ANGRY;
        private final float[] legs = {1.5f, 2.5f};
        private final String[] parts = {"head", "tail"};

        private int doubleAge() {
            return this.age * 2;
        }

        private static int triple(int value) {
            return value * 3;
        }

        private String kind(int value) {
            return "int";
        }

        private String kind(float value) {
            return "float";
        }

        private String kind(String value) {
            return "string";
        }

        private int takesInt(int value) {
            return value;
        }

        private float takesFloat(float value) {
            return value;
        }

        private long takesLong(long value) {
            return value;
        }

        private boolean takesBoolean(boolean value) {
            return value;
        }
    }
}
