package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public final class InventoryOrdering {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ThreadLocal<Boolean> APPLYING = new ThreadLocal<>();

    private InventoryOrdering() {}

    public static boolean isApplying() {
        return Boolean.TRUE.equals(APPLYING.get());
    }

    public static boolean sort(Player player, AbstractContainerMenu menu, boolean hotbar, long locked) {
        if (isApplying() || player.level().isClientSide() || !player.isAlive() || player.isSpectator()
            || player.containerMenu != menu || !menu.stillValid(player) || !menu.getCarried().isEmpty()) {
            return false;
        }

        int capacity = menu == player.inventoryMenu ? player.getInventory().getMaxStackSize() : StackLimits.STORAGE;
        List<Slot> candidates = SortSlots.select(menu, player, hotbar, locked);
        List<ItemStack> items = candidates.stream().map(Slot::getItem).filter(stack -> !stack.isEmpty()).toList();
        List<Slot> slots = candidates.stream().filter(slot -> items.stream().allMatch(item ->
            StackLimits.mayPlace(slot, item) && StackLimits.forSlot(slot, item) == limit(item, capacity))).toList();
        if (slots.isEmpty()) {
            return false;
        }
        List<ItemStack> before = slots.stream().map(Slot::getItem).map(ItemStack::copy).toList();
        List<ItemStack> after = plan(before, capacity, slots.size());
        if (after == null || !canApply(slots, before, after, player)) {
            return false;
        }

        APPLYING.set(true);
        try {
            for (int i = 0; i < slots.size(); i++) {
                if (!ItemStack.matches(before.get(i), after.get(i))) {
                    slots.get(i).set(after.get(i).copy());
                }
            }
            for (int i = 0; i < slots.size(); i++) {
                if (!ItemStack.matches(slots.get(i).getItem(), after.get(i))) {
                    throw new IllegalStateException("An inventory slot did not accept its planned contents");
                }
            }
        } catch (RuntimeException failure) {
            restore(slots, before, failure);
            LOGGER.error("Could not sort menu {}", menu.getClass().getName(), failure);
            return false;
        } finally {
            APPLYING.remove();
        }
        menu.broadcastChanges();
        return true;
    }

    private static boolean canApply(List<Slot> slots, List<ItemStack> before, List<ItemStack> after, Player player) {
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            ItemStack item = after.get(i);
            if (!slot.isActive() || !ItemStack.matches(slot.getItem(), before.get(i))
                || (slot.hasItem() && !slot.mayPickup(player))
                || (!item.isEmpty() && (!StackLimits.mayPlace(slot, item) || item.getCount() > StackLimits.forSlot(slot, item)))) {
                return false;
            }
        }
        return true;
    }

    private static void restore(List<Slot> slots, List<ItemStack> before, RuntimeException failure) {
        for (int i = 0; i < slots.size(); i++) {
            try {
                if (!ItemStack.matches(slots.get(i).getItem(), before.get(i))) {
                    slots.get(i).set(before.get(i).copy());
                }
            } catch (RuntimeException restoreFailure) {
                failure.addSuppressed(restoreFailure);
            }
        }
    }

    private static List<ItemStack> plan(List<ItemStack> before, int capacity, int slots) {
        var ids = new TreeMap<String, List<Group>>();
        for (ItemStack stack : before) {
            if (stack.isEmpty()) {
                continue;
            }
            var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (key == null || stack.getCount() > StackLimits.MAXIMUM) {
                return null;
            }
            var groups = ids.computeIfAbsent(key.toString(), id -> new ArrayList<>());
            if (limit(stack, capacity) == 1) {
                // Keep the original order and individual data of each tool or piece of equipment.
                if (stack.getCount() != 1) {
                    return null;
                }
                groups.add(new Group(stack, 1));
                continue;
            }
            var compatible = groups.stream().filter(group -> ItemStack.isSameItemSameComponents(group.item, stack)).findFirst();
            if (compatible.isPresent()) {
                compatible.get().count += stack.getCount();
            } else {
                groups.add(new Group(stack, stack.getCount()));
            }
        }

        var result = new ArrayList<ItemStack>(slots);
        for (List<Group> groups : ids.values()) {
            var partial = new ArrayList<ItemStack>();
            for (Group group : groups) {
                int maximum = limit(group.item, capacity);
                int full = group.count / maximum;
                if (full > slots - result.size()) {
                    return null;
                }
                for (int i = 0; i < full; i++) {
                    result.add(withCount(group.item, maximum));
                }
                int remaining = group.count % maximum;
                if (remaining > 0) {
                    partial.add(withCount(group.item, remaining));
                }
            }
            result.addAll(partial);
            if (result.size() > slots) {
                return null;
            }
        }
        while (result.size() < slots) {
            result.add(ItemStack.EMPTY);
        }
        return result;
    }

    private static int limit(ItemStack stack, int capacity) {
        return StackLimits.forItem(stack.getMaxStackSize(), capacity);
    }

    private static ItemStack withCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    private static final class Group {
        final ItemStack item;
        int count;

        Group(ItemStack item, int count) {
            this.item = item;
            this.count = count;
        }
    }
}
