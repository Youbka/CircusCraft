package dev.youbka.circuscraft.item;

import dev.youbka.circuscraft.entity.ModEntities;
import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class UnicycleItem extends Item {
    public UnicycleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        UnicycleEntity unicycle = ModEntities.UNICYCLE.create(level);
        if (unicycle == null) {
            return InteractionResult.FAIL;
        }

        var clickedPos = context.getClickedPos();
        double x = clickedPos.getX() + 0.5D;
        double y = clickedPos.getY() + 1.0D;
        double z = clickedPos.getZ() + 0.5D;
        float yaw = player != null ? player.getYRot() : 0.0F;
        unicycle.moveTo(x, y, z, yaw, 0.0F);

        if (!level.noCollision(unicycle) || !level.addFreshEntity(unicycle)) {
            return InteractionResult.FAIL;
        }

        unicycle.playSound(net.minecraft.sounds.SoundEvents.METAL_PLACE, 0.55F, 1.15F);
        // Placement only: mounting is handled by right-clicking the placed entity.
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}