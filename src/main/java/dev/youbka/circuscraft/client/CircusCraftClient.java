package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResultHolder;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class CircusCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            var stack = player.getItemInHand(hand);
            if (world.isClientSide && stack.is(ModItems.JUGGLING_BALLS)
                    && player == Minecraft.getInstance().player && !player.isSpectator()) {
                Minecraft.getInstance().setScreen(new JugglingScreen());
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        });
        EntityModelLayerRegistry.registerModelLayer(UnicycleModel.LAYER, UnicycleModel::createLayer);
        EntityRendererRegistry.register(ModEntities.UNICYCLE, UnicycleRenderer::new);
    }
}
