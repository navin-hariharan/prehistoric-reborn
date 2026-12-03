package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.MutadonFlightGoal;
import com.prehistoricreborn.entity.ai.MutadonPerchGoal;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Mutadon: a flying raptor with leathery wings - a voxel "digital camo" hide of white, greys and blue-black, a
 * blue-black head full of teeth, and rust-orange wing membranes stretched from an enormously long wing finger back to
 * its hips, with three hooked claws at each wrist. Built on the shared
 * senses and AI (it hunts on the ground like a raptor), plus:
 * <ul>
 *   <li><b>Flight</b>: it takes off with a leap and a few hard wingbeats, flaps to climb, glides to cruise, banks round,
 *       and lands again (MutadonFlightGoal). It flies to reach what it can't walk to, to cross ravines and water,
 *       and now and then just to patrol its range.</li>
 *   <li><b>The aerial ambush</b>: hunting from the air, it climbs high over its quarry, circles - then folds its wings
 *       back and dives, sickle claws thrown forward: a heavy strike that pins the victim (slowness) - and lands on it.</li>
 *   <li><b>Perching</b>: it settles on treetops, cliffs and roofs and watches the ground; anything that walks by
 *       below gets the dive (MutadonPerchGoal).</li>
 *   <li><b>Raptor intelligence</b>: on the ground it stalks, pounces and slashes with its claws; it calls its pack with
 *       a piercing cry, and when one of them is already on the quarry on the ground the others come at it from the air.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}): it stoops on a player it is hunting - or, hungry, on a farm animal
 *       out in the open - seizes it in its sickle-clawed feet, carries it up and drops it from a height; a player
 *       survives the fall (on half a heart at worst), an animal that dies it lands on and feeds on, wings mantled over
 *       the kill. Struggle free by hitting it or pressing sneak.</li>
 * </ul>
 */
public class Mutadon extends IndominusRex implements SnatchingFlier {

    /** Renderer scale: hips ~1.7 blocks up, ~7.5 blocks from snout to tail tip, ~9 blocks of wingspan. */
    public static final float TEMP_MODEL_SCALE = 0.56F;
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mutadon/storm.png");
    public static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mutadon/storm_glow.png");
    private static final EntityDataAccessor<Byte> DATA_FLIGHT = SynchedEntityData.defineId(Mutadon.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Mutadon.class, EntityDataSerializers.BYTE);
    /** The snatch: always in its feet - a player, a sheep, a goat, a pig, a calf or a cow (grip point measured on the
     *  model's carrying pose: MutadonPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(1.2F, TEMP_MODEL_SCALE, false, -1.0F,
            6.8F, 2.5F, 77.0F, 72.0F, 1.2D, 10.0D, 1.2D, 0.6D, 30.0D, 0.4F, 1.2F, 0.5F, 3, 1.55D);
    public static final double PACK_RANGE = 48.0D;

    private int pounceCooldown = 40;
    private int callCooldown;
    private int flapSoundIn;
    private boolean calling;
    private boolean answering;
    /** Where it is flying to (the flight goal steers it there). */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private boolean perched;
    private int perchTicks;
    private boolean caughtAir;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Mutadon(EntityType<? extends Mutadon> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.placePart("head", 5.1F, 4.3F);
        this.placePart("neck", 3.0F, 3.8F);
        this.placePart("tail_base", -2.6F, 3.0F);
        this.placePart("tail_mid", -4.8F, 2.8F);
        this.placePart("tail_tip", -7.1F, 2.5F);
    }

