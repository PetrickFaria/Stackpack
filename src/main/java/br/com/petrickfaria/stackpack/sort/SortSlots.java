package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class SortSlots {
    private SortSlots() {}

    public static List<Slot> select(AbstractContainerMenu menu, Player player, boolean hotbar, long locked) {
        Inventory inventory = player.getInventory();
        if (menu == player.inventoryMenu) {
            return menu.slots.stream().filter(slot -> slot.getClass() == Slot.class && slot.container == inventory)
                .filter(slot -> {
                    int index = slot.getSlotIndex();
                    return index >= (hotbar ? 0 : Inventory.getSelectionSize()) && index < Inventory.INVENTORY_SIZE
                        && (locked & (1L << index)) == 0;
                })
                .filter(slot -> movable(slot, player))
                // Main inventory first, followed by the optional hotbar.
                .sorted(Comparator.comparingInt(slot -> (slot.getSlotIndex() + Inventory.INVENTORY_SIZE - Inventory.getSelectionSize()) % Inventory.INVENTORY_SIZE))
                .toList();
        }
        if (menu instanceof StorageSortAccess storage) {
            return storage.stackpack$storageSlots().stream().filter(slot -> movable(slot, player)).toList();
        }

        if (menu instanceof DispenserMenu || menu instanceof HopperMenu) {
            return List.of();
        }
        Map<Object, List<Slot>> inventories = new IdentityHashMap<>();
        for (Slot slot : menu.slots) {
            Object inventoryKey = storageKey(slot);
            if (inventoryKey != null) {
                inventories.computeIfAbsent(inventoryKey, key -> new ArrayList<>()).add(slot);
            }
        }
        if (inventories.size() != 1) {
            return List.of();
        }
        List<Slot> slots = inventories.values().iterator().next();
        var indices = new HashSet<Integer>();
        var positions = new HashSet<Long>();
        // A general grid has physical positions and a unique backing index for every visible slot.
        if (slots.size() < 9 || slots.stream().anyMatch(slot -> !indices.add(slot.getSlotIndex())
            || !positions.add(((long) slot.y << 32) | Integer.toUnsignedLong(slot.x)))) {
            return List.of();
        }
        return slots.stream().filter(slot -> movable(slot, player))
            .sorted(Comparator.comparingInt((Slot slot) -> slot.y).thenComparingInt(slot -> slot.x))
            .toList();
    }

    private static Object storageKey(Slot slot) {
        if (!ContextualSlot.of(slot).stackpack$isExternalStorage() || slot.x < 0 || slot.y < 0
            || slot.getMaxStackSize() != StackLimits.STORAGE) {
            return null;
        }
        if (slot.getClass() == Slot.class && !(slot.container instanceof WorldlyContainer)
            || slot.getClass() == ShulkerBoxSlot.class) {
            return slot.container;
        }
        if (slot.getClass() == SlotItemHandler.class && slot instanceof SlotItemHandler handlerSlot) {
            var handler = handlerSlot.getItemHandler();
            if (handler.getClass() == InvWrapper.class && handler instanceof InvWrapper wrapper
                && !(wrapper.getInv() instanceof WorldlyContainer)) {
                return wrapper.getInv();
            }
            if (handler instanceof ItemStackHandler standard && StackLimits.usesStandardInsertion(standard)) {
                return handler;
            }
        }
        return null;
    }

    private static boolean movable(Slot slot, Player player) {
        Object backing = slot.container;
        if (slot instanceof SlotItemHandler forgeSlot && forgeSlot.getItemHandler() instanceof InvWrapper wrapper) {
            backing = wrapper.getInv();
        }
        if (backing instanceof BlockEntity block && (block.isRemoved() || !player.level.hasChunkAt(block.getBlockPos())
            || player.level.getBlockEntity(block.getBlockPos()) != block)) {
            return false;
        }
        return slot.isActive() && (!slot.hasItem() || slot.mayPickup(player));
    }
}
