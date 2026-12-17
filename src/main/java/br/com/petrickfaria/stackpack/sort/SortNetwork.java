package br.com.petrickfaria.stackpack.sort;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.client.SortButtonEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Supplier;

public final class SortNetwork {
    private static final String VERSION = "1";
    private static final int COOLDOWN_TICKS = 5;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(Stackpack.ID, "inventory_sort"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static final Map<ServerPlayer, Long> LAST_SORT = new WeakHashMap<>();

    private SortNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, Request.class, Request::encode, Request::decode, Request::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Response.class, (message, buffer) -> {}, buffer -> new Response(), Response::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void request(AbstractContainerMenu menu, boolean hotbar, long locked) {
        CHANNEL.sendToServer(new Request(menu.containerId, menu.getStateId(), hotbar, locked, storageSelection(menu)));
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
        long tick = player.getLevel().getGameTime();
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

        void handle(Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context network = context.get();
            network.enqueueWork(() -> {
                ServerPlayer player = network.getSender();
                if (player != null) {
                    try {
                        trySort(player, menuId, stateId, hotbar, locked, selection);
                    } finally {
                        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Response());
                    }
                }
            });
            network.setPacketHandled(true);
        }
    }

    private record Response() {
        void handle(Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context network = context.get();
            network.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> SortButtonEvents::complete));
            network.setPacketHandled(true);
        }
    }
}
