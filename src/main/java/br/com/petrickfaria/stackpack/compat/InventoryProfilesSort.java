package br.com.petrickfaria.stackpack.compat;

import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The limits and eligible slots for one Inventory Profiles Next sorting plan. */
public final class InventoryProfilesSort {
    private static final ThreadLocal<InventoryProfilesSort> CURRENT = new ThreadLocal<>();

    private final Player player;
    private final AbstractContainerMenu menu;
    private final Set<Integer> allowed = new HashSet<>();
    private final Set<Integer> locked = new HashSet<>();
    private int capacity;
    private boolean invalid;

    private InventoryProfilesSort(Player player, AbstractContainerMenu menu) {
        this.player = player;
        this.menu = menu;
    }

    public static boolean begin(Player player, AbstractContainerMenu menu) {
        if (player == null || player.containerMenu != menu || !menu.getCarried().isEmpty()) {
            return false;
        }
        CURRENT.set(new InventoryProfilesSort(player, menu));
        return true;
    }

    public static void end() {
        CURRENT.remove();
    }

    public static int limit(int original) {
        InventoryProfilesSort sort = CURRENT.get();
        return sort == null || sort.capacity == 0 ? original : StackLimits.forItem(original, sort.capacity);
    }

    public static void readLocks(Iterable<Integer> lockedPlayerSlots) {
        InventoryProfilesSort sort = CURRENT.get();
        if (sort != null) {
            lockedPlayerSlots.forEach(sort.locked::add);
        }
    }

    public static void filterStorage(List<Integer> indices) {
        InventoryProfilesSort sort = CURRENT.get();
        if (sort != null) {
            indices.removeIf(index -> !sort.isOrdinaryStorage(sort.menu.getSlot(index)));
            List<ItemStack> stacks = indices.stream().map(sort.menu::getSlot).map(Slot::getItem)
                .filter(stack -> !stack.isEmpty()).toList();
            indices.removeIf(index -> {
                Slot slot = sort.menu.getSlot(index);
                return stacks.stream().anyMatch(stack -> !slot.mayPlace(stack)
                    || StackLimits.forSlot(slot, stack) != StackLimits.forItem(stack.getMaxStackSize(), StackLimits.STORAGE));
            });
        }
    }

    public static List<Integer> select(List<Integer> indices) {
        InventoryProfilesSort sort = CURRENT.get();
        if (sort == null) {
            return indices;
        }
        return indices.stream().filter(sort::include).toList();
    }

    private boolean include(int index) {
        Slot slot = menu.getSlot(index);
        int requested;
        if (slot.container == player.getInventory()) {
            int playerSlot = slot.getSlotIndex();
            if (playerSlot < 0 || playerSlot >= Inventory.INVENTORY_SIZE || locked.contains(playerSlot)
                || !slot.isActive() || !slot.mayPickup(player)) {
                return false;
            }
            requested = player.getInventory().getMaxStackSize();
            if (slot.getMaxStackSize() != requested) {
                return false;
            }
        } else if (isOrdinaryStorage(slot)) {
            requested = StackLimits.STORAGE;
        } else {
            return false;
        }
        if (capacity != 0 && capacity != requested) {
            invalid = true;
            return false;
        }
        capacity = requested;
        allowed.add(index);
        return true;
    }

    private boolean isOrdinaryStorage(Slot slot) {
        return ContextualSlot.of(slot).stackpack$isExternalStorage() && slot.getMaxStackSize() == StackLimits.STORAGE
            && slot.isActive() && slot.x >= 0 && slot.y >= 0 && slot.mayPickup(player);
    }

    public static void checkClick(int index) {
        InventoryProfilesSort sort = CURRENT.get();
        if (sort != null && !sort.allowed.contains(index)) {
            sort.invalid = true;
        }
    }

    public static boolean canExecute() {
        InventoryProfilesSort sort = CURRENT.get();
        return sort == null || (!sort.invalid && sort.player.containerMenu == sort.menu && sort.menu.getCarried().isEmpty());
    }

    public static int clickInterval(int interval) {
        // Keep a validated plan together when the player presses Sort again.
        return CURRENT.get() == null ? interval : 0;
    }
}
