package dev.youbka.circuscraft.client.mixin;
import dev.youbka.circuscraft.client.JugglingHud;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method="onPress(JIII)V",at=@At("HEAD"),cancellable=true)
    private void circuscraft$catch(long window,int button,int action,int mods,CallbackInfo ci){
        if(window==Minecraft.getInstance().getWindow().getWindow() && JugglingHud.mouse(button,action)){
            Minecraft.getInstance().options.keyAttack.setDown(false);
            Minecraft.getInstance().options.keyUse.setDown(false);
            ci.cancel();
        }
    }
}
