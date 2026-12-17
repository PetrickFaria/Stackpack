package br.com.petrickfaria.stackpack.sort;

import net.minecraft.world.inventory.Slot;

import java.util.List;

/** Storage menus with explicit information about their grid and protected slots. */
public interface StorageSortAccess {
    List<Slot> stackpack$storageSlots();
    List<Slot> stackpack$storageGrid();

    /** Current server-authoritative selection for menus that can switch backing inventories. */
    default int stackpack$storageSelection() {
        return 0;
    }
}
