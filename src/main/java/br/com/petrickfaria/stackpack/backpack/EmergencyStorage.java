package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraftforge.fml.util.thread.EffectiveSide;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class EmergencyStorage {
    private static final ThreadLocal<Container> DEFERRED_INSERTION = new ThreadLocal<>();
    private static final String LEGACY_RECOVERY = "StackpackLegacyRecovery";
    private static final String CONTENTS = "StackpackEmergencyItems";
    private static final String DISPLAY_COUNT = "StackpackEmergencyCount";
    private static final int[] PLAYER_SLOTS = IntStream.concat(
        IntStream.range(0, Inventory.INVENTORY_SIZE), IntStream.of(Inventory.SLOT_OFFHAND)).toArray();

    private EmergencyStorage() {}

    public static void recoverLegacy(Player player, boolean normalize) {
        Inventory inventory = player.getInventory();
        CompoundTag forgeData = player.getPersistentData();
        CompoundTag persisted = forgeData.getCompound(Player.PERSISTED_NBT_TAG);
        List<ItemStack> pending = decode(persisted.getList(LEGACY_RECOVERY, Tag.TAG_COMPOUND));
        int capacity = inventory.getMaxStackSize();
        if (normalize) {
            for (int slot : PLAYER_SLOTS) {
                ItemStack excess = splitSurplus(inventory.getItem(slot), capacity);
                if (!excess.isEmpty()) {
                    pending.add(excess);
                }
            }
        }
        if (pending.isEmpty()) {
            return;
        }

        for (ItemStack stack : pending) {
            distribute(inventory, PLAYER_SLOTS, stack, capacity);
        }
        ListTag recovery = encode(pending);
        if (recovery.isEmpty()) {
            persisted.remove(LEGACY_RECOVERY);
        } else {
            persisted.put(LEGACY_RECOVERY, recovery);
        }
        forgeData.put(Player.PERSISTED_NBT_TAG, persisted);
        inventory.setChanged();
    }

    public static void normalizeLegacyContainer(Container destination) {
        if (!isGeneralStorage(destination)) {
            return;
        }
        int[] slots = IntStream.range(0, destination.getContainerSize()).toArray();
        List<Integer> originalSlots = new ArrayList<>();
        List<ItemStack> surplus = new ArrayList<>();
        for (int slot : slots) {
            ItemStack excess = splitSurplus(destination.getItem(slot), StackLimits.STORAGE);
            if (!excess.isEmpty()) {
                originalSlots.add(slot);
                surplus.add(excess);
            }
        }
        if (surplus.isEmpty()) {
            return;
        }
        for (int i = 0; i < surplus.size(); i++) {
            ItemStack excess = surplus.get(i);
            distribute(destination, slots, excess, StackLimits.STORAGE);
            if (!excess.isEmpty()) {
                // A completely full legacy container keeps its remainder in the original slot.
                destination.getItem(originalSlots.get(i)).grow(excess.getCount());
            }
        }
        destination.setChanged();
    }

    private static ItemStack splitSurplus(ItemStack stack, int capacity) {
        int limit = StackLimits.forItem(stack.getMaxStackSize(), capacity);
        return isStorable(stack) && stack.getCount() > limit
            ? stack.split(stack.getCount() - limit) : ItemStack.EMPTY;
    }

    static void resize(Inventory inventory, ItemStack removed, int capacity) {
        if (!(removed.getItem() instanceof BackpackItem)) {
            return;
        }
        List<ItemStack> surplus = new ArrayList<>();
        for (int slot : PLAYER_SLOTS) {
            ItemStack excess = splitSurplus(inventory.getItem(slot), capacity);
            if (!excess.isEmpty()) {
                surplus.add(excess);
            }
        }
        if (surplus.isEmpty()) {
            return;
        }

        List<ItemStack> stored = read(removed);
        for (ItemStack excess : surplus) {
            distribute(inventory, PLAYER_SLOTS, excess, capacity);
            if (!excess.isEmpty()) {
                stored.add(excess);
            }
        }
        write(removed, stored);
        inventory.setChanged();
    }

    static void unpackToPlayer(Player player, ItemStack backpack, int capacity) {
        List<ItemStack> stored = read(backpack);
        if (stored.isEmpty()) {
            return;
        }

        Inventory inventory = player.getInventory();
        for (ItemStack stack : stored) {
            distribute(inventory, PLAYER_SLOTS, stack, capacity);
            while (!stack.isEmpty()) {
                ItemStack dropped = stack.copy();
                dropped.setCount(Math.min(stack.getCount(), Math.min(64, stack.getMaxStackSize())));
                ItemEntity entity = new ItemEntity(player.level, player.getX(), player.getY() + 0.25, player.getZ(), dropped);
                entity.setDefaultPickUpDelay();
                if (!player.level.addFreshEntity(entity)) {
                    break;
                }
                stack.shrink(dropped.getCount());
            }
        }
        write(backpack, stored);
        inventory.setChanged();
    }

    public static void insertIntoCombinedStorage(CompoundContainer destination, Container first, Container second,
                                                  Container half, int fullSlot, int halfSlot, ItemStack backpack) {
        if (!(backpack.getItem() instanceof BackpackItem) || !(first instanceof ChestBlockEntity)
            || !(second instanceof ChestBlockEntity)) {
            half.setItem(halfSlot, backpack);
            return;
        }

        // Wait until the backpack is in place, then transfer against both halves together.
        Container previous = DEFERRED_INSERTION.get();
        DEFERRED_INSERTION.set(half);
        try {
            half.setItem(halfSlot, backpack);
        } finally {
            if (previous == null) {
                DEFERRED_INSERTION.remove();
            } else {
                DEFERRED_INSERTION.set(previous);
            }
        }
        afterContainerInsertion(destination, fullSlot, backpack);
    }

    public static void afterContainerInsertion(Container destination, int slot, ItemStack backpack) {
        if (!(backpack.getItem() instanceof BackpackItem) || EffectiveSide.get().isClient()
            || destination == DEFERRED_INSERTION.get() || !isGeneralStorage(destination)
            || destination.getItem(slot) != backpack) {
            return;
        }
        List<ItemStack> stored = read(backpack);
        if (stored.isEmpty()) {
            return;
        }
        int[] slots = IntStream.range(0, destination.getContainerSize()).toArray();
        int capacity = Math.min(StackLimits.STORAGE, destination.getMaxStackSize());
        for (ItemStack stack : stored) {
            mergeInto(destination, slots, stack, capacity);
        }
        for (ItemStack stack : stored) {
            fillEmptySlots(destination, slots, stack, capacity);
        }
        write(backpack, stored);
        destination.setChanged();
    }

    private static boolean isGeneralStorage(Container container) {
        return container instanceof ChestBlockEntity || container instanceof BarrelBlockEntity
            || container instanceof ShulkerBoxBlockEntity || container instanceof HopperBlockEntity
            || container instanceof PlayerEnderChestContainer || container instanceof AbstractMinecartContainer
            || container instanceof CompoundContainer;
    }

    private static void distribute(Container destination, int[] slots, ItemStack source, int capacity) {
        mergeInto(destination, slots, source, capacity);
        fillEmptySlots(destination, slots, source, capacity);
    }

    private static void mergeInto(Container destination, int[] slots, ItemStack source, int capacity) {
        int limit = StackLimits.forItem(source.getMaxStackSize(), capacity);
        for (int slot : slots) {
            if (source.isEmpty()) {
                return;
            }
            ItemStack current = destination.getItem(slot);
            if (current.getCount() < limit && !current.isEmpty()
                && ItemStack.isSameItemSameTags(current, source) && canStoreInSlot(destination, slot, source)) {
                int count = Math.min(limit - current.getCount(), source.getCount());
                source.shrink(count);
                current.grow(count);
            }
        }
    }

    private static void fillEmptySlots(Container destination, int[] slots, ItemStack source, int capacity) {
        int limit = StackLimits.forItem(source.getMaxStackSize(), capacity);
        if (limit <= 0) {
            return;
        }
        for (int slot : slots) {
            if (source.isEmpty()) {
                return;
            }
            if (destination.getItem(slot).isEmpty() && canStoreInSlot(destination, slot, source)) {
                destination.setItem(slot, source.split(limit));
            }
        }
    }

    private static boolean canStoreInSlot(Container destination, int slot, ItemStack stack) {
        if (destination instanceof ShulkerBoxBlockEntity
            && (Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock || !stack.getItem().canFitInsideContainerItems())) {
            return false;
        }
        return destination.canPlaceItem(slot, stack);
    }

    private static boolean isStorable(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof BackpackItem);
    }

    private static List<ItemStack> read(ItemStack backpack) {
        CompoundTag tag = backpack.getTag();
        return tag == null ? new ArrayList<>() : decode(tag.getList(CONTENTS, Tag.TAG_COMPOUND));
    }

    private static List<ItemStack> decode(ListTag tag) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < tag.size(); slot++) {
            ItemStack stack = ItemStack.of(tag.getCompound(slot));
            if (isStorable(stack)) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    private static ListTag encode(List<ItemStack> stacks) {
        ListTag encoded = new ListTag();
        for (ItemStack stack : stacks) {
            if (isStorable(stack)) {
                encoded.add(stack.save(new CompoundTag()));
            }
        }
        return encoded;
    }

    private static void write(ItemStack backpack, List<ItemStack> stacks) {
        ListTag encoded = encode(stacks);
        if (encoded.isEmpty()) {
            clearPayload(backpack);
        } else {
            CompoundTag tag = backpack.getOrCreateTag();
            tag.put(CONTENTS, encoded);
            tag.putLong(DISPLAY_COUNT, stacks.stream().filter(EmergencyStorage::isStorable)
                .mapToLong(ItemStack::getCount).sum());
        }
    }

    public static void clearPayload(ItemStack backpack) {
        backpack.removeTagKey(CONTENTS);
        backpack.removeTagKey(DISPLAY_COUNT);
    }

    public static long count(ItemStack backpack) {
        CompoundTag tag = backpack.getTag();
        return tag == null ? 0 : tag.getLong(DISPLAY_COUNT);
    }

    static CompoundTag shareTag(ItemStack backpack) {
        CompoundTag tag = backpack.getTag();
        if (tag == null || !tag.contains(CONTENTS, Tag.TAG_LIST)) {
            return tag;
        }
        CompoundTag shared = tag.copy();
        shared.remove(CONTENTS);
        return shared;
    }
}
