package br.com.petrickfaria.stackpack.mixin;

import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEnderChestContainer.class)
abstract class EnderChestLoadMixin {
    @Redirect(method = "fromSlots", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/world/inventory/PlayerEnderChestContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private void stackpack$restoreSavedStack(PlayerEnderChestContainer chest, int slot, ItemStack stack) {
        // setItem clamps to 50. Keep the saved stack until opening can redistribute it with room checks.
        chest.getItems().set(slot, stack);
        chest.setChanged();
    }
}
