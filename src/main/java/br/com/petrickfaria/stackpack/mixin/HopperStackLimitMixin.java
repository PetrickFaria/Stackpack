package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
abstract class HopperStackLimitMixin {
    @Shadow
    private static boolean canPlaceItemInContainer(Container container, ItemStack stack, int slot,
                                                    Direction side) {
        throw new AssertionError();
    }

    @Inject(method = "isFullContainer", at = @At("HEAD"), cancellable = true)
    private static void stackpack$checkDestinationFull(Container destination, Direction side,
                                                       CallbackInfoReturnable<Boolean> result) {
        if (!(destination instanceof StackpackStorage)) {
            return;
        }
        if (destination instanceof WorldlyContainer sided) {
            for (int slot : sided.getSlotsForFace(side)) {
                if (stackpack$hasRoom(destination, slot)) {
                    result.setReturnValue(false);
                    return;
                }
            }
        } else {
            for (int slot = 0; slot < destination.getContainerSize(); slot++) {
                if (stackpack$hasRoom(destination, slot)) {
                    result.setReturnValue(false);
                    return;
                }
            }
        }
        result.setReturnValue(true);
    }

    @Inject(method = "inventoryFull", at = @At("HEAD"), cancellable = true)
    private void stackpack$checkHopperFull(CallbackInfoReturnable<Boolean> result) {
        HopperBlockEntity hopper = (HopperBlockEntity) (Object) this;
        for (int slot = 0; slot < hopper.getContainerSize(); slot++) {
            if (stackpack$hasRoom(hopper, slot)) {
                result.setReturnValue(false);
                return;
            }
        }
        result.setReturnValue(true);
    }

    @Unique
    private static boolean stackpack$hasRoom(Container container, int slot) {
        ItemStack stack = container.getItem(slot);
        return stack.isEmpty() || stack.getCount() < StackLimits.forContainer(stack, container);
    }

    @Inject(method = "tryMoveInItem", at = @At("HEAD"), cancellable = true)
    private static void stackpack$insert(Container source, Container destination, ItemStack incoming,
                                         int slot, Direction side, CallbackInfoReturnable<ItemStack> result) {
        if (!(destination instanceof StackpackStorage)) {
            return;
        }
        result.setReturnValue(incoming);
        if (incoming.isEmpty() || !canPlaceItemInContainer(destination, incoming, slot, side)) {
            return;
        }

        ItemStack current = destination.getItem(slot);
        if (!current.isEmpty() && !ItemStack.isSameItemSameTags(current, incoming)) {
            return;
        }
        int capacity = StackLimits.forItem(incoming.getMaxStackSize(), destination.getMaxStackSize());
        int moved = Math.min(incoming.getCount(), capacity - current.getCount());
        if (moved <= 0) {
            return;
        }

        boolean wasEmpty = destination.isEmpty();
        if (current.isEmpty()) {
            destination.setItem(slot, incoming.split(moved));
        } else {
            incoming.shrink(moved);
            current.grow(moved);
        }
        if (wasEmpty && destination instanceof HopperBlockEntity hopper && !hopper.isOnCustomCooldown()) {
            int adjustment = source instanceof HopperBlockEntity sender
                && hopper.getLastUpdateTime() >= sender.getLastUpdateTime() ? 1 : 0;
            hopper.setCooldown(8 - adjustment);
        }
        destination.setChanged();
    }
}
