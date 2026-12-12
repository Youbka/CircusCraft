package dev.youbka.circuscraft;

import dev.youbka.circuscraft.block.ModBlocks;
import dev.youbka.circuscraft.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CircusCraft implements ModInitializer {
    public static final String MOD_ID = "circuscraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Map<UUID, Long> LAST_NOSE_SQUEAK = new ConcurrentHashMap<>();
    private static final long NOSE_SQUEAK_COOLDOWN_TICKS = 20L;

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();

        // Handle Shift + right-click while the nose is equipped, even with empty hands.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!player.isShiftKeyDown()
                    || !player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CLOWN_NOSE)) {
                return InteractionResult.PASS;
            }

            if (world.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            long now = world.getGameTime();
            long previous = LAST_NOSE_SQUEAK.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2);
            if (now - previous < NOSE_SQUEAK_COOLDOWN_TICKS) {
                return InteractionResult.FAIL;
            }

            LAST_NOSE_SQUEAK.put(player.getUUID(), now);
            world.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(),
                    SoundSource.PLAYERS, 0.9F, 1.0F);
            return InteractionResult.SUCCESS;
        });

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
