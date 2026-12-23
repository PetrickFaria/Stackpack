package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.HandlerSlotLimits;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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
        return container instanceof Inventory || stackpack$isExternalStorage()
            || ((Object) this instanceof SlotItemHandler slot && slot.getItemHandler() instanceof InvWrapper wrapper
                && wrapper.getInv() instanceof Inventory);
    }

    @Override
    public boolean stackpack$isExternalStorage() {
        if ((Object) this instanceof ResourceHandlerSlot slot) {
            return StackLimits.isExternalHandlerSlot(slot);
        }
        if ((Object) this instanceof SlotItemHandler slot) {
            return StackLimits.isConventionalHandler(slot.getItemHandler(), slot.getSlotIndex())
                || (slot.getItemHandler() instanceof HandlerSlotLimits && StackLimits.isExternalHandlerSlot(slot));
        }
        return (stackpack$storageView || container instanceof StackpackStorage
            || container.getClass() != SimpleContainer.class) && StackLimits.isConventionalContainer(container);
    }

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void stackpack$respectContainerFilter(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (stackpack$isExternalStorage() && !container.canPlaceItem(((Slot) (Object) this).getSlotIndex(), stack)) {
            result.setReturnValue(false);
        }
    }

    @Shadow @Final public Container container;

    @Shadow public abstract int getMaxStackSize();

    @Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
    private void stackpack$storageViewLimit(CallbackInfoReturnable<Integer> result) {
        if (stackpack$isExternalStorage()) {
            result.setReturnValue(StackLimits.containerSlotLimit(container, ((Slot) (Object) this).getSlotIndex()));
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
            || slot.getItem().getCount() >= StackLimits.forSlot(slot, incoming))) {
            result.setReturnValue(incoming);
        }
    }

    @Redirect(method = "safeInsert(Lnet/minecraft/world/item/ItemStack;I)Lnet/minecraft/world/item/ItemStack;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$insertLimit(Slot slot, ItemStack stack) {
        return StackLimits.forSlot(slot, stack);
    }
}
