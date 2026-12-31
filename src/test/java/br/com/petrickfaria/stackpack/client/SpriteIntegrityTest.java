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
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpriteIntegrityTest {
    @Test
    void guiAtlasMapsEachBackpackToItsInventoryAndOriginalTextures() throws IOException {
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
            assertEquals(14, sources.size());
            assertEquals(sources.size(), aliases.size());
            for (String tier : List.of("leather", "copper", "iron", "gold", "emerald", "diamond", "netherite")) {
                String item = tier + "_backpack";
                assertEquals("stackpack:gui/backpack_items/" + item, aliases.get("stackpack:inventory/" + item));
                assertEquals("stackpack:item/" + item, aliases.get("stackpack:inventory_original/" + item));
            }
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
        "leather, 004e7670bef738cbc4feb323f060697b2cef711629b6259b82a584c93038aabc",
        "copper, c8f2b4e5852c95fe0045ccdb3f3fa85188b254714683fd93b6693682248cba92",
        "iron, ca02c7231e715f315e8fac078cd519e834e47899bbbe80e0344c7c3b85ceb648",
        "gold, 85ad35a521d0fafe7dd19a229e051978af6f8c4be9e6d4d93fbeac008956dd46",
        "emerald, 0da1746aa230e8b52ef2436af7e6539d2e7f9490a7c1a6d544f2b8875a434acd",
        "diamond, e171b01410a9d8955aadbb163f1667faa15db765d9c4c090fb357a69712c332e",
        "netherite, 325c49f06585202d3fcc975f276cb3dc68096c3c92386ca224764f07681624ee"
    })
    void usesApprovedPngInItemModelsAndInterfaces(String tier, String expectedSha256)
        throws IOException, NoSuchAlgorithmException {
        String root = "/assets/stackpack/textures/";
        String filename = tier + "_backpack.png";
        try (var item = getClass().getResourceAsStream(root + "item/" + filename);
             var gui = getClass().getResourceAsStream(root + "gui/backpack_items/" + filename)) {
            assertNotNull(item);
            assertNotNull(gui);
            byte[] png = item.readAllBytes();
            assertEquals(expectedSha256, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(png)));
            assertArrayEquals(png, gui.readAllBytes());
        }
        try (var item = getClass().getResourceAsStream(root + "item/" + filename)) {
            var sprite = ImageIO.read(item);
            assertNotNull(sprite);
            assertEquals(64, sprite.getWidth());
            assertEquals(64, sprite.getHeight());
            assertTrue(sprite.getColorModel().hasAlpha());
            int[] pixels = sprite.getRGB(0, 0, 64, 64, null, 0, 64);
            assertTrue(Arrays.stream(pixels).anyMatch(pixel -> pixel == 0), "The sprite has a transparent background");
            assertTrue(Arrays.stream(pixels).allMatch(pixel -> pixel == 0 || pixel >>> 24 == 255),
                "Transparent pixels must have no residual RGB and visible pixels must be opaque");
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
