package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
abstract class PlayerInventoryMixin implements Container {
    @Shadow @Final public Player player;

    @Override
    public int getMaxStackSize() {
        return BackpackWearer.equipment(player).capacity();
    }

    @Redirect(method = "hasRemainingSpaceForItem",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$pickupLimit(ItemStack stack) {
        return StackLimits.forItem(stack.getMaxStackSize(), getMaxStackSize());
    }

    @Redirect(method = "addResource(ILnet/minecraft/world/item/ItemStack;)I",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$insertionLimit(ItemStack current, int slot, ItemStack incoming) {
        return stackpack$pickupLimit(incoming);
    }

    @Inject(method = "addResource(ILnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void stackpack$protectOccupiedSlot(int slot, ItemStack incoming, CallbackInfoReturnable<Integer> result) {
        ItemStack current = getItem(slot);
        if (!current.isEmpty() && (current.getCount() >= stackpack$pickupLimit(incoming)
            || !ItemStack.isSameItemSameTags(current, incoming))) {
            result.setReturnValue(incoming.getCount());
        }
    }
}
