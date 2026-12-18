package dev.youbka.circuscraft.mixin;
import dev.youbka.circuscraft.JugglingState;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Player.class)
public abstract class PlayerJugglingMixin implements JugglingState.Access {
    @Unique private static final EntityDataAccessor<Integer> circuscraft$SPEED=SynchedEntityData.defineId(Player.class,EntityDataSerializers.INT);
    @Inject(method="defineSynchedData",at=@At("TAIL"))
    private void circuscraft$define(SynchedEntityData.Builder builder,CallbackInfo ci){builder.define(circuscraft$SPEED,0);}
    public int circuscraft$getSpeed(){return ((Player)(Object)this).getEntityData().get(circuscraft$SPEED);}
    public void circuscraft$setSpeed(int speed){((Player)(Object)this).getEntityData().set(circuscraft$SPEED,speed);}
}
