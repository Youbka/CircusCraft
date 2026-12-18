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
import net.minecraft.util.Mth;

public final class UnicycleEntity extends Entity {
    private static final double MAX_FORWARD_SPEED = 0.34D;
    private static final double MIN_FORWARD_SPEED = 0.12D;
    private static final double ACCELERATION = 0.018D;
    private double driveSpeed;
    private double soundDistance;
    private boolean hadRider;
    private float accumulatedDamage;
    private float lean, previousLean;
    private Entity animatedPassenger;
    private int mountTicks = 8;
    private Vec3 mountOffset = Vec3.ZERO;
    private int wobbleTicks, wobbleDirection = 1;
    private float wheelAngle, previousWheelAngle;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;
    private float lerpYaw, lerpPitch;

    public UnicycleEntity(EntityType<? extends UnicycleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        // Vanilla riding input is sent to the server by the mounted player.
        // Keep movement server-authoritative; remote clients receive entity updates.
        if (this.level().isClientSide) {
            Entity passenger = getFirstPassenger();
            if (passenger != animatedPassenger) {
                animatedPassenger = passenger;
                mountTicks = passenger == null ? 8 : 0;
                if (passenger != null) {
                    // Start near the previous rendered position, bounded to avoid
                    // animating long network corrections or teleports.
                    Vec3 offset = new Vec3(passenger.xOld - passenger.getX(),
                            passenger.yOld - passenger.getY(), passenger.zOld - passenger.getZ());
                    mountOffset = offset.lengthSqr() <= 9.0D ? offset : Vec3.ZERO;
                }
            } else if (mountTicks < 8) mountTicks++;
            this.previousWheelAngle = this.wheelAngle;
            previousLean = lean;
            float oldYaw = getYRot();
            if (wobbleTicks > 0) wobbleTicks--;
            double oldX = this.getX(), oldZ = this.getZ();
            if (this.lerpSteps > 0) {
                double fraction = 1.0D / this.lerpSteps;
                this.setPos(Mth.lerp(fraction, this.getX(), this.lerpX),
                        Mth.lerp(fraction, this.getY(), this.lerpY),
                        Mth.lerp(fraction, this.getZ(), this.lerpZ));
                this.setYRot(this.getYRot() + Mth.wrapDegrees(this.lerpYaw - this.getYRot()) * (float) fraction);
                this.setXRot(Mth.lerp((float) fraction, this.getXRot(), this.lerpPitch));
                this.lerpSteps--;
            }
            double distance = Math.hypot(this.getX() - oldX, this.getZ() - oldZ);
            float targetLean = isVehicle() && distance > 0.015D
                    ? Mth.clamp(-Mth.wrapDegrees(getYRot() - oldYaw) * 1.8F, -10F, 10F) : 0F;
            lean = Mth.lerp(0.3F, lean, targetLean);
            this.wheelAngle += (float) (distance / 0.5D);
            if (this.wheelAngle >= Mth.TWO_PI) {
                this.wheelAngle -= Mth.TWO_PI;
                this.previousWheelAngle -= Mth.TWO_PI;
            }
            return;
        }

        if (accumulatedDamage > 0.0F) accumulatedDamage = Math.max(0.0F, accumulatedDamage - 1.0F);
        boolean submerged = this.isInWater();
        Vec3 velocity = this.getDeltaMovement();
        if (this.getFirstPassenger() instanceof Player rider) {
            hadRider = true;
            // Automatic forward drive with optional pedaling boost.
            float strafe = Mth.clamp(rider.xxa, -1.0F, 1.0F) * 0.5F;
            this.setYRot(rider.getYRot());
            if (this.onGround()) {
                double target = Mth.lerp(Mth.clamp(rider.zza, 0.0F, 1.0F), MIN_FORWARD_SPEED, MAX_FORWARD_SPEED);
                driveSpeed += Mth.clamp(target - driveSpeed, -ACCELERATION, ACCELERATION);
                Vec3 direction = new Vec3(strafe, 0.0D, 1.0D).normalize()
                        .yRot(-this.getYRot() * Mth.DEG_TO_RAD);
                velocity = new Vec3(direction.x * driveSpeed, velocity.y,
                        direction.z * driveSpeed);
            }
        } else {
            driveSpeed = 0.0D;
            if (hadRider) {
                velocity = new Vec3(0.0D, velocity.y, 0.0D);
                hadRider = false;
            }
            // Retain external pushes, with friction on the ground.
            double friction = this.onGround() ? 0.65D : 0.91D;
            velocity = velocity.multiply(friction, 1.0D, friction);
            if (velocity.horizontalDistanceSqr() < 0.000001D)
                velocity = new Vec3(0.0D, velocity.y, 0.0D);
        }

        if (!this.isNoGravity()) {
            velocity = velocity.add(0.0D, -0.08D, 0.0D);
        }
        if (submerged) {
            // Dense metal vehicle: water slows motion but provides no buoyancy.
            velocity = velocity.multiply(0.35D, 0.65D, 0.35D);
            if (!this.isNoGravity()) {
                velocity = new Vec3(velocity.x, Math.min(velocity.y, -0.035D), velocity.z);
            }
        }
        double soundX = getX(), soundZ = getZ();
        this.move(MoverType.SELF, velocity);
        double traveled = Math.hypot(getX() - soundX, getZ() - soundZ);
        if (!submerged && onGround() && traveled > 0.015D) {
            soundDistance += traveled;
            if (soundDistance >= 1.65D) {
                soundDistance %= 1.65D;
                playSound(net.minecraft.sounds.SoundEvents.CHAIN_STEP, 0.075F,
                        0.78F + (float)Math.min(traveled, 0.34D) * 0.35F);
            }
        } else {
            soundDistance = 0;
        }
        if (this.horizontalCollision) {
            driveSpeed = 0.0D;
            velocity = new Vec3(0.0D, velocity.y, 0.0D);
        }
        if (this.verticalCollision) {
            velocity = new Vec3(velocity.x, 0.0D, velocity.z);
        }
        this.setDeltaMovement(velocity.multiply(1.0D, 0.98D, 1.0D));
        if (!this.isVehicle()) {
            for (Entity other : this.level().getEntities(this, this.getBoundingBox().inflate(0.15D, 0.0D, 0.15D),
                    e -> e.isPushable() && !e.isSpectator() && !this.isPassengerOfSameVehicle(e))) {
                this.push(other);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == 60) {
            wobbleTicks = 10;
            wobbleDirection = -wobbleDirection;
        } else {
            super.handleEntityEvent(event);
        }
    }

    public Vec3 getMountRenderOffset(float partialTick) {
        if (animatedPassenger == null || mountTicks >= 8) return Vec3.ZERO;
        float t = Mth.clamp((mountTicks + partialTick) / 8.0F, 0F, 1F);
        float ease = t * t * (3F - 2F * t);
        return mountOffset.scale(1F - ease).add(0, 0.18D * Mth.sin(t * Mth.PI), 0);
    }

    public float getLean(float partialTick) {
        return Mth.lerp(partialTick, previousLean, lean);
    }

    public float getHitWobble(float partialTick) {
        float remaining = Math.max(0F, wobbleTicks - partialTick);
        return Mth.sin(remaining * 0.85F) * remaining * 0.8F * wobbleDirection;
    }

    public float getWheelAngle(float partialTick) {
        return Mth.lerp(partialTick, this.previousWheelAngle, this.wheelAngle);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        // Large corrections (teleports) must not animate across the world.
        if (steps <= 0 || this.distanceToSqr(x, y, z) > 16.0D) {
            this.lerpSteps = 0;
            this.setPos(x, y, z);
            this.setRot(yaw, pitch);
            return;
        }
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        this.lerpPitch = pitch;
        this.lerpSteps = Math.max(2, steps);
    }

    @Override
    public float maxUpStep() {
        return 1.0F;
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
        return new Vec3(0.0D, 1.04D, 0.0D);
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
                playSound(net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE, 0.35F, 1.4F);
                this.discard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (this.getPassengers().isEmpty() && !player.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                this.setYRot(player.getYRot());
                this.driveSpeed = 0.0D;
                if (player.startRiding(this)) playSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.45F, 0.85F);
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

        boolean creative = damageSource.getEntity() instanceof Player player && player.getAbilities().instabuild;
        accumulatedDamage += amount * 10.0F;
        // Match vanilla boat damage threshold and recovery.
        if (creative || accumulatedDamage > 40.0F) {
            if (!creative && this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)) {
                this.spawnAtLocation(new ItemStack(ModItems.UNICYCLE));
            }
            playSound(net.minecraft.sounds.SoundEvents.CHAIN_BREAK, 0.65F, 0.9F);
            this.discard();
        } else {
            level().broadcastEntityEvent(this, (byte)60);
            playSound(net.minecraft.sounds.SoundEvents.METAL_HIT, 0.4F, 1.2F);
        }
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.UNICYCLE);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return !this.isPassengerOfSameVehicle(other)
                && (other.canBeCollidedWith() || other.isPushable());
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !this.isRemoved() && !this.isVehicle();
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}