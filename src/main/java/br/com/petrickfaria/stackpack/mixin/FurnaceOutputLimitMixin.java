package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceOutputLimitMixin {
    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true)
    private void stackpack$fitNewResult(NonNullList<ItemStack> items, int capacity, ItemStack result,
                                        CallbackInfoReturnable<Boolean> callback) {
        if (result.getCount() > StackLimits.forItem(result.getMaxStackSize(), Math.min(capacity, StackLimits.STORAGE))) {
            callback.setReturnValue(false);
        }
    }

    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$outputLimit(ItemStack result) {
        return StackLimits.forItem(result.getMaxStackSize(), StackLimits.STORAGE);
    }
}
