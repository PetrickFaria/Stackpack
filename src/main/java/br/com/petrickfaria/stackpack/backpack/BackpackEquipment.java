package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class BackpackEquipment implements Container {
    private final Player owner;
    private ItemStack equipped = ItemStack.EMPTY;

    public BackpackEquipment(Player owner) {
        this.owner = owner;
    }

    public int capacity() {
        return equipped.getItem() instanceof BackpackItem backpack ? backpack.capacity() : StackLimits.PLAYER;
    }

    public void restore(ItemStack stack) {
        equipped = allowed(stack) ? stack : ItemStack.EMPTY;
    }

    private static boolean allowed(ItemStack stack) {
        return stack.isEmpty() || stack.getCount() == 1 && stack.getItem() instanceof BackpackItem;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return equipped.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? equipped : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0 || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = equipped;
        setItem(slot, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return removeItem(slot, 1);
    }

    @Override
    public void setItem(int slot, ItemStack replacement) {
        if (slot == 0 && allowed(replacement) && replacement != equipped) {
            ItemStack removed = equipped;
            int previousCapacity = capacity();
            equipped = replacement;
            if (!owner.level().isClientSide()) {
                int newCapacity = capacity();
                if (newCapacity < previousCapacity) {
                    EmergencyStorage.resize(owner.getInventory(), removed, newCapacity);
                }
                if (!equipped.isEmpty()) {
                    EmergencyStorage.unpackToPlayer(owner, equipped, newCapacity);
                    EmergencyStorage.recoverLegacy(owner, false);
                }
            }
            if (owner instanceof ServerPlayer player) {
                BackpackNetwork.broadcast(player);
            }
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && stack.getItem() instanceof BackpackItem;
    }

    @Override
    public void clearContent() {
        setItem(0, ItemStack.EMPTY);
    }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) {
        return owner == player;
    }
}
