package org.geysermc.hydraulic.entity.animation;

import org.cloudburstmc.mojava.MoJava;
import org.cloudburstmc.mojava.runtime.MoRuntime;
import org.geysermc.conduit.Value;
import org.geysermc.conduit.Value.Operator;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs compiled expressions and compares them with what Java computes. Each is tried with values read
 * from the render state and with constants, which the compiler works out itself.
 */
class MolangCompilerTest {
    private static final Value X = new Value.InstanceField(new Value.Parameter(0), "State", "x");
    private static final Value Y = new Value.InstanceField(new Value.Parameter(0), "State", "y");
    private static final Value UNKNOWN = new Value.Unknown("unknown");
    private static final double[][] SAMPLES = {{1, 2}, {2, 2}, {3, 2}, {-5, 0.5}, {0, 4}};

    @Test
    void arithmeticMatchesJava() {
        check(Operator.ADD, (x, y) -> x + y);
        check(Operator.SUBTRACT, (x, y) -> x - y);
        check(Operator.MULTIPLY, (x, y) -> x * y);
        check(Operator.DIVIDE, (x, y) -> x / y);
    }

    @Test
    void comparisonsMatchJava() {
        check(Operator.EQUAL, (x, y) -> x == y ? 1 : 0);
        check(Operator.NOT_EQUAL, (x, y) -> x != y ? 1 : 0);
        check(Operator.LESS, (x, y) -> x < y ? 1 : 0);
        check(Operator.LESS_OR_EQUAL, (x, y) -> x <= y ? 1 : 0);
        check(Operator.GREATER, (x, y) -> x > y ? 1 : 0);
        check(Operator.GREATER_OR_EQUAL, (x, y) -> x >= y ? 1 : 0);
    }

    @Test
    void scaledAndShiftedTermsAreCombined() {
        Value shiftedX = operation(Operator.ADD, operation(Operator.MULTIPLY, X, Value.literal(2)), Value.literal(3));
        Value shiftedY = operation(Operator.SUBTRACT, Y, Value.literal(4));
        check(operation(Operator.ADD, shiftedX, X), (x, y) -> 2 * x + 3 + x);
        check(operation(Operator.SUBTRACT, shiftedX, operation(Operator.ADD, X, Value.literal(1))), (x, y) -> 2 * x + 3 - (x + 1));
        check(operation(Operator.MULTIPLY, shiftedX, shiftedY), (x, y) -> (2 * x + 3) * (y - 4));
        check(operation(Operator.MULTIPLY, shiftedX, Y), (x, y) -> (2 * x + 3) * y);
        check(operation(Operator.MULTIPLY, X, shiftedY), (x, y) -> x * (y - 4));
        check(operation(Operator.NEGATE, X), (x, y) -> -x);
    }

    @Test
    void logicMatchesJava() {
        Value positive = operation(Operator.GREATER, X, Value.literal(0));
        Value large = operation(Operator.GREATER, Y, Value.literal(1));
        check(operation(Operator.LOGICAL_AND, positive, large), (x, y) -> x > 0 && y > 1 ? 1 : 0);
        check(operation(Operator.LOGICAL_OR, positive, large), (x, y) -> x > 0 || y > 1 ? 1 : 0);
        check(operation(Operator.LOGICAL_NOT, positive), (x, y) -> x > 0 ? 0 : 1);
        check(new Value.Conditional(positive, X, Y), (x, y) -> x > 0 ? x : y);
        assertEquals("0", compile(operation(Operator.LOGICAL_NOT, Value.literal(true))));
        assertEquals("1", compile(operation(Operator.LOGICAL_NOT, Value.literal(false))));
    }

    @Test
    void mathCallsMatchJava() {
        check(math("toRadians", X), (x, y) -> Math.toRadians(x));
        check(math("toDegrees", X), (x, y) -> Math.toDegrees(x));
        check(math("atan2", X, Y), Math::atan2);
        check(math("square", X), (x, y) -> x * x);
        check(new Value.StaticCall("net/minecraft/util/Mth", "lerp", List.of(Value.literal(0.25f), X, Y)), (x, y) -> x + 0.25 * (y - x));
    }

