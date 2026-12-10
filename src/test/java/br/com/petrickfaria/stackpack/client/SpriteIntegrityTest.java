package br.com.petrickfaria.stackpack.client;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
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
    void emptySlotIconIsExactlyTheLeatherSpriteInGrayscale() throws IOException {
        String textures = "/assets/stackpack/textures/";
        try (var leatherResource = getClass().getResourceAsStream(textures + "item/leather_backpack.png");
             var iconResource = getClass().getResourceAsStream(textures + "gui/backpack_slot_empty.png")) {
            assertNotNull(leatherResource);
            assertNotNull(iconResource);
            var leather = ImageIO.read(leatherResource);
            var icon = ImageIO.read(iconResource);
            assertNotNull(leather);
            assertNotNull(icon);
            assertTrue(icon.getColorModel().hasAlpha());
            assertEquals(leather.getWidth(), icon.getWidth());
            assertEquals(leather.getHeight(), icon.getHeight());

            for (int y = 0; y < icon.getHeight(); y++) {
                for (int x = 0; x < icon.getWidth(); x++) {
                    int color = leather.getRGB(x, y);
                    int red = color >>> 16 & 255;
                    int green = color >>> 8 & 255;
                    int blue = color & 255;
                    int gray = (2126 * red + 7152 * green + 722 * blue + 5000) / 10000;
                    int expected = (color & 0xff000000) | (gray << 16) | (gray << 8) | gray;
                    assertEquals(expected, icon.getRGB(x, y), "Pixel at " + x + ", " + y);
                }
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
        "leather, c75d561bd4e8afc4be7f03032e3bdce36baac38496b9aa78fe86de11b6ce2f65",
        "iron, b5a2dd528ea2442c2bb5ceb0c95494f938848b73c00a6873f233c3a114ae7d09",
        "gold, 15a69fe257d3c8168cda0beb6377b07a392ebc51dda10be75bc6ce334897dc8a",
        "emerald, 086a778596955786bc6af3cb261ff38cfa717eaf8ef3e23d51bc35d65f4a4a15",
        "diamond, bc3414d2d1a884c4244f689e44d60a2d8a468ad613f584a3209ce22c201caab1",
        "netherite, 2f1aed094d4d8b72aaa3f8578e04b88368430bc880bf9104a6630f3a18240829"
    })
    void preservesApprovedPixelsAndCleanAlpha(String tier, String approvedArgbDigest)
        throws IOException, NoSuchAlgorithmException {
        String path = "/assets/stackpack/textures/item/" + tier + "_backpack.png";
        try (var resource = getClass().getResourceAsStream(path)) {
            assertNotNull(resource, path);
            var sprite = ImageIO.read(resource);
            assertNotNull(sprite, path);
            assertEquals(128, sprite.getWidth());
            assertEquals(128, sprite.getHeight());
            assertTrue(sprite.getColorModel().hasAlpha());

            ByteBuffer originalPixels = ByteBuffer.allocate(64 * 64 * Integer.BYTES);
            for (int y = 0; y < 128; y += 2) {
                for (int x = 0; x < 128; x += 2) {
                    int pixel = sprite.getRGB(x, y);
                    assertEquals(pixel, sprite.getRGB(x + 1, y));
                    assertEquals(pixel, sprite.getRGB(x, y + 1));
                    assertEquals(pixel, sprite.getRGB(x + 1, y + 1));
                    assertTrue(pixel == 0 || pixel >>> 24 == 255,
                        "Transparent pixels must have no residual RGB and visible pixels must be opaque");
                    originalPixels.putInt(pixel);
                }
            }

            // Fingerprint of the approved 64×64 art after zeroing RGB where alpha was zero.
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(originalPixels.array());
            assertEquals(approvedArgbDigest, HexFormat.of().formatHex(digest));
        }
    }
}
