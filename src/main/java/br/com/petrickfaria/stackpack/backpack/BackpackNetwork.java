package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class BackpackNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(Stackpack.ID, "equipment"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private BackpackNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, EquipmentMessage.class, EquipmentMessage::encode, EquipmentMessage::decode,
            EquipmentMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void broadcast(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message(player));
    }

    static void sendTo(ServerPlayer observer, ServerPlayer wearer) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> observer), message(wearer));
    }

    private static EquipmentMessage message(ServerPlayer player) {
        return new EquipmentMessage(player.getId(), BackpackWearer.equipment(player).getItem(0).copy());
    }

    record EquipmentMessage(int entityId, ItemStack stack) {
        private void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(entityId);
            buffer.writeItem(stack);
        }

        private static EquipmentMessage decode(FriendlyByteBuf buffer) {
            return new EquipmentMessage(buffer.readVarInt(), buffer.readItem());
        }

        private void handle(Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context network = context.get();
            network.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> BackpackClient.apply(this)));
            network.setPacketHandled(true);
        }
    }
}
