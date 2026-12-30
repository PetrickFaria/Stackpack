package br.com.petrickfaria.stackpack.stack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = Stackpack.ID)
public final class ExternalStorageEvents {
    // Scheduled and drained on the server thread, after transactions and block entity loads complete.
    private static final Map<ServerLevel, Set<BaseContainerBlockEntity>> PENDING = new HashMap<>();

    private ExternalStorageEvents() {}

    public static void changed(BlockEntity block) {
        if (block instanceof BaseContainerBlockEntity storage && !(storage instanceof AbstractFurnaceBlockEntity
            || storage instanceof BrewingStandBlockEntity || storage instanceof CrafterBlockEntity)
            && block.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()) {
            PENDING.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(storage);
        }
    }

    @SubscribeEvent
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var pending = PENDING.remove(level);
        if (pending == null) {
            return;
        }
        for (var storage : pending) {
            var pos = storage.getBlockPos();
            if (!storage.isRemoved() && level.hasChunkAt(pos) && level.getBlockEntity(pos) == storage
                && !(storage instanceof RandomizableContainerBlockEntity loot && loot.getLootTable() != null)
                && StorageOverflow.redistribute(storage)) {
                storage.setChanged();
            }
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            PENDING.remove(level);
        }
    }
}
