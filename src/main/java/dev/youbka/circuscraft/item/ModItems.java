package dev.youbka.circuscraft.item;

import dev.youbka.circuscraft.CircusCraft;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public final class ModItems {
    public static final Item CLOWN_NOSE = register("clown_nose", ClownNoseItem::new, new Item.Properties());
    public static final Item TOP_HAT = register("top_hat", properties ->
            new Item(properties.equippable(net.minecraft.world.entity.EquipmentSlot.HEAD)), new Item.Properties());
    public static final Item UNICYCLE = register("unicycle", Item::new, new Item.Properties());
    public static final Item JUGGLING_BALLS = register("juggling_balls", Item::new,
            new Item.Properties().stacksTo(16));

    private ModItems() {}

    private static ResourceKey<Item> key(String name) {
        return ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(CircusCraft.MOD_ID, name));
    }

    private static Item register(String name, Function<Item.Properties, Item> factory,
                                 Item.Properties properties) {
        ResourceKey<Item> itemKey = key(name);
        Item item = factory.apply(properties.setId(itemKey));
        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(CLOWN_NOSE);
            entries.accept(TOP_HAT);
            entries.accept(UNICYCLE);
            entries.accept(JUGGLING_BALLS);
        });
    }
}
