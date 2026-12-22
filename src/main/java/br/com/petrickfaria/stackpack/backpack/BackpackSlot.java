package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BackpackSlot extends Slot {
    public static final int COMPACT_X = 77;
    public static final int COMPACT_Y = 44;

    public BackpackSlot(Player player) {
        super(BackpackWearer.equipment(player), 0, COMPACT_X, COMPACT_Y, Section.EQUIPMENT);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return container.canPlaceItem(0, stack);
    }
}
