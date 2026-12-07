package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
abstract class QuickMoveMixin {
    @Shadow @Final public NonNullList<Slot> slots;

    @Inject(method = "moveItemStackTo", at = @At("HEAD"), cancellable = true)
    private void stackpack$moveToSlots(ItemStack source, int start, int end, boolean reverse,
                                       CallbackInfoReturnable<Boolean> result) {
        boolean usesStackpackLimits = false;
        for (int index = start; index < end; index++) {
            if (stackpack$hasCustomLimit(slots.get(index))) {
                usesStackpackLimits = true;
                break;
            }
        }
        if (!usesStackpackLimits || source.isEmpty()) {
            return;
        }

        int first = reverse ? end - 1 : start;
        int step = reverse ? -1 : 1;
        int initialCount = source.getCount();
        for (int index = first; index >= start && index < end && !source.isEmpty(); index += step) {
            Slot destination = slots.get(index);
            ItemStack current = destination.getItem();
            if (destination.mayPlace(source) && !current.isEmpty() && current != source
                && ItemStack.isSameItemSameTags(source, current)) {
                int room = destination.getMaxStackSize(source) - current.getCount();
                int moved = Math.min(room, source.getCount());
                if (moved > 0) {
                    source.shrink(moved);
                    current.grow(moved);
                    destination.setChanged();
                }
            }
        }

        for (int index = first; index >= start && index < end && !source.isEmpty(); index += step) {
            Slot destination = slots.get(index);
            if (!destination.hasItem() && destination.mayPlace(source)) {
                int limit = destination.getMaxStackSize(source);
                if (limit > 0) {
                    destination.set(source.split(limit));
                    destination.setChanged();
                    if (!stackpack$hasCustomLimit(destination)) {
                        break;
                    }
                }
            }
        }
        result.setReturnValue(source.getCount() < initialCount);
    }

    @Unique
    private static boolean stackpack$hasCustomLimit(Slot slot) {
        return slot.container instanceof Inventory || slot.container instanceof StackpackStorage;
    }
}
