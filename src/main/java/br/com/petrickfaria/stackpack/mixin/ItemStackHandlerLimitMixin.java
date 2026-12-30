package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStackHandler.class, remap = false)
abstract class ItemStackHandlerLimitMixin implements HandlerSlotLimits {
    @Shadow public abstract int getSlotLimit(int slot);
    @Shadow public abstract boolean isItemValid(int slot, ItemStack stack);
    @Shadow protected abstract int getStackLimit(int slot, ItemStack stack);

    @Override
    public int stackpack$insertionLimit(int slot, ItemStack stack) {
        return isItemValid(slot, stack) ? getStackLimit(slot, stack) : 0;
    }

    @Inject(method = "getSlotLimit", at = @At("RETURN"), cancellable = true)
    private void stackpack$defaultSlotLimit(int slot, CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(Math.min(result.getReturnValueI(), StackLimits.STORAGE));
    }

    @Inject(method = "getStackLimit", at = @At("RETURN"), cancellable = true)
    private void stackpack$itemLimit(int slot, ItemStack stack, CallbackInfoReturnable<Integer> result) {
        if (StackLimits.isConventionalHandler((ItemStackHandler) (Object) this, slot)) {
            result.setReturnValue(StackLimits.forItem(stack.getMaxStackSize(), Math.min(StackLimits.STORAGE, getSlotLimit(slot))));
        }
    }

    @ModifyVariable(method = "insertItem", at = @At(value = "STORE", ordinal = 0), ordinal = 1)
    private int stackpack$capOverriddenLimit(int limit, int slot, ItemStack stack, boolean simulate) {
        return StackLimits.isConventionalHandler((ItemStackHandler) (Object) this, slot)
            ? Math.min(limit, StackLimits.forItem(stack.getMaxStackSize(), StackLimits.STORAGE)) : limit;
    }

    @Inject(method = "deserialize", at = @At("TAIL"))
    private void stackpack$redistributeSavedStacks(ValueInput input, CallbackInfo callback) {
        ItemStackHandler handler = (ItemStackHandler) (Object) this;
        if (handler.getClass() == ItemStackHandler.class) {
            EmergencyStorage.normalizeLegacyHandler(handler);
        }
    }
}
