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

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return StackLimits.forItem(stack.getMaxStackSize(), getMaxStackSize());
    }

    @Redirect(method = "addResource(ILnet/minecraft/world/item/ItemStack;)I",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$insertionLimit(Inventory inventory, ItemStack current, int slot, ItemStack incoming) {
        return getMaxStackSize(incoming);
    }

    @Inject(method = "addResource(ILnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void stackpack$protectOccupiedSlot(int slot, ItemStack incoming, CallbackInfoReturnable<Integer> result) {
        ItemStack current = getItem(slot);
        if (!current.isEmpty() && (current.getCount() >= getMaxStackSize(incoming)
            || !ItemStack.isSameItemSameComponents(current, incoming))) {
            result.setReturnValue(incoming.getCount());
        }
    }
}
