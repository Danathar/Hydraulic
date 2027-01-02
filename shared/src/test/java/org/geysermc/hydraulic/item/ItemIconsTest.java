package org.geysermc.hydraulic.item;

import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;
import team.unnamed.creative.item.ItemModel;
import team.unnamed.creative.item.property.ItemBooleanProperty;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ItemIconsTest {
    @Test
    void semiTransparentBottomLayerKeepsItsColour() throws IOException {
        assertEquals(0x80FFFFFF, bake(List.of(0x80FFFFFF)));
    }

    @Test
    void layerOverOpaqueLayerBlends() throws IOException {
        assertEquals(0xFF808080, bake(List.of(0xFF000000, 0x80FFFFFF)));
    }

    @Test
    void halfOverHalfAddsUpAlpha() throws IOException {
        // ~50% white over ~50% black: alpha ~0.75, colour 2/3 white
        assertEquals(0xC0AAAAAA, bake(List.of(0x80000000, 0x80FFFFFF)));
    }

    @Test
    void layerOverColouredLayerMixesEachChannel() throws IOException {
        // Half white over a colour that differs per channel: each ends up halfway to white
        assertEquals(0xFF90A0B0, bake(List.of(0xFF204060, 0x80FFFFFF)));
    }

    @Test
    void tintMultipliesTheLayer() throws IOException {
        assertEquals(0xFF79C05A, bake(List.of(0xFFFFFFFF), 0x79C05A));
        // White alone can't tell a multiplied layer from one replaced by the tint
        assertEquals(0xFF3C300B, bake(List.of(0xFF804020), 0x79C05A));
    }

    @Test
    void conditionalItemShowsItsModelAtRest() {
        ItemModel broken = ItemModel.reference(Key.key("test:item/glider_broken"));
        ItemModel whole = ItemModel.reference(Key.key("test:item/glider"));

        assertSame(whole, ItemIcons.atRest(ItemModel.conditional(ItemBooleanProperty.broken(), broken, whole)));
    }

    // Bakes 1x1 layers of the given ARGB colours and returns the resulting pixel
    private static int bake(List<Integer> pixels, Integer... tints) throws IOException {
        List<byte[]> layers = pixels.stream().map(ItemIconsTest::png).toList();
        byte[] icon = ItemIcons.bake(layers, Arrays.asList(tints));
        return ImageIO.read(new ByteArrayInputStream(icon)).getRGB(0, 0);
    }

    private static byte[] png(int argb) {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, argb);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return out.toByteArray();
    }
}
