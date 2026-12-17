package dev.youbka.circuscraft.entity;

import dev.youbka.circuscraft.CircusCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<UnicycleEntity> UNICYCLE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(CircusCraft.MOD_ID, "unicycle"),
            EntityType.Builder.of(UnicycleEntity::new, MobCategory.MISC)
                    .sized(0.8F, 1.25F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("unicycle")
    );

    private ModEntities() {}

    public static void initialize() {
        // Static registration.
    }
}
