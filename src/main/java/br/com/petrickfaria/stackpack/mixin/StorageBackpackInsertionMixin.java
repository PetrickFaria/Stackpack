package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({RandomizableContainerBlockEntity.class, HopperBlockEntity.class, AbstractMinecartContainer.class,
    CompoundContainer.class, SimpleContainer.class})
abstract class StorageBackpackInsertionMixin {
    @Inject(method = "setItem", at = @At("TAIL"))
    private void stackpack$unpackBackpack(int slot, ItemStack stack, CallbackInfo callback) {
        EmergencyStorage.afterContainerInsertion((Container) (Object) this, slot, stack);
    }
}
