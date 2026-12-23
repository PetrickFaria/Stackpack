package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.sort.StorageSortAccess;
import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.items.SlotItemHandler;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase", remap = false)
abstract class SophisticatedTransferMixin implements StorageSortAccess {
    @Shadow public abstract int getNumberOfStorageInventorySlots();
    @Shadow protected abstract Set<Integer> getNoSortSlotIndexes();

    @Redirect(method = "mergeItemStack(Lnet/minecraft/world/item/ItemStack;IIZZZ)Lnet/minecraft/world/item/ItemStack;",
        at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/inventory/Slot;getMaxStackSize()I"))
    private int stackpack$emptySlotCapacity(Slot slot, ItemStack incoming, int start, int end,
                                            boolean reverse, boolean nativeBatch, boolean storage) {
        return ContextualSlot.of(slot).stackpack$usesDestinationLimit()
            ? StackLimits.forSlot(slot, incoming) : slot.getMaxStackSize();
    }

    @Redirect(method = "mergeItemStack(Lnet/minecraft/world/item/ItemStack;IIZZZ)Lnet/minecraft/world/item/ItemStack;",
        at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/inventory/Slot;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$mergeCapacity(Slot slot, ItemStack incoming) {
        return StackLimits.forSlot(slot, incoming);
    }

    @Override
    public List<Slot> stackpack$storageGrid() {
        Object menu = this;
        if (!menu.getClass().getName().equals("net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu")) {
            return List.of();
        }
        var storage = (AbstractContainerMenu) menu;
        return IntStream.range(0, Math.min(getNumberOfStorageInventorySlots(), storage.slots.size()))
            .mapToObj(storage::getSlot)
            .filter(slot -> slot.getClass().getName().equals("net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase$1"))
            .toList();
    }

    @Override
    public List<Slot> stackpack$storageSlots() {
        var grid = stackpack$storageGrid();
        if (grid.isEmpty()) {
            return grid;
        }
        Set<Integer> reserved = getNoSortSlotIndexes();
        return grid.stream().filter(slot -> !reserved.contains(slot.index) && slot instanceof SlotItemHandler forgeSlot
            && forgeSlot.getItemHandler() instanceof HandlerSlotLimits limits && limits.stackpack$isSortable(slot.getSlotIndex())
            && ContextualSlot.of(slot).stackpack$isExternalStorage() && slot.getMaxStackSize() == StackLimits.STORAGE).toList();
    }
}
