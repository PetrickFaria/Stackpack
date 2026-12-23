package br.com.petrickfaria.stackpack.client;

import com.google.gson.JsonParser;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpriteIntegrityTest {
    @Test
    void guiAtlasUsesOnlyTheExistingBackpackItemSprites() throws IOException {
        try (var resource = getClass().getResourceAsStream("/assets/minecraft/atlases/gui.json")) {
            assertNotNull(resource);
            var reader = new InputStreamReader(resource, StandardCharsets.UTF_8);
            var sources = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("sources");
            var aliases = new HashMap<String, String>();
            for (var element : sources) {
                var source = element.getAsJsonObject();
                assertEquals("minecraft:single", source.get("type").getAsString());
                aliases.put(source.get("sprite").getAsString(), source.get("resource").getAsString());
            }
            assertEquals(6, sources.size());
            assertEquals(Map.of(
                "stackpack:inventory/leather_backpack", "stackpack:item/leather_backpack",
                "stackpack:inventory/iron_backpack", "stackpack:item/iron_backpack",
                "stackpack:inventory/gold_backpack", "stackpack:item/gold_backpack",
                "stackpack:inventory/emerald_backpack", "stackpack:item/emerald_backpack",
                "stackpack:inventory/diamond_backpack", "stackpack:item/diamond_backpack",
                "stackpack:inventory/netherite_backpack", "stackpack:item/netherite_backpack"
            ), aliases);
        }
    }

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
        "leather, 75b6e0cd8b9166776cdaeb236ffad27c05c9901f4170717818f36da93a8d3b07",
        "iron, bf839c5a525bec112ddb7157b49344dfc8107af9e75962a926fbcae23edbd38b",
        "gold, 7be01e2c50de59e9a8976c9302ee2c5dc041d1454e4087bcbae8c0c202aec4cb",
        "emerald, 89648b3b925a520dcc46e344344f88d4428c91ba4e20afc789452e76890038cf",
        "diamond, 87d0772b0f8fcdb4d5c467492fe542dd62228d09644034ea67c51f34fbe74152",
        "netherite, e058c69cf1ec7a981681b1ee7e8b982aa011ab49b6ad6b402b43bf0358bf11aa"
    })
    void preservesRefinedPixelsAndCleanAlpha(String tier, String refinedArgbDigest)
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

            assertEquals(refinedArgbDigest, argbDigest(sprite));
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
