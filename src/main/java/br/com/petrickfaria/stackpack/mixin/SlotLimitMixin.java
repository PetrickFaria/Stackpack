package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
abstract class SlotLimitMixin implements ContextualSlot {
    @Unique private boolean stackpack$storageView;

    @Override
    public void stackpack$markStorageView() {
        stackpack$storageView = true;
    }

    @Override
    public boolean stackpack$usesDestinationLimit() {
        return stackpack$storageView || container instanceof Inventory || container instanceof StackpackStorage;
    }

    @Shadow @Final public Container container;

    @Shadow public abstract int getMaxStackSize();

    @Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
    private void stackpack$storageViewLimit(CallbackInfoReturnable<Integer> result) {
        if (stackpack$storageView) {
            result.setReturnValue(StackLimits.STORAGE);
        }
    }

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void stackpack$stackLimit(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        if (stackpack$usesDestinationLimit()) {
            result.setReturnValue(StackLimits.forItem(stack.getMaxStackSize(), getMaxStackSize()));
        }
    }

    @Inject(method = "safeInsert(Lnet/minecraft/world/item/ItemStack;I)Lnet/minecraft/world/item/ItemStack;",
        at = @At("HEAD"), cancellable = true)
    private void stackpack$rejectFullSlot(ItemStack incoming, int requested, CallbackInfoReturnable<ItemStack> result) {
        Slot slot = (Slot) (Object) this;
        if (stackpack$usesDestinationLimit() && (requested <= 0
            || slot.getItem().getCount() >= slot.getMaxStackSize(incoming))) {
            result.setReturnValue(incoming);
        }
    }
}
