package org.geysermc.hydraulic.entity.geckolib;

import com.google.gson.JsonObject;
import org.geysermc.hydraulic.entity.TestMod;
import org.geysermc.hydraulic.entity.geckolib.GeckoLibEntity.LiveRotation;
import org.geysermc.hydraulic.entity.runtime.ValueEvaluator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Follows the test mod's puppet, which plays no animations, from its renderer to what Bedrock is sent.
 */
class GeckoLibLiveRotationTest {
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
    void eachBoneReadsItsOwnProperty() {
        JsonObject live = GeckoLibPack.animations(puppet).getAsJsonObject("animations").getAsJsonObject("animation.hydraulic_test_mod.puppet.live");
        assertNotNull(live);
        assertTrue(live.get("loop").getAsBoolean());

        JsonObject bones = live.getAsJsonObject("bones");
        assertEquals("[\"query.property('hydraulic_test_mod:geckolib_live_0')\",0,0]", rotation(bones, "arm"));
        assertEquals("[\"query.property('hydraulic_test_mod:geckolib_live_1')\",0,0]", rotation(bones, "jaw"));
    }

    private static double angle(int index, Angles entity) {
        return ValueEvaluator.number(new ValueEvaluator().evaluate(puppet.rotations().get(index).angle(), entity));
    }

    private static String rotation(JsonObject bones, String bone) {
        return bones.getAsJsonObject(bone).getAsJsonArray("rotation").asList().stream()
            .map(element -> element.getAsJsonPrimitive().isString() ? "\"" + element.getAsString() + "\"" : element.toString())
            .collect(java.util.stream.Collectors.joining(",", "[", "]"));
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
