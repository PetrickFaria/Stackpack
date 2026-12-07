package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

final class BackpackClient {
    private BackpackClient() {}

    static void apply(BackpackNetwork.EquipmentMessage message) {
        var world = Minecraft.getInstance().level;
        if (world != null && world.getEntity(message.entityId()) instanceof Player player) {
            BackpackWearer.equipment(player).restore(message.stack());
        }
    }
}
