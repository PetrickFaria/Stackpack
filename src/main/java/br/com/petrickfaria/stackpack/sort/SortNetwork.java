package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.client.SortButtonEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.WeakHashMap;

public final class SortNetwork {
    private static final int COOLDOWN_TICKS = 5;
    private static final Map<ServerPlayer, Long> LAST_SORT = new WeakHashMap<>();

    private SortNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("4")
            .playToServer(Request.TYPE, Request.CODEC, Request::handle)
            .playToClient(Response.TYPE, Response.CODEC);
    }

    public static void registerClient(RegisterClientPayloadHandlersEvent event) {
        event.register(Response.TYPE, (message, context) -> SortButtonEvents.complete());
    }

    public static void request(AbstractContainerMenu menu, boolean hotbar, long locked) {
        ClientPacketDistributor.sendToServer(new Request(menu.containerId, menu.getStateId(), hotbar, locked,
            storageSelection(menu)));
    }

    public static boolean trySort(ServerPlayer player, int menuId, int stateId, boolean hotbar, long locked) {
        return trySort(player, menuId, stateId, hotbar, locked, 0);
    }

    public static boolean trySort(ServerPlayer player, int menuId, int stateId, boolean hotbar, long locked,
                                  int selection) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != menuId || menu.getStateId() != stateId || selection != storageSelection(menu)) {
            return false;
        }
        long tick = player.level().getGameTime();
        Long last = LAST_SORT.get(player);
        if (last != null && tick >= last && tick - last < COOLDOWN_TICKS) {
            return false;
        }
        LAST_SORT.put(player, tick);
        return InventoryOrdering.sort(player, menu, hotbar, locked);
    }

    private static int storageSelection(AbstractContainerMenu menu) {
        return menu instanceof StorageSortAccess storage ? storage.stackpack$storageSelection() : 0;
    }

    private record Request(int menuId, int stateId, boolean hotbar, long locked, int selection) implements CustomPacketPayload {
        private static final Type<Request> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Stackpack.ID, "inventory_sort"));
        private static final StreamCodec<FriendlyByteBuf, Request> CODEC = StreamCodec.ofMember(Request::encode, Request::decode);

        @Override
        public Type<Request> type() {
            return TYPE;
        }

        void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(menuId);
            buffer.writeVarInt(stateId);
            buffer.writeBoolean(hotbar);
            buffer.writeLong(locked);
            // Keep the previous packet layout for inventories with a single backing store.
            if (selection != 0) {
                buffer.writeVarInt(selection);
            }
        }

        static Request decode(FriendlyByteBuf buffer) {
            int menuId = buffer.readVarInt();
            int stateId = buffer.readVarInt();
            boolean hotbar = buffer.readBoolean();
            long locked = buffer.readLong();
            return new Request(menuId, stateId, hotbar, locked, buffer.isReadable() ? buffer.readVarInt() : 0);
        }

        void handle(IPayloadContext context) {
            if (context.player() instanceof ServerPlayer player) {
                try {
                    trySort(player, menuId, stateId, hotbar, locked, selection);
                } finally {
                    context.reply(Response.INSTANCE);
                }
            }
        }
    }

    private record Response() implements CustomPacketPayload {
        private static final Type<Response> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Stackpack.ID, "inventory_sort_result"));
        private static final Response INSTANCE = new Response();
        private static final StreamCodec<FriendlyByteBuf, Response> CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<Response> type() {
            return TYPE;
        }
    }
}
