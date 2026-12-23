package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.ResourceSlotIndex;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ResourceHandlerSlot.class, remap = false)
abstract class ResourceHandlerSlotMixin implements ResourceSlotIndex {
    @Shadow @Final private int index;

    @Override
    public int stackpack$resourceIndex() {
        return index;
    }

    @Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true)
    private void stackpack$slotCapacity(CallbackInfoReturnable<Integer> result) {
        if (StackLimits.isExternalHandlerSlot((ResourceHandlerSlot) (Object) this)) {
            result.setReturnValue(Math.min(result.getReturnValueI(), StackLimits.STORAGE));
        }
    }

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
    private void stackpack$itemCapacity(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        if (StackLimits.isExternalHandlerSlot((ResourceHandlerSlot) (Object) this)) {
            result.setReturnValue(Math.min(result.getReturnValueI(), StackLimits.STORAGE));
        }
    }
}
