package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * Taming and riding for the big pterosaurs that weren't built as mounts (the Quetzalcoatlus, the Tropeognathus, the
 * Moganopterus) - the Pteranodon's way, as one piece each of them holds:
 * <ul>
 *   <li><b>Taming</b>: hand-feed a wild adult its food, again and again - its trust in that player grows with each
 *       meal (smoke: not yet; hearts: tamed). A youngster is won over by a single meal. Not while it is after you.</li>
 *   <li><b>A tamed one</b>: its food heals it (or, at full health, the usual breeding / growing-up); right-click:
 *       sit / follow; it flies after its owner when they get far ahead ({@link FlierPetGoals}); it never goes for its
 *       owner or their animals, and defends them.</li>
 *   <li><b>Riding</b>: a saddle on an adult, then right-click to climb on (sneak + right-click: sit / follow).
 *       Shears take the saddle off. The flight controls, the stamina and the safe dismount are the Pteranodon's
 *       ({@link RiddenFlight}, {@link FlyingMountEvents}).</li>
 * </ul>
 * The host keeps two synced values (owner, saddle / sit flags - {@link #define}) and hands its vanilla hooks over.
 */
public final class FlierTaming {
    public static final byte SADDLED = 1, SITTING = 2;

    /**
     * @param food        what tames and heals it
     * @param taming      config: can it be tamed
     * @param riding      config: can it be ridden
     * @param trustMin    meals by hand it takes at least (to at most trustMax)
     * @param seatUp      the rider's seat above its feet, standing / in level flight (in the shared pterosaur rig's units:
     *                    blocks at the Indominus' scale - the Pteranodon's saddle is at 4.6 / 4.45)
     * @param seatForward the seat ahead of its centre (the same units; standing / flying use the same)
     */
    public record Settings(Predicate<ItemStack> food, BooleanSupplier taming, BooleanSupplier riding, int trustMin, int trustMax,
                           double seatUp, double seatUpFlying, double seatForward) {
    }

    private final IndominusRex host;
    private final FlyingMount flier;
    private final EntityDataAccessor<Optional<UUID>> ownerData;
    private final EntityDataAccessor<Byte> flagsData;
    private final Settings settings;
    private final RiddenFlight flight;
    @Nullable
    private UUID trustOf;
    private int trust;
    private final int trustNeeded;
    private boolean dismountOk;
    /** Defending its owner: it goes for this one for a while. */
    @Nullable
    private LivingEntity defendTarget;
    private int defendTicks;

    public <T extends IndominusRex & FlyingMount> FlierTaming(T host, EntityDataAccessor<Optional<UUID>> ownerData,
                                                              EntityDataAccessor<Byte> flagsData, Settings settings) {
        this.host = host;
        this.flier = host;
        this.ownerData = ownerData;
        this.flagsData = flagsData;
        this.settings = settings;
        this.flight = new RiddenFlight(host);
        this.trustNeeded = settings.trustMin() + host.getRandom().nextInt(Math.max(1, settings.trustMax() - settings.trustMin() + 1));
    }

    /** The host's defineSynchedData: the two synced values. */
    public static void define(SynchedEntityData.Builder builder, EntityDataAccessor<Optional<UUID>> ownerData, EntityDataAccessor<Byte> flagsData) {
        builder.define(ownerData, Optional.empty());
        builder.define(flagsData, (byte) 0);
    }

    public RiddenFlight flight() {
        return this.flight;
    }

    // =========================================================================== owner, saddle, sitting

    public boolean isTame() {
        return this.host.getEntityData().get(this.ownerData).isPresent();
    }

    @Nullable
    public UUID ownerUUID() {
        return this.host.getEntityData().get(this.ownerData).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.host.getEntityData().set(this.ownerData, Optional.ofNullable(uuid));
    }

    @Nullable
    public Player owner() {
        UUID id = this.ownerUUID();
        return id == null ? null : this.host.level().getPlayerByUUID(id);
    }

    public boolean isOwnedBy(@Nullable Entity e) {
        UUID owner = this.ownerUUID();
        return e != null && owner != null && owner.equals(e.getUUID());
    }

    private boolean flag(byte f) {
        return (this.host.getEntityData().get(this.flagsData) & f) != 0;
    }

    private void setFlag(byte f, boolean on) {
        byte b = this.host.getEntityData().get(this.flagsData);
        this.host.getEntityData().set(this.flagsData, (byte) (on ? b | f : b & ~f));
    }

    public boolean isSaddled() {
        return this.flag(SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.setFlag(SADDLED, saddled);
    }

    public boolean isSitting() {
        return this.flag(SITTING);
    }

    public void setSitting(boolean sitting) {
        this.setFlag(SITTING, sitting);
    }

    /** Its owner, or one of its owner's animals: never its quarry. */
    public boolean spares(@Nullable Entity e) {
        UUID owner = this.ownerUUID();
        if (owner == null || e == null) return false;
        return owner.equals(e.getUUID()) || e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID());
    }

    // =========================================================================== taming

    public void tame(Player player) {
        IndominusRex h = this.host;
        this.setOwnerUUID(player.getUUID());
        h.setPersistenceRequired();
        h.setTarget(null);
        h.getNavigation().stop();
        h.endRetreat();
        this.trust = 0;
        this.trustOf = null;
        if (h instanceof SnatchingFlier s && s.getCarried() != null) s.snatch().release("tamed");
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, h);
        h.level().broadcastEntityEvent(h, (byte) 7);
        h.playAction(IndominusAction.CHIRP, true);
        ModLog.info("{} TAMED by {}", ModLog.who(h), player.getName().getString());
    }

    /** A hatchling bonds with the player close by when it hatches (as the Pteranodon's does). */
    public void imprintOn(Player player) {
        if (!this.settings.taming().getAsBoolean() || this.isTame() || player.isSpectator()) return;
        this.tame(player);
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.flier.imprinted", this.host.getDisplayName()), true);
    }

    /**
     * Right-click with: food (wild: taming, by trust; tamed: healing), a saddle, shears; empty-handed on a saddled one:
     * climb on; otherwise sit / follow. Null: not for it (the host carries on with its own handling).
     */
    @Nullable
    public InteractionResult interact(Player player, InteractionHand hand) {
        IndominusRex h = this.host;
        ItemStack stack = player.getItemInHand(hand);
        boolean food = this.settings.food().test(stack);
        if (h.level().isClientSide()) {
            boolean mine = this.isOwnedBy(player);
            return food && !this.isTame() && this.settings.taming().getAsBoolean() || mine ? InteractionResult.CONSUME : null;
        }
        if (!this.isTame()) {
            if (food && this.settings.taming().getAsBoolean()) return this.feedWild(player, stack);
            return null;
        }
        if (!this.isOwnedBy(player)) return InteractionResult.PASS;
        if (food) {
            if (h.getHealth() < h.getMaxHealth()) {
                stack.consume(1, player);
                h.heal(Math.max(4.0F, h.getMaxHealth() * 0.08F));
                h.onAte();
                h.playAction(IndominusAction.SWALLOW);
                return InteractionResult.SUCCESS;
            }
            return null;                                                       // breeding / growing up, as for any animal
        }
        if (stack.is(Items.SADDLE) && !this.isSaddled() && !h.isBaby()) {
            stack.consume(1, player);
            this.setSaddled(true);
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 0.8F);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.SHEARS) && this.isSaddled() && !h.isVehicle()) {
            this.setSaddled(false);
            h.spawnAtLocation(new ItemStack(Items.SADDLE));
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (this.isSaddled() && !h.isBaby() && !player.isSecondaryUseActive() && this.settings.riding().getAsBoolean() && !h.isVehicle()) {
            if (this.flier.isFlying()) return InteractionResult.PASS;
            this.setSitting(false);
            h.setTarget(null);
            h.getNavigation().stop();
            player.setYRot(h.getYRot());
            player.setXRot(h.getXRot());
            player.startRiding(h);
            return InteractionResult.SUCCESS;
        }
        if (this.flier.isFlying()) return InteractionResult.PASS;
        boolean sit = !this.isSitting();
        this.setSitting(sit);
        h.getNavigation().stop();
        h.playAction(IndominusAction.CHIRP, true);
        player.displayClientMessage(Component.translatable(sit ? "message.prehistoricreborn.flier.sit" : "message.prehistoricreborn.flier.follow",
                h.getDisplayName()), true);
        return InteractionResult.SUCCESS;
    }

    /** A wild one fed by hand: a little more trust each time - enough, and it is theirs. */
    private InteractionResult feedWild(Player player, ItemStack stack) {
        IndominusRex h = this.host;
        if (h.getTarget() == player || h instanceof SnatchingFlier s && s.getCarried() != null || this.flier.isFlying()) {
            h.level().broadcastEntityEvent(h, (byte) 6);
            return InteractionResult.PASS;                                     // not while it's after you, or on the wing
        }
        stack.consume(1, player);
        h.playAction(IndominusAction.SWALLOW);
        h.onAte();
        if (this.trustOf == null || !this.trustOf.equals(player.getUUID())) {
            this.trustOf = player.getUUID();
            this.trust = 0;
        }
        this.trust++;
        if (h.isBaby() || this.trust >= this.trustNeeded) {
            if (!com.prehistoricreborn.platform.Services.PLATFORM.onAnimalTame(h, player)) {
                this.tame(player);
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.flier.tamed", h.getDisplayName()), true);
                return InteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.flier.trust", h.getDisplayName(),
                this.trust, this.trustNeeded), true);
        h.level().broadcastEntityEvent(h, (byte) 6);
        return InteractionResult.SUCCESS;
    }

    /** The host's handleEntityEvent: 6 = smoke (not yet), 7 = hearts (tamed). True if handled. */
    public boolean handleEntityEvent(byte id) {
        if (id != 6 && id != 7) return false;
        IndominusRex h = this.host;
        ParticleOptions p = id == 7 ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; i++) {
            h.level().addParticle(p, h.getRandomX(1.0D), h.getRandomY() + 0.5D, h.getRandomZ(1.0D),
                    h.getRandom().nextGaussian() * 0.02D, h.getRandom().nextGaussian() * 0.02D, h.getRandom().nextGaussian() * 0.02D);
        }
        return true;
    }

    // =========================================================================== defending its owner

    public void defend(LivingEntity target) {
        if (target == this.host || this.spares(target) || !target.isAlive()) return;
        this.defendTarget = target;
        this.defendTicks = 400;
        if (!this.isSitting() && !this.host.isVehicle()) this.host.setTarget(target);
    }

    // =========================================================================== riding

    /** The saddled owner steers it; nobody else (a carried victim least of all). */
    @Nullable
    public Player controller() {
        IndominusRex h = this.host;
        if (this.isSaddled() && this.isTame() && !h.isBaby() && this.settings.riding().getAsBoolean()
                && h.getFirstPassenger() instanceof Player p && this.isOwnedBy(p)) return p;
        return null;
    }

    /** Its rider (the owner on its back), as opposed to something it carries. */
    public boolean isRider(Entity passenger) {
        return passenger instanceof Player p && this.isTame() && this.isOwnedBy(p);
    }

    /** What it carries in its beak or feet (a passenger that isn't its rider). */
    @Nullable
    public LivingEntity carried() {
        Entity first = this.host.getFirstPassenger();
        return first instanceof LivingEntity le && !this.isRider(first) ? le : null;
    }

    /** The host's travel: true if it flew this tick for its rider. */
    public boolean travel() {
        Player rider = this.controller();
        if (rider != null && this.flight.flyingNow()) {
            this.flight.travel(rider);
            return true;
        }
        return false;
    }

    /** On the ground under a rider: walk, a little sideways; it won't walk its rider into deep water. */
    public Vec3 riddenInput(Player player) {
        if (this.flight.flyingNow()) return Vec3.ZERO;
        float strafe = player.xxa * 0.5F;
        float forward = player.zza;
        if (forward <= 0.0F) forward *= 0.3F;
        IndominusRex h = this.host;
        if (forward > 0.0F) {
            BlockPos ahead = BlockPos.containing(h.position().add(h.getLookAngle().multiply(1.6D, 0.0D, 1.6D)));
            if (!h.level().getFluidState(ahead).isEmpty() && !h.level().getFluidState(ahead.below()).isEmpty()) forward = 0.0F;
        }
        return new Vec3(strafe, 0.0D, forward);
    }

    /** The rider's seat on its back (between the wings). */
    public void positionRider(Entity passenger, Entity.MoveFunction callback) {
        IndominusRex h = this.host;
        float s = h.sizeScale() / IndominusRex.MODEL_SCALE;                  // (the seat is in the shared rig's units)
        float yaw = h.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 attach = passenger.getVehicleAttachmentPoint(h);
        double forward = this.settings.seatForward() * s;
        double up = (this.flier.isFlying() ? this.settings.seatUpFlying() : this.settings.seatUp()) * s;
        callback.accept(passenger, h.getX() - Mth.sin(yaw) * forward - attach.x, h.getY() + up - attach.y,
                h.getZ() + Mth.cos(yaw) * forward - attach.z);
    }

    public void onPlayerJump(int power) {
        if (this.controller() != null) this.flight.onJumpClient(power);
    }

    public boolean canJump() {
        return this.controller() != null && this.flier.getFlightStamina() > 0.05F;
    }

    public void handleStartJump(int power) {
        if (this.controller() != null) this.flight.onJumpServer(power);
    }

    public void allowDismount(boolean allow) {
        this.dismountOk = allow;
    }

    public boolean dismountAllowed() {
        return this.dismountOk;
    }

    // =========================================================================== ticking

    /** Every tick, both sides (the rider's client simulates the flight). */
    public void tick() {
        this.flight.tickClientTimers();
    }

    /**
     * Server, every AI step: the ridden flight (stamina, landing, flags); the defend timer; never its owner as target.
     * @return true while a rider flies it (the host's own steering and flight AI stay out of it)
     */
    public boolean serverTick() {
        IndominusRex h = this.host;
        if (this.defendTicks > 0 && --this.defendTicks == 0) {
            if (h.getTarget() == this.defendTarget) h.setTarget(null);
            this.defendTarget = null;
        }
        LivingEntity t = h.getTarget();
        if (t != null && (this.spares(t) || t.getVehicle() == h && this.isRider(t))) h.setTarget(null);
        Player rider = this.controller();
        this.flight.serverTick(rider);
        if (rider != null) {
            if (h.isSleeping()) h.wakeUp();
            if (this.isSitting()) this.setSitting(false);
            h.getNavigation().stop();
            if (h.getTarget() != null) h.setTarget(null);
            return true;
        }
        return false;
    }

    // =========================================================================== saving

    public void save(CompoundTag tag) {
        UUID owner = this.ownerUUID();
        if (owner != null) tag.putUUID("FlierOwner", owner);
        tag.putBoolean("FlierSaddled", this.isSaddled());
        tag.putBoolean("FlierSitting", this.isSitting());
        if (this.trustOf != null) {
            tag.putUUID("FlierTrustOf", this.trustOf);
            tag.putInt("FlierTrust", this.trust);
        }
    }

    public void load(CompoundTag tag) {
        this.setOwnerUUID(tag.hasUUID("FlierOwner") ? tag.getUUID("FlierOwner") : null);
        this.setSaddled(tag.getBoolean("FlierSaddled"));
        this.setSitting(tag.getBoolean("FlierSitting"));
        this.trustOf = tag.hasUUID("FlierTrustOf") ? tag.getUUID("FlierTrustOf") : null;
        this.trust = tag.getInt("FlierTrust");
    }

    /** Dropped when it dies: its saddle. */
    public void dropSaddle() {
        if (this.isSaddled() && !this.host.level().isClientSide()) this.host.spawnAtLocation(new ItemStack(Items.SADDLE));
    }
}
