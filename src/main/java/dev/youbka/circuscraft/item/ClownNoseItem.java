package dev.youbka.circuscraft.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Cosmetic clown nose. It can be equipped in the head slot and played as
 * a short comedy sound while the player is sneaking.
 */
public final class ClownNoseItem extends Item {
    private static final int SOUND_COOLDOWN_TICKS = 20;

    public ClownNoseItem(Properties properties) {
        super(properties.equippable(EquipmentSlot.HEAD));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Sneak-use is reserved for the sound; normal use equips the nose.
        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }

        if (!level.isClientSide()) {
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }

            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.NOTE_BLOCK_BELL,
                    SoundSource.PLAYERS,
                    0.9F,
                    0.65F + level.getRandom().nextFloat() * 0.25F
            );
            player.getCooldowns().addCooldown(this, SOUND_COOLDOWN_TICKS);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
