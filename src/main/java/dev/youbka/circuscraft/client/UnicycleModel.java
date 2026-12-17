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
    private final ModelPart wheel;
    private final ModelPart spokes;
    private final ModelPart rightCrank, leftCrank;

    public UnicycleModel(ModelPart root) {
        this.root = root;
        ModelPart seatBase = root.getChild("seat").getChild("base");
        seatBase.xScale = 1.5F;
        seatBase.zScale = 3.5F;
        for (String edge : new String[] {"front", "rear"}) {
            ModelPart rim = root.getChild("seat").getChild(edge);
            rim.xScale = 1.5F;
            rim.yScale = 0.5F;
            rim.zScale = 0.75F;
        }
        this.wheel = root.getChild("wheel");
        this.spokes = root.getChild("spokes");
        this.rightCrank = root.getChild("right_crank");
        this.leftCrank = root.getChild("left_crank");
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
                    CubeListBuilder.create().texOffs(16, 0).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, angle, 0.0F, 0.0F));
        }

        root.addOrReplaceChild("hub",
                CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, 14.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("fork_left",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 7.0F, -0.7F, 1.2F, 10.0F, 1.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("fork_right",
                CubeListBuilder.create().texOffs(32, 0).addBox(1.8F, 7.0F, -0.7F, 1.2F, 10.0F, 1.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("fork_bridge",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 6.5F, -0.7F, 6.0F, 1.0F, 1.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("seat_post",
                CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO);
        PartDefinition seat = root.addOrReplaceChild("seat", CubeListBuilder.create(), PartPose.ZERO);
        seat.addOrReplaceChild("base", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-2.0F, 0, -1.0F, 4.0F, 1.0F, 2.0F), PartPose.offset(0, 5, 0));
        seat.addOrReplaceChild("rear", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-2.0F, 0, -1.0F, 4.0F, 1.0F, 2.0F), PartPose.offset(0, 4.5F, 2.75F));
        seat.addOrReplaceChild("front", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-2.0F, 0, -1.0F, 4.0F, 1.0F, 2.0F), PartPose.offset(0, 4.5F, -2.75F));

        addCrank(root, "right_crank", -1);
        addCrank(root, "left_crank", 1);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addCrank(PartDefinition root, String name, int side) {
        PartDefinition crank = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-0.5F, -0.5F, -0.5F, 1, 3, 1),
                PartPose.offset(side * 3.5F, 16, 0));
        crank.addOrReplaceChild("pedal",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(side < 0 ? -2.5F : -0.5F, -0.5F, -1.5F, 3, 1, 3),
                PartPose.offset(0, 3, 0));
    }

    public void setWheelAngle(float angle) {
        // Both parts share the axle at (0, 16, 0), in the YZ plane.
        wheel.xRot = -angle;
        spokes.xRot = -angle;
        rightCrank.xRot = -angle;
        leftCrank.xRot = -angle + (float)Math.PI;
        rightCrank.getChild("pedal").xRot = -rightCrank.xRot;
        leftCrank.getChild("pedal").xRot = -leftCrank.xRot;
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
