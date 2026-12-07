package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.world.entity.player.Player;

public interface BackpackWearer {
    BackpackEquipment stackpack$getBackpack();

    static BackpackEquipment equipment(Player player) {
        return ((BackpackWearer) player).stackpack$getBackpack();
    }
}
