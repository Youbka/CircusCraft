package dev.youbka.circuscraft.item;

import dev.youbka.circuscraft.entity.ModEntities;
import dev.youbka.circuscraft.entity.UnicycleEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class UnicycleItem extends Item {
    public UnicycleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        UnicycleEntity unicycle = ModEntities.UNICYCLE.create(level);
        if (unicycle == null) {
            return InteractionResultHolder.fail(stack);
        }

        double radians = Math.toRadians(player.getYRot());
        double x = player.getX() - Math.sin(radians) * 0.9D;
        double z = player.getZ() + Math.cos(radians) * 0.9D;
        unicycle.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);

        if (!level.noCollision(unicycle) || !level.addFreshEntity(unicycle)) {
            return InteractionResultHolder.fail(stack);
        }

        // Placement only: mounting is handled by right-clicking the placed entity.
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}