package dev.youbka.circuscraft;

import dev.youbka.circuscraft.block.ModBlocks;
import dev.youbka.circuscraft.item.ModItems;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModItemGroups {
    public static final CreativeModeTab CIRCUS_CRAFT = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(CircusCraft.MOD_ID, "circus_craft"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.circuscraft"))
                    .icon(() -> new ItemStack(ModItems.CLOWN_NOSE))
                    .displayItems((context, entries) -> {
                        entries.accept(ModItems.CLOWN_NOSE);
                        entries.accept(ModItems.TOP_HAT);
                        entries.accept(ModBlocks.TOP_HAT_BLOCK);
                        entries.accept(ModItems.UNICYCLE);
                        entries.accept(ModItems.JUGGLING_BALLS);
                    })
                    .build()
    );

    private ModItemGroups() {}

    public static void initialize() {
        // Loading this class registers the creative tab.
    }
}
