package org.geysermc.hydraulic.block;

import com.google.gson.JsonParser;
import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;
import team.unnamed.creative.blockstate.Condition;
import team.unnamed.creative.metadata.pack.FormatVersion;
import team.unnamed.creative.metadata.pack.PackFormat;
import team.unnamed.creative.serialize.minecraft.blockstate.BlockStateSerializer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MultipartConditionTest {
    private static final List<String> SIDES = List.of("none", "side", "up");

    @Test
    void valueListsMatchAnyTerm() throws Exception {
        assertEquals(54, matching("{\"north\": \"side|up\"}"));
    }

    @Test
    void negatedValuesMatchEveryOtherValue() throws Exception {
        assertEquals(54, matching("{\"north\": \"!none\"}"));
    }

    @Test
    void groupsInsideOrAndAndAreChecked() throws Exception {
        String north = "{\"north\": \"side\", \"east\": \"side\"}";
        String south = "{\"south\": \"up\", \"west\": \"up\"}";

        assertEquals(17, matching("{\"OR\": [" + north + ", " + south + "]}"));
        assertEquals(1, matching("{\"AND\": [" + north + ", " + south + "]}"));
    }

    @Test
    void plainValuesMustAllMatch() throws Exception {
        assertEquals(9, matching("{\"north\": \"side\", \"east\": \"none\"}"));
    }

    @Test
    void unknownPropertiesNeverMatch() throws Exception {
        assertFalse(BlockPackModule.matches(parse("{\"axis\": \"!y\"}"), name -> null));
    }

    // Counts the states of four sides, each none, side or up, that a "when" matches
    private static int matching(String when) throws Exception {
        Condition condition = parse(when);
        int matching = 0;
        for (String north : SIDES) {
            for (String east : SIDES) {
                for (String south : SIDES) {
                    for (String west : SIDES) {
                        Map<String, String> state = Map.of("north", north, "east", east, "south", south, "west", west);
                        if (BlockPackModule.matches(condition, state::get)) {
                            matching++;
                        }
                    }
                }
            }
        }
        return matching;
    }

    // Parsed by the same serializer that reads mods' blockstate files
    private static Condition parse(String when) throws Exception {
        String json = "{\"multipart\": [{\"when\": " + when + ", \"apply\": {\"model\": \"mod:block/part\"}}]}";
        return BlockStateSerializer.INSTANCE.deserializeFromJson(
                JsonParser.parseString(json), Key.key("mod", "block"), PackFormat.format(FormatVersion.of(75, 0))
        ).multipart().getFirst().condition();
    }
}
