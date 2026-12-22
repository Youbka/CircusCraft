package dev.youbka.circuscraft.client.mixin;

import dev.youbka.circuscraft.client.JugglingHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class JugglingExperienceMixin {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void circuscraft$hideCrosshair(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if(JugglingHud.showing()) ci.cancel();
    }

    @Inject(method="renderExperienceBar",at=@At("HEAD"),cancellable=true)
    private void circuscraft$hideExperienceBar(GuiGraphics graphics, int x, CallbackInfo ci) {
        if(JugglingHud.showing()) ci.cancel();
    }

    @Inject(method="renderExperienceLevel",at=@At("HEAD"),cancellable=true)
    private void circuscraft$hideExperienceLevel(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if(JugglingHud.showing()) ci.cancel();
    }
}
