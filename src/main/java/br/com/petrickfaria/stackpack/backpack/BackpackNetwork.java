package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class BackpackNetwork {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(
        Identifier.fromNamespaceAndPath(Stackpack.ID, "equipment")).networkProtocolVersion(2).simpleChannel();

    private BackpackNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(EquipmentMessage.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(EquipmentMessage::encode)
            .decoder(EquipmentMessage::decode)
            .consumerMainThread(EquipmentMessage::handle)
            .add().build();
    }

    static void broadcast(ServerPlayer player) {
        CHANNEL.send(message(player), PacketDistributor.TRACKING_ENTITY_AND_SELF.with(player));
    }

    static void sendTo(ServerPlayer observer, ServerPlayer wearer) {
        CHANNEL.send(message(wearer), PacketDistributor.PLAYER.with(observer));
    }

    private static EquipmentMessage message(ServerPlayer player) {
        return new EquipmentMessage(player.getId(), BackpackWearer.equipment(player).getItem(0).copy());
    }

    record EquipmentMessage(int entityId, ItemStack stack) {
        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(entityId);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
        }

        private static EquipmentMessage decode(RegistryFriendlyByteBuf buffer) {
            return new EquipmentMessage(buffer.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        }

        private void handle(CustomPayloadEvent.Context context) {
            if (context.isClientSide()) {
                BackpackClient.apply(this);
            }
        }
    }
}
