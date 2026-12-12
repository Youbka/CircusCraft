package dev.youbka.circuscraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Placeable magician's hat. Using it creates one rabbit, with a separate
 * cooldown for each placed hat.
 */
public final class TopHatBlock extends Block {
    private static final long TRICK_COOLDOWN_TICKS = 20L * 30L;
    private static final Map<BlockPos, Long> NEXT_USE_BY_POSITION = new HashMap<>();

    public TopHatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        long now = level.getGameTime();
        Long nextUse = NEXT_USE_BY_POSITION.get(pos);
        if (nextUse != null && now < nextUse) {
            return InteractionResult.FAIL;
        }

        Direction direction = player.getDirection();
        BlockPos spawnPos = pos.relative(direction).above();
        boolean safeSpace = level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getFluidState(spawnPos).isEmpty()
                && level.getBlockState(spawnPos.below()).isSolid();

        if (!safeSpace) {
            return InteractionResult.FAIL;
        }

        if (EntityType.RABBIT.spawn(serverLevel, spawnPos, EntitySpawnReason.SPAWN_ITEM_USE) == null) {
            return InteractionResult.FAIL;
        }

        NEXT_USE_BY_POSITION.put(pos.immutable(), now + TRICK_COOLDOWN_TICKS);
        level.playSound(null, pos, SoundEvents.RABBIT_AMBIENT.value(), SoundSource.BLOCKS, 0.8F, 1.1F);
        if (NEXT_USE_BY_POSITION.size() > 256) {
            Iterator<Map.Entry<BlockPos, Long>> iterator = NEXT_USE_BY_POSITION.entrySet().iterator();
            while (iterator.hasNext()) {
                if (iterator.next().getValue() <= now) {
                    iterator.remove();
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
