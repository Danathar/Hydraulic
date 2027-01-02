package org.geysermc.hydraulic.util;

import org.junit.jupiter.api.Test;
import team.unnamed.creative.base.Writable;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ImageUtilTest {
    @Test
    void opaqueImage() throws IOException {
        assertEquals(ImageUtil.Transparency.OPAQUE, transparency(BufferedImage.TYPE_INT_RGB, 0xFF336699, 0xFF336699));
        assertEquals(ImageUtil.Transparency.OPAQUE, transparency(BufferedImage.TYPE_INT_ARGB, 0xFF336699, 0xFF336699));
    }

    @Test
    void holesMakeCutout() throws IOException {
        assertEquals(ImageUtil.Transparency.CUTOUT, transparency(BufferedImage.TYPE_INT_ARGB, 0xFF336699, 0x00000000));
    }

    @Test
    void semiTransparentPixelsMakeTranslucent() throws IOException {
        assertEquals(ImageUtil.Transparency.TRANSLUCENT, transparency(BufferedImage.TYPE_INT_ARGB, 0x80336699, 0x80336699));
    }

    @Test
    void fewSemiTransparentPixelsStayCutout() throws IOException {
        // Soft edges: 8 of the 64 visible pixels, below the quarter that makes a texture translucent
        assertEquals(ImageUtil.Transparency.CUTOUT, transparency(BufferedImage.TYPE_INT_ARGB, 0x80336699, 0xFF336699, 1));
        // Exactly a quarter is enough
        assertEquals(ImageUtil.Transparency.TRANSLUCENT, transparency(BufferedImage.TYPE_INT_ARGB, 0x80336699, 0xFF336699, 2));
    }

    // 8x8 image: the first 3 rows use the first colour, the rest the second
    private static ImageUtil.Transparency transparency(int type, int first, int second) throws IOException {
        return transparency(type, first, second, 3);
    }

    // 8x8 image: the given number of rows use the first colour, the rest the second
    private static ImageUtil.Transparency transparency(int type, int first, int second, int rows) throws IOException {
        BufferedImage image = new BufferedImage(8, 8, type);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                image.setRGB(x, y, y < rows ? first : second);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return ImageUtil.transparency(Writable.bytes(out.toByteArray()));
    }
}
