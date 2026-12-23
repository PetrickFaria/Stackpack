package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BackpackNetwork {
    private BackpackNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("4").playToClient(EquipmentMessage.TYPE, EquipmentMessage.CODEC);
    }

    public static void registerClient(RegisterClientPayloadHandlersEvent event) {
        event.register(EquipmentMessage.TYPE, (message, context) -> BackpackClient.apply(message));
    }

    static void broadcast(ServerPlayer player) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, message(player));
    }

    static void sendTo(ServerPlayer observer, ServerPlayer wearer) {
        PacketDistributor.sendToPlayer(observer, message(wearer));
    }

    private static EquipmentMessage message(ServerPlayer player) {
        return new EquipmentMessage(player.getId(), BackpackWearer.equipment(player).getItem(0).copy());
    }

    record EquipmentMessage(int entityId, ItemStack stack) implements CustomPacketPayload {
        private static final Type<EquipmentMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Stackpack.ID, "equipment"));
        private static final StreamCodec<RegistryFriendlyByteBuf, EquipmentMessage> CODEC =
            StreamCodec.ofMember(EquipmentMessage::encode, EquipmentMessage::decode);

        @Override
        public Type<EquipmentMessage> type() {
            return TYPE;
        }

        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(entityId);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
        }

        private static EquipmentMessage decode(RegistryFriendlyByteBuf buffer) {
            return new EquipmentMessage(buffer.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        }

    }
}
