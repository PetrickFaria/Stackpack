package br.com.petrickfaria.stackpack.compat;

import mezz.jei.common.config.IServerConfig;
import mezz.jei.common.network.packets.PacketCheatPermission;
import mezz.jei.common.util.ServerCommandUtil;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class JeiPermissions {
    private static volatile IServerConfig config;

    private JeiPermissions() {}

    public static void useServerConfig(IServerConfig serverConfig) {
        config = serverConfig;
    }

    static boolean canGive(ServerPlayer player) {
        IServerConfig serverConfig = config;
        if (serverConfig == null) {
            return false;
        }
        if (ServerCommandUtil.hasPermissionForCheatMode(player, serverConfig)) {
            return true;
        }
        if (player.connection.hasChannel(PacketCheatPermission.TYPE)) {
            PacketDistributor.sendToPlayer(player, new PacketCheatPermission(false, serverConfig));
        }
        return false;
    }
}
