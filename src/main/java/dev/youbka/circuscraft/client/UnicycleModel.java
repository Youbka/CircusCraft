package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public final class UnicycleModel extends EntityModel<UnicycleEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("circuscraft", "unicycle"), "main");

    private final ModelPart root;
    private final ModelPart wheel, spokes, crank, leftPedal, rightPedal;

    public UnicycleModel(ModelPart root) {
        this.root = root;
        this.wheel = root.getChild("wheel");
        this.spokes = root.getChild("spokes");
        this.crank = root.getChild("crank");
        this.leftPedal = crank.getChild("left_pedal");
        this.rightPedal = crank.getChild("right_pedal");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition wheel = root.addOrReplaceChild("wheel", CubeListBuilder.create(),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        for (int i = 0; i < 12; i++) {
            float angle = (float) (Math.PI * 2.0 * i / 12.0);
            wheel.addOrReplaceChild("tire_" + i,
                    CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 4.5F, 3.0F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, angle, 0.0F, 0.0F));
        }

        PartDefinition spokes = root.addOrReplaceChild("spokes", CubeListBuilder.create(),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float angle = (float) (Math.PI * i / 4.0);
            spokes.addOrReplaceChild("spoke_" + i,
                    CubeListBuilder.create().texOffs(16, 0).addBox(-0.6F, -7.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, angle, 0.0F, 0.0F));
        }

        PartDefinition crank = root.addOrReplaceChild("crank",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-1.0F, -5.0F, -4.0F, 2.0F, 5.0F, 1.0F)
                        .addBox(-1.0F, 0.0F, 3.0F, 2.0F, 5.0F, 1.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        crank.addOrReplaceChild("left_pedal",
                CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, -5.0F, -4.0F));
        crank.addOrReplaceChild("right_pedal",
                CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 5.0F, 4.0F));

        root.addOrReplaceChild("hub",
                CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, 14.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("fork_left",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 7.0F, -0.7F, 1.2F, 10.0F, 1.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("fork_right",
                CubeListBuilder.create().texOffs(32, 0).addBox(1.8F, 7.0F, -0.7F, 1.2F, 10.0F, 1.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("seat_post",
                CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("seat",
                CubeListBuilder.create().texOffs(48, 0).addBox(-4.0F, 1.0F, -2.0F, 8.0F, 2.0F, 4.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }

    public void animatePedals(UnicycleEntity entity, float partialTick) {
        float angle = entity.getWheelAngle(partialTick);
        wheel.zRot = angle;
        spokes.zRot = angle;
        crank.zRot = angle;
        leftPedal.zRot = -angle;
        rightPedal.zRot = -angle;
    }

    @Override
    public void setupAnim(UnicycleEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public ModelPart root() {
        return root;
    }
}
