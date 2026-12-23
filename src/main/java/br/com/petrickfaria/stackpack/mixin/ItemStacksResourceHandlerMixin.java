package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStacksResourceHandler.class, remap = false)
abstract class ItemStacksResourceHandlerMixin {
    @Inject(method = "getCapacity(ILnet/neoforged/neoforge/transfer/item/ItemResource;)I",
        at = @At("RETURN"), cancellable = true)
    private void stackpack$capacity(int slot, ItemResource resource, CallbackInfoReturnable<Integer> result) {
        if (StackLimits.usesStandardInsertion((ItemStacksResourceHandler) (Object) this)) {
            result.setReturnValue(resource.isEmpty() ? StackLimits.STORAGE
                : StackLimits.forItem(resource.getMaxStackSize(), StackLimits.STORAGE));
        }
    }
}
