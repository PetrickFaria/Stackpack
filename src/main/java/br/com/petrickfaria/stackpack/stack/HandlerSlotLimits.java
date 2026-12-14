package br.com.petrickfaria.stackpack.stack;

import net.minecraft.world.item.ItemStack;

/** Reads a standard Forge slot's insertion limit without temporarily changing its contents. */
public interface HandlerSlotLimits {
    int stackpack$insertionLimit(int slot, ItemStack stack);

    default boolean stackpack$isSortable(int slot) {
        return true;
    }
}
