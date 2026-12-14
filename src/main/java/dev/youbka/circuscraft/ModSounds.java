package dev.youbka.circuscraft;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final SoundEvent CLOWN_NOSE_EQUIP = register("clown_nose.equip");
    public static final SoundEvent CLOWN_NOSE_REMOVE = register("clown_nose.remove");

    private ModSounds() {}

    private static SoundEvent register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CircusCraft.MOD_ID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id,
                SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        // Static fields register the sound events when this class is loaded.
    }
}
