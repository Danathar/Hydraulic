package org.geysermc.hydraulic.entity.geckolib;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import org.geysermc.conduit.Value;
import org.geysermc.pack.bedrock.resource.BedrockResourcePack;
import org.geysermc.pack.bedrock.resource.entity.cliententity.Description;
import org.geysermc.pack.bedrock.resource.entity.cliententity.description.Scripts;
import org.geysermc.pack.bedrock.resource.render_controllers.rendercontrollers.RenderControllers;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeckoLibPackTest {
    private static final String GEOMETRY = """
        {"format_version": "1.12.0", "minecraft:geometry": [
            {"description": {"identifier": "geometry.unknown", "texture_width": 64, "texture_height": 64}, "bones": [{"name": "head"}, {"name": "Right Arm", "parent": "head"}]},
            {"description": {"identifier": "geometry.other"}}
        ]}
        """;

    private static final String ANIMATIONS = """
        {"format_version": "1.8.0", "animations": {
            "idle": {"loop": true, "animation_length": 2, "bones": {"head": {
                "rotation": {"0.0": {"post": {"vector": [1, 2, 3]}, "lerp_mode": "catmullrom"}, "1.0": {"vector": [4, 5, 6], "easing": "easeInSine"}},
                "scale": {"vector": [1, 1, 1]}
            }}},
            "attack": {"loop": "hold_on_last_frame", "animation_length": 0.75, "bones": {"Right Arm": {"rotation": [0, 0, 0]}, "head": {"rotation": {"0.0": [0, 0, 0], "0.75": [10, 0, 0]}}}},
            "hurt": {"animation_length": 0.5}
        }}
        """;

    private static GeckoLibEntity entity(List<String> heads) {
        JsonObject animations = JsonParser.parseString(ANIMATIONS).getAsJsonObject();
        return new GeckoLibEntity(
                Identifier.fromNamespaceAndPath("mod", "beast"), JsonParser.parseString(GEOMETRY).getAsJsonObject(),
                "mod:textures/entity/beast.png", animations, heads
        );
    }

    @Test
    void clipsKeepOrderLoopAndLength() {
        List<GeckoLibEntity.Clip> clips = entity(List.of()).clips();
        assertEquals(List.of("idle", "attack", "hurt"), clips.stream().map(GeckoLibEntity.Clip::name).toList());
        assertEquals(GeckoLibEntity.Loop.LOOP, clips.get(0).loop());
        assertEquals(GeckoLibEntity.Loop.HOLD, clips.get(1).loop());
        assertEquals(0.75, clips.get(1).length());
        assertEquals(GeckoLibEntity.Loop.ONCE, clips.get(2).loop());
    }

    @Test
    void geometryIsRenamedAndAlone() {
        JsonArray geometries = GeckoLibPack.geometry(entity(List.of())).getAsJsonArray("minecraft:geometry");
        assertEquals(1, geometries.size());
        assertEquals("geometry.mod.beast", geometries.get(0).getAsJsonObject().getAsJsonObject("description").get("identifier").getAsString());
    }

    @Test
    void boneNamesHaveNoSpaces() {
        GeckoLibEntity entity = entity(List.of());
        JsonObject arm = GeckoLibPack.geometry(entity).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones").get(1).getAsJsonObject();
        assertEquals("Right_Arm", arm.get("name").getAsString());
        assertEquals("head", arm.get("parent").getAsString());

        JsonObject bones = GeckoLibPack.animations(entity).getAsJsonObject("animations")
                .getAsJsonObject("animation.mod.beast.clip" + GeckoLibEntity.state(1, GeckoLibEntity.Loop.HOLD)).getAsJsonObject("bones");
        assertTrue(bones.has("Right_Arm"));
        assertFalse(bones.has("Right Arm"));
    }

    @Test
    void everyClipIsWrittenOncePerLoop() {
        GeckoLibEntity entity = entity(List.of());
        JsonObject animations = GeckoLibPack.animations(entity).getAsJsonObject("animations");
        assertEquals(entity.states() - 1, animations.size());

        JsonObject attackLooping = animations.getAsJsonObject("animation.mod.beast.clip" + GeckoLibEntity.state(1, GeckoLibEntity.Loop.LOOP));
        assertNotNull(attackLooping);
        assertTrue(attackLooping.get("loop").getAsBoolean());
        assertTrue(attackLooping.has("bones"));
        assertFalse(animations.getAsJsonObject("animation.mod.beast.clip" + GeckoLibEntity.state(0, GeckoLibEntity.Loop.ONCE)).get("loop").getAsBoolean());
    }

    @Test
    void geckoLibKeyframesAreUnwrapped() {
        JsonObject head = GeckoLibPack.animations(entity(List.of())).getAsJsonObject("animations")
                .getAsJsonObject("animation.mod.beast.clip" + GeckoLibEntity.state(0, GeckoLibEntity.Loop.LOOP))
                .getAsJsonObject("bones").getAsJsonObject("head");
        JsonObject rotation = head.getAsJsonObject("rotation");
        assertEquals("[1,2,3]", rotation.getAsJsonObject("0.0").get("post").toString());
        assertEquals("catmullrom", rotation.getAsJsonObject("0.0").get("lerp_mode").getAsString());
        assertEquals("[4,5,6]", rotation.get("1.0").toString());
        assertEquals("[1,1,1]", head.get("scale").toString());
    }

    @Test
    void controllersFlipBetweenTwoStates() {
        GeckoLibEntity entity = entity(List.of());
        JsonObject controllers = GeckoLibPack.controllers(entity).getAsJsonObject("animation_controllers");
        assertEquals(GeckoLibEntity.CONTROLLERS, controllers.size());

        JsonObject states = controllers.getAsJsonObject("controller.animation.mod.beast.geckolib_0").getAsJsonObject("states");
        assertEquals(entity.states() - 1, states.getAsJsonObject("a").getAsJsonArray("animations").size());
        assertEquals("math.mod(query.property('mod:geckolib_0'), 2) == 1", states.getAsJsonObject("a").getAsJsonArray("transitions").get(0).getAsJsonObject().get("b").getAsString());
    }

    @Test
    void clipsAreNotSmoothed() {
        BedrockResourcePack pack = new BedrockResourcePack(Path.of("unused"));
        GeckoLibPack.write(pack, entity(List.of()), List.of("textures/entity/beast"));
        Scripts scripts = pack.clientEntities().get("entity/beast.entity.json").clientEntity().description().scripts();
        assertNull(scripts.initialize());
        assertNull(scripts.preAnimation());
    }

    @Test
    void headsLookAtTheirTarget() {
        JsonObject animations = GeckoLibPack.animations(entity(List.of("head"))).getAsJsonObject("animations");
        JsonArray rotation = animations.getAsJsonObject("animation.mod.beast.look_at").getAsJsonObject("bones").getAsJsonObject("head").getAsJsonArray("rotation");
        assertEquals("query.target_x_rotation", rotation.get(0).getAsString());
    }

    @Test
    void singleModelEntityRefersToEverythingThatIsWritten() {
        JsonObject geometry = JsonParser.parseString(GEOMETRY).getAsJsonObject();
        JsonObject source = JsonParser.parseString(ANIMATIONS).getAsJsonObject();
        GeckoLibEntity entity = new GeckoLibEntity(
                Identifier.fromNamespaceAndPath("mod", "beast"), List.of(geometry),
                new GeckoLibEntity.Variants(List.of("mod:beast"), null),
                new GeckoLibEntity.Variants(List.of("mod:textures/entity/beast.png"), null),
                source, GeckoLibEntity.Clip.of(source), List.of("head"),
                List.of(new GeckoLibEntity.LiveRotation("head", 0, Value.literal(0f)))
        );

        BedrockResourcePack pack = new BedrockResourcePack(Path.of("unused"));
        GeckoLibPack.write(pack, entity, List.of("textures/entity/beast"));

        assertEquals(GeckoLibPack.geometry(entity), file(pack, "models/entity/beast.geo.json"));
        JsonObject animations = file(pack, "animations/beast.animation.json").getAsJsonObject("animations");
        JsonObject controllers = file(pack, "animation_controllers/beast.animation_controllers.json")
                .getAsJsonObject("animation_controllers");

        Description description = description(pack);
        assertEquals("mod:beast", description.identifier());
        assertEquals(Map.of("default", "entity_alphatest"), description.materials());
        assertEquals(Map.of("default", "textures/entity/beast"), description.textures());
        assertEquals(Map.of("default", "geometry.mod.beast"), description.geometry());
        assertArrayEquals(new String[] {"controller.render.default"}, description.renderControllers());
        assertTrue(pack.renderControllers() == null || pack.renderControllers().isEmpty());

        // Every clip, look_at, live and both controllers, each under the last part of its identifier
        Set<String> written = new HashSet<>(animations.keySet());
        written.addAll(controllers.keySet());
        Map<String, String> names = description.animations();
        assertEquals(entity.states() - 1 + 2 + GeckoLibEntity.CONTROLLERS, written.size());
        assertEquals(written, new HashSet<>(names.values()));
        assertEquals(written.size(), names.size());
        names.forEach((name, id) -> assertTrue(id.endsWith("." + name), name + " is " + id));

        assertEquals(
                List.of(Map.of("geckolib_0", "1"), Map.of("geckolib_1", "1"), Map.of("look_at", "1"), Map.of("live", "1")),
                description.scripts().animate()
        );
    }

    @Test
    void severalModelsAndTexturesArePickedByProperties() {
        BedrockResourcePack pack = write(3, 3);
        Description description = description(pack);
        assertEquals(
                Map.of("default", "geometry.mod.beast", "variant1", "geometry.mod.beast.variant1", "variant2", "geometry.mod.beast.variant2"),
                description.geometry()
        );
        assertEquals(Map.of("default", "textures/0", "variant1", "textures/1", "variant2", "textures/2"), description.textures());
        assertEquals(3, file(pack, "models/entity/beast.geo.json").getAsJsonArray("minecraft:geometry").size());

        // With no head or live rotation there is only the controllers to play
        assertEquals(List.of(Map.of("geckolib_0", "1"), Map.of("geckolib_1", "1")), description.scripts().animate());

        RenderControllers controller = renderController(pack);
        assertEquals(List.of(Map.of("*", "Material.default")), controller.materials());
        assertEquals("Array.models[query.property('mod:geckolib_model')]", controller.geometry());
        assertArrayEquals(new String[] {"Array.textures[query.property('mod:geckolib_texture')]"}, controller.textures());
        assertArrayEquals(new String[] {"Geometry.default", "Geometry.variant1", "Geometry.variant2"},
                controller.arrays().geometries().get("Array.models"));
        assertArrayEquals(new String[] {"Texture.default", "Texture.variant1", "Texture.variant2"},
                controller.arrays().textures().get("Array.textures"));
    }

    @Test
    void severalModelsShareOneTexture() {
        RenderControllers controller = renderController(write(2, 1));
        assertEquals("Array.models[query.property('mod:geckolib_model')]", controller.geometry());
        assertArrayEquals(new String[] {"Texture.default"}, controller.textures());
        assertArrayEquals(new String[] {"Geometry.default", "Geometry.variant1"},
                controller.arrays().geometries().get("Array.models"));
        assertTrue(controller.arrays().textures() == null || controller.arrays().textures().isEmpty());
    }

    @Test
    void oneModelHasSeveralTextures() {
        RenderControllers controller = renderController(write(1, 2));
        assertEquals("Geometry.default", controller.geometry());
        assertArrayEquals(new String[] {"Array.textures[query.property('mod:geckolib_texture')]"}, controller.textures());
        assertArrayEquals(new String[] {"Texture.default", "Texture.variant1"},
                controller.arrays().textures().get("Array.textures"));
        assertTrue(controller.arrays().geometries() == null || controller.arrays().geometries().isEmpty());
    }

    private static BedrockResourcePack write(int models, int textures) {
        List<String> modelIds = IntStream.range(0, models).mapToObj(i -> "mod:model" + i).toList();
        List<String> paths = IntStream.range(0, textures).mapToObj(i -> "textures/" + i).toList();
        GeckoLibEntity entity = new GeckoLibEntity(
                Identifier.fromNamespaceAndPath("mod", "beast"),
                IntStream.range(0, models).mapToObj(i -> JsonParser.parseString(GEOMETRY).getAsJsonObject()).toList(),
                new GeckoLibEntity.Variants(modelIds, null),
                new GeckoLibEntity.Variants(paths, null),
                JsonParser.parseString(ANIMATIONS).getAsJsonObject(), List.of()
        );

        BedrockResourcePack pack = new BedrockResourcePack(Path.of("unused"));
        GeckoLibPack.write(pack, entity, paths);
        return pack;
    }

    private static Description description(BedrockResourcePack pack) {
        return pack.clientEntities().get("entity/beast.entity.json").clientEntity().description();
    }

    private static JsonObject file(BedrockResourcePack pack, String path) {
        byte[] bytes = pack.extraFiles().get(path);
        assertNotNull(bytes, path);
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    // The render controller written for the entity, which the entity must also name
    private static RenderControllers renderController(BedrockResourcePack pack) {
        assertArrayEquals(new String[] {"controller.render.mod.beast"}, description(pack).renderControllers());
        RenderControllers controller = pack.renderControllers().get("render_controllers/beast.render_controllers.json")
                .renderControllers().get("controller.render.mod.beast");
        assertNotNull(controller);
        return controller;
    }
}
