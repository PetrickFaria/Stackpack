package br.com.petrickfaria.stackpack.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

class TestPlayer extends ServerPlayer {
    TestPlayer(ServerLevel level, GameProfile profile) {
        super(level.getServer(), level, profile, ClientInformation.createDefault());
        net.minecraft.network.Connection network = new net.minecraft.network.Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(network);
        connection = new ServerGamePacketListenerImpl(level.getServer(), network, this,
            CommonListenerCookie.createInitial(profile, false));
    }
}
