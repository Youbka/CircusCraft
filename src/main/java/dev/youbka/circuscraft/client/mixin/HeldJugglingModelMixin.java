package dev.youbka.circuscraft.client.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class HeldJugglingModelMixin {
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void circuscraft$heldModel(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose, MultiBufferSource buffers, int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (!stack.is(ModItems.JUGGLING_BALLS)) return;
        if (context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && context != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
            && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND && context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        BakedModel held = Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("circuscraft","item/juggling_balls_held")));
        if (held == model || held == Minecraft.getInstance().getModelManager().getMissingModel()) return;
        ci.cancel();
        ((ItemRenderer)(Object)this).render(stack,context,leftHand,pose,buffers,light,overlay,held);
    }
}
