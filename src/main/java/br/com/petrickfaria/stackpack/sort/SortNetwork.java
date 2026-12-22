package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.client.SortButtonEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.Map;
import java.util.WeakHashMap;

public final class SortNetwork {
    private static final int COOLDOWN_TICKS = 5;
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(
        Identifier.fromNamespaceAndPath(Stackpack.ID, "inventory_sort")).networkProtocolVersion(2).simpleChannel();
    private static final Map<ServerPlayer, Long> LAST_SORT = new WeakHashMap<>();

    private SortNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(Request.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(Request::encode)
            .decoder(Request::decode)
            .consumerMainThread(Request::handle)
            .add();
        CHANNEL.messageBuilder(Response.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((message, buffer) -> {})
            .decoder(buffer -> new Response())
            .consumerMainThread(Response::handle)
            .add().build();
    }

    public static void request(AbstractContainerMenu menu, boolean hotbar, long locked) {
        CHANNEL.send(new Request(menu.containerId, menu.getStateId(), hotbar, locked, storageSelection(menu)),
            PacketDistributor.SERVER.noArg());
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

    private record Request(int menuId, int stateId, boolean hotbar, long locked, int selection) {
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

        void handle(CustomPayloadEvent.Context context) {
            ServerPlayer player = context.getSender();
            if (player != null) {
                try {
                    trySort(player, menuId, stateId, hotbar, locked, selection);
                } finally {
                    CHANNEL.send(new Response(), PacketDistributor.PLAYER.with(player));
                }
            }
        }
    }

    private record Response() {
        void handle(CustomPayloadEvent.Context context) {
            if (context.isClientSide()) {
                SortButtonEvents.complete();
            }
        }
    }
}
