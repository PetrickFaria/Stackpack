package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler", remap = false)
abstract class SophisticatedHandlerMixin implements HandlerSlotLimits {
    @Shadow public abstract int getBaseSlotLimit();
    @Shadow public abstract int getStackLimit(int slot, ItemStack stack);
    @Shadow public abstract boolean isItemValid(int slot, ItemStack stack);
    @Shadow public abstract Set<Integer> getNoSortSlots();

    @Override
    public int stackpack$insertionLimit(int slot, ItemStack stack) {
        return isItemValid(slot, stack) ? getStackLimit(slot, stack) : 0;
    }

    @Override
    public boolean stackpack$isSortable(int slot) {
        return !getNoSortSlots().contains(slot);
    }

    // The default partition uses this limit for both GUI slots and automation.
    @Redirect(method = "getBaseStackLimit", at = @At(value = "INVOKE", remap = true, ordinal = 1,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$physicalStorageCapacity(ItemStack stack) {
        int maximum = stack.getMaxStackSize();
        return getBaseSlotLimit() == 64
            && ((Object) this).getClass().getName().equals("net.p3pp3rf1y.sophisticatedstorage.block.StorageWrapper$4")
            ? StackLimits.forItem(maximum, StackLimits.STORAGE) : maximum;
    }
}
