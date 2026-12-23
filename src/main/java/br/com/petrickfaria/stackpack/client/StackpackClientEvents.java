package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackNetwork;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

@EventBusSubscriber(modid = Stackpack.ID, value = Dist.CLIENT)
public final class StackpackClientEvents {
    private StackpackClientEvents() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterClientPayloadHandlersEvent event) {
        BackpackNetwork.registerClient(event);
        SortNetwork.registerClient(event);
    }

    @SubscribeEvent
    public static void registerBackpackSprites(AddClientReloadListenersEvent event) {
        BackpackGuiSprites.register(event);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BackpackRenderLayer.LAYER, BackpackRenderLayer::createLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var modelType : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(modelType);
            if (renderer != null) {
                renderer.addLayer(new BackpackRenderLayer(renderer, event.getEntityModels().bakeLayer(BackpackRenderLayer.LAYER)));
            }
        }
    }
}
