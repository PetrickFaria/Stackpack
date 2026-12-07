package br.com.petrickfaria.stackpack.client;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;

/** Uses the server-backed inventory menu for the creative inventory tab. */
public final class CreativeEquipmentScreen extends InventoryScreen {
    public CreativeEquipmentScreen(Player player) {
        super(player);
    }
}
