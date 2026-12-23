package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackSlot;
import br.com.petrickfaria.stackpack.client.CreativeEquipmentScreen;
import br.com.petrickfaria.stackpack.client.access.RecipeBookVisibility;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    @Unique private static final Identifier STACKPACK_SLOT = Identifier.fromNamespaceAndPath(
        Stackpack.ID, "textures/gui/backpack_slot.png");
    @Unique private static final Identifier STACKPACK_EMPTY_SLOT_ICON = Identifier.fromNamespaceAndPath(
        Stackpack.ID, "textures/gui/backpack_slot_empty.png");

    @Unique private static final int STACKPACK_PANEL_SIZE = 30;
    @Unique private static final int STACKPACK_PANEL_INSET = 7;
    @Unique private static final int STACKPACK_PANEL_GAP = 3;
    @Unique private static final int STACKPACK_ICON_SIZE = 16;
    @Unique private static final int STACKPACK_ICON_TEXTURE_SIZE = 128;

    protected InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(method = {"init", "containerTick"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;hasInfiniteMaterials()Z"))
    private boolean stackpack$shouldOpenCreativeTabs(LocalPlayer player) {
        return !((Object) this instanceof CreativeEquipmentScreen) && player.hasInfiniteMaterials();
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void stackpack$drawEquipmentSlot(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo callback) {
        var recipeBook = (RecipeBookVisibility) this;
        boolean recipeBookOpen = recipeBook.stackpack$recipeBook().isVisible();
        if (recipeBook.stackpack$isNarrow() && recipeBookOpen) {
            return;
        }

        for (var slot : menu.slots) {
            if (slot instanceof BackpackSlot) {
                int panelSpace = STACKPACK_PANEL_SIZE + STACKPACK_PANEL_GAP;
                int x = BackpackSlot.COMPACT_X;
                int y = BackpackSlot.COMPACT_Y;
                int inset = 1;
                int size = 18;
                int textureX = 60;
                if (!recipeBookOpen && leftPos >= panelSpace) {
                    x = -panelSpace + STACKPACK_PANEL_INSET;
                } else if (width - leftPos - imageWidth >= panelSpace) {
                    x = imageWidth + STACKPACK_PANEL_GAP + STACKPACK_PANEL_INSET;
                }
                if (x < 0 || x >= imageWidth) {
                    y = STACKPACK_PANEL_INSET;
                    inset = STACKPACK_PANEL_INSET;
                    size = STACKPACK_PANEL_SIZE;
                    textureX = 0;
                }

                if (slot.x != x || slot.y != y) {
                    SlotPositionAccessor position = (SlotPositionAccessor) (Object) slot;
                    position.stackpack$setX(x);
                    position.stackpack$setY(y);
                }
                graphics.blit(RenderPipelines.GUI_TEXTURED, STACKPACK_SLOT, leftPos + x - inset, topPos + y - inset,
                    textureX + size, 0, size, size, 96, 30);
                if (!slot.hasItem()) {
                    graphics.blit(RenderPipelines.GUI_TEXTURED, STACKPACK_EMPTY_SLOT_ICON, leftPos + x, topPos + y,
                        0, 0, STACKPACK_ICON_SIZE, STACKPACK_ICON_SIZE, STACKPACK_ICON_TEXTURE_SIZE,
                        STACKPACK_ICON_TEXTURE_SIZE, STACKPACK_ICON_TEXTURE_SIZE, STACKPACK_ICON_TEXTURE_SIZE);
                }
                return;
            }
        }
    }
}
