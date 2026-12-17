package dev.youbka.circuscraft.client.mixin;

import dev.youbka.circuscraft.client.PedalParts;

import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import java.util.EnumSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Unique private ModelPart circuscraft$right;
    @Unique private ModelPart circuscraft$left;
    @Unique private ModelPart circuscraft$rightOverlay;
    @Unique private ModelPart circuscraft$leftOverlay;

    @Unique
    private static ModelPart circuscraft$leg(int u, int v, float inflation) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition upper = mesh.getRoot().addOrReplaceChild("upper",
                CubeListBuilder.create(), PartPose.ZERO);
        upper.addOrReplaceChild("surface",
                CubeListBuilder.create().texOffs(u, v).addBox(-2, -3, -2, 4, 6, 4,
                        EnumSet.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)),
                PartPose.offset(0, 3, 0));
        PartDefinition shin = upper.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        shin.addOrReplaceChild("surface",
                CubeListBuilder.create().texOffs(u, v + 6).addBox(-2, -3, -2, 4, 6, 4,
                        EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
                        .texOffs(u, v).addBox(-2, -3, -2, 4, 6, 4, EnumSet.of(Direction.DOWN)),
                PartPose.offset(0, 3, 0));
        // Joint core: a square cross-section at the knee, sampling the middle
        // of the trouser texture on all faces instead of the shoe sole.
        upper.addOrReplaceChild("knee",
                CubeListBuilder.create().texOffs(u, v + 3).addBox(-2, -2, -2, 4, 4, 4),
                PartPose.offset(0, 6, 0));
        ModelPart result = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("upper");
        // Scale only the geometry, not the joint pivots or texture coordinates.
        for (ModelPart surface : new ModelPart[] {result.getChild("surface"), result.getChild("shin").getChild("surface")}) {
            surface.xScale = surface.zScale = 1.0F + inflation / 2.0F;
            surface.yScale = 1.0F + (inflation + 0.35F) / 3.0F;
        }
        ModelPart knee = result.getChild("knee");
        knee.xScale = knee.yScale = knee.zScale = 1.0F + inflation / 2.0F;
        return result;
    }

    @Unique
    private static void circuscraft$pose(ModelPart original, ModelPart replacement, float phase) {
        // Two equal segments: solve a planar knee bend for a circular foot path.
        float down = 9.0F + 3.0F * Mth.cos(phase);
        float forward = 3.0F * Mth.sin(phase);
        float distance = Mth.clamp(Mth.sqrt(down * down + forward * forward), 0.1F, 11.9F);
        float halfBend = (float) Math.acos(distance / 12.0F);
        replacement.copyFrom(original);
        replacement.xRot = -(float) Math.atan2(forward, down) - halfBend;
        replacement.yRot = 0;
        replacement.zRot = original.x < 0 ? 0.20F : -0.20F;
        replacement.getChild("shin").xRot = 2.0F * halfBend;
        replacement.getChild("knee").xRot = halfBend;
        PedalParts.replace(original, replacement);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void circuscraft$pedal(LivingEntity player, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        PedalParts.replace(model.rightLeg, null);
        PedalParts.replace(model.leftLeg, null);
        PedalParts.replace(model.rightPants, null);
        PedalParts.replace(model.leftPants, null);
        if (!(player.getVehicle() instanceof UnicycleEntity unicycle)) return;
        if (circuscraft$right == null) {
            circuscraft$right = circuscraft$leg(0, 16, 0);
            circuscraft$left = circuscraft$leg(16, 48, 0);
            circuscraft$rightOverlay = circuscraft$leg(0, 32, 0.25F);
            circuscraft$leftOverlay = circuscraft$leg(0, 48, 0.25F);
        }
        float phase = unicycle.getWheelAngle(Mth.clamp(ageInTicks - player.tickCount, 0, 1));
        circuscraft$pose(model.rightLeg, circuscraft$right, phase);
        circuscraft$pose(model.leftLeg, circuscraft$left, phase + Mth.PI);
        circuscraft$pose(model.rightPants, circuscraft$rightOverlay, phase);
        circuscraft$pose(model.leftPants, circuscraft$leftOverlay, phase + Mth.PI);
    }
}
