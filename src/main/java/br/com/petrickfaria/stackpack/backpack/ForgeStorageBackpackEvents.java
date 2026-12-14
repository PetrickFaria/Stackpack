package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.sort.InventoryOrdering;
import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Stackpack.ID)
public final class ForgeStorageBackpackEvents {
    private static final TagKey<Block> BARRELS = TagKey.create(Registry.BLOCK_REGISTRY,
        new ResourceLocation("forge", "barrels"));
    private static final TagKey<Block> STORAGE = TagKey.create(Registry.BLOCK_REGISTRY,
        new ResourceLocation(Stackpack.ID, "emergency_storage"));
    private static final Map<ServerLevel, Set<BlockEntity>> CHANGED = new ConcurrentHashMap<>();
    private static final ThreadLocal<BlockEntity> UNPACKING = new ThreadLocal<>();

    private ForgeStorageBackpackEvents() {}

    public static void storageChanged(BlockEntity storage) {
        if (InventoryOrdering.isApplying() || !(storage.getLevel() instanceof ServerLevel level) || !level.getServer().isSameThread()
            || storage.isRemoved() || storage == UNPACKING.get() || !isModdedStorage(storage)) {
            return;
        }
        CHANGED.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(storage);
    }

    static boolean isModdedStorage(BlockEntity storage) {
        if (storage instanceof Container container && EmergencyStorage.isGeneralStorage(container)) {
            return false;
        }
        var state = storage.getBlockState();
        return state.is(Tags.Blocks.CHESTS) || state.is(BARRELS) || state.is(STORAGE)
            || state.getBlock() instanceof AbstractChestBlock<?>
            || (storage instanceof RandomizableContainerBlockEntity && storage instanceof LidBlockEntity);
    }

    @SubscribeEvent
    public static void afterLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        // Coalesce inventory callbacks, then inspect the committed slots once the insertion has returned.
        Set<BlockEntity> pending = CHANGED.remove(level);
        if (pending == null) {
            return;
        }
        for (BlockEntity storage : pending) {
            var pos = storage.getBlockPos();
            if (!storage.isRemoved() && level.hasChunkAt(pos) && level.getBlockEntity(pos) == storage) {
                unpack(storage);
            }
        }
    }

    private static void unpack(BlockEntity storage) {
        IItemHandler handler = storage.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null && storage instanceof Container container && !(storage instanceof WorldlyContainer)) {
            handler = new InvWrapper(container);
        }
        if (handler instanceof IItemHandlerModifiable writable) {
            UNPACKING.set(storage);
            try {
                if (writable instanceof ItemStackHandler standard) {
                    EmergencyStorage.normalizeLegacyHandler(standard);
                }
                EmergencyStorage.unpackIntoHandler(writable);
            } finally {
                UNPACKING.remove();
            }
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            CHANGED.remove(level);
        }
    }
}
