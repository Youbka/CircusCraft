package dev.youbka.circuscraft.client.mixin;
import dev.youbka.circuscraft.client.JugglingHud;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method="keyPress(JIIII)V", at=@At("HEAD"), cancellable=true)
    private void circuscraft$juggling(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (JugglingHud.key(key, action)) ci.cancel();
    }
}
