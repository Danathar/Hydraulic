package org.geysermc.hydraulic.entity.animation;

import org.cloudburstmc.mojava.MoJava;
import org.cloudburstmc.mojava.runtime.MoRuntime;
import org.geysermc.conduit.ConduitContext;
import org.geysermc.conduit.Summary;
import org.geysermc.conduit.Value;
import org.geysermc.conduit.VirtualMachine;
import org.geysermc.conduit.VirtualMachineFactory;
import org.geysermc.hydraulic.entity.CustomEntity;
import org.geysermc.hydraulic.entity.JavaEntityModel;
import org.geysermc.hydraulic.entity.TestMod;
import org.geysermc.pack.bedrock.resource.animations.ActorAnimation;
import org.geysermc.pack.bedrock.resource.animations.actoranimation.Animations;
import org.geysermc.pack.bedrock.resource.animations.actoranimation.animations.Bones;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimationCompilerTest {
    private static final Map<String, String> QUERIES = Map.ofEntries(
        Map.entry("walkAnimationPos", "modified_distance_moved"),
        Map.entry("walkAnimationSpeed", "modified_move_speed"),
        Map.entry("yRot", "target_y_rotation"),
        Map.entry("xRot", "target_x_rotation"),
        Map.entry("bodyRot", "body_y_rotation"),
        Map.entry("deathTime", "death_ticks"),
        Map.entry("isBaby", "is_baby"),
        Map.entry("isInWater", "is_in_water"),
        Map.entry("isDiscrete", "is_sneaking"),
        Map.entry("isInvisible", "is_invisible"),
        Map.entry("displayFireAnimation", "is_on_fire")
    );

    private static final Map<String, Compiled> compiled = new HashMap<>();

    @BeforeAll
    static void compile() {
        ConduitContext context = TestMod.context();
        VirtualMachine vm = VirtualMachineFactory.create(context).await();
        for (CustomEntity entity : TestMod.scan(context).values()) {
            Summary constructor = vm.summarize(entity.binding().modelClass(), "<init>", null);
            Summary setupAnim = vm.summarize(entity.binding().modelClass(), "setupAnim", null);
            assertNotNull(constructor);
            assertNotNull(setupAnim);
            BoneMap bones = BoneMap.of(constructor, entity.model());
            AnimationCompiler.CompiledAnimation animation = AnimationCompiler.compile("animation." + entity.id().getPath(), setupAnim, bones,
                entity.model().scale(), RenderStateQueries::query, LoggerFactory.getLogger("test"));
            compiled.put(entity.id().getPath(), new Compiled(animation, bones, entity.animation()));
        }
    }

    @Test
    void critterWalks() {
        AnimationCompiler.CompiledAnimation critter = compiled.get("critter").animation();
        assertNotNull(critter);
        AnimationCompiler.Channel leg = critter.channels().stream()
            .filter(channel -> channel.bone().equals("leg0") && channel.kind() == AnimationCompiler.Channel.Kind.ROTATION)
            .findFirst().orElseThrow(() -> new AssertionError(critter.channels()));
        assertTrue(leg.molang()[0].contains("math.cos") && leg.molang()[0].contains("query.modified_distance_moved"), leg.molang()[0]);
        assertEquals("0", leg.molang()[1]);
    }

    @Test
    void molangMatchesJava() {
        Random random = new Random(1);
        int checked = 0;
        List<String> mismatches = new ArrayList<>();
        for (Map.Entry<String, Compiled> entry : compiled.entrySet()) {
            AnimationCompiler.CompiledAnimation animation = entry.getValue().animation();
            if (animation == null) {
                continue;
            }

            for (int sample = 0; sample < 200; sample++) {
                Map<String, Double> state = sample(random);
                MoRuntime runtime = runtime(state);
                for (String statement : animation.preAnimation()) {
                    runtime.execute(MoJava.parse(statement));
                }

                for (AnimationCompiler.Channel channel : animation.channels()) {
                    for (int axis = 0; axis < 3; axis++) {
                        Value value = channel.values()[axis];
                        if (value == null || channel.molang()[axis].equals(channel.kind() == AnimationCompiler.Channel.Kind.SCALE ? "1" : "0")
                            && !(value instanceof Value.Literal)) {
                            continue;
                        }

                        double expected = evaluate(value, state, entry.getValue().bones());
                        double actual = runtime.execute(MoJava.parse(channel.molang()[axis])).asDouble();
                        checked++;
                        if (Math.abs(expected - actual) > 1e-3 * Math.max(1, Math.abs(expected))) {
                            mismatches.add(entry.getKey() + " " + channel.bone() + " " + channel.kind() + "[" + axis + "] expected "
                                + expected + " got " + actual + " for " + channel.molang()[axis]);
                        }
                    }
                }
            }
        }

        int total = checked;
        assertTrue(total > 1000, () -> "only checked " + total);
        assertTrue(mismatches.isEmpty(), () -> mismatches.size() + " mismatches, first: " + mismatches.subList(0, Math.min(5, mismatches.size())));
    }

    @Test
    void animationFileHoldsEveryChannelAndKeyframeAnimation() {
        for (String entity : List.of("critter", "golem")) {
            AnimationCompiler.CompiledAnimation animation = compiled.get(entity).scanned();
            assertNotNull(animation, entity);
            ActorAnimation file = animation.toAnimation();
            assertEquals("1.8.0", file.formatVersion());

            Set<String> names = animation.keyframes().stream()
                .map(AnimationCompiler.KeyframeAnimation::name)
                .collect(Collectors.toSet());
            if (!animation.channels().isEmpty()) {
                names.add(animation.name());
            }
            assertEquals(names, file.animations().keySet());

            for (AnimationCompiler.KeyframeAnimation keyframe : animation.keyframes()) {
                Animations written = file.animations().get(keyframe.name());
                assertSame(keyframe.animation(), written);
                assertEquals(Boolean.TRUE, written.loop(), keyframe.name());
                assertTrue(!written.bones().isEmpty(), keyframe.name());
            }

            if (animation.channels().isEmpty()) {
                continue;
            }

            Animations main = file.animations().get(animation.name());
            assertEquals(Boolean.TRUE, main.loop());
            assertEquals(animation.channels().stream().map(AnimationCompiler.Channel::bone).collect(Collectors.toSet()),
                main.bones().keySet());
            for (AnimationCompiler.Channel channel : animation.channels()) {
                Bones bone = main.bones().get(channel.bone());
                String[] written = switch (channel.kind()) {
                    case ROTATION -> bone.rotation().get("0.0").post();
                    case POSITION -> bone.position().get("0.0").post();
                    case SCALE -> bone.scale().get("0.0").post();
                };
                assertArrayEquals(channel.molang(), written, channel.bone() + " " + channel.kind());
            }
        }

        // The loops above check nothing unless the test mod still has both sorts of animation
        assertTrue(!compiled.get("critter").scanned().channels().isEmpty());
        assertEquals(2, compiled.get("golem").scanned().keyframes().size());
    }

    @Test
    void oneOffAnimationsStartWhenTheirStateChanges() {
        AnimationCompiler.CompiledAnimation golem = compiled.get("golem").scanned();
        assertNotNull(golem);
        AnimationCompiler.KeyframeAnimation wave = golem.keyframes().stream()
            .filter(keyframe -> keyframe.name().endsWith(".wave_animation"))
            .findFirst().orElseThrow(() -> new AssertionError(golem.keyframes()));

        // The property holds the tick the wave started on, or -1 while it isn't playing
        Map<String, Double> properties = new HashMap<>();
        double[] lifeTime = {0};
        MoRuntime runtime = MoJava.createRuntime();
        runtime.getEnvironment().query.addDoubleFunction("property", params -> properties.getOrDefault(params.getString(0), 0.0));
        runtime.getEnvironment().query.addDoubleFunction("life_time", _ -> lifeTime[0]);
        runtime.getEnvironment().query.addDoubleFunction("modified_distance_moved", _ -> 0.0);
        runtime.getEnvironment().query.addDoubleFunction("modified_move_speed", _ -> 0.0);
        for (String statement : golem.initialize()) {
            runtime.execute(MoJava.parse(statement));
        }

        // Each row is the property, query.life_time, and the weight and time the wave should then have.
        // A time of -1 isn't checked, as nothing is drawn. Starting on tick 0 must count as a change too.
        double[][] frames = {
            {0, 5.25, 1, 0},
            {0, 5.5, 1, 0.25},
            {0, 6.0, 1, 0.75},
            {-1, 7.0, 0, -1},
            {200, 10.25, 1, 0},
            {200, 10.75, 1, 0.5}
        };
        for (double[] frame : frames) {
            properties.put("hydraulic_test_mod:wave_animation_state", frame[0]);
            lifeTime[0] = frame[1];
            for (String statement : golem.preAnimation()) {
                runtime.execute(MoJava.parse(statement));
            }

            String at = "at " + frame[1];
            assertEquals(frame[2], runtime.execute(MoJava.parse(wave.weight())).asDouble(), 0.001, at);
            if (frame[3] >= 0) {
                assertEquals(frame[3], runtime.execute(MoJava.parse(wave.time())).asDouble(), 0.001, at);
            }
        }
    }

    private static Map<String, Double> sample(Random random) {
        Map<String, Double> state = new HashMap<>();
        state.put("walkAnimationPos", random.nextDouble() * 100);
        state.put("walkAnimationSpeed", random.nextDouble());
        state.put("ageInTicks", random.nextDouble() * 1000);
        state.put("yRot", random.nextDouble() * 120 - 60);
        state.put("xRot", random.nextDouble() * 90 - 45);
        state.put("bodyRot", random.nextDouble() * 360);
        state.put("deathTime", (double) random.nextInt(20));
        for (String flag : List.of("isBaby", "isInWater", "isDiscrete", "isInvisible", "displayFireAnimation")) {
            state.put(flag, random.nextBoolean() ? 1d : 0d);
        }

        return state;
    }

    private static MoRuntime runtime(Map<String, Double> state) {
        MoRuntime runtime = MoJava.createRuntime();
        QUERIES.forEach((field, query) -> runtime.getEnvironment().query.addDoubleFunction(query, _ -> state.get(field)));
        runtime.getEnvironment().query.addDoubleFunction("life_time", _ -> state.get("ageInTicks") / 20);
        return runtime;
    }

    private static double evaluate(Value value, Map<String, Double> state, BoneMap bones) {
        return switch (value) {
            case Value.Literal(Number n) -> n instanceof Float f ? Double.parseDouble(f.toString()) : n.doubleValue();
            case Value.Literal(Boolean b) -> b ? 1 : 0;
            case Value.InstanceField(Value.Parameter _, String _, String field) -> {
                String query = RenderStateQueries.query(field);
                if (state.containsKey(field)) {
                    yield state.get(field);
                }
                yield Double.parseDouble(query.replaceAll("[()]", ""));
            }
            case Value.InstanceField(Value receiver, String _, String field) -> rest(bones.bone(receiver).part(), field);
            case Value.Conditional(Value condition, Value then, Value otherwise) ->
                evaluate(condition, state, bones) != 0 ? evaluate(then, state, bones) : evaluate(otherwise, state, bones);
            case Value.StaticCall(String _, String name, List<Value> args) -> {
                double a = evaluate(args.getFirst(), state, bones);
                yield switch (name) {
                    case "sin" -> Math.sin(a);
                    case "cos" -> Math.cos(a);
                    case "abs" -> Math.abs(a);
                    case "sqrt" -> Math.sqrt(a);
                    case "min" -> Math.min(a, evaluate(args.get(1), state, bones));
                    case "max" -> Math.max(a, evaluate(args.get(1), state, bones));
                    case "clamp" -> Math.min(evaluate(args.get(2), state, bones), Math.max(a, evaluate(args.get(1), state, bones)));
                    default -> throw new IllegalStateException(name);
                };
            }
            case Value.Operation(Value.Operator operator, List<Value> operands) -> {
                double a = evaluate(operands.getFirst(), state, bones);
                if (operands.size() == 1) {
                    yield switch (operator) {
                        case NEGATE -> -a;
                        case LOGICAL_NOT -> a == 0 ? 1 : 0;
                        case TRUNCATE -> (long) a;
                        default -> throw new IllegalStateException(operator.name());
                    };
                }

                if (operator == Value.Operator.LOGICAL_AND || operator == Value.Operator.LOGICAL_OR) {
                    boolean and = operator == Value.Operator.LOGICAL_AND;
                    for (Value operand : operands) {
                        if ((evaluate(operand, state, bones) != 0) != and) {
                            yield and ? 0 : 1;
                        }
                    }
                    yield and ? 1 : 0;
                }

                double b = evaluate(operands.get(1), state, bones);
                yield switch (operator) {
                    case ADD -> a + b;
                    case SUBTRACT -> a - b;
                    case MULTIPLY -> a * b;
                    case DIVIDE -> a / b;
                    case REMAINDER -> a % b;
                    case EQUAL -> a == b ? 1 : 0;
                    case NOT_EQUAL -> a != b ? 1 : 0;
                    case LESS -> a < b ? 1 : 0;
                    case LESS_OR_EQUAL -> a <= b ? 1 : 0;
                    case GREATER -> a > b ? 1 : 0;
                    case GREATER_OR_EQUAL -> a >= b ? 1 : 0;
                    default -> throw new IllegalStateException(operator.name());
                };
            }
            default -> throw new IllegalStateException(String.valueOf(value));
        };
    }

    private static double rest(JavaEntityModel.Part part, String field) {
        JavaEntityModel.Pose pose = part.pose() == null ? JavaEntityModel.Pose.ZERO : part.pose();
        return switch (field) {
            case "x" -> pose.x();
            case "y" -> pose.y();
            case "z" -> pose.z();
            case "xRot" -> pose.xRot();
            case "yRot" -> pose.yRot();
            case "zRot" -> pose.zRot();
            default -> 1;
        };
    }

    /**
     * @param animation compiled with only the vanilla queries, so that every value can be checked against Java
     * @param scanned compiled as the scanner does for a server, which can also send entity properties
     */
    private record Compiled(AnimationCompiler.CompiledAnimation animation, BoneMap bones,
                            AnimationCompiler.CompiledAnimation scanned) {
    }
}
