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
    private static final String CONTENTS = "StackpackEmergencyItems";
    private static final String DISPLAY_COUNT = "StackpackEmergencyCount";
    private static final int[] PLAYER_SLOTS = IntStream.concat(
        IntStream.range(0, Inventory.INVENTORY_SIZE), IntStream.of(Inventory.SLOT_OFFHAND)).toArray();

    private EmergencyStorage() {}

    static void resize(Inventory inventory, ItemStack removed, int capacity) {
        if (!(removed.getItem() instanceof BackpackItem)) {
            return;
        }
        List<ItemStack> surplus = new ArrayList<>();
        for (int slot : PLAYER_SLOTS) {
            ItemStack stack = inventory.getItem(slot);
            int limit = StackLimits.forItem(stack.getMaxStackSize(), capacity);
            if (stack.getCount() > limit && isStorable(stack)) {
                surplus.add(stack.split(stack.getCount() - limit));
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

    public static void afterContainerInsertion(Container destination, int slot, ItemStack backpack) {
        if (EffectiveSide.get().isClient() || !(backpack.getItem() instanceof BackpackItem)
            || !isGeneralStorage(destination) || destination.getItem(slot) != backpack) {
            return;
        }
        List<ItemStack> stored = read(backpack);
        if (stored.isEmpty()) {
            return;
        }
        int[] slots = IntStream.range(0, destination.getContainerSize()).toArray();
        for (ItemStack stack : stored) {
            distribute(destination, slots, stack, StackLimits.STORAGE);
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
        int limit = StackLimits.forItem(source.getMaxStackSize(), capacity);
        for (int slot : slots) {
            if (source.isEmpty()) {
                return;
            }
            ItemStack current = destination.getItem(slot);
            if (current.getCount() < limit && !current.isEmpty()
                && ItemStack.isSameItemSameTags(current, source) && destination.canPlaceItem(slot, source)) {
                int count = Math.min(limit - current.getCount(), source.getCount());
                source.shrink(count);
                current.grow(count);
            }
        }
        for (int slot : slots) {
            if (source.isEmpty()) {
                return;
            }
            if (destination.getItem(slot).isEmpty() && destination.canPlaceItem(slot, source)) {
                destination.setItem(slot, source.split(limit));
            }
        }
    }

    private static boolean isStorable(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof BackpackItem);
    }

    private static List<ItemStack> read(ItemStack backpack) {
        List<ItemStack> stacks = new ArrayList<>();
        CompoundTag tag = backpack.getTag();
        if (tag != null) {
            ListTag contents = tag.getList(CONTENTS, Tag.TAG_COMPOUND);
            for (int slot = 0; slot < contents.size(); slot++) {
                ItemStack stack = ItemStack.of(contents.getCompound(slot));
                if (isStorable(stack)) {
                    stacks.add(stack);
                }
            }
        }
        return stacks;
    }

    private static void write(ItemStack backpack, List<ItemStack> stacks) {
        ListTag encoded = new ListTag();
        long total = 0;
        for (ItemStack stack : stacks) {
            if (isStorable(stack)) {
                encoded.add(stack.save(new CompoundTag()));
                total += stack.getCount();
            }
        }
        if (encoded.isEmpty()) {
            backpack.removeTagKey(CONTENTS);
            backpack.removeTagKey(DISPLAY_COUNT);
        } else {
            CompoundTag tag = backpack.getOrCreateTag();
            tag.put(CONTENTS, encoded);
            tag.putLong(DISPLAY_COUNT, total);
        }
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
