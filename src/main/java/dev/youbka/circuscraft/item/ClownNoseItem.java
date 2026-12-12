package dev.youbka.circuscraft.item;

import dev.youbka.circuscraft.CircusCraft;
import dev.youbka.circuscraft.ModSounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;

public final class ClownNoseItem extends Item {
    private static final int SOUND_COOLDOWN_TICKS = 20;
    private static final ResourceKey<EquipmentAsset> NOSE_EQUIPMENT =
            ResourceKey.create(EquipmentAssets.ROOT_ID,
                    Identifier.fromNamespaceAndPath(CircusCraft.MOD_ID, "clown_nose"));

    public ClownNoseItem(Properties properties) {
        // The equipment asset draws the four-pixel nose on the front of the head.
        // Equip and remove sounds are played by the equipment-change listener.
        super(properties.component(
                DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD)
                        .setAsset(NOSE_EQUIPMENT)
                        .build()
        ));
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
        if (!level.isClientSide()) {
            level.playSound(null, player.blockPosition(),
                    ModSounds.CLOWN_NOSE_EQUIP,
                    net.minecraft.sounds.SoundSource.PLAYERS,
                    0.9F, 1.0F);
            player.getCooldowns().addCooldown(stack, SOUND_COOLDOWN_TICKS);
        }
        return InteractionResult.SUCCESS;
    }
}