    @Test
    void whatCantBeCompiledOnlyMattersWhereItIsRead() {
        assertNull(compile(operation(Operator.ADD, X, UNKNOWN)));
        assertNull(compile(operation(Operator.LOGICAL_AND, X, UNKNOWN)));
        assertNull(compile(new Value.Conditional(X, UNKNOWN, Y)));
        assertEquals("0", compile(operation(Operator.LOGICAL_AND, UNKNOWN, Value.literal(false))));
        assertEquals("1", compile(operation(Operator.LOGICAL_OR, UNKNOWN, Value.literal(true))));
        assertEquals("query.x", compile(new Value.Conditional(Value.literal(true), X, UNKNOWN)));
        assertEquals("query.y", compile(new Value.Conditional(Value.literal(false), UNKNOWN, Y)));
    }

    @Test
    void sharedExpressionsAreComputedOnce() {
        Value shared = operation(Operator.ADD, operation(Operator.MULTIPLY, X, Y), Value.literal(1));
        Value first = math("sin", shared);
        Value second = math("cos", shared);

        MolangCompiler compiler = compiler();
        compiler.add(first);
        compiler.add(second);
        String sin = compiler.compile(first);
        String cos = compiler.compile(second);
        assertEquals(1, compiler.variables().size(), compiler.variables()::toString);
        String variable = compiler.variables().getFirst().split(" = ")[0];
        assertTrue(sin.contains(variable) && cos.contains(variable), () -> sin + " " + cos);

        MoRuntime runtime = runtime(3, 2);
        compiler.variables().forEach(statement -> runtime.execute(MoJava.parse(statement)));
        assertEquals(Math.sin(7), runtime.execute(MoJava.parse(sin)).asDouble(), 1e-4);
        assertEquals(Math.cos(7), runtime.execute(MoJava.parse(cos)).asDouble(), 1e-4);
    }

    private static void check(Operator operator, DoubleBinaryOperator java) {
        check(operation(operator, X, Y), java);
        for (double[] sample : SAMPLES) {
            double expected = java.applyAsDouble(sample[0], sample[1]);
            Value a = Value.literal(sample[0]);
            Value b = Value.literal(sample[1]);
            assertEquals(expected, run(compile(operation(operator, a, b)), sample), 1e-4, operator + " of constants");
            assertEquals(expected, run(compile(operation(operator, a, Y)), sample), 1e-4, operator + " of a constant and a value");
            assertEquals(expected, run(compile(operation(operator, X, b)), sample), 1e-4, operator + " of a value and a constant");
        }
    }

    private static void check(Value value, DoubleBinaryOperator java) {
        String molang = compile(value);
        for (double[] sample : SAMPLES) {
            assertEquals(java.applyAsDouble(sample[0], sample[1]), run(molang, sample), 1e-4, () -> molang + " with x=" + sample[0] + " y=" + sample[1]);
        }
    }

    private static double run(String molang, double[] sample) {
        return runtime(sample[0], sample[1]).execute(MoJava.parse(molang)).asDouble();
    }

    private static MoRuntime runtime(double x, double y) {
        MoRuntime runtime = MoJava.createRuntime();
        runtime.getEnvironment().query.addDoubleFunction("x", _ -> x);
        runtime.getEnvironment().query.addDoubleFunction("y", _ -> y);
        return runtime;
    }

    private static Value operation(Operator operator, Value... operands) {
        return new Value.Operation(operator, List.of(operands));
    }

    private static Value math(String name, Value... args) {
        return new Value.StaticCall("java/lang/Math", name, List.of(args));
    }

    private static String compile(Value value) {
        MolangCompiler compiler = compiler();
        compiler.add(value);
        return compiler.compile(value);
    }

    private static MolangCompiler compiler() {
        return new MolangCompiler(new MolangCompiler.Inputs() {
            @Override
            public String state(@NotNull String field) {
                return "query." + field;
            }

            @Override
            public Double rest(@NotNull Value receiver, @NotNull String field) {
                return null;
            }

            @Override
            public String property(@NotNull Value value) {
                return null;
            }
        }, "t");
    }
}
