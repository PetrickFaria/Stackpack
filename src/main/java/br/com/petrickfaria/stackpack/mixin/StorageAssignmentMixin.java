package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BaseContainerBlockEntity.class, AbstractFurnaceBlockEntity.class})
abstract class StorageAssignmentMixin {
    @WrapWithCondition(method = "setItem(ILnet/minecraft/world/item/ItemStack;Z)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;limitSize(I)V"))
    private boolean stackpack$preserveAssignedExcess(ItemStack stack, int maximum, int slot, ItemStack assigned,
                                                    boolean insideTransaction) {
        // Transactional insertions already checked capacity. Extracting or rolling back may restore a legacy count.
        return !insideTransaction && stack.getCount() <= StackLimits.STORAGE;
    }
}
