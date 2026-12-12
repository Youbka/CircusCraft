package dev.youbka.circuscraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;

public final class ModSounds {
    public static final SoundEvent CLOWN_NOSE_EQUIP = register("clown_nose.equip");
    public static final SoundEvent CLOWN_NOSE_REMOVE = register("clown_nose.remove");
    public static final SoundEvent VILLAGER_GIGGLE = register("villager.giggle");

    private ModSounds() {}

    private static SoundEvent register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(CircusCraft.MOD_ID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id,
                SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        // Static fields register the sound events when this class is loaded.
    }
}
