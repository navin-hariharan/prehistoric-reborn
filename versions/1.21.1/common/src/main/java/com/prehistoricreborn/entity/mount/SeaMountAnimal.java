package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.marine.MarineAnimal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The shared base of the sea mounts (the Plesiosaurus, the Ichthyosaurus): a swimmer (MarineAnimal) wired to its
 * {@link SeaTaming} - every vanilla riding / pet hook handed over in one line, the three synced values, saving, Jade.
 * A species gives its {@link #seaSettings()} and its own behaviour; see {@link SeaMount} for what the taming and the
 * riding do.
 */
public abstract class SeaMountAnimal extends MarineAnimal implements SeaMount, OwnableEntity, PlayerRideableJumping {
    private static final EntityDataAccessor<Optional<UUID>> DATA_SEA_OWNER = SynchedEntityData.defineId(SeaMountAnimal.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Byte> DATA_SEA_FLAGS = SynchedEntityData.defineId(SeaMountAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_SEA_STAMINA = SynchedEntityData.defineId(SeaMountAnimal.class, EntityDataSerializers.FLOAT);

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    @Nullable
    private SeaTaming taming;
    private float stamina = 1.0F;

    protected SeaMountAnimal(EntityType<? extends SeaMountAnimal> type, Level level) {
        super(type, level);
    }

    /** Its taming and riding settings (food, config switches, trust, seat, how it swims under a rider). */
    protected abstract SeaTaming.Settings seaSettings();

    @Override
    public SeaTaming seaTaming() {
        if (this.taming == null) this.taming = new SeaTaming(this, DATA_SEA_OWNER, DATA_SEA_FLAGS, this.seaSettings());
        return this.taming;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        SeaTaming.define(builder, DATA_SEA_OWNER, DATA_SEA_FLAGS);
        builder.define(DATA_SEA_STAMINA, 1.0F);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        SeaMountGoals.addTo(this, this.goalSelector, this.targetSelector);
    }

    // =========================================================================== stamina (synced in 1 % steps)

    @Override
    public float getRideStamina() {
        return this.level().isClientSide() ? this.entityData.get(DATA_SEA_STAMINA) : this.stamina;
    }

    @Override
    public void setRideStamina(float stamina) {
        this.stamina = Mth.clamp(stamina, 0.0F, 1.0F);
        float synced = this.entityData.get(DATA_SEA_STAMINA);
        if (Math.abs(this.stamina - synced) >= 0.01F || this.stamina != synced && (this.stamina == 0.0F || this.stamina == 1.0F)) {
            this.entityData.set(DATA_SEA_STAMINA, this.stamina);
        }
    }

    // =========================================================================== owner

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.seaTaming().ownerUUID();
    }

    public boolean isTame() {
        return this.seaTaming().isTame();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return this.seaTaming().spares(entity) || super.isAlliedTo(entity);
    }

    /** A tamed one never turns on its owner or their animals. */
    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.seaTaming().spares(target)) return false;
        return super.canAttack(target);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && super.removeWhenFarAway(distance);
    }

    // =========================================================================== interaction

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult r = this.seaTaming().interact(player, hand);
        return r != null ? r : super.mobInteract(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (!this.seaTaming().handleEntityEvent(id)) super.handleEntityEvent(id);
    }

    // =========================================================================== riding

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.seaTaming().controller();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.seaTaming().positionRider(passenger, callback);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.seaTaming().dismountSpot(passenger);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.seaTaming().steerRotation(player);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return Vec3.ZERO;                                                  // (SeaTaming#travel reads the rider's keys)
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.seaTaming().settings().ride().cruise();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.seaTaming().travel()) return;                            // its rider swims it
        super.travel(input);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        this.seaTaming().onPlayerJump(jumpPower);
    }

    @Override
    public boolean canJump() {
        return this.seaTaming().canJump();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        this.seaTaming().handleStartJump(jumpPower);
    }

    @Override
    public void handleStopJump() {
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.seaTaming().tick();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.seaTaming().serverTick();
    }

    @Override
    public void die(DamageSource source) {
        this.seaTaming().dropSaddle();
        super.die(source);
    }

    // =========================================================================== saving & Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.seaTaming().save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.seaTaming().load(tag);
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        this.seaTaming().jadeServerData(data);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        SeaTaming.jadeLines(data, lines);
    }
}
