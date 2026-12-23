package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlotItemHandler.class)
abstract class SlotItemHandlerLimitMixin {
    @Shadow(remap = false) public abstract IItemHandler getItemHandler();
    @Shadow(remap = false) @Final private int index;

    @Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true)
    private void stackpack$handlerCapacity(CallbackInfoReturnable<Integer> result) {
        if (StackLimits.isExternalHandlerSlot((SlotItemHandler) (Object) this)) {
            result.setReturnValue(Math.min(StackLimits.STORAGE, result.getReturnValue()));
        }
    }

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void stackpack$handlerSlotLimit(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        IItemHandler handler = getItemHandler();
        if (handler instanceof HandlerSlotLimits limits && StackLimits.isExternalHandlerSlot((SlotItemHandler) (Object) this)) {
            result.setReturnValue(Math.min(StackLimits.forItem(stack.getMaxStackSize(), StackLimits.STORAGE),
                limits.stackpack$insertionLimit(index, stack)));
        } else if (handler.getClass() == InvWrapper.class && handler instanceof InvWrapper wrapper
            && (StackLimits.isConventionalContainer(wrapper.getInv()) || wrapper.getInv() instanceof Inventory)) {
            result.setReturnValue(wrapper.isItemValid(index, stack)
                ? StackLimits.forContainer(stack, wrapper.getInv(), index) : 0);
        }
    }
}
