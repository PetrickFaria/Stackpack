package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.client.CreativeEquipmentScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeInventoryScreenMixin {
    @Inject(method = "showTab", at = @At("HEAD"), cancellable = true)
    private void stackpack$openServerInventory(CreativeModeTab tab, CallbackInfo callback) {
        if (tab.getType() != CreativeModeTab.Type.INVENTORY) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            if (client.player.inventoryMenu.getCarried().isEmpty()) {
                client.player.containerMenu = client.player.inventoryMenu;
                client.gui.setScreen(new CreativeEquipmentScreen(client.player));
            } else {
                client.gui.hud.setOverlayMessage(Component.translatable("screen.stackpack.clear_creative_cursor"), true);
            }
        }
        callback.cancel();
    }
}
