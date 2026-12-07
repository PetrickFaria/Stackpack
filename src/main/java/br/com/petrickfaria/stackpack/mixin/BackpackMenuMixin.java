package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
abstract class BackpackMenuMixin extends AbstractContainerMenu {
    protected BackpackMenuMixin() {
        super(null, 0);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void stackpack$addBackpackSlot(Inventory inventory, boolean active, Player player, CallbackInfo callback) {
        addSlot(new BackpackSlot(player));
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void stackpack$quickMove(Player player, int index, CallbackInfoReturnable<ItemStack> result) {
        if (index < 0 || index >= slots.size()) {
            return;
        }
        Slot source = slots.get(index);
        Slot backpack = slots.get(slots.size() - 1);
        if (!(backpack instanceof BackpackSlot)) {
            return;
        }
        if (source == backpack) {
            int freeSlot = player.getInventory().getFreeSlot();
            if (freeSlot == -1 || !backpack.hasItem()) {
                result.setReturnValue(ItemStack.EMPTY);
                return;
            }
            player.getInventory().setItem(freeSlot, backpack.getItem());
            ItemStack equipped = backpack.remove(1);
            result.setReturnValue(equipped.copy());
        } else if (!backpack.hasItem() && source.hasItem() && source.mayPickup(player)
            && backpack.mayPlace(source.getItem())) {
            ItemStack moved = source.remove(1);
            backpack.set(moved);
            source.onTake(player, moved);
            result.setReturnValue(moved.copy());
        }
    }
}
