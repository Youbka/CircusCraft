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
                        EnumSet.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)),
                PartPose.offset(0, 3, 0));
        PartDefinition shin = upper.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(0, 6, 0));
        CubeListBuilder shinSurface = CubeListBuilder.create().texOffs(u, v + 6)
                .addBox(-2, -3, -2, 4, 6, 4,
                        EnumSet.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        // Each bottom quad is one skin texel. The north/south edges own
        // the corners; the two remaining edges use their adjacent side rows.
        for (int z = 0; z < 4; z++) {
            for (int x = 0; x < 4; x++) {
                int tu, tv;
                if (z == 0) { tu = u + 4 + x; tv = v + 15; }
                else if (z == 3) { tu = u + 15 - x; tv = v + 15; }
                else if (x == 0) { tu = u + 3 - z; tv = v + 15; }
                else if (x == 3) { tu = u + 8 + z; tv = v + 15; }
                else { tu = u + 8 + x; tv = v + z; }
                // Model Y grows toward the feet: UP is the max-Y face before renderer inversion.
                shinSurface.texOffs(tu - 2, tv)
                        .addBox(x - 2, 2.99F, z - 2, 1, 0.01F, 1, EnumSet.of(Direction.UP));
            }
        }
        shin.addOrReplaceChild("surface", shinSurface, PartPose.offset(0, 3, 0));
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
    private static void circuscraft$pose(ModelPart original, ModelPart replacement,
            float phase, float side, float hipHeight, float yawDelta, float inflation) {
        // Pedal platform center in vehicle model coordinates, converted to rider space.
        float px = side * 4.5F;
        float pz = 3.0F * Mth.sin(phase);
        float dx = px * Mth.cos(yawDelta) - pz * Mth.sin(yawDelta) - original.x;
        float z = px * Mth.sin(yawDelta) + pz * Mth.cos(yawDelta) - original.z;
        float down = hipHeight + 3.0F * Mth.cos(phase) - 0.5F;
        float planarDown = Mth.sqrt(down * down + dx * dx);
        float distance = Mth.sqrt(planarDown * planarDown + z * z);
        // Preserve vanilla limb proportions; unreachable targets are clamped.
        float length = 6.0F;
        float halfBend = (float) Math.acos(Mth.clamp(distance / (2.0F * length), 0.0F, 1.0F));
        replacement.copyFrom(original);
        replacement.xRot = (float) Math.atan2(z, planarDown) - halfBend;
        replacement.yRot = 0;
        replacement.zRot = -(float) Math.atan2(dx, down);
        ModelPart shin = replacement.getChild("shin");
        shin.y = length;
        shin.xRot = 2.0F * halfBend;
        ModelPart knee = replacement.getChild("knee");
        knee.y = length;
        knee.xRot = halfBend;
        for (ModelPart surface : new ModelPart[] {replacement.getChild("surface"), shin.getChild("surface")}) {
            surface.yScale = (inflation + 0.35F) / 3.0F + length / 6.0F;
            surface.y = length / 2.0F;
        }
        PedalParts.replace(original, replacement);
    }

    @Unique
    private static void circuscraft$juggleArm(ModelPart arm,float handPhase,int side,float blend){
        // Catch, dip and lift during the dwell; hands alternate at half a beat.
        float angle=Mth.TWO_PI*(handPhase-.18F);
        float pitch=-1.38F+.19F*Mth.cos(angle);
        float yaw=side*(.10F+.14F*Mth.sin(angle));
        arm.xRot=Mth.lerp(blend,arm.xRot,pitch);
        arm.yRot=Mth.lerp(blend,arm.yRot,yaw);
        arm.zRot=Mth.lerp(blend,arm.zRot,side*.025F);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void circuscraft$pedal(LivingEntity player, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        PedalParts.replace(model.rightLeg, null);
        PedalParts.replace(model.leftLeg, null);
        PedalParts.replace(model.rightPants, null);
        PedalParts.replace(model.leftPants, null);
        float juggleBlend = player instanceof net.minecraft.client.player.AbstractClientPlayer cp && ageInTicks != 0
                ? dev.youbka.circuscraft.client.JugglingMotion.blend(cp,ageInTicks) : 0F;
        boolean juggling = juggleBlend > 0F;
        if(juggling){
            float phase=dev.youbka.circuscraft.client.JugglingMotion.phase((net.minecraft.client.player.AbstractClientPlayer)player,ageInTicks);
            float right=dev.youbka.circuscraft.client.JugglingMotion.handPhase(phase,-1);
            float left=dev.youbka.circuscraft.client.JugglingMotion.handPhase(phase,1);
            circuscraft$juggleArm(model.rightArm,right,-1,juggleBlend);
            circuscraft$juggleArm(model.leftArm,left,1,juggleBlend);
            model.rightSleeve.copyFrom(model.rightArm);model.leftSleeve.copyFrom(model.leftArm);
        }
        if (!(player.getVehicle() instanceof UnicycleEntity unicycle)) return;
        if (circuscraft$right == null) {
            circuscraft$right = circuscraft$leg(0, 16, 0);
            circuscraft$left = circuscraft$leg(16, 48, 0);
            circuscraft$rightOverlay = circuscraft$leg(0, 32, 0.25F);
            circuscraft$leftOverlay = circuscraft$leg(0, 48, 0.25F);
        }
        float phase = unicycle.getWheelAngle(Mth.clamp(ageInTicks - player.tickCount, 0, 1));
        float partial = Mth.clamp(ageInTicks - player.tickCount, 0, 1);
        // Cosmetic balance pose. Keep vanilla item-use and swing animations.
        float turn = Mth.clamp(Mth.wrapDegrees(unicycle.getYRot() - unicycle.yRotO) / 18.0F, -1.0F, 1.0F);
        float sway = Mth.sin(ageInTicks * 0.19F) * 0.12F + turn * 0.20F;
        float reach = Mth.sin(ageInTicks * 0.13F) * 0.08F;
        // First-person hand rendering also calls setupAnim, but with all five
        // animation arguments set to zero. Do not override that vanilla pose.
        boolean handRender = limbSwing == 0.0F && limbSwingAmount == 0.0F
                && ageInTicks == 0.0F && netHeadYaw == 0.0F && headPitch == 0.0F;
        if (!juggling && !handRender && !player.isUsingItem() && player.getAttackAnim(partial) <= 0.0F) {
            model.rightArm.xRot = -0.22F + reach;
            model.leftArm.xRot = -0.22F - reach;
            model.rightArm.yRot = 0.0F;
            model.leftArm.yRot = 0.0F;
            model.rightArm.zRot = 1.12F + sway;
            model.leftArm.zRot = -1.12F + sway;
            model.rightSleeve.copyFrom(model.rightArm);
            model.leftSleeve.copyFrom(model.leftArm);
        }
        float hipHeight = 8.0F;
        float yawDelta = Mth.wrapDegrees(unicycle.getYRot() - player.yBodyRot) * Mth.DEG_TO_RAD;
        circuscraft$pose(model.rightLeg, circuscraft$right, phase, -1, hipHeight, yawDelta, 0);
        circuscraft$pose(model.leftLeg, circuscraft$left, phase + Mth.PI, 1, hipHeight, yawDelta, 0);
        circuscraft$pose(model.rightPants, circuscraft$rightOverlay, phase, -1, hipHeight, yawDelta, 0.25F);
        circuscraft$pose(model.leftPants, circuscraft$leftOverlay, phase + Mth.PI, 1, hipHeight, yawDelta, 0.25F);
    }
}
