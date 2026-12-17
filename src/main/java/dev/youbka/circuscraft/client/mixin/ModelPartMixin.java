package dev.youbka.circuscraft.client.mixin;

import dev.youbka.circuscraft.client.PedalParts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ModelPart.class)
public abstract class ModelPartMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), cancellable = true)
    private void circuscraft$render(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color, CallbackInfo ci) {
        ModelPart original = (ModelPart) (Object) this;
        ModelPart replacement = PedalParts.get(original);
        if (replacement == null) return;
        if (original.visible && !original.skipDraw) replacement.render(pose, buffer, light, overlay, color);
        ci.cancel();
    }
}
