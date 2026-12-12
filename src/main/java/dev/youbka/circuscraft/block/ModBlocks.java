package dev.youbka.circuscraft.block;

import dev.youbka.circuscraft.CircusCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block TOP_HAT_BLOCK = registerTopHatBlock();

    private ModBlocks() {}

    private static Block registerTopHatBlock() {
        Identifier id = Identifier.fromNamespaceAndPath(CircusCraft.MOD_ID, "top_hat_block");
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = new TopHatBlock(BlockBehaviour.Properties.of().strength(0.5F).noOcclusion().setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return block;
    }

    public static void initialize() {
        // The top hat block item is listed in the Circus Craft creative tab.
    }
}
