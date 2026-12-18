package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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
                JugglingHud.start(hand);
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        });
        HudRenderCallback.EVENT.register((graphics, delta) -> JugglingHud.render(graphics, delta.getGameTimeDeltaPartialTick(false)));
        ClientTickEvents.END_CLIENT_TICK.register(JugglingHud::tick);
        EntityModelLayerRegistry.registerModelLayer(UnicycleModel.LAYER, UnicycleModel::createLayer);
        EntityRendererRegistry.register(ModEntities.UNICYCLE, UnicycleRenderer::new);
    }
}