    public static AttributeSupplier.Builder createMutadonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLIGHT, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new MutadonFlightGoal(this));
        this.goalSelector.addGoal(2, new MutadonPerchGoal(this));
    }

    // =========================================================================== identity & body

    /** A pack animal that never fights its own kind: any adult of its kind is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Mutadon";
    }

    @Override
    public String variantName() {
        if (this.getCarried() != null) return "storm (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return "storm (feeding on its kill)";
        if (this.isDiving()) return "storm (diving)";
        if (this.isFlying()) return this.isGliding() ? "storm (gliding)" : "storm (flying)";
        return this.perched ? "storm (perched)" : "storm";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return 0;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(0);
    }

    @Override
    public float modelScale() {
        return TEMP_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** Never sleeps on the wing (it lands first). */
    @Override
    public boolean isRestTime() {
        return !this.isFlying() && super.isRestTime();
    }

    /** It sees from on high: a long view over open ground (and down from a perch). */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() || this.perched ? range * 1.3D : range;
    }

    // =========================================================================== flight state

    private boolean flag(int f) {
        return (this.entityData.get(DATA_FLIGHT) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_FLIGHT);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_FLIGHT, n);
    }

    @Override
    public boolean isFlying() {
        return this.flag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.flag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.flag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setFlag(F_GLIDING, gliding);
    }

    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
        this.setFlag(F_DIVING, diving);
    }

    public boolean isPerched() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        this.perched = perched;
        this.perchTicks = 0;
    }

    public int getPerchTicks() {
        return this.perchTicks;
    }

    /** Leaps up into the air with a few hard wingbeats. */
    public void takeOff() {
        if (this.isFlying()) return;
        ModLog.debug("{} TAKES OFF", ModLog.who(this));
        this.getNavigation().stop();
        this.setFlag(F_FLYING, true);
        this.setFlag(F_GLIDING, false);
        this.setFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.perched = false;
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x, 0.65D, v.z);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.flyTarget = this.position().add(0.0D, 6.0D, 0.0D);
    }

    /** Falling: the wings open and it glides instead of dropping (the flight goal then takes it on: down to land, or
     *  after its quarry). */
    public void catchAir() {
        ModLog.info("{} is falling - spreads its wings and catches the air ({} blocks)", ModLog.who(this), ModLog.num(this.fallDistance, 1));
        this.getNavigation().stop();
        this.setFlag(F_FLYING, true);
        this.setFlag(F_GLIDING, true);
        this.setFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.perched = false;
        this.fallDistance = 0.0F;
        Vec3 v = this.getDeltaMovement();
        Vec3 ahead = new Vec3(v.x, 0.0D, v.z).lengthSqr() > 1.0E-3D ? new Vec3(v.x, 0.0D, v.z).normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.25D, Math.max(v.y, -0.25D), v.z + ahead.z * 0.25D);
        this.flyTarget = this.position().add(ahead.scale(8.0D)).add(0.0D, -2.0D, 0.0D);
        this.flySpeed = 0.55D;
        this.caughtAir = true;
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.3F, 0.95F);
    }

    /** Whether it has just caught the air from a fall (read once by the flight goal). */
    public boolean consumeCaughtAir() {
        boolean c = this.caughtAir;
        this.caughtAir = false;
        return c;
    }

    /** Back on its feet: the wings fold. */
    public void land() {
        if (!this.isFlying()) return;
        ModLog.debug("{} LANDS", ModLog.who(this));
        this.setFlag(F_FLYING | F_GLIDING | F_DIVING, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.fallDistance = 0.0F;
    }

    public void setFlyTarget(Vec3 target, double speed) {
        this.flyTarget = target;
        this.flySpeed = speed;
    }

    /** Height of the ground (or treetops) under a point. */
    public int groundBelow(double x, double z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    /** Steers toward the fly target: flapping to climb, gliding when level or going down; it clears the ground and
     *  climbs over what is in its way. */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.35D * load);             // laden: slower...
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.15D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.5D * load), want.z);   // ...and it climbs slowly
        // keep clear of the ground (unless it means to come down there)
        if (!this.isDiving()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 2.5D && target.y > ground + 1.5D) want = want.add(0.0D, 0.25D, 0.0D);
        }
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.22D : 0.1D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);      // climb over it
        this.setDeltaMovement(v);
        // face where it flies
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // flapping to climb or speed up; gliding when level or going down
        boolean glide = !this.isDiving() && load < 0.05F && v.y < 0.02D && want.y < 0.05D && v.length() > 0.35D;
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playSound(ModSounds.TEMP_FLAP.get(), 1.2F + 0.3F * load, 0.9F - 0.12F * load + this.random.nextFloat() * 0.2F);
            this.flapSoundIn = 15 - Math.round(4.0F * load);
        }
        this.fallDistance = 0.0F;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isFlying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.97D));
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;                                       // it has wings
    }

    // =========================================================================== hunting: the pounce, the dive strike

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isFlying()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.5D && h < 9.0D && dy < 1.5D && dy > -4.0D
                && this.clearSight(target) && this.random.nextInt(3) == 0) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A wing-assisted leap at the quarry, claws first (lands on it on the hit tick). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.85D, 5.0D, 12.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.0F, 1.1F);
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 60 + this.random.nextInt(60);
    }

    /** The end of the dive: talons into the quarry. */
    public void diveStrike(LivingEntity target) {
        ModLog.info("{} STRIKES {} from the air", ModLog.who(this), ModLog.who(target));
        this.startAttack(IndominusAction.POUNCE, target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.2D) {
                boolean fromAir = this.isFlying() || this.fallDistance > 1.5F || this.getDeltaMovement().y < -0.3D;
                this.hurtOne(target, fromAir ? 1.6F : 1.25F, 0.9F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, fromAir ? 50 : 30, 2), this);   // pinned down
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the pack

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Mutadon && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Mutadon) return false;
        return super.isRival(other);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering) return;
        if (IndominusConfig.tempPackCalls() && !this.isBaby() && this.callCooldown <= 0 && !(target instanceof Mutadon)) {
            this.callPack(target, false);
        }
    }

    /** The piercing cry: every other Mutadon within range that isn't busy joins the hunt. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Mutadon) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Mutadon mate : this.level().getEntitiesOfClass(Mutadon.class, this.getBoundingBox().inflate(PACK_RANGE),
                t -> t != this && t.isAlive() && !t.isBaby())) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            mate.callCooldown = 200;
            joined++;
            ModLog.info("{} answers the cry of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        this.callCooldown = 200 + this.random.nextInt(100);
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.TEMP_CALL.get(), 3.0F, this.getVoicePitch());
        }
        ModLog.info("{} CALLS the pack against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
    }

    /** Another of its pack is already on this quarry on the ground: this one comes at it from the air. */
    public boolean packmateOnGround(LivingEntity target) {
        for (Mutadon mate : this.level().getEntitiesOfClass(Mutadon.class, this.getBoundingBox().inflate(PACK_RANGE),
                t -> t != this && t.isAlive() && t.getTarget() == target && !t.isFlying())) {
            if (mate.distanceTo(target) < 12.0D) return true;
        }
        return false;
    }

    @Override
    public boolean packSees(LivingEntity target) {
        for (Mutadon mate : this.level().getEntitiesOfClass(Mutadon.class, this.getBoundingBox().inflate(PACK_RANGE),
                t -> t != this && t.isAlive() && t.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) this.snatch().onHurt(source, amount);   // (blows from its prey)
        if (result && !this.level().isClientSide() && this.isAlive() && source.getEntity() instanceof LivingEntity attacker
                && attacker != this && !(attacker instanceof Mutadon) && this.callCooldown <= 0 && IndominusConfig.tempPackCalls()) {
            this.callPack(attacker, true);
        }
        if (result && this.perched) this.perched = false;
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.perched) this.perchTicks++;
        // falling (off a cliff, a roof, a ledge, knocked off something): it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && !this.isBaby() && IndominusConfig.tempFlight()
                && this.fallDistance > 3.0F && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isInWater() || !IndominusConfig.tempFlight()) {
                this.land();
            } else {
                this.steer();
            }
        }
        this.snatch().serverTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) this.snatch().clientTick();
    }

    // =========================================================================== the snatch (FlightSnatch)

    @Override
    public FlightSnatch snatch() {
        if (this.snatch == null) this.snatch = new FlightSnatch(this);
        return this.snatch;
    }

    @Override
    public SnatchProfile snatchProfile() {
        return SNATCH;
    }

    @Override
    public boolean snatchEnabled() {
        return IndominusConfig.tempSnatch() && IndominusConfig.tempFlight();
    }

    @Override
    public boolean snatchesPlayers() {
        return IndominusConfig.tempSnatchPlayers();
    }

    @Override
    public boolean canSnatchNow() {
        return !this.isFeigning();
    }

    /** (It has no flight stamina of its own: its flights are cut short by time.) */
    @Override
    public float getFlightStamina() {
        return 1.0F;
    }

    @Override
    public float getFlightLoad() {
        return this.flightLoad;
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    /** What it holds in its feet. */
    @Nullable
    @Override
    public LivingEntity getCarried() {
        return this.getFirstPassenger() instanceof LivingEntity le ? le : null;
    }

    @Override
    public SnatchPhase getSnatchPhase() {
        return SnatchPhase.byId(this.entityData.get(DATA_SNATCH));
    }

    @Override
    public void setSnatchPhase(SnatchPhase phase) {
        this.entityData.set(DATA_SNATCH, (byte) phase.ordinal());
    }

    @Override
    public void snatchHurt(LivingEntity target, float damageMul) {
        this.hurtOne(target, damageMul, 0.0F);
    }

    @Override
    public void playSnatchCry() {
        this.playSound(ModSounds.TEMP_ATTACK.get(), 2.4F, this.getVoicePitch());
    }

    /** Nobody steers it - what it carries least of all. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.snatch().positionVictim(passenger, callback);                 // in its talons
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        this.snatch().onVictimAttached(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.snatch().dismountSpot(passenger);
    }

    /** What it carries hangs from its talons (it doesn't sit). */
    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    /** A player in its talons can hit it (to struggle free). */
    @Override
    public boolean canRiderInteract() {
        return this.getCarried() != null;
    }

    @Override
    public void die(DamageSource source) {
        this.snatch().onDeath();                                          // (what it carries falls - a player survives it)
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.tempAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.tempAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.tempNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.tempMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.tempAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.tempArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Mutadon && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Mutadon;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.MUTADON_EGG.get().defaultBlockState();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Mutadon baby = ModEntities.MUTADON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** In small packs on windswept hills and mountain peaks. */
    public static boolean checkMutadonSpawnRules(EntityType<Mutadon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        // (the cheap ground test first: the entity count searches a wide area)
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Mutadon.class, new AABB(pos).inflate(96.0D)).size() < 3;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", this.isFlying());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Flying")) {
            this.setFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.TEMP_CALL.get() : ModSounds.TEMP_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.TEMP_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.TEMP_HISS.get();
            case STOMP, STAGGER -> ModSounds.TEMP_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.TEMP_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 3.2F : 3.0F;
            default -> super.volumeFor(action) * 0.75F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isStalking() || this.getTarget() != null) return null;
        return ModSounds.TEMP_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TEMP_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TEMP_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TEMP_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.TEMP_STEP_RUN.get() : ModSounds.TEMP_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.35F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.28F;
    }
}
