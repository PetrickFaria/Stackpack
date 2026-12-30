package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerEntity.class)
public interface ContainerVehicleStorageMixin {
    @Inject(method = "readChestVehicleSaveData", at = @At("TAIL"))
    private void stackpack$redistributeSavedItems(ValueInput input, CallbackInfo callback) {
        ContainerEntity vehicle = (ContainerEntity) this;
        if (vehicle.getContainerLootTable() == null) {
            StorageOverflow.redistribute(vehicle);
        }
    }

    @WrapWithCondition(method = "setChestVehicleItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;limitSize(I)V"))
    private boolean stackpack$preserveAssignedExcess(ItemStack stack, int capacity) {
        return stack.getCount() <= StackLimits.STORAGE;
    }
}
