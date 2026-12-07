package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BackpackSlot extends Slot {
    public BackpackSlot(Player player) {
        super(BackpackWearer.equipment(player), 0, 77, 44);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return container.canPlaceItem(0, stack);
    }
}
