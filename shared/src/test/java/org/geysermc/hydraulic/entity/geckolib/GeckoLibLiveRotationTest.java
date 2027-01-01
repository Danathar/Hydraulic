package org.geysermc.hydraulic.entity.geckolib;

import com.google.gson.JsonObject;
import org.cloudburstmc.mojava.MoJava;
import org.cloudburstmc.mojava.runtime.MoRuntime;
import org.geysermc.hydraulic.entity.TestMod;
import org.geysermc.hydraulic.entity.geckolib.GeckoLibEntity.LiveRotation;
import org.geysermc.hydraulic.entity.runtime.ValueEvaluator;
import org.geysermc.pack.bedrock.resource.BedrockResourcePack;
import org.geysermc.pack.bedrock.resource.entity.cliententity.description.Scripts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Follows the test mod's puppet, which plays no animations, from its renderer to what Bedrock is sent.
 */
class GeckoLibLiveRotationTest {
    private static final int FRAMES = 3;

    private static GeckoLibEntity puppet;

    @BeforeAll
    static void scan() {
        puppet = TestMod.scanGeckoLib().get("puppet");
        assertNotNull(puppet);
    }

    @Test
    void bonesTheRendererTurnsAreFound() {
        assertTrue(puppet.clips().isEmpty());
        assertEquals(List.of("arm", "jaw"), puppet.rotations().stream().map(LiveRotation::bone).toList());
        assertEquals(List.of(0, 0), puppet.rotations().stream().map(LiveRotation::axis).toList());
    }

    @Test
    void anglesFollowTheEntityIndependently() {
        Angles entity = new Angles();
        entity.arm = 30;
        entity.jaw = 20;
        assertEquals(-30, angle(0, entity), 0.001);
        assertEquals(20, angle(1, entity), 0.001);

        entity.arm = -10;
        assertEquals(10, angle(0, entity), 0.001);
        assertEquals(20, angle(1, entity), 0.001);
    }

    @Test
    void eachBoneReadsItsOwnSmoothedAngle() {
        JsonObject live = GeckoLibPack.animations(puppet).getAsJsonObject("animations").getAsJsonObject("animation.hydraulic_test_mod.puppet.live");
        assertNotNull(live);
        assertTrue(live.get("loop").getAsBoolean());

        JsonObject bones = live.getAsJsonObject("bones");
        assertEquals("[\"v.hyd_live_0_angle\",0,0]", rotation(bones, "arm"));
        assertEquals("[\"v.hyd_live_1_angle\",0,0]", rotation(bones, "jaw"));
    }

    @Test
    void bonesTurnBetweenUpdatesAndReachEveryAngle() {
        Client client = new Client();
        for (int tick = 0; tick < 200; tick++) {
            client.receive(0, arm(tick));
            client.receive(1, jaw(tick));
            for (int frame = 0; frame < FRAMES; frame++) {
                double arm = client.angle("arm");
                double jaw = client.angle("jaw");
                client.draw();

                // The arm turns up to 9 degrees a tick and the jaw up to 6.25, which is shared between the frames
                assertEquals(arm, client.angle("arm"), 9.0 / FRAMES + 0.01);
                assertEquals(jaw, client.angle("jaw"), 6.25 / FRAMES + 0.01);
                if (frame == 0 && tick > 2) {
                    assertEquals(arm(tick - 2), client.angle("arm"), 0.01);
                    assertEquals(jaw(tick - 2), client.angle("jaw"), 0.01);
                }
            }
        }
    }

    @Test
    void missingUpdatesAndFullTurnsKeepTheSpeed() {
        Client client = new Client();
        for (int tick = 0; tick < 300; tick++) {
            if (tick % 7 != 3) {
                client.receive(0, turned(0, tick * 3));
            }

            for (int frame = 0; frame < FRAMES; frame++) {
                double before = client.angle("arm");
                client.draw();
                if (tick > 5) {
                    assertEquals(3.0 / FRAMES, turned(before, client.angle("arm")), 0.01, "tick " + tick);
                }
            }
        }
    }

    @Test
    void bonesSettleOnTheAngleAndStay() {
        Client client = new Client();
        client.draw();
        client.receive(0, 80);
        double before = client.angle("arm");
        for (int frame = 0; frame <= FRAMES * 2; frame++) {
            client.draw();
            assertTrue(client.angle("arm") >= before - 0.01 && client.angle("arm") <= 80.01);
            before = client.angle("arm");
        }

        for (int frame = 0; frame < 1000; frame++) {
            assertEquals(80, client.angle("arm"), 0.01);
            client.draw();
        }
    }

    // The angles the puppet works out when its arm swings 90 degrees, in the direction Bedrock turns
    private static double arm(int tick) {
        return -Math.sin(tick * 0.1) * 90;
    }

    private static double jaw(int tick) {
        return Math.abs(Math.sin(tick * 0.25)) * 25;
    }

    // How far it is from one angle to another the short way around
    private static double turned(double from, double to) {
        return Math.IEEEremainder(to - from, 360);
    }

    private static double angle(int index, Angles entity) {
        return ValueEvaluator.number(new ValueEvaluator().evaluate(puppet.rotations().get(index).angle(), entity));
    }

    private static String rotation(JsonObject bones, String bone) {
        return bones.getAsJsonObject(bone).getAsJsonArray("rotation").asList().stream()
            .map(element -> element.getAsJsonPrimitive().isString() ? "\"" + element.getAsString() + "\"" : element.toString())
            .collect(java.util.stream.Collectors.joining(",", "[", "]"));
    }

    // Draws the puppet from the files in its pack, as a Bedrock client does
    private static final class Client {
        private final MoRuntime runtime = MoJava.createRuntime();
        private final Map<String, Double> properties = new HashMap<>();
        private final String[] preAnimation;
        private final JsonObject bones;

        private Client() {
            BedrockResourcePack pack = new BedrockResourcePack(Path.of("unused"));
            GeckoLibPack.write(pack, puppet, List.of("textures/entity/puppet"));
            Scripts scripts = pack.clientEntities().get("entity/puppet.entity.json").clientEntity().description().scripts();
            this.preAnimation = scripts.preAnimation();
            assertNotNull(this.preAnimation, "nothing fills the frames between updates");

            this.bones = GeckoLibPack.animations(puppet).getAsJsonObject("animations")
                .getAsJsonObject("animation.hydraulic_test_mod.puppet.live").getAsJsonObject("bones");
            this.runtime.getEnvironment().query.addDoubleFunction("property", params -> this.properties.getOrDefault(params.getString(0), 0.0));
            this.runtime.getEnvironment().query.addDoubleFunction("delta_time", _ -> 1.0 / 20 / FRAMES);
            this.run(scripts.initialize());
        }

        private void receive(int index, double angle) {
            this.properties.put("hydraulic_test_mod:geckolib_live_" + index, angle);
        }

        private void draw() {
            this.run(this.preAnimation);
        }

        private double angle(String bone) {
            String molang = this.bones.getAsJsonObject(bone).getAsJsonArray("rotation").get(0).getAsString();
            return this.runtime.execute(MoJava.parse(molang)).asDouble();
        }

        private void run(String[] statements) {
            for (String statement : statements) {
                this.runtime.execute(MoJava.parse(statement));
            }
        }
    }

    // Stands in for the puppet, whose class can't be loaded here
    public static final class Angles {
        private float arm;
        private float jaw;

        public float getArmAngle() {
            return this.arm;
        }

        public float getJawAngle() {
            return this.jaw;
        }
    }
}
