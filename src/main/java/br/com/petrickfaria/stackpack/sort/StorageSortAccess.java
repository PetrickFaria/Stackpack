package br.com.petrickfaria.stackpack.sort;

import net.minecraft.world.inventory.Slot;

import java.util.List;

/** Storage menus with explicit information about movable slots and their display order. */
public interface StorageSortAccess {
    List<Slot> stackpack$storageSlots();
}
