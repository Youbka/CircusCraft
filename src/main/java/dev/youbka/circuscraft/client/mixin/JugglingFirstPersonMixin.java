package dev.youbka.circuscraft.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.youbka.circuscraft.client.JugglingHud;
import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class JugglingFirstPersonMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void circuscraft$hideHeldBalls(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack stack, float equippedProgress,
            PoseStack pose, MultiBufferSource buffers, int packedLight, CallbackInfo ci) {
        if (stack.is(ModItems.JUGGLING_BALLS) && JugglingHud.hidesHeldBalls(hand)) {
            ci.cancel();
        }
    }
}
