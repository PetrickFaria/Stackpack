package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.PhysicalContainerAccess;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class SortSlots {
    private static final Comparator<Slot> GRID_ORDER = Comparator.comparingInt((Slot slot) -> slot.y)
        .thenComparingInt(slot -> slot.x);
    private static final ClassValue<Boolean> PHYSICAL_SLOT = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (ResourceHandlerSlot.class.isAssignableFrom(type)) {
                return type == ResourceHandlerSlot.class;
            }
            Class<?> base = SlotItemHandler.class.isAssignableFrom(type) ? SlotItemHandler.class : Slot.class;
            if (type == base || type == ShulkerBoxSlot.class) {
                return true;
            }
            // Cosmetic and lockable subclasses can share the vanilla/Forge backing. Specialized slots often
            // override these methods to display a filter, redirect the write or accept only a particular item.
            return inherits(type, base, "getItem", "m_7993_")
                && inherits(type, base, "set", "m_5852_", ItemStack.class)
                && inherits(type, base, "mayPlace", "m_5857_", ItemStack.class)
                && inherits(type, Slot.class, "getSlotIndex", "getSlotIndex")
                && (base != SlotItemHandler.class || inherits(type, base, "getItemHandler", "getItemHandler"));
        }
    };
    private static final ClassValue<Boolean> STOCK_FORGE_PICKUP = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return inherits(type, SlotItemHandler.class, "mayPickup", "m_8010_", Player.class);
        }
    };
    private static final ClassValue<Boolean> PHYSICAL_HANDLER = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return inherits(type, ItemStackHandler.class, "getStackInSlot", "getStackInSlot", int.class)
                && inherits(type, ItemStackHandler.class, "setStackInSlot", "setStackInSlot", int.class, ItemStack.class);
        }
    };

    private SortSlots() {}

    public static List<Slot> select(AbstractContainerMenu menu, Player player, boolean hotbar, long locked) {
        if (menu == player.inventoryMenu) {
            return menu.slots.stream().filter(slot -> isMainInventorySlot(slot, player.getInventory(), hotbar))
                .filter(slot -> (locked & (1L << slot.getSlotIndex())) == 0 && movable(slot, player, false))
                // Main inventory first, followed by the optional hotbar.
                .sorted(Comparator.comparingInt(slot -> (slot.getSlotIndex() + Inventory.INVENTORY_SIZE - Inventory.getSelectionSize()) % Inventory.INVENTORY_SIZE))
                .toList();
        }
        if (menu instanceof StorageSortAccess storage) {
            return storage.stackpack$storageSlots().stream().filter(slot -> movable(slot, player, true)).toList();
        }

        return storageGrid(menu).stream().filter(slot -> movable(slot, player, false)).toList();
    }

    public static Slot topRight(AbstractContainerMenu menu, Player player) {
        if (menu == player.inventoryMenu) {
            return menu.slots.stream().filter(slot -> isMainInventorySlot(slot, player.getInventory(), false)
                && slot.getSlotIndex() == Inventory.getSelectionSize() * 2 - 1 && slot.isActive())
                .findFirst().orElse(null);
        }
        var grid = menu instanceof StorageSortAccess storage ? storage.stackpack$storageGrid() : storageGrid(menu);
        var visible = grid.stream().filter(slot -> slot.isActive() && slot.x >= 0 && slot.y >= 0).toList();
        if (visible.isEmpty() || !hasDistinctPositions(visible)) {
            return null;
        }
        return visible.stream().min(Comparator.comparingInt((Slot slot) -> slot.y)
            .thenComparing(Comparator.comparingInt((Slot slot) -> slot.x).reversed())).orElse(null);
    }

    private static boolean isMainInventorySlot(Slot slot, Inventory inventory, boolean hotbar) {
        return slot.getClass() == Slot.class && slot.container == inventory
            && slot.getSlotIndex() >= (hotbar ? 0 : Inventory.getSelectionSize())
            && slot.getSlotIndex() < Inventory.INVENTORY_SIZE;
    }

    private static List<Slot> storageGrid(AbstractContainerMenu menu) {
        if (menu instanceof DispenserMenu || menu instanceof HopperMenu) {
            return List.of();
        }
        Map<Object, List<Slot>> inventories = new IdentityHashMap<>();
        for (Slot slot : menu.slots) {
            Object backing = backing(slot);
            if (!(backing instanceof Inventory)) {
                inventories.computeIfAbsent(backing, key -> new ArrayList<>()).add(slot);
            }
        }
        List<Slot> grid = List.of();
        for (var entry : inventories.entrySet()) {
            Object backing = entry.getKey();
            List<Slot> slots = entry.getValue();
            if (slots.size() < 9) {
                continue;
            }
            var indices = new HashSet<Integer>();
            int size = switch (backing) {
                case Container container -> container.getContainerSize();
                case ResourceHandler<?> handler -> handler.size();
                default -> ((IItemHandler) backing).getSlots();
            };
            if (slots.stream().anyMatch(slot -> StackLimits.slotIndex(slot) < 0 || StackLimits.slotIndex(slot) >= size
                || !indices.add(StackLimits.slotIndex(slot)) || !isStorageSlot(slot, backing))) {
                continue;
            }
            if (!grid.isEmpty()) {
                return List.of();
            }
            if (slots.stream().allMatch(slot -> slot.x >= 0 && slot.y >= 0) && hasDistinctPositions(slots)) {
                grid = slots.stream().sorted(GRID_ORDER).toList();
            } else if (slots.size() == size && slots.stream().allMatch(slot -> slot.x == slots.get(0).x && slot.y == slots.get(0).y)) {
                // Some menus assign positions only on the client. A complete physical backing remains sortable
                // in menu order on the server. The client still needs distinct positions to expose the button.
                grid = slots;
            }
        }
        return grid;
    }

    private static boolean hasDistinctPositions(List<Slot> slots) {
        var positions = new HashSet<Long>();
        return slots.stream().allMatch(slot -> positions.add(((long) slot.y << 32) | Integer.toUnsignedLong(slot.x)));
    }

    private static boolean isStorageSlot(Slot slot, Object backing) {
        if (!PHYSICAL_SLOT.get(slot.getClass()) || !ContextualSlot.of(slot).stackpack$isExternalStorage()
            || slot.getMaxStackSize() != StackLimits.STORAGE) {
            return false;
        }
        if (slot instanceof ResourceHandlerSlot resourceSlot) {
            var handler = resourceSlot.getResourceHandler();
            return handler.getClass() == VanillaContainerWrapper.class && !(backing instanceof WorldlyContainer)
                || handler.getClass() == ItemStacksResourceHandler.class;
        }
        if (slot instanceof SlotItemHandler handlerSlot) {
            var handler = handlerSlot.getItemHandler();
            return handler.getClass() == InvWrapper.class && !(backing instanceof WorldlyContainer)
                || handler instanceof ItemStackHandler standard && PHYSICAL_HANDLER.get(handler.getClass())
                    && StackLimits.usesStandardInsertion(standard);
        }
        return !(backing instanceof WorldlyContainer) || slot.getClass() == ShulkerBoxSlot.class;
    }

    private static Object backing(Slot slot) {
        if (slot instanceof ResourceHandlerSlot resourceSlot) {
            var handler = resourceSlot.getResourceHandler();
            return handler instanceof PhysicalContainerAccess physical ? physical.stackpack$container() : handler;
        }
        if (slot instanceof SlotItemHandler forgeSlot) {
            var handler = forgeSlot.getItemHandler();
            return handler instanceof InvWrapper wrapper ? wrapper.getInv() : handler;
        }
        return slot.container;
    }

    private static boolean movable(Slot slot, Player player, boolean protectedByAdapter) {
        if (backing(slot) instanceof BlockEntity block && (block.isRemoved() || !player.level().hasChunkAt(block.getBlockPos())
            || player.level().getBlockEntity(block.getBlockPos()) != block)) {
            return false;
        }
        if (!slot.isActive()) {
            return false;
        }
        // Forge's stock check simulates extraction and rejects empty slots. A subclass can also use it as a lock.
        return slot.mayPickup(player) || !slot.hasItem() && (protectedByAdapter
            || slot.getClass() == ResourceHandlerSlot.class
            || slot instanceof SlotItemHandler && STOCK_FORGE_PICKUP.get(slot.getClass()));
    }

    private static boolean inherits(Class<?> type, Class<?> base, String developmentName, String productionName, Class<?>... arguments) {
        try {
            String name;
            try {
                name = base.getMethod(developmentName, arguments).getName();
            } catch (NoSuchMethodException remapped) {
                name = productionName;
            }
            return type.getMethod(name, arguments).getDeclaringClass() == base;
        } catch (NoSuchMethodException unknownImplementation) {
            return false;
        }
    }
}
