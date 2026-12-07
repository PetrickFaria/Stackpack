package br.com.petrickfaria.stackpack.stack;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Limits for supported destinations. Specialized slots may lower these limits. */
public final class StackLimits {
    public static final int PLAYER = 10;
    public static final int STORAGE = 50;
    public static final int MAXIMUM = 150;

    private StackLimits() {}

    public static int forItem(int itemMaximum, int destinationMaximum) {
        return itemMaximum <= 1 ? itemMaximum : destinationMaximum;
    }

    public static int forContainer(ItemStack stack, Container destination) {
        int itemLimit = stack.getMaxStackSize();
        return destination instanceof Inventory || destination instanceof StackpackStorage
            ? forItem(itemLimit, destination.getMaxStackSize()) : itemLimit;
    }
}
