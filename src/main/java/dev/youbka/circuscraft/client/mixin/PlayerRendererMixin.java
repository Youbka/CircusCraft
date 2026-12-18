package dev.youbka.circuscraft.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at=@At("HEAD"))
    private void circuscraft$bank(AbstractClientPlayer player, float yaw, float partialTick,
            PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        stack.pushPose();
        if (player.getVehicle() instanceof UnicycleEntity cycle) {
            double dx = Mth.lerp(partialTick, cycle.xOld, cycle.getX()) - Mth.lerp(partialTick, player.xOld, player.getX());
            double dy = Mth.lerp(partialTick, cycle.yOld, cycle.getY()) - Mth.lerp(partialTick, player.yOld, player.getY());
            double dz = Mth.lerp(partialTick, cycle.zOld, cycle.getZ()) - Mth.lerp(partialTick, player.zOld, player.getZ());
            float rotation = 180F - Mth.rotLerp(partialTick, cycle.yRotO, cycle.getYRot());
            stack.translate(dx, dy, dz);
            stack.mulPose(Axis.YP.rotationDegrees(rotation));
            stack.mulPose(Axis.ZP.rotationDegrees(cycle.getLean(partialTick)));
            stack.mulPose(Axis.XP.rotationDegrees(cycle.getHitWobble(partialTick)));
            stack.mulPose(Axis.YP.rotationDegrees(-rotation));
            stack.translate(-dx, -dy, -dz);
            Vec3 mount = cycle.getMountRenderOffset(partialTick);
            stack.translate(mount.x, mount.y, mount.z);
        }
    }

    @Inject(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at=@At("RETURN"))
    private void circuscraft$restore(AbstractClientPlayer player, float yaw, float partialTick,
            PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        stack.popPose();
    }
}
