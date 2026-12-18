package dev.youbka.circuscraft;

import dev.youbka.circuscraft.entity.ModEntities;
import dev.youbka.circuscraft.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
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
    private static final Map<UUID, Boolean> NOSE_EQUIPPED = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        ModEntities.initialize();
        ModSounds.initialize();
        ModItems.initialize();
        ModItemGroups.initialize();
        JugglingState.initialize();

        // 1.21.1 has no equipment-change event matching the newer API.
        // Track the head slot on the server and play the agreed sounds on transitions.
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                boolean equipped = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CLOWN_NOSE);
                Boolean previous = NOSE_EQUIPPED.put(player.getUUID(), equipped);

                // Treat a missing entry as "not equipped". This also handles joining
                // a world while already wearing the nose, instead of silently skipping it.
                boolean wasEquipped = previous != null && previous;
                if (wasEquipped != equipped) {
                    var sound = equipped ? ModSounds.CLOWN_NOSE_EQUIP : ModSounds.CLOWN_NOSE_REMOVE;
                    float volume = equipped ? 0.9F : 0.85F;

                    // Send the sound to nearby players and explicitly to the wearer.
                    // The latter avoids the wearer being excluded by a sound broadcast.
                    world.playSound(player, player.blockPosition(), sound,
                            SoundSource.PLAYERS, volume, 1.0F);
                    player.playNotifySound(sound, SoundSource.PLAYERS, volume, 1.0F);
                }
            }
        });

        LOGGER.info("CircusCraft for Minecraft 1.21.1 initialized.");
    }
}
