package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SidedInvWrapper.class, remap = false)
abstract class SidedInvWrapperLimitMixin implements HandlerSlotLimits {
    @Shadow @Final protected WorldlyContainer inv;
    @Shadow @Final protected Direction side;

    @Override
    public int stackpack$insertionLimit(int slot, ItemStack stack) {
        int targetSlot = SidedInvWrapper.getSlot(inv, slot, side);
        return targetSlot >= 0 && inv.canPlaceItem(targetSlot, stack) && inv.canPlaceItemThroughFace(targetSlot, stack, side)
            ? StackLimits.forContainer(stack, inv, targetSlot) : 0;
    }

    @Redirect(method = "insertItem", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$sidedLimit(ItemStack stack, int slot, ItemStack incoming, boolean simulate) {
        return StackLimits.forContainer(stack, inv, SidedInvWrapper.getSlot(inv, slot, side));
    }

    @Redirect(method = {"lambda$new$3", "lambda$new$4"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$emptySidedSlotLimit(ItemStack stack, int wrapperSlot, int inventorySlot, ItemStack incoming) {
        return StackLimits.forContainer(stack, inv, inventorySlot);
    }

    @Inject(method = "getSlotLimit", at = @At("HEAD"), cancellable = true)
    private void stackpack$sidedSlotLimit(int slot, CallbackInfoReturnable<Integer> result) {
        int targetSlot = slot >= 0 ? SidedInvWrapper.getSlot(inv, slot, side) : -1;
        result.setReturnValue(StackLimits.containerSlotLimit(inv, targetSlot));
    }
}
