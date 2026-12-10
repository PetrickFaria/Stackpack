package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackSlot;
import br.com.petrickfaria.stackpack.client.CreativeEquipmentScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    @Unique private static final ResourceLocation STACKPACK_SLOT = new ResourceLocation(
        Stackpack.ID, "textures/gui/backpack_slot.png");
    @Unique private static final ResourceLocation STACKPACK_EMPTY_SLOT_ICON = new ResourceLocation(
        Stackpack.ID, "textures/gui/backpack_slot_empty.png");

    @Unique private static final int STACKPACK_PANEL_SIZE = 30;
    @Unique private static final int STACKPACK_PANEL_INSET = 7;
    @Unique private static final int STACKPACK_PANEL_GAP = 3;
    @Unique private static final int STACKPACK_ICON_SIZE = 16;
    @Unique private static final int STACKPACK_ICON_TEXTURE_SIZE = 128;

    @Shadow private boolean widthTooNarrow;
    @Shadow public abstract RecipeBookComponent getRecipeBookComponent();

    protected InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(method = {"init", "containerTick"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;hasInfiniteItems()Z"))
    private boolean stackpack$shouldOpenCreativeTabs(MultiPlayerGameMode mode) {
        return !((Object) this instanceof CreativeEquipmentScreen) && mode.hasInfiniteItems();
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void stackpack$drawEquipmentSlot(PoseStack pose, float partialTick, int mouseX, int mouseY,
                                            CallbackInfo callback) {
        boolean recipeBookOpen = getRecipeBookComponent().isVisible();
        if (widthTooNarrow && recipeBookOpen) {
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

                SlotPositionAccessor position = (SlotPositionAccessor) (Object) slot;
                position.stackpack$setX(x);
                position.stackpack$setY(y);
                RenderSystem.setShaderTexture(0, STACKPACK_SLOT);
                // Both panel sizes already have a frame without the old placeholder in the atlas.
                blit(pose, leftPos + x - inset, topPos + y - inset, textureX + size, 0, size, size, 96, 30);
                if (!slot.hasItem()) {
                    RenderSystem.setShaderTexture(0, STACKPACK_EMPTY_SLOT_ICON);
                    blit(pose, leftPos + x, topPos + y, STACKPACK_ICON_SIZE, STACKPACK_ICON_SIZE, 0.0F, 0.0F,
                        STACKPACK_ICON_TEXTURE_SIZE, STACKPACK_ICON_TEXTURE_SIZE,
                        STACKPACK_ICON_TEXTURE_SIZE, STACKPACK_ICON_TEXTURE_SIZE);
                }
                return;
            }
        }
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void stackpack$keepPanelInside(double mouseX, double mouseY, int left, int top, int button,
                                           CallbackInfoReturnable<Boolean> result) {
        if (widthTooNarrow && getRecipeBookComponent().isVisible()) {
            return;
        }
        for (var slot : menu.slots) {
            if (slot instanceof BackpackSlot && (slot.x < 0 || slot.x >= imageWidth)) {
                int panelX = left + slot.x - STACKPACK_PANEL_INSET;
                int panelY = top + slot.y - STACKPACK_PANEL_INSET;
                if (mouseX >= panelX && mouseX < panelX + STACKPACK_PANEL_SIZE
                    && mouseY >= panelY && mouseY < panelY + STACKPACK_PANEL_SIZE) {
                    result.setReturnValue(false);
                }
                return;
            }
        }
    }
}
