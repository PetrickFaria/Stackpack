package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InvWrapper.class, remap = false)
abstract class InvWrapperLimitMixin {
    @Shadow public abstract Container getInv();

    @Redirect(method = "insertItem", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$wrapperLimit(ItemStack stack, int slot, ItemStack incoming, boolean simulate) {
        return StackLimits.forContainer(stack, getInv(), slot);
    }

    @Inject(method = "getSlotLimit", at = @At("HEAD"), cancellable = true)
    private void stackpack$wrapperSlotLimit(int slot, CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(StackLimits.containerSlotLimit(getInv(), slot));
    }
}
