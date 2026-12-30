package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.transfer.StacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StacksResourceHandler.class, remap = false)
abstract class StacksResourceCapacityMixin<S> {
    @Shadow protected NonNullList<S> stacks;

    @WrapOperation(method = {"getCapacityAsLong", "insert"}, at = @At(value = "INVOKE",
        target = "Lnet/neoforged/neoforge/transfer/StacksResourceHandler;getCapacity(ILnet/neoforged/neoforge/transfer/resource/Resource;)I"))
    private int stackpack$limitEffectiveCapacity(StacksResourceHandler<?, ?> handler, int slot, Resource resource,
                                                Operation<Integer> original) {
        int capacity = original.call(handler, slot, resource);
        if (handler instanceof ItemStacksResourceHandler && resource instanceof ItemResource item) {
            int limit = item.isEmpty() ? StackLimits.STORAGE : StackLimits.forItem(item.getMaxStackSize(), StackLimits.STORAGE);
            return Math.min(capacity, limit);
        }
        return capacity;
    }

    @Inject(method = "deserialize", at = @At("TAIL"))
    private void stackpack$redistributeSavedItems(ValueInput input, CallbackInfo callback) {
        if ((Object) this instanceof ItemStacksResourceHandler handler
            && handler.getClass() == ItemStacksResourceHandler.class) {
            // Stock handlers own a flat item inventory. Subclasses may group slots or forbid input on outputs.
            @SuppressWarnings("unchecked")
            NonNullList<ItemStack> contents = (NonNullList<ItemStack>) stacks;
            if (contents.stream().anyMatch(stack -> stack.getCount() > StackLimits.STORAGE)) {
                var storage = new SimpleContainer(contents.toArray(ItemStack[]::new));
                if (StorageOverflow.redistribute(storage)) {
                    for (int slot = 0; slot < contents.size(); slot++) {
                        contents.set(slot, storage.getItem(slot));
                    }
                }
            }
        }
    }
}
