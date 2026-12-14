package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mekanism.common.inventory.slot.BasicInventorySlot", remap = false)
abstract class MekanismSlotMixin {
    @Shadow @Final private int limit;
    @Shadow protected boolean obeyStackLimit;

    @Inject(method = "getLimit", at = @At("RETURN"), cancellable = true)
    private void stackpack$machineSlotCapacity(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        if (obeyStackLimit && limit <= 64) {
            result.setReturnValue(stack.isEmpty() ? Math.min(limit, StackLimits.STORAGE)
                : StackLimits.forItem(stack.getMaxStackSize(), Math.min(limit, StackLimits.STORAGE)));
        }
    }
}
