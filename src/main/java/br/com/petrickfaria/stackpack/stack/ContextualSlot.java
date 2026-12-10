package br.com.petrickfaria.stackpack.stack;

import net.minecraft.world.inventory.Slot;

public interface ContextualSlot {
    void stackpack$markStorageView();

    boolean stackpack$isExternalStorage();

    boolean stackpack$usesDestinationLimit();

    static ContextualSlot of(Slot slot) {
        return (ContextualSlot) slot;
    }
}
