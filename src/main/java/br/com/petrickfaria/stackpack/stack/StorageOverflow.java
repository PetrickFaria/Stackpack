package br.com.petrickfaria.stackpack.stack;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiPredicate;
import java.util.stream.IntStream;

/** Moves saved excess only into storage that has room for the same item and components. */
public final class StorageOverflow {
    private StorageOverflow() {}

    public static boolean redistribute(Container storage) {
        if (!StackLimits.isConventionalContainer(storage) || !hasExcess(storage)) {
            return false;
        }
        return redistribute(storage, IntStream.range(0, storage.getContainerSize()).toArray(), storage::canPlaceItem);
    }

    public static boolean hasExcess(Container storage) {
        for (int slot = 0; slot < storage.getContainerSize(); slot++) {
            if (storage.getItem(slot).getCount() > StackLimits.STORAGE) {
                return true;
            }
        }
        return false;
    }

    /** The supplied slots must all belong to the same storage bank. */
    public static boolean redistribute(Container storage, int[] slots, BiPredicate<Integer, ItemStack> accepts) {
        boolean moved = false;
        for (int sourceSlot : slots) {
            ItemStack source = storage.getItem(sourceSlot);
            if (source.getCount() <= StackLimits.STORAGE) {
                continue;
            }
            int originalExcess = source.getCount() - StackLimits.forContainer(source, storage, sourceSlot);
            int excess = placeExcess(storage, slots, accepts, source, originalExcess, false);
            moved |= placeExcess(storage, slots, accepts, source, excess, true) != originalExcess;
        }
        return moved;
    }

    private static int placeExcess(Container storage, int[] slots, BiPredicate<Integer, ItemStack> accepts,
                                   ItemStack source, int excess, boolean emptySlots) {
        for (int slot : slots) {
            if (excess == 0) {
                break;
            }
            ItemStack current = storage.getItem(slot);
            if (current.isEmpty() != emptySlots
                || (!emptySlots && !ItemStack.isSameItemSameComponents(current, source)) || !accepts.test(slot, source)) {
                continue;
            }
            int inserted = Math.min(excess, StackLimits.forContainer(source, storage, slot) - current.getCount());
            if (inserted <= 0) {
                continue;
            }
            if (emptySlots) {
                storage.setItem(slot, source.copyWithCount(inserted), true);
                ItemStack actual = storage.getItem(slot);
                inserted = ItemStack.isSameItemSameComponents(source, actual) ? Math.min(inserted, actual.getCount()) : 0;
            } else {
                current.grow(inserted);
            }
            source.shrink(inserted);
            excess -= inserted;
        }
        return excess;
    }
}
