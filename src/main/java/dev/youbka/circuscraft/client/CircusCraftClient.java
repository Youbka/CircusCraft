package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class CircusCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(UnicycleModel.LAYER, UnicycleModel::createLayer);
        EntityRendererRegistry.register(ModEntities.UNICYCLE, UnicycleRenderer::new);
    }
}
