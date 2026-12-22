package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Stackpack.ID)
public final class BackpackPlayerEvents {
    private BackpackPlayerEvents() {}

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (!event.isWasDeath() || (event.getEntity() instanceof ServerPlayer player && player.level().getGameRules().get(GameRules.KEEP_INVENTORY))) {
            BackpackWearer.equipment(event.getEntity()).restore(
                BackpackWearer.equipment(event.getOriginal()).getItem(0).copy());
        }
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            EmergencyStorage.recoverLegacy(player, true);
            BackpackNetwork.sendTo(player, player);
        }
    }

    @SubscribeEvent
    public static void openContainer(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer) {
            event.getContainer().slots.stream().map(slot -> slot.container).distinct()
                .forEach(EmergencyStorage::normalizeLegacyContainer);
        }
    }

    @SubscribeEvent
    public static void closeContainer(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            EmergencyStorage.recoverLegacy(player, false);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BackpackNetwork.sendTo(player, player);
        }
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BackpackNetwork.sendTo(player, player);
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer wearer) {
            BackpackNetwork.sendTo(observer, wearer);
        }
    }
}
