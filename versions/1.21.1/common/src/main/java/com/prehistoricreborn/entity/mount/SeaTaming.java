package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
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
 * Taming and riding for the sea mounts ({@link SeaMount}: the Plesiosaurus, the Ichthyosaurus) - the flying mounts'
 * way ({@link FlierTaming}) carried into the water, as one piece each of them holds:
 * <ul>
 *   <li><b>Taming</b>: hand-feed a wild adult its fish, again and again - its trust in that player grows with each meal
 *       (smoke: not yet; hearts: tamed). A youngster is won over by a single meal; a hatchling imprints on whoever
 *       hatches it. Not while it is after you.</li>
 *   <li><b>A tamed one</b>: its food heals it (at full health: breeding / growing up as usual); sneak + right-click:
 *       stay / follow; it swims after its owner ({@link SeaMountGoals}), defends them, never goes for them or their
 *       animals, and flees from the big sea hunters.</li>
 *   <li><b>Riding</b>: a saddle on an adult (it shows on the model), then right-click to climb on; shears take the
 *       saddle off. The controls ({@link #travel}): LOOK where to swim - look down to dive, up to surface; FORWARD
 *       swims (back slows / backs off); STRAFE edges sideways; SPRINT swims hard (stamina); JUMP: a surge of speed - or,
 *       if it can ({@link RideProfile#leap}), at the surface a LEAP clear of the water; SNEAK: get off (it carries you
 *       up first if you're deep, and puts you ashore if land is close: {@link #dismountSpot}).</li>
 *   <li><b>Breath</b>: you hold your breath when it dives (your own air, as swimming); it holds its own much longer.
 *       When either runs low it heads up by itself ({@link #FLAG_SURFACING}: the gentle ones as soon as YOU run short -
 *       {@link RideProfile#surfaceAssist}) - surface to breathe. The action bar shows its stamina and its breath.</li>
 *   <li>It never carries its rider onto land: it keeps to water deep enough to swim (MarineAnimal#keepInWater).</li>
 * </ul>
 * The rider's client moves the mount (vanilla sends the moves to the server, as for a horse); the server owns the flags
 * and the stamina.
 */
public final class SeaTaming {
    public static final byte SADDLED = 1, SITTING = 2, FLAG_SURFACING = 4, LEAPING = 8;

    /**
     * How it swims under a rider. Speeds in blocks a tick.
     *
     * @param cruise        swimming with forward held
     * @param sprint        swimming hard (sprint; costs stamina)
     * @param surge         the jump key's burst of speed
     * @param leap          the jump key at the surface: the leap's forward speed (0 = it can't leap: a surge instead)
     * @param staminaTicks  ticks of sprinting on a full bar
     * @param turnRate      degrees a tick it turns after the rider's look (agility)
     * @param nightVision   the rider sees in the dark while it is under water (its big eyes)
     * @param surfaceAssist it carries its rider up as soon as the rider runs short of breath
     */
    public record RideProfile(double cruise, double sprint, double surge, double leap, double staminaTicks, float turnRate,
                              boolean nightVision, boolean surfaceAssist) {
    }

    /**
     * @param food        what tames and heals it
     * @param taming      config: can it be tamed
     * @param riding      config: can it be ridden
     * @param trustMin    meals by hand it takes at least (to at most trustMax)
     * @param seatForward the seat ahead of the body's middle (blocks at the Indominus' scale, as MarineAnimal#bodyPoint)
     * @param seatUp      the seat above its feet (same units)
     */
    public record Settings(Predicate<ItemStack> food, BooleanSupplier taming, BooleanSupplier riding, int trustMin, int trustMax,
                           float seatForward, float seatUp, RideProfile ride) {
    }

    private final MarineAnimal host;
    private final SeaMount mount;
    private final EntityDataAccessor<Optional<UUID>> ownerData;
    private final EntityDataAccessor<Byte> flagsData;
    private final Settings settings;
    @Nullable
    private UUID trustOf;
    private int trust;
    private final int trustNeeded;
    @Nullable
    private LivingEntity defendTarget;
    private int defendTicks;
    // ---- the rider's client (it moves the mount)
    private double speed;
    private double boost;
    private int leapGrace;
    // ---- server
    private int readoutIn;
    private boolean warnedTired;
    private boolean warnedAir;
    @Nullable
    private Vec3 lastPos;

    public <T extends MarineAnimal & SeaMount> SeaTaming(T host, EntityDataAccessor<Optional<UUID>> ownerData,
                                                        EntityDataAccessor<Byte> flagsData, Settings settings) {
        this.host = host;
        this.mount = host;
        this.ownerData = ownerData;
        this.flagsData = flagsData;
        this.settings = settings;
        this.trustNeeded = settings.trustMin() + host.getRandom().nextInt(Math.max(1, settings.trustMax() - settings.trustMin() + 1));
    }

    /** The host's defineSynchedData: owner and flags (the host defines its own stamina FLOAT). */
    public static void define(SynchedEntityData.Builder builder, EntityDataAccessor<Optional<UUID>> ownerData, EntityDataAccessor<Byte> flagsData) {
        builder.define(ownerData, Optional.empty());
        builder.define(flagsData, (byte) 0);
    }

    public Settings settings() {
        return this.settings;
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
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.host.getEntityData().set(this.flagsData, n);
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

    /** Synced: it is heading up to breathe (its rider's breath or its own) - the rider's client steers it up. */
    public boolean isSurfacing() {
        return this.flag(FLAG_SURFACING);
    }

    /** Synced: in a ridden leap (for the animation and the Jade line). */
    public boolean isLeaping() {
        return this.flag(LEAPING);
    }

    /** Its owner, or one of its owner's animals: never its quarry. */
    public boolean spares(@Nullable Entity e) {
        UUID owner = this.ownerUUID();
        if (owner == null || e == null) return false;
        return owner.equals(e.getUUID()) || e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID());
    }

    // =========================================================================== taming

    public void tame(Player player) {
        MarineAnimal h = this.host;
        this.setOwnerUUID(player.getUUID());
        h.setPersistenceRequired();
        h.setTarget(null);
        h.getNavigation().stop();
        h.endRetreat();
        this.trust = 0;
        this.trustOf = null;
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, h);
        h.level().broadcastEntityEvent(h, (byte) 7);
        h.playAction(IndominusAction.CHIRP, true);
        ModLog.info("{} TAMED by {}", ModLog.who(h), player.getName().getString());
    }

    /** A hatchling bonds with the player close by when it hatches (as the flying mounts' do). */
    public void imprintOn(Player player) {
        if (!this.settings.taming().getAsBoolean() || this.isTame() || player.isSpectator()) return;
        this.tame(player);
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.imprinted", this.host.getDisplayName()), true);
    }

    /**
     * Right-click with: food (wild: taming, by trust; tamed: healing), a saddle, shears; empty-handed on a saddled adult:
     * climb on; sneak + right-click: stay / follow. Null: not for it (the host carries on with its own handling).
     */
    @Nullable
    public InteractionResult interact(Player player, InteractionHand hand) {
        MarineAnimal h = this.host;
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
                h.heal(Math.max(3.0F, h.getMaxHealth() * 0.1F));
                h.onAte();
                h.playAction(IndominusAction.SWALLOW);
                return InteractionResult.SUCCESS;
            }
            return null;                                                       // breeding / growing up, as for any animal
        }
        if (stack.is(Items.SADDLE) && !this.isSaddled() && !h.isBaby()) {
            stack.consume(1, player);
            this.setSaddled(true);
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 0.9F);
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.saddled"), true);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.SHEARS) && this.isSaddled() && !h.isVehicle()) {
            this.setSaddled(false);
            h.spawnAtLocation(new ItemStack(Items.SADDLE));
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (!player.isSecondaryUseActive() && this.isSaddled() && !h.isBaby() && this.settings.riding().getAsBoolean() && !h.isVehicle()) {
            this.setSitting(false);
            h.setTarget(null);
            h.getNavigation().stop();
            player.setYRot(h.getYRot());
            player.setXRot(0.0F);
            player.startRiding(h);
            return InteractionResult.SUCCESS;
        }
        boolean sit = !this.isSitting();
        this.setSitting(sit);
        h.getNavigation().stop();
        h.playAction(IndominusAction.CHIRP, true);
        player.displayClientMessage(Component.translatable(sit ? "message.prehistoricreborn.sea.stay" : "message.prehistoricreborn.sea.follow",
                h.getDisplayName()), true);
        return InteractionResult.SUCCESS;
    }

    /** A wild one fed by hand: a little more trust each time - enough, and it is theirs. */
    private InteractionResult feedWild(Player player, ItemStack stack) {
        MarineAnimal h = this.host;
        if (h.getTarget() == player || h.getHeldPrey() != null) {
            h.level().broadcastEntityEvent(h, (byte) 6);
            return InteractionResult.PASS;                                     // not while it's after you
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
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.tamed", h.getDisplayName()), true);
                return InteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.trust", h.getDisplayName(),
                this.trust, this.trustNeeded), true);
        h.level().broadcastEntityEvent(h, (byte) 6);
        return InteractionResult.SUCCESS;
    }

    /** The host's handleEntityEvent: 6 = smoke (not yet), 7 = hearts (tamed). True if handled. */
    public boolean handleEntityEvent(byte id) {
        if (id != 6 && id != 7) return false;
        MarineAnimal h = this.host;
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

    /** The saddled owner steers it; nobody else. */
    @Nullable
    public Player controller() {
        MarineAnimal h = this.host;
        if (this.isSaddled() && this.isTame() && !h.isBaby() && this.settings.riding().getAsBoolean()
                && h.getFirstPassenger() instanceof Player p && this.isOwnedBy(p)) return p;
        return null;
    }

    /** The rider's seat on its back (at the body's pitch: it tips with the mount as it dives and climbs). */
    public void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MarineAnimal h = this.host;
        Vec3 seat = h.bodyPoint(this.settings.seatForward(), this.settings.seatUp());
        Vec3 attach = passenger.getVehicleAttachmentPoint(h);
        callback.accept(passenger, seat.x - attach.x, seat.y - attach.y, seat.z - attach.z);
    }

    /** tickRidden: it turns after the rider's look (no faster than its turn rate) and pitches with it when swimming. */
    public void steerRotation(Player rider) {
        MarineAnimal h = this.host;
        float rate = this.settings.ride().turnRate();
        float yaw = Mth.approachDegrees(h.getYRot(), rider.getYRot(), rate);
        boolean swimming = h.isInWater() && rider.zza > 0.01F;
        float want = swimming ? Mth.clamp(rider.getXRot(), -60.0F, 70.0F) * 0.8F : 0.0F;
        if (this.isSurfacing() && h.isInWater()) want = Math.min(want, -35.0F);
        if (!h.isInWater()) want = Mth.clamp((float) (-h.getDeltaMovement().y * 90.0D), -60.0F, 60.0F);   // the leap's arc
        float pitch = Mth.approach(h.getXRot(), want, 4.0F);
        h.setYRot(yaw);
        h.setXRot(pitch);
        h.yRotO = h.getYRot();
        h.yBodyRot = h.getYRot();
        h.yHeadRot = h.getYRot();
    }

    /** The host's travel: true if its rider swam it this tick (the rider's client). */
    public boolean travel() {
        Player rider = this.controller();
        if (rider == null || !this.host.isControlledByLocalInstance()) return false;
        this.travel(rider);
        return true;
    }

    /** One tick of the ridden swim (the rider's client). Moves the mount. */
    public void travel(Player rider) {
        MarineAnimal h = this.host;
        RideProfile r = this.settings.ride();
        if (this.leapGrace > 0) this.leapGrace--;
        if (!h.isInWater() || this.leapGrace > 0) {
            // the leap's arc (or a mount run aground): momentum and gravity
            Vec3 d = h.getDeltaMovement();
            h.move(MoverType.SELF, d);
            double fr = h.onGround() ? 0.6D : 0.985D;
            h.setDeltaMovement(d.x * fr, d.y - 0.07D, d.z * fr);
            h.resetFallDistance();
            this.speed *= 0.98D;
            return;
        }
        float yaw = h.getYRot() * Mth.DEG_TO_RAD;
        float pitch = h.getXRot() * Mth.DEG_TO_RAD;                       // (steerRotation eases it after the rider's look)
        boolean fwd = rider.zza > 0.01F, back = rider.zza < -0.01F;
        boolean tired = this.mount.getRideStamina() <= 0.03F;
        boolean sprint = rider.isSprinting() && fwd && !tired;
        double target = fwd ? (sprint ? r.sprint() : r.cruise()) : back ? -r.cruise() * 0.3D : 0.0D;
        this.speed += (target - this.speed) * (target > this.speed ? 0.12D : 0.08D);
        double cp = Mth.cos(pitch), sp = Mth.sin(pitch);
        Vec3 dir = new Vec3(-Mth.sin(yaw) * cp, -sp, Mth.cos(yaw) * cp);
        Vec3 want = dir.scale(this.speed + this.boost);
        if (rider.xxa != 0.0F) want = want.add(new Vec3(Mth.cos(yaw), 0.0D, Mth.sin(yaw)).scale(rider.xxa * 0.07D));
        want = want.add(0.0D, -this.mount.riddenBallast(), 0.0D);
        if (this.isSurfacing()) want = new Vec3(want.x * 0.7D, Math.max(want.y, 0.12D), want.z * 0.7D);
        this.boost *= 0.9D;
        if (this.boost < 0.005D) this.boost = 0.0D;
        Vec3 v = h.getDeltaMovement();
        v = v.add(want.subtract(v).scale(0.25D));
        if (this.leapGrace <= 0) v = h.keepInWater(v);
        h.setDeltaMovement(v);
        h.move(MoverType.SELF, v);
        if (h.horizontalCollision) this.speed *= 0.7D;
    }

    /** Near enough to the surface to leap: its back out of the water, or within a block and a half of it. */
    private boolean atSurface() {
        MarineAnimal h = this.host;
        double surface = h.surfaceY(h.getX(), h.getZ(), h.getY());
        return !h.isEyeInFluid(FluidTags.WATER) || surface - (h.getY() + h.getBbHeight()) < 1.5D;
    }

    public void onPlayerJump(int power) {
        if (this.controller() == null || this.mount.getRideStamina() < 0.08F) return;
        MarineAnimal h = this.host;
        float p = Mth.clamp(power, 0, 100) / 100.0F;
        RideProfile r = this.settings.ride();
        if (r.leap() > 0.0D && h.isInWater() && this.atSurface() && this.mount.getRideStamina() > 0.2F) {
            // the leap: out of the water in an arc, ahead of the look
            float yaw = h.getYRot() * Mth.DEG_TO_RAD;
            double fwd = r.leap() * (0.6D + 0.4D * p);
            h.setDeltaMovement(-Mth.sin(yaw) * fwd, 0.55D + 0.35D * p, Mth.cos(yaw) * fwd);
            this.leapGrace = 8;
            this.speed = Math.max(this.speed, r.cruise());
        } else {
            this.boost = Math.max(this.boost, r.surge() * (0.5D + 0.5D * p));
        }
    }

    public boolean canJump() {
        return this.controller() != null && this.mount.getRideStamina() > 0.08F;
    }

    public void handleStartJump(int power) {
        if (this.controller() == null) return;
        MarineAnimal h = this.host;
        float p = Mth.clamp(power, 0, 100) / 100.0F;
        boolean leap = this.settings.ride().leap() > 0.0D && h.isInWater() && this.atSurface() && this.mount.getRideStamina() > 0.2F;
        this.mount.setRideStamina(this.mount.getRideStamina() - (leap ? 0.12F + 0.1F * p : 0.06F + 0.08F * p));
        if (leap) {
            this.setFlag(LEAPING, true);
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.DOLPHIN_JUMP, SoundSource.NEUTRAL, 1.2F, 0.8F);
        } else {
            h.level().playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.DOLPHIN_SWIM, SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
        if (h.level() instanceof ServerLevel sl) {
            Vec3 tail = h.bodyPoint(-3.0F, 1.0F);
            sl.sendParticles(leap ? ParticleTypes.SPLASH : ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 20, 0.5D, 0.3D, 0.5D, 0.1D);
        }
        this.mount.onRiderJump(power);
    }

    /**
     * Where its rider gets off: on land, if there is a spot to stand within a few blocks (the nearest one, toward where it
     * faces) - off at the shore; else at the surface right above it (never left deep under water).
     */
    public Vec3 dismountSpot(LivingEntity passenger) {
        MarineAnimal h = this.host;
        BlockPos base = h.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        Vec3 look = Vec3.directionFromRotation(0.0F, h.getYRot());
        Vec3 best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 3; dy++) {
                    p.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
                    if (!h.level().getFluidState(p).isEmpty() || !h.level().getFluidState(p.above()).isEmpty()) continue;
                    if (!h.level().getBlockState(p).getCollisionShape(h.level(), p).isEmpty()) continue;
                    if (!h.level().getBlockState(p.above()).getCollisionShape(h.level(), p.above()).isEmpty()) continue;
                    BlockPos below = p.below();
                    if (!h.level().getBlockState(below).isFaceSturdy(h.level(), below, net.minecraft.core.Direction.UP)) continue;
                    Vec3 c = new Vec3(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
                    Vec3 rel = c.subtract(h.position());
                    double score = rel.lengthSqr() - 3.0D * rel.normalize().dot(look);
                    if (score < bestScore) {
                        bestScore = score;
                        best = c;
                    }
                }
            }
        }
        if (best != null) return best;
        double surface = h.surfaceY(h.getX(), h.getZ(), h.getY());
        return new Vec3(h.getX(), Math.max(h.getY() + h.getBbHeight(), surface - 0.4D), h.getZ());
    }

    // =========================================================================== ticking

    /** Every tick, both sides. */
    public void tick() {
        if (!this.host.level().isClientSide() && this.isLeaping() && this.host.isInWater() && this.host.getDeltaMovement().y < 0.0D) {
            this.setFlag(LEAPING, false);
        }
    }

    /**
     * Server, every AI step: stamina, the breath rule, the rider's night vision and read-out, the defend timer; never its
     * owner as target.
     * @return true while a rider swims it (the host's own steering and hunting stay out of it)
     */
    public boolean serverTick() {
        MarineAnimal h = this.host;
        if (this.defendTicks > 0 && --this.defendTicks == 0) {
            if (h.getTarget() == this.defendTarget) h.setTarget(null);
            this.defendTarget = null;
        }
        LivingEntity t = h.getTarget();
        if (t != null && this.spares(t)) h.setTarget(null);
        Player rider = this.controller();
        Vec3 pos = h.position();
        Vec3 delta = this.lastPos == null ? Vec3.ZERO : pos.subtract(this.lastPos);
        this.lastPos = pos;
        RideProfile r = this.settings.ride();
        float stamina = this.mount.getRideStamina();
        if (rider != null && rider.isSprinting() && delta.lengthSqr() > 0.04D) {
            stamina -= (float) (1.0D / r.staminaTicks());
        } else {
            stamina += rider != null ? 1.0F / 400.0F : 1.0F / 200.0F;
        }
        if (stamina > 0.3F) this.warnedTired = false;
        this.mount.setRideStamina(Mth.clamp(stamina, 0.0F, 1.0F));
        if (rider == null) {
            this.setFlag(FLAG_SURFACING, false);
            if (this.isLeaping() && h.isInWater()) this.setFlag(LEAPING, false);
            return false;
        }
        if (h.isSleeping()) h.wakeUp();
        if (this.isSitting()) this.setSitting(false);
        h.getNavigation().stop();
        if (h.getTarget() != null) h.setTarget(null);
        // the breath rule: it heads up when its own air runs low, or (the gentle ones) when its rider's does
        boolean under = rider.isEyeInFluid(FluidTags.WATER);
        float riderAir = rider.getMaxAirSupply() > 0 ? (float) rider.getAirSupply() / rider.getMaxAirSupply() : 1.0F;
        float ownAir = h.getMaxAirSupply() > 0 ? (float) h.getAirSupply() / h.getMaxAirSupply() : 1.0F;
        boolean surfacing = ownAir < 0.15F || r.surfaceAssist() && under && riderAir < 0.3F && !rider.hasEffect(MobEffects.WATER_BREATHING)
                || this.isSurfacing() && h.isEyeInFluid(FluidTags.WATER) && (ownAir < 0.4F || r.surfaceAssist() && under && riderAir < 0.6F);
        if (surfacing && !this.isSurfacing()) {
            ModLog.debug("{} carries its rider up to breathe", ModLog.who(h));
            rider.displayClientMessage(Component.translatable(ownAir < 0.15F ? "message.prehistoricreborn.sea.needs_air"
                    : "message.prehistoricreborn.sea.surfacing", h.getDisplayName()).withStyle(ChatFormatting.AQUA), true);
            this.readoutIn = 40;
        }
        this.setFlag(FLAG_SURFACING, surfacing);
        if (!under) this.warnedAir = false;
        else if (riderAir < 0.3F && !this.warnedAir && !r.surfaceAssist()) {
            this.warnedAir = true;
            rider.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.hold_breath").withStyle(ChatFormatting.AQUA), true);
            this.readoutIn = 40;
        }
        // its big eyes: the rider sees in the dark under water
        if (r.nightVision() && under && h.tickCount % 20 == 0) {
            rider.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
        if (this.mount.getRideStamina() <= 0.03F && !this.warnedTired) {
            this.warnedTired = true;
            rider.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.exhausted").withStyle(ChatFormatting.RED), true);
            this.readoutIn = 40;
        }
        // the read-out: its stamina and its breath
        if (--this.readoutIn <= 0 && rider instanceof ServerPlayer sp) {
            this.readoutIn = 10;
            sp.displayClientMessage(Component.translatable("message.prehistoricreborn.sea.readout",
                    RiddenFlight.staminaBar(this.mount.getRideStamina()), RiddenFlight.staminaBar(ownAir)), true);
        }
        return true;
    }

    // =========================================================================== saving

    public void save(CompoundTag tag) {
        UUID owner = this.ownerUUID();
        if (owner != null) tag.putUUID("SeaOwner", owner);
        tag.putBoolean("SeaSaddled", this.isSaddled());
        tag.putBoolean("SeaSitting", this.isSitting());
        tag.putFloat("SeaStamina", this.mount.getRideStamina());
        if (this.trustOf != null) {
            tag.putUUID("SeaTrustOf", this.trustOf);
            tag.putInt("SeaTrust", this.trust);
        }
    }

    public void load(CompoundTag tag) {
        this.setOwnerUUID(tag.hasUUID("SeaOwner") ? tag.getUUID("SeaOwner") : null);
        this.setSaddled(tag.getBoolean("SeaSaddled"));
        this.setSitting(tag.getBoolean("SeaSitting"));
        if (tag.contains("SeaStamina")) this.mount.setRideStamina(tag.getFloat("SeaStamina"));
        this.trustOf = tag.hasUUID("SeaTrustOf") ? tag.getUUID("SeaTrustOf") : null;
        this.trust = tag.getInt("SeaTrust");
    }

    /** Dropped when it dies: its saddle. */
    public void dropSaddle() {
        if (this.isSaddled() && !this.host.level().isClientSide()) this.host.spawnAtLocation(new ItemStack(Items.SADDLE));
    }

    /** Jade: who tamed it, whether it stays, its saddle and stamina. */
    public void jadeServerData(CompoundTag data) {
        Player o = this.owner();
        if (this.isTame()) data.putString("SeaOwner", o != null ? o.getName().getString() : "?");
        if (this.isSitting()) data.putBoolean("SeaStay", true);
        if (this.isSaddled()) data.putBoolean("SeaSaddle", true);
        data.putFloat("SeaStamina", this.mount.getRideStamina());
    }

    public static void jadeLines(CompoundTag data, java.util.List<Component> lines) {
        if (data.contains("SeaOwner")) lines.add(Component.translatable("jade.prehistoricreborn.sea.owner", data.getString("SeaOwner")).withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("SeaStay")) lines.add(Component.translatable("jade.prehistoricreborn.sea.stay").withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("SeaSaddle")) {
            lines.add(Component.translatable("jade.prehistoricreborn.sea.saddled").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("jade.prehistoricreborn.sea.stamina", RiddenFlight.staminaBar(data.getFloat("SeaStamina"))));
        }
    }

    /** Server, the host's tickRidden side: keep the AI's idea of "ridden" (no wandering). */
    public boolean ridden() {
        return this.controller() != null;
    }
}
