package dev.youbka.circuscraft.client.mixin;

import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void circuscraft$pedal(LivingEntity player, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(player.getVehicle() instanceof UnicycleEntity unicycle)) return;
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        float partialTick = Mth.clamp(ageInTicks - player.tickCount, 0.0F, 1.0F);
        float phase = unicycle.getWheelAngle(partialTick);
        float swing = Mth.sin(phase) * 0.45F;
        float lift = Mth.cos(phase) * 1.5F;
        model.rightLeg.xRot = -0.35F + swing;
        model.leftLeg.xRot = -0.35F - swing;
        model.rightLeg.yRot = 0.0F;
        model.leftLeg.yRot = 0.0F;
        model.rightLeg.zRot = 0.08F;
        model.leftLeg.zRot = -0.08F;
        // Keep vanilla hip pivots intact between renders.
        model.rightLeg.zRot += lift * 0.025F;
        model.leftLeg.zRot += lift * 0.025F;
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
    }
}
