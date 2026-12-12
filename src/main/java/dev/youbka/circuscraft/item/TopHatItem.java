package dev.youbka.circuscraft.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Wearable magician's hat. Sneak-use performs a simple rabbit trick.
 */
public final class TopHatItem extends Item {
    private static final int TRICK_COOLDOWN_TICKS = 20 * 30;

    public TopHatItem(Properties properties) {
        super(properties.equippable(EquipmentSlot.HEAD));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }

        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockPos spawnPos = player.blockPosition().relative(player.getDirection());
        boolean safeSpace = level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getFluidState(spawnPos).isEmpty();

        if (!safeSpace || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        // EntityType.spawn performs the normal entity initialization and spawn checks.
        EntityType.RABBIT.spawn(serverLevel, spawnPos, EntitySpawnReason.SPAWN_ITEM_USE);
        player.getCooldowns().addCooldown(stack, TRICK_COOLDOWN_TICKS);
        return InteractionResult.SUCCESS;
    }
}
