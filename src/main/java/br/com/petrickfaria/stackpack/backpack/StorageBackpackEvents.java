package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.sort.InventoryOrdering;
import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Stackpack.ID)
public final class StorageBackpackEvents {
    private static final TagKey<Block> BARRELS = TagKey.create(Registries.BLOCK,
        Identifier.fromNamespaceAndPath("c", "barrels"));
    private static final TagKey<Block> STORAGE = TagKey.create(Registries.BLOCK,
        Identifier.fromNamespaceAndPath(Stackpack.ID, "emergency_storage"));
    private static final Map<ServerLevel, Set<BlockEntity>> CHANGED = new ConcurrentHashMap<>();
    private static final Map<ServerLevel, Set<AbstractMinecartContainer>> MINECARTS = new ConcurrentHashMap<>();
    private static final ThreadLocal<BlockEntity> UNPACKING = new ThreadLocal<>();
    private static final ThreadLocal<AbstractMinecartContainer> UNPACKING_CART = new ThreadLocal<>();

    private StorageBackpackEvents() {}

    public static void storageChanged(BlockEntity storage) {
        if (InventoryOrdering.isApplying() || !(storage.getLevel() instanceof ServerLevel level) || !level.getServer().isSameThread()
            || storage.isRemoved() || storage == UNPACKING.get() || !isStorage(storage)) {
            return;
        }
        CHANGED.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(storage);
    }

    static boolean isStorage(BlockEntity storage) {
        if (storage instanceof Container container && EmergencyStorage.isGeneralStorage(container)) {
            return true;
        }
        var state = storage.getBlockState();
        return state.is(Tags.Blocks.CHESTS) || state.is(BARRELS) || state.is(STORAGE)
            || state.getBlock() instanceof AbstractChestBlock<?>
            || (storage instanceof RandomizableContainerBlockEntity && storage instanceof LidBlockEntity);
    }

    public static void minecartChanged(AbstractMinecartContainer cart) {
        if (cart != UNPACKING_CART.get() && !cart.isRemoved() && cart.level() instanceof ServerLevel level
            && level.getServer().isSameThread()) {
            MINECARTS.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(cart);
        }
    }

    @SubscribeEvent
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        // Work from committed slots after the handler and any transaction callbacks have returned.
        Set<BlockEntity> pending = CHANGED.remove(level);
        if (pending != null) {
            for (BlockEntity storage : pending) {
                var pos = storage.getBlockPos();
                if (!storage.isRemoved() && level.hasChunkAt(pos) && level.getBlockEntity(pos) == storage) {
                    unpack(level, storage);
                }
            }
        }
        Set<AbstractMinecartContainer> carts = MINECARTS.remove(level);
        if (carts != null) {
            for (var cart : carts) {
                if (!cart.isRemoved() && cart.level() == level) {
                    UNPACKING_CART.set(cart);
                    try {
                        EmergencyStorage.unpackIntoHandler(VanillaContainerWrapper.of(cart));
                    } finally {
                        UNPACKING_CART.remove();
                    }
                }
            }
        }
    }

    private static void unpack(ServerLevel level, BlockEntity storage) {
        var handler = level.getCapability(Capabilities.Item.BLOCK, storage.getBlockPos(),
            storage.getBlockState(), storage, null);
        if (handler == null && storage instanceof Container container && !(container instanceof WorldlyContainer)) {
            handler = VanillaContainerWrapper.of(container);
        }
        if (handler != null) {
            UNPACKING.set(storage);
            try {
                EmergencyStorage.unpackIntoHandler(handler);
            } finally {
                UNPACKING.remove();
            }
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            CHANGED.remove(level);
            MINECARTS.remove(level);
        }
    }
}
