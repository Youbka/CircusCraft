package dev.youbka.circuscraft.item;

import dev.youbka.circuscraft.CircusCraft;
import dev.youbka.circuscraft.ModSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public final class ModItems {
    private static final Holder<ArmorMaterial> CIRCUS_COSMETIC_MATERIAL = Holder.direct(
            new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, 0,
                            ArmorItem.Type.CHESTPLATE, 0,
                            ArmorItem.Type.LEGGINGS, 0,
                            ArmorItem.Type.BOOTS, 0
                    ),
                    0,
                    Holder.direct(ModSounds.CLOWN_NOSE_EQUIP),
                    () -> Ingredient.of(Items.LEATHER),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(CircusCraft.MOD_ID, "clown_nose")
                    )),
                    0.0F,
                    0.0F
            )
    );

    public static final Item CLOWN_NOSE = register("clown_nose",
            new ClownNoseItem(CIRCUS_COSMETIC_MATERIAL, new Item.Properties().stacksTo(1)));
    public static final Item TOP_HAT = register("top_hat",
            new TopHatItem(new Item.Properties().stacksTo(1)));
    public static final Item UNICYCLE = register("unicycle",
            new UnicycleItem(new Item.Properties().stacksTo(1)));
    public static final Item JUGGLING_BALLS = register("juggling_balls",
            new Item(new Item.Properties().stacksTo(16)));

    private ModItems() {}

    private static Item register(String name, Item item) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CircusCraft.MOD_ID, name);
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    public static void initialize() {
        // Items are registered by their static fields. The custom creative tab lists them.
    }
}
