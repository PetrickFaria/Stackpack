package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BackpackGuiSprites {
    private static final Identifier LISTENER = Identifier.fromNamespaceAndPath(Stackpack.ID, "backpack_gui_sprites");
    private static final String STACKPACK_PACK = "mod/" + Stackpack.ID;
    private static final int ITEM_GUI_SIZE = 16;
    private static Map<Item, Sprite> sprites = Map.of();

    private BackpackGuiSprites() {}

    public static void register(AddClientReloadListenersEvent event) {
        event.addListener(LISTENER, (ResourceManagerReloadListener) BackpackGuiSprites::reload);
        event.addDependency(VanillaClientListeners.MODELS, LISTENER);
    }

    private static void reload(ResourceManager resources) {
        var resolved = new HashMap<Item, Sprite>();
        for (var backpack : List.of(Backpacks.LEATHER, Backpacks.COPPER, Backpacks.IRON, Backpacks.GOLD,
            Backpacks.EMERALD, Backpacks.DIAMOND, Backpacks.NETHERITE)) {
            Identifier model = backpack.getId();
            if (isStackpackResource(resources, model.withPrefix("items/").withSuffix(".json"))
                && isStackpackResource(resources, model.withPrefix("models/item/").withSuffix(".json"))) {
                Identifier itemTexture = model.withPrefix("textures/item/").withSuffix(".png");
                // Keep the resource pack's own artwork (including animation metadata) when it replaces the item PNG.
                boolean useInventoryArtwork = isStackpackResource(resources, itemTexture)
                    && resources.getResource(itemTexture.withSuffix(".mcmeta")).isEmpty();
                String atlasFolder = useInventoryArtwork ? "inventory/" : "inventory_original/";
                resolved.put(backpack.get(), new Sprite(model, new Material(Sheets.GUI_SHEET, model.withPrefix(atlasFolder))));
            }
        }
        sprites = Map.copyOf(resolved);
    }

    private static boolean isStackpackResource(ResourceManager resources, Identifier path) {
        return resources.getResource(path).map(Resource::sourcePackId).filter(STACKPACK_PACK::equals).isPresent();
    }

    public static boolean render(GuiGraphics graphics, ItemStack stack, int x, int y) {
        Sprite sprite = sprites.get(stack.getItem());
        if (sprite == null || stack.hasFoil() || !sprite.model().equals(stack.get(DataComponents.ITEM_MODEL))) {
            return false;
        }
        var texture = graphics.getSprite(sprite.material());
        if (!texture.contents().name().equals(sprite.material().texture()) || texture.contents().isAnimated()
            || texture.contents().width() != texture.contents().height()) {
            return false;
        }
        // Sample the GUI texture without baking a lit item model into the item framebuffer.
        graphics.blit(Sheets.GUI_SHEET, x, y, x + ITEM_GUI_SIZE, y + ITEM_GUI_SIZE,
            texture.getU0(), texture.getU1(), texture.getV0(), texture.getV1());
        return true;
    }

    private record Sprite(Identifier model, Material material) {}
}
