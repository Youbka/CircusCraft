package dev.youbka.circuscraft.client.mixin;

import dev.youbka.circuscraft.client.PedalParts;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.Direction;
import java.util.EnumSet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @Unique private static ModelPart circuscraft$armorLeg(ModelPart pose, boolean boots) {
        if (boots) {
            // Use only the lower six rows of the vanilla leg side UVs.
            // Keep the original bottom UV and avoid vertical inflation at the knee.
            MeshDefinition bootMesh = new MeshDefinition();
            PartDefinition hip = bootMesh.getRoot().addOrReplaceChild("hip",
                    CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition boot = hip.addOrReplaceChild("boot", CubeListBuilder.create(),
                    PartPose.offset(0,6,0));
            boot.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0,22)
                    .addBox(-2,0,-2,4,6,4,EnumSet.of(Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST))
                    .texOffs(0,22).addBox(-2,0,-2,4,0.1F,4,EnumSet.of(Direction.UP))
                    .texOffs(0,16).addBox(-2,5.95F,-2,4,0.1F,4),
                    PartPose.ZERO);
            ModelPart result = LayerDefinition.create(bootMesh,64,32).bakeRoot().getChild("hip");
            result.copyFrom(pose);
            ModelPart bootPart = result.getChild("boot");
            bootPart.copyFrom(pose.getChild("shin"));
            ModelPart shell = bootPart.getChild("shell");
            shell.xScale = shell.zScale = 1.55F;
            // Keep the upper rim away from the hinge, and cover the foot below.
            shell.yScale = 1.0F;
            shell.y = 0.75F;
            return result;
        }
        MeshDefinition mesh = new MeshDefinition();
        float inflate = boots ? 1.0F : 0.5F;
        CubeDeformation deformation = new CubeDeformation(inflate);
        PartDefinition upper = mesh.getRoot().addOrReplaceChild("upper",
                CubeListBuilder.create().texOffs(0,16).addBox(-2,0,-2,4,6,4,deformation), PartPose.ZERO);
        PartDefinition shin = upper.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(0,22)
                .addBox(-2,0,-2,4,6,4,deformation), PartPose.offset(0,6,0));
        // Armor textures use the vanilla leg UV layout. Sample the original
        // bottom square with a closed cuboid, not the shifted shin UV.
        shin.addOrReplaceChild("sole", CubeListBuilder.create().texOffs(0,16)
                .addBox(-2, -0.05F, -2, 4, 0.1F, 4), PartPose.offset(0,0,0));
        // Cover the hinge with a joint shell following the bisector of the bend.
        upper.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(0,19)
                .addBox(-2,-2,-2,4,4,4,new CubeDeformation(inflate + 0.15F)),
                PartPose.offset(0,6,0));
        ModelPart result = LayerDefinition.create(mesh,64,32).bakeRoot().getChild("upper");
        result.copyFrom(pose);
        result.getChild("shin").copyFrom(pose.getChild("shin"));
        result.getChild("knee").copyFrom(pose.getChild("knee"));
        ModelPart sole = result.getChild("shin").getChild("sole");
        sole.xScale = sole.zScale = 1.0F + inflate / 2.0F;
        sole.y = 6.0F + inflate + 0.02F;
        return result;
    }

    @Inject(method="renderArmorPiece", at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V", shift=At.Shift.AFTER))
    private void circuscraft$armor(PoseStack stack, MultiBufferSource buffers, LivingEntity entity,
            EquipmentSlot slot, int light, HumanoidModel<?> armor, CallbackInfo ci) {
        HumanoidArmorLayer<?,?,?> layer = (HumanoidArmorLayer<?,?,?>)(Object)this;
        HumanoidModel<?> parent = layer.getParentModel();
        ModelPart right = PedalParts.get(parent.rightLeg);
        ModelPart left = PedalParts.get(parent.leftLeg);
        boolean boots = slot == EquipmentSlot.FEET;
        boolean legs = boots || slot == EquipmentSlot.LEGS;
        PedalParts.replace(armor.rightLeg, legs && right != null ? circuscraft$armorLeg(right, boots) : null);
        PedalParts.replace(armor.leftLeg, legs && left != null ? circuscraft$armorLeg(left, boots) : null);
    }

    @Inject(method="renderArmorPiece", at=@At("RETURN"))
    private void circuscraft$clear(PoseStack stack, MultiBufferSource buffers, LivingEntity entity,
            EquipmentSlot slot, int light, HumanoidModel<?> armor, CallbackInfo ci) {
        PedalParts.replace(armor.rightLeg, null);
        PedalParts.replace(armor.leftLeg, null);
    }
}
