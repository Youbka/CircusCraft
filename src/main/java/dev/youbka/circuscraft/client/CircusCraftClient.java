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
    private int lastSpeed = -1, heartbeat;
    @Override
    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(context ->
            context.addModels(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("circuscraft","item/juggling_balls_held")));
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
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            JugglingHud.tick(mc);
            if(mc.player==null){lastSpeed=-1;return;}
            int speed=JugglingHud.visualSpeed();
            if(speed!=lastSpeed || ++heartbeat>=10){
                if(net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(dev.youbka.circuscraft.JugglingState.Update.TYPE))
                    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new dev.youbka.circuscraft.JugglingState.Update(speed));
                lastSpeed=speed;heartbeat=0;
            }
        });
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type,renderer,helper,context)->{
            if(renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer)
                helper.register(new JugglingLayer(playerRenderer));
        });
        EntityModelLayerRegistry.registerModelLayer(UnicycleModel.LAYER, UnicycleModel::createLayer);
        EntityRendererRegistry.register(ModEntities.UNICYCLE, UnicycleRenderer::new);
    }
}
