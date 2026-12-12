package dev.youbka.circuscraft.mixin;

import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    private static final double CLOWN_NOSE_RANGE_SQUARED = 64.0D;

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void circuscraft$replaceMumbleWithLaugh(CallbackInfoReturnable<SoundEvent> cir) {
        Villager villager = (Villager) (Object) this;

        boolean clownNoseNearby = villager.level().players().stream().anyMatch(player ->
                player.distanceToSqr(villager) <= CLOWN_NOSE_RANGE_SQUARED
                        && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CLOWN_NOSE));

        if (clownNoseNearby) {
            cir.setReturnValue(SoundEvents.VILLAGER_CELEBRATE);
        }
    }
}
