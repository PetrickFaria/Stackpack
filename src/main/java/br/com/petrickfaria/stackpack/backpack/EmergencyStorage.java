package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.sort.InventoryOrdering;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class EmergencyStorage {
    private static final ThreadLocal<Container> DEFERRED_INSERTION = new ThreadLocal<>();
    private static final String RECOVERY = "StackpackRecovery";
    private static final String LEGACY_RECOVERY = "StackpackLegacyRecovery";
    private static final int[] PLAYER_SLOTS = IntStream.concat(
        IntStream.range(0, Inventory.INVENTORY_SIZE), IntStream.of(Inventory.SLOT_OFFHAND)).toArray();

    private EmergencyStorage() {}

    public static void recoverLegacy(Player player, boolean normalize) {
        Inventory inventory = player.getInventory();
        CompoundTag forgeData = player.getPersistentData();
        CompoundTag persisted = forgeData.getCompoundOrEmpty("PlayerPersisted");
        var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var codec = ItemStack.CODEC.listOf();
        var current = Optional.ofNullable(persisted.get(RECOVERY)).flatMap(tag -> codec.parse(ops, tag).result());
        if (persisted.contains(RECOVERY) && current.isEmpty()) {
            return;
        }
        var legacy = Optional.ofNullable(persisted.get(LEGACY_RECOVERY)).flatMap(tag -> codec.parse(ops, tag).result());
        List<ItemStack> pending = new ArrayList<>(current.orElseGet(List::of));
        legacy.ifPresent(pending::addAll);
        int capacity = inventory.getMaxStackSize();
        if (normalize) {
            for (int slot : PLAYER_SLOTS) {
                ItemStack excess = splitSurplus(inventory.getItem(slot), capacity);
                if (!excess.isEmpty()) {
                    pending.add(excess);
                }
            }
        }
        if (pending.isEmpty() && legacy.isEmpty()) {
            return;
        }

        for (ItemStack stack : pending) {
            distribute(inventory, PLAYER_SLOTS, stack, capacity);
        }
        pending.removeIf(ItemStack::isEmpty);
        if (pending.isEmpty()) {
            persisted.remove(RECOVERY);
        } else {
            persisted.store(RECOVERY, codec, ops, pending);
        }
        if (legacy.isPresent()) {
            persisted.remove(LEGACY_RECOVERY);
        }
        forgeData.put("PlayerPersisted", persisted);
        inventory.setChanged();
    }

    public static void normalizeLegacyContainer(Container destination) {
        if (!StackLimits.isConventionalContainer(destination) || (!isGeneralStorage(destination)
            && !(destination instanceof DispenserBlockEntity)
            && !(destination instanceof BlockEntity block && ForgeStorageBackpackEvents.isModdedStorage(block)))) {
            return;
        }
        int capacity = StackLimits.containerSlotLimit(destination, -1);
        int[] slots = IntStream.range(0, destination.getContainerSize()).toArray();
        List<Integer> originalSlots = new ArrayList<>();
        List<ItemStack> surplus = new ArrayList<>();
        for (int slot : slots) {
            ItemStack excess = splitSurplus(destination.getItem(slot), capacity);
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
            distribute(destination, slots, excess, capacity);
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
                ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getY() + 0.25, player.getZ(), dropped);
                entity.setDefaultPickUpDelay();
                if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level) || !level.addFreshEntity(entity)) {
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
        if (InventoryOrdering.isApplying() || !(backpack.getItem() instanceof BackpackItem) || EffectiveSide.get().isClient()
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

    static boolean isGeneralStorage(Container container) {
        return container instanceof ChestBlockEntity || container instanceof BarrelBlockEntity
            || container instanceof ShulkerBoxBlockEntity || container instanceof HopperBlockEntity
            || container instanceof PlayerEnderChestContainer || container instanceof AbstractMinecartContainer
            || container instanceof CompoundContainer;
    }

    static void unpackIntoHandler(IItemHandlerModifiable destination) {
        for (int slot = 0; slot < destination.getSlots(); slot++) {
            ItemStack backpack = destination.getStackInSlot(slot);
            if (!(backpack.getItem() instanceof BackpackItem) || backpack.getCount() != 1) {
                continue;
            }
            List<ItemStack> stored = read(backpack);
            if (stored.isEmpty()) {
                continue;
            }
            boolean changed = false;
            for (ItemStack source : stored) {
                changed |= insertThroughHandler(destination, slot, source, false, true);
            }
            for (ItemStack source : stored) {
                changed |= insertThroughHandler(destination, slot, source, true, true);
            }
            if (changed) {
                // The handler owns its stacks. Replace only the backpack's payload, using its normal save callback.
                ItemStack updated = backpack.copy();
                write(updated, stored);
                destination.setStackInSlot(slot, updated);
            }
        }
    }

    public static void normalizeLegacyHandler(ItemStackHandler destination) {
        if (!StackLimits.usesStandardInsertion(destination)) {
            return;
        }
        for (int slot = 0; slot < destination.getSlots(); slot++) {
            ItemStack current = destination.getStackInSlot(slot);
            if (current.getCount() <= StackLimits.STORAGE || !isStorable(current)
                || !StackLimits.isConventionalHandler(destination, slot)) {
                continue;
            }
            ItemStack updated = current.copy();
            ItemStack excess = splitSurplus(updated, StackLimits.STORAGE);
            boolean changed = insertThroughHandler(destination, slot, excess, false, false);
            changed |= insertThroughHandler(destination, slot, excess, true, false);
            if (changed) {
                updated.grow(excess.getCount());
                destination.setStackInSlot(slot, updated);
            }
        }
    }

    private static boolean insertThroughHandler(IItemHandlerModifiable destination, int sourceSlot,
                                                ItemStack source, boolean emptySlots, boolean checkRouting) {
        int originalCount = source.getCount();
        for (int slot = 0; slot < destination.getSlots() && !source.isEmpty(); slot++) {
            if (slot == sourceSlot || (!checkRouting && !StackLimits.isConventionalHandler(destination, slot))) {
                continue;
            }
            ItemStack current = destination.getStackInSlot(slot);
            int capacity = Math.min(StackLimits.STORAGE, destination.getSlotLimit(slot));
            int room = StackLimits.forItem(source.getMaxStackSize(), capacity) - current.getCount();
            if (room <= 0 || current.isEmpty() != emptySlots
                || (!emptySlots && !ItemStack.isSameItemSameComponents(current, source))
                || !destination.isItemValid(slot, source)) {
                continue;
            }

            ItemStack offer = source.copy();
            offer.setCount(Math.min(room, source.getCount()));
            int simulated = offer.getCount() - destination.insertItem(slot, offer.copy(), true).getCount();
            if (simulated > 0) {
                offer.setCount(simulated);
                if (checkRouting && destination.insertItem(sourceSlot, offer.copy(), true).getCount() != simulated) {
                    // This handler routes or consumes items despite targeting an occupied, incompatible slot.
                    break;
                }
                int previous = current.getCount();
                ItemStack remainder = destination.insertItem(slot, offer.copy(), false);
                ItemStack placed = destination.getStackInSlot(slot);
                int deposited = ItemStack.isSameItemSameComponents(placed, source) ? placed.getCount() - previous : 0;
                source.shrink(Math.max(0, Math.min(deposited, simulated - remainder.getCount())));
            }
        }
        return source.getCount() != originalCount;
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
                && ItemStack.isSameItemSameComponents(current, source) && canStoreInSlot(destination, slot, source)) {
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
        List<ItemStack> stacks = new ArrayList<>();
        // Combine serialized chunks before offering items so each destination sees the whole batch.
        for (ItemStack chunk : backpack.getOrDefault(Backpacks.EMERGENCY_ITEMS.get(), List.<ItemStack>of())) {
            var same = stacks.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, chunk)
                && stack.getCount() <= Integer.MAX_VALUE - chunk.getCount()).findFirst();
            if (same.isPresent()) {
                same.get().grow(chunk.getCount());
            } else {
                stacks.add(chunk.copy());
            }
        }
        return stacks;
    }

    private static void write(ItemStack backpack, List<ItemStack> stacks) {
        List<ItemStack> contents = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (isStorable(stack)) {
                for (int remaining = stack.getCount(); remaining > 0; remaining -= StackLimits.MAXIMUM) {
                    contents.add(stack.copyWithCount(Math.min(remaining, StackLimits.MAXIMUM)));
                }
            }
        }
        if (contents.isEmpty()) {
            clearPayload(backpack);
        } else {
            backpack.set(Backpacks.EMERGENCY_ITEMS.get(), List.copyOf(contents));
            backpack.set(Backpacks.EMERGENCY_COUNT.get(), contents.stream().mapToLong(ItemStack::getCount).sum());
        }
    }

    public static void clearPayload(ItemStack backpack) {
        backpack.remove(Backpacks.EMERGENCY_ITEMS.get());
        backpack.remove(Backpacks.EMERGENCY_COUNT.get());
    }

    public static long count(ItemStack backpack) {
        return backpack.getOrDefault(Backpacks.EMERGENCY_COUNT.get(), 0L);
    }
}
