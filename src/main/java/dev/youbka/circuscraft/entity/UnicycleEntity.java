package dev.youbka.circuscraft.entity;

import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class UnicycleEntity extends Entity {
    public UnicycleEntity(EntityType<? extends UnicycleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();

        // An unoccupied unicycle behaves like a small physics object.
        // Gravity is applied even while onGround() is true so removing its
        // support immediately makes it fall on the next tick.
        if (!this.isNoGravity() && !this.isVehicle()) {
            Vec3 velocity = this.getDeltaMovement().add(0.0D, -0.08D, 0.0D);
            this.move(MoverType.SELF, velocity);

            if (this.onGround() && velocity.y < 0.0D) {
                velocity = new Vec3(velocity.x, 0.0D, velocity.z);
            }
            this.setDeltaMovement(velocity.multiply(0.98D, 0.98D, 0.98D));
        }
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, serverEntity);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0.0D, 0.95D, 0.0D);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && this.getPassengers().isEmpty()) {
            if (!this.level().isClientSide) {
                ItemStack unicycle = new ItemStack(ModItems.UNICYCLE);
                if (!player.getInventory().add(unicycle)) {
                    this.spawnAtLocation(unicycle);
                }
                this.discard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (this.getPassengers().isEmpty() && !player.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (this.level().isClientSide || this.isRemoved() || this.isInvulnerableTo(damageSource)) {
            return false;
        }

        // Breaking the unicycle drops exactly one reusable unicycle item.
        this.spawnAtLocation(new ItemStack(ModItems.UNICYCLE));
        this.discard();
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.UNICYCLE);
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}