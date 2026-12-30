package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StorageView;
import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(SimpleContainer.class)
abstract class SimpleStorageViewMixin implements StorageView {
    @Shadow @Final private NonNullList<ItemStack> items;
    @Shadow public abstract void setChanged();
    @Unique private boolean stackpack$physicalStorage;

    @Override
    public void stackpack$markPhysical() {
        stackpack$physicalStorage = true;
    }

    @Redirect(method = "moveItemsBetweenStacks", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/SimpleContainer;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$limitPhysicalMerge(SimpleContainer target, ItemStack stack) {
        return stackpack$physicalStorage ? StackLimits.forContainer(stack, target) : target.getMaxStackSize(stack);
    }

    @Inject(method = "canAddItem", at = @At("HEAD"), cancellable = true)
    private void stackpack$checkRoom(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        var storage = (SimpleContainer) (Object) this;
        if (!StackLimits.isConventionalContainer(storage)) {
            return;
        }
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack current = items.get(slot);
            if ((current.isEmpty() || ItemStack.isSameItemSameComponents(current, stack))
                && current.getCount() < StackLimits.forContainer(stack, storage, slot) && storage.canPlaceItem(slot, stack)) {
                result.setReturnValue(true);
                return;
            }
        }
        result.setReturnValue(false);
    }

    @Inject(method = "addItem", at = @At("HEAD"), cancellable = true)
    private void stackpack$insertWithRemainder(ItemStack stack, CallbackInfoReturnable<ItemStack> result) {
        var storage = (SimpleContainer) (Object) this;
        if (stack.isEmpty() || !StackLimits.isConventionalContainer(storage)) {
            return;
        }
        ItemStack remainder = stack.copy();
        for (int pass = 0; pass < 2; pass++) {
            for (int slot = 0; slot < items.size() && !remainder.isEmpty(); slot++) {
                ItemStack current = items.get(slot);
                if (current.isEmpty() != (pass == 1)
                    || (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, remainder))
                    || !storage.canPlaceItem(slot, remainder)) {
                    continue;
                }
                int moved = Math.min(remainder.getCount(), StackLimits.forContainer(remainder, storage, slot) - current.getCount());
                if (moved > 0) {
                    if (current.isEmpty()) {
                        storage.setItem(slot, remainder.copyWithCount(moved));
                        ItemStack actual = storage.getItem(slot);
                        if (ItemStack.isSameItemSameComponents(remainder, actual)) {
                            remainder.shrink(Math.min(moved, actual.getCount()));
                        }
                    } else {
                        current.grow(moved);
                        remainder.shrink(moved);
                        setChanged();
                    }
                }
            }
        }
        result.setReturnValue(remainder.isEmpty() ? ItemStack.EMPTY : remainder);
    }

    @WrapWithCondition(method = "setItem(ILnet/minecraft/world/item/ItemStack;Z)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;limitSize(I)V"))
    private boolean stackpack$preserveAssignedExcess(ItemStack stack, int maximum, int slot, ItemStack assigned,
                                                    boolean insideTransaction) {
        // Direct assignments cannot return a remainder. Preserve saved excess and transactional snapshots.
        return (!insideTransaction && stack.getCount() <= StackLimits.STORAGE)
            || !StackLimits.isConventionalContainer((SimpleContainer) (Object) this);
    }

    @Inject(method = "fromItemList", at = @At("HEAD"), cancellable = true)
    private void stackpack$restoreWithoutTruncation(ValueInput.TypedInputList<ItemStack> saved, CallbackInfo callback) {
        var storage = (SimpleContainer) (Object) this;
        if (!StackLimits.isConventionalContainer(storage)) {
            return;
        }
        var stacks = new ArrayList<ItemStack>();
        saved.forEach(stacks::add);
        // This save format writes a flat list of occupied slots. Restore every saved stack before finding room.
        if (stacks.size() <= items.size()) {
            items.clear();
            for (int slot = 0; slot < stacks.size(); slot++) {
                items.set(slot, stacks.get(slot));
            }
            StorageOverflow.redistribute(storage);
            setChanged();
            callback.cancel();
        }
    }
}
