package dev.youbka.circuscraft.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class TopHatItem extends ArmorItem {
    private static final int TRICK_COOLDOWN_TICKS = 20 * 30;

    public TopHatItem(Holder<ArmorMaterial> material, Item.Properties properties) {
        super(material, ArmorItem.Type.HELMET, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.fail(stack);
        }

        BlockPos spawnPos = player.blockPosition().relative(player.getDirection());
        boolean safeSpace = level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getFluidState(spawnPos).isEmpty()
                && level.getBlockState(spawnPos.below()).isSolid();

        if (!safeSpace || EntityType.RABBIT.spawn(serverLevel, spawnPos, MobSpawnType.EVENT) == null) {
            return InteractionResultHolder.fail(stack);
        }

        player.getCooldowns().addCooldown(this, TRICK_COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}
