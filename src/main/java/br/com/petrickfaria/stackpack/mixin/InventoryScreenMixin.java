package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackSlot;
import br.com.petrickfaria.stackpack.client.CreativeEquipmentScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
    @Unique private static final ResourceLocation STACKPACK_SLOT = new ResourceLocation(
        Stackpack.ID, "textures/gui/backpack_slot.png");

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
        for (var slot : menu.slots) {
            if (slot instanceof BackpackSlot) {
                RenderSystem.setShaderTexture(0, STACKPACK_SLOT);
                blit(pose, leftPos + slot.x - 1, topPos + slot.y - 1, slot.hasItem() ? 18 : 0, 0, 18, 18, 36, 18);
                return;
            }
        }
    }
}
