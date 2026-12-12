package dev.youbka.circuscraft;

import dev.youbka.circuscraft.block.ModBlocks;
import dev.youbka.circuscraft.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CircusCraft implements ModInitializer {
    public static final String MOD_ID = "circuscraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();

        // Play a soft exhale when the clown nose leaves the head slot.
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, previous, current) -> {
            if (slot == EquipmentSlot.HEAD && previous.is(ModItems.CLOWN_NOSE)
                    && !current.is(ModItems.CLOWN_NOSE)) {
                entity.level().playSound(null, entity.blockPosition(),
                        SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 0.55F, 0.8F);
            }
        });

        LOGGER.info("Circus Craft initialized. The show is getting ready!");
    }
}
