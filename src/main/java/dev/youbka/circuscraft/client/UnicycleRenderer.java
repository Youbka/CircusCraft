package dev.youbka.circuscraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class UnicycleRenderer extends EntityRenderer<UnicycleEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "circuscraft", "textures/entity/unicycle.png");
    private final UnicycleModel model;

    public UnicycleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new UnicycleModel(context.bakeLayer(UnicycleModel.LAYER));
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(UnicycleEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getLean(partialTick)));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getHitWobble(partialTick)));
        poseStack.translate(0.0D, 1.5D, 0.0D);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        VertexConsumer vertices = buffer.getBuffer(model.renderType(TEXTURE));
        model.setWheelAngle(entity.getWheelAngle(partialTick));
        model.root().render(poseStack, vertices, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(UnicycleEntity entity) {
        return TEXTURE;
    }
}
