package br.com.petrickfaria.stackpack.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class StackpackClientEvents {
    private StackpackClientEvents() {}

    public static void register() {
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(StackpackClientEvents::registerLayers);
        EntityRenderersEvent.AddLayers.BUS.addListener(StackpackClientEvents::addLayers);
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BackpackRenderLayer.LAYER, BackpackRenderLayer::createLayer);
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var modelType : event.getModelTypes()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(modelType);
            if (renderer != null) {
                renderer.addLayer(new BackpackRenderLayer(renderer, event.getEntityModels().bakeLayer(BackpackRenderLayer.LAYER)));
            }
        }
    }
}
