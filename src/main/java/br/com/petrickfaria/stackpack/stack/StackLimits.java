package br.com.petrickfaria.stackpack.stack;

import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/** Limits for supported destinations. Specialized slots may lower these limits. */
public final class StackLimits {
    public static final int PLAYER = 10;
    public static final int STORAGE = 50;
    public static final int MAXIMUM = 250;
    private static final ClassValue<Boolean> STANDARD_INSERTION = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                return type.getMethod("insertItem", int.class, ItemStack.class, boolean.class)
                    .getDeclaringClass() == ItemStackHandler.class;
            } catch (NoSuchMethodException impossible) {
                return false;
            }
        }
    };

    private StackLimits() {}

    public static int forItem(int itemMaximum, int destinationMaximum) {
        return itemMaximum <= 1 ? Math.min(itemMaximum, destinationMaximum) : destinationMaximum;
    }

    public static int forContainer(ItemStack stack, Container destination) {
        return forContainer(stack, destination, -1);
    }

    public static int forContainer(ItemStack stack, Container destination, int slot) {
        int maximum = destination.getMaxStackSize();
        if (destination instanceof Inventory) {
            return forItem(stack.getMaxStackSize(), maximum);
        }
        int declared = destination.getMaxStackSize(stack);
        if (!isConventionalContainer(destination)) {
            return declared;
        }
        int slotLimit = containerSlotLimit(destination, slot);
        return declared < Math.min(maximum, stack.getMaxStackSize())
            ? Math.min(declared, slotLimit) : forItem(stack.getMaxStackSize(), slotLimit);
    }

    public static int containerSlotLimit(Container container, int slot) {
        if (container instanceof BrewingStandBlockEntity && slot >= 0 && slot < 3) {
            return 1;
        }
        int maximum = container.getMaxStackSize();
        return isConventionalContainer(container) ? Math.min(STORAGE, maximum) : maximum;
    }

    public static boolean isConventionalContainer(Container container) {
        if (container instanceof CrafterBlockEntity) {
            return true;
        }
        return !(container instanceof Inventory || container instanceof BackpackEquipment
            || container instanceof CraftingContainer || container instanceof ResultContainer
            || container instanceof MerchantContainer);
    }

    public static int forSlot(Slot slot, ItemStack stack) {
        int limit = Math.max(0, slot.getMaxStackSize(stack));
        return ContextualSlot.of(slot).stackpack$isExternalStorage()
            ? Math.min(limit, forItem(stack.getMaxStackSize(), STORAGE)) : limit;
    }

    public static boolean isExternalHandlerSlot(SlotItemHandler slot) {
        IItemHandler handler = slot.getItemHandler();
        if (handler instanceof InvWrapper wrapper) {
            return isConventionalContainer(wrapper.getInv());
        }
        return handler instanceof IItemHandlerModifiable;
    }

    public static boolean isExternalHandlerSlot(ResourceHandlerSlot slot) {
        var handler = slot.getResourceHandler();
        if (handler instanceof PhysicalContainerAccess physical) {
            return isConventionalContainer(physical.stackpack$container());
        }
        return true;
    }

    public static int slotIndex(Slot slot) {
        return slot instanceof ResourceSlotIndex resourceSlot ? resourceSlot.stackpack$resourceIndex() : slot.getSlotIndex();
    }

    public static boolean mayPlace(Slot slot, ItemStack stack) {
        return slot.mayPlace(stack) && (slot instanceof SlotItemHandler || slot instanceof ResourceHandlerSlot
            || slot.container.canPlaceItem(slot.getSlotIndex(), stack));
    }

    public static boolean isConventionalHandler(IItemHandler handler, int slot) {
        if (handler instanceof InvWrapper wrapper) {
            return isConventionalContainer(wrapper.getInv());
        }
        return handler instanceof SidedInvWrapper || handler instanceof ItemStackHandler;
    }

    public static boolean usesStandardInsertion(ItemStackHandler handler) {
        return STANDARD_INSERTION.get(handler.getClass());
    }
}
