package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import br.com.petrickfaria.stackpack.stack.StorageView;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
abstract class ContainerInteractionMixin {
    @Shadow @Final private MenuType<?> menuType;

    @Inject(method = "addSlot", at = @At("HEAD"))
    private void stackpack$markStorageView(Slot slot, CallbackInfoReturnable<Slot> result) {
        // Synchronized menus often mirror storage on the client with a plain SimpleContainer.
        if (menuType != null && menuType != MenuType.ANVIL && menuType != MenuType.SMITHING
            && menuType != MenuType.GRINDSTONE && menuType != MenuType.LOOM && menuType != MenuType.CARTOGRAPHY_TABLE
            && menuType != MenuType.ENCHANTMENT && menuType != MenuType.BEACON && menuType != MenuType.STONECUTTER
            && slot.getClass() == Slot.class && slot.container instanceof SimpleContainer
            && StackLimits.isConventionalContainer(slot.container)) {
            ContextualSlot.of(slot).stackpack$markStorageView();
            ((StorageView) slot.container).stackpack$markPhysical();
        }
    }

    @Redirect(method = "canItemQuickReplace", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int stackpack$quickReplaceLimit(ItemStack stack, Slot slot, ItemStack incoming, boolean ignoreCount) {
        return ContextualSlot.of(slot).stackpack$usesDestinationLimit()
            ? StackLimits.forSlot(slot, incoming) : stack.getMaxStackSize();
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/inventory/Slot;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$limitClickDestination(Slot slot, ItemStack stack) {
        return StackLimits.forSlot(slot, stack);
    }

    @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
    private void stackpack$limitSwap(int index, int button, ClickType type, Player player, CallbackInfo callback) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (type != ClickType.SWAP || index < 0 || index >= menu.slots.size()
            || !(Inventory.isHotbarSlot(button) || button == Inventory.SLOT_OFFHAND)) {
            return;
        }

        Slot source = menu.getSlot(index);
        ItemStack stored = source.getItem();
        Inventory inventory = player.getInventory();
        int capacity = StackLimits.forItem(stored.getMaxStackSize(), inventory.getMaxStackSize());
        if (stored.getCount() <= capacity) {
            return;
        }

        callback.cancel();
        ItemStack destination = inventory.getItem(button);
        if (destination == stored || (!destination.isEmpty() && !ItemStack.isSameItemSameComponents(destination, stored))) {
            return;
        }
        int room = capacity - destination.getCount();
        if (room <= 0) {
            return;
        }
        ItemStack moved = source.safeTake(room, room, player);
        if (destination.isEmpty()) {
            inventory.setItem(button, moved);
        } else {
            destination.grow(moved.getCount());
        }
        inventory.setChanged();
    }

    @ModifyArg(method = "doClick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setCarried(Lnet/minecraft/world/item/ItemStack;)V"),
        slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/ClickType;CLONE:Lnet/minecraft/world/inventory/ClickType;"),
            to = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/ClickType;THROW:Lnet/minecraft/world/inventory/ClickType;")))
    private ItemStack stackpack$cloneWithoutEmergencyContents(ItemStack copy) {
        if (copy.getItem() instanceof BackpackItem) {
            EmergencyStorage.clearPayload(copy);
            LegacyItemData.clearEmergencyTags(copy);
        }
        return copy;
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$allowDragToDestinationLimit(ItemStack stack) {
        return StackLimits.forItem(stack.getMaxStackSize(), StackLimits.MAXIMUM);
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"),
        slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/ClickType;PICKUP_ALL:Lnet/minecraft/world/inventory/ClickType;")))
    private int stackpack$doubleClickLimit(ItemStack stack, int slot, int button, ClickType type, Player player) {
        return StackLimits.forItem(stack.getMaxStackSize(), player.getInventory().getMaxStackSize());
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE", ordinal = 2,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"),
        slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/ClickType;PICKUP_ALL:Lnet/minecraft/world/inventory/ClickType;")))
    private int stackpack$doubleClickRemainder(ItemStack stack, int slot, int button, ClickType type, Player player) {
        return stackpack$doubleClickLimit(stack, slot, button, type, player);
    }
}
