package br.com.petrickfaria.stackpack.client;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpriteIntegrityTest {
    @Test
    void preservesTheEmptySlotIconFromThePreviousRelease() throws Exception {
        try (var resource = getClass().getResourceAsStream("/assets/stackpack/textures/gui/backpack_slot_empty.png")) {
            assertNotNull(resource);
            var icon = ImageIO.read(resource);
            assertNotNull(icon);
            assertEquals(128, icon.getWidth());
            assertEquals(128, icon.getHeight());
            assertEquals("850ec5984807e664e5e45c217e8eb8e2e7d080d0ccfbf9e49c8ed27e1e7459a2", argbDigest(icon));
        }
    }

    @ParameterizedTest
    @CsvSource({
        "leather, aa6f68af4c18b6495eda54d636d5904d97512381618b599c1680faca386ce6ef",
        "iron, 30a6b6397776ea3517ce1df37624cf9324fab28c9226e2bceed673e8d5371022",
        "gold, 179543204a3f23661f89384e3e12defd0bb4418230b2cbd26c46a44a926f1b4b",
        "emerald, a7a900969ce8e38a4107d05671457e278b2c2bae30f133549b96fd6ae112d7d4",
        "diamond, f20a5ba3f3d4ba1abea53ba4e4278dd96f493d736a75102f5a52f7feac149e57",
        "netherite, 37786ba6054b9b586dbe097e0dec2675d4894c3ead69a89c2876e8a4a7665994"
    })
    void preservesApprovedPixelsAndCleanAlpha(String tier, String approvedArgbDigest)
        throws IOException, NoSuchAlgorithmException {
        String path = "/assets/stackpack/textures/item/" + tier + "_backpack.png";
        try (var resource = getClass().getResourceAsStream(path)) {
            assertNotNull(resource, path);
            var sprite = ImageIO.read(resource);
            assertNotNull(sprite, path);
            assertEquals(64, sprite.getWidth());
            assertEquals(64, sprite.getHeight());
            assertTrue(sprite.getColorModel().hasAlpha());

            for (int y = 0; y < sprite.getHeight(); y++) {
                for (int x = 0; x < sprite.getWidth(); x++) {
                    int pixel = sprite.getRGB(x, y);
                    assertTrue(pixel == 0 || pixel >>> 24 == 255,
                        "Transparent pixels must have no residual RGB and visible pixels must be opaque");
                }
            }

            if (tier.equals("leather")) {
                for (int y = 19; y <= 22; y++) {
                    assertEquals(0, sprite.getRGB(8, y), "Outside the left edge");
                }
                assertEquals(0, sprite.getRGB(8, 57), "Below the left edge");
                assertEquals(0, sprite.getRGB(50, 18), "Inside the strap opening");
                assertEquals(0, sprite.getRGB(50, 19), "Inside the strap opening");
            } else {
                for (int y = 20; y <= 31; y++) {
                    assertEquals(0, sprite.getRGB(50, y), "Inside the strap opening");
                }
            }

            assertEquals(approvedArgbDigest, argbDigest(sprite));
        }
    }

    private static String argbDigest(BufferedImage image) throws NoSuchAlgorithmException {
        var pixels = ByteBuffer.allocate(image.getWidth() * image.getHeight() * Integer.BYTES);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                pixels.putInt(image.getRGB(x, y));
            }
        }
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pixels.array()));
    }
}
