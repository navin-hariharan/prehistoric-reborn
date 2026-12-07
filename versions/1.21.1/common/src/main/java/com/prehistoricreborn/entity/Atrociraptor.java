package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.AtrociraptorConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Atrociraptor marshalli, the "savage robber" of the Horseshoe Canyon Formation, Alberta (Late Cretaceous, ~70 million
 * years ago; Currie &amp; Varricchio 2004): a Velociraptor-sized dromaeosaurid with a short, deep snout and big,
 * forward-slanted teeth. In Jurassic World Dominion (2022) four of them - Ghost, Panthera, Red and Tiger - are the
 * attack animals of Soyona Santos' smugglers in Malta: trained to hunt down whatever a handler marks with a laser, they
 * chase Owen Grady over the rooftops and through the streets, and run down his motorbike. Built on the Velociraptor (the
 * pack's bark and the flank, the pounce, opening doors, imprinting on its trainer and the Raptor Clicker), and its own:
 * <ul>
 *   <li><b>The laser</b>: while its trainer aims the Targeting Laser it stops and watches the red dot, screeching; when
 *       the laser locks onto a creature it hunts it RELENTLESSLY - it always knows where the mark is, ignores everything
 *       else, never breaks off hurt and runs faster, until the mark is dead (or the hunt times out). Aiming the laser
 *       again, or the clicker, calls it off.</li>
 *   <li><b>The rooftop chase</b>: a great leaper - it springs up to 5 blocks onto walls and roofs after its quarry and
 *       drops off them unhurt.</li>
 *   <li><b>Running down riders</b>: a quarry on horseback (or in a boat, a minecart, on another animal) makes it sprint,
 *       and it pounces from further off - a pounce that can knock the rider out of the saddle.</li>
 *   <li><b>Lying in wait</b>: a hungry wild one crouches still and silent in cover and bursts out at prey that comes
 *       close.</li>
 * </ul>
 */
public class Atrociraptor extends Velociraptor {

    /** Renderer scale: a little bigger and heavier-set than the Velociraptor (0.42). */
    public static final float ATRO_MODEL_SCALE = 0.46F;
    /** The colour schemes, by variant id (textures/entity/atrociraptor/<name>.png): the four Dominion animals + natural. */
    public static final String[] VARIANT_NAMES = {"ghost", "panthera", "red", "tiger", "horseshoe"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/atrociraptor/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/atrociraptor/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How far the laser's signal carries to it. */
    public static final double LASER_RANGE = 64.0D;
    /** The highest it leaps up after its quarry (blocks). */
    private static final double MAX_LEAP_UP = 5.0D;

    // ---- the laser
    @Nullable
    private LivingEntity marked;
    private int markedUntil;
    @Nullable
    private Vec3 laserDot;
    private int laserHeardAt = -1000;
    private int screechAt = -1000;
    // ---- the rooftop chase and the rider chase
    private int leapCooldown;
    private int riderPounceCooldown;
    // ---- lying in wait
    private int ambushTicks;
    private int ambushCheck;

    public Atrociraptor(EntityType<? extends Atrociraptor> type, Level level) {
        super(type, level);
        this.xpReward = 28;
    }

    public static AttributeSupplier.Builder createAtrociraptorAttributes() {
        return Velociraptor.createVelociraptorAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.37D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 12.0D);       // it drops off roofs unhurt
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Atrociraptor";
    }

    @Override
    protected String colourName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
    }

    @Override
    protected String colourLangKey() {
        return "variant.prehistoricreborn.atrociraptor." + this.colourName();
    }

    @Override
    protected String imprintMessageKey() {
        return "message.prehistoricreborn.atrociraptor.imprinted";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return ATRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== the laser

    /** Whether it answers this player's laser: its trainer's - or anyone's, for a wild one, if the config says so. */
    public boolean answersLaserOf(Player holder) {
        if (!AtrociraptorConfig.laserTargeting() || this.isBaby() || !this.isAlive()) return false;
        if (this.isImprinted()) return this.isTrainer(holder) && !this.isTurned();
        return AtrociraptorConfig.wildAnswerLaser();
    }

    /**
     * The laser is being aimed (called every few ticks while the holder picks a target): it drops what it was doing, stops
     * and watches the red dot - screeching the first time it hears the signal.
     */
    public void hearLaser(Player holder, Vec3 dot) {
        if (!this.answersLaserOf(holder)) return;
        boolean fresh = this.tickCount - this.laserHeardAt > 60;
        this.laserDot = dot;
        this.laserHeardAt = this.tickCount;
        if (!fresh) return;
        if (this.marked != null) {
            ModLog.info("{} hears the laser again - drops its mark {}", ModLog.who(this), ModLog.who(this.marked));
            this.dropMark();
        }
        this.endLyingInWait();
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() != null && !this.isTrainer(this.getTarget())) this.setTarget(null);
        if (this.tickCount - this.screechAt > 100) {
            this.screechAt = this.tickCount;
            this.playSound(ModSounds.ATRO_SCREECH.get(), 2.2F, this.getVoicePitch());
            if (!this.isActionLocked()) this.playAction(IndominusAction.ALERT_SNAP);
        }
        ModLog.info("{} hears the LASER aimed by {} - watches the dot", ModLog.who(this), holder.getName().getString());
    }

    /** The laser locked onto this creature: hunt it down. Returns whether it answered. */
    public boolean laserMark(LivingEntity target, Player by) {
        if (!this.answersLaserOf(by) || target == this || !target.isAlive() || this.isTrainer(target)) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (target instanceof Atrociraptor other && other.isImprinted() && this.isImprinted() && other.isTrainer(by)) return false;
        int ticks = AtrociraptorConfig.laserHuntSeconds() * 20;
        this.laserDot = null;
        this.endLyingInWait();
        this.marked = target;
        this.markedUntil = this.tickCount + ticks;
        if (!this.order(target, ticks)) {
            this.marked = null;
            return false;
        }
        if (this.getTarget() != target) this.setTarget(target);
        ModLog.info("{} MARKED by the laser of {}: hunts {} relentlessly", ModLog.who(this), by.getName().getString(), ModLog.who(target));
        return true;
    }

    /** Hunting a laser-marked creature. */
    public boolean isHuntingMark() {
        return this.marked != null && this.marked.isAlive();
    }

    /** Standing still, eyes on the red dot. */
    public boolean isWatchingLaser() {
        return this.laserDot != null && this.tickCount - this.laserHeardAt <= 12 && this.marked == null;
    }

    private void dropMark() {
        if (this.marked != null && this.orderedTarget() == this.marked) this.clearOrder();
        if (this.marked != null && this.getTarget() == this.marked) this.setTarget(null);
        this.marked = null;
    }

    private void tickMark() {
        if (this.isWatchingLaser() && this.laserDot != null) {
            Vec3 d = this.laserDot;
            this.getNavigation().stop();
            this.getLookControl().setLookAt(d.x, d.y, d.z, 30.0F, 30.0F);
            this.turnBodyToward(d.x, d.z, 12.0F);
        }
        if (this.marked == null) return;
        LivingEntity m = this.marked;
        if (!m.isAlive() || m.isRemoved() || m.level() != this.level() || this.tickCount > this.markedUntil
                || m instanceof Player p && (p.isCreative() || p.isSpectator())) {
            ModLog.info("{} laser mark {} {} - the hunt is over", ModLog.who(this), ModLog.who(m), m.isAlive() ? "lost" : "dead");
            if (!m.isAlive() && !this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            this.dropMark();
            return;
        }
        if (this.getTarget() != m && this.canAttack(m)) this.setTarget(m);
        if (this.tickCount % 20 == 0) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, false, false));   // it doesn't let up
        }
    }

    /** Relentless: on a laser mark it ignores anything else that would draw it off. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (this.marked != null && this.marked.isAlive() && target != null && target != this.marked && !this.level().isClientSide()) {
            return;
        }
        super.setTarget(target);
    }

    /** ... and it never breaks off, however badly hurt. */
    @Override
    public void beginRetreat(@Nullable Entity threat) {
        if (this.isHuntingMark()) return;
        super.beginRetreat(threat);
    }

    @Override
    public boolean smells(LivingEntity target) {
        return target == this.marked && target.isAlive() || super.smells(target);
    }

    /** The clicker calls it off its mark. */
    @Override
    public boolean hearClicker(Player player) {
        if (this.isTrainer(player) && this.marked != null) {
            ModLog.info("{} is called off its laser mark by the clicker", ModLog.who(this));
            this.dropMark();
        }
        return super.hearClicker(player);
    }

    // =========================================================================== the rooftop chase

    /** Peak height (blocks) of a jump with this upward speed (the game's gravity and drag). */
    private static double peakFor(double vy) {
        double h = 0.0D;
        while (vy > 0.0D) {
            h += vy;
            vy = (vy - 0.08D) * 0.98D;
        }
        return h;
    }

    /** Ticks from the take-off to coming down to `dy` above it after a jump with this upward speed. */
    private static int flightTicks(double vy, double dy) {
        double h = 0.0D;
        for (int t = 1; t < 60; t++) {
            h += vy;
            vy = (vy - 0.08D) * 0.98D;
            if (vy < 0.0D && h <= dy + 0.2D) return t;
        }
        return 60;
    }

    /** Leaps up onto a wall or roof its quarry is on (or that stands in its way): up to {@link #MAX_LEAP_UP} blocks. */
    private void tickLeap(LivingEntity target) {
        if (this.leapCooldown > 0 || !AtrociraptorConfig.rooftopLeap() || this.isBaby() || !this.onGround() || this.isInWater()
                || this.isActionLocked() || this.busyGettingIn()) return;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        double rise;
        if (dy >= 1.6D && dy <= MAX_LEAP_UP && h < 7.5D && h > 0.5D) {
            rise = dy;                                              // up onto the quarry's roof
        } else if (this.horizontalCollision && h < 16.0D && dy > -1.0D) {
            rise = this.wallHeightAhead();                          // a wall in the way: over it
            if (rise < 1.6D || rise > MAX_LEAP_UP) return;
            double lim = Math.max(1.0D, Math.min(h, 2.5D));
            dx = dx / h * lim;
            dz = dz / h * lim;
            h = lim;
        } else {
            return;
        }
        double vy = 0.42D;
        while (vy < 1.2D && peakFor(vy) < rise + 0.9D) vy += 0.02D;
        int t = flightTicks(vy, rise);
        double horizontal = Math.min(0.09D / (1.0D - Math.pow(0.91D, t)), 0.25D);
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.leapCooldown = 30 + this.random.nextInt(20);
        if (h < 3.0D && dy >= 1.6D) this.startAttack(IndominusAction.POUNCE, target);
        else this.playAction(IndominusAction.POUNCE);
        ModLog.info("{} LEAPS {} blocks up after {}", ModLog.who(this), ModLog.num(rise, 1), ModLog.who(target));
    }

    /** How high the solid wall just in front of it is (blocks), or 0. */
    private double wallHeightAhead() {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        BlockPos base = BlockPos.containing(this.getX() - Mth.sin(yaw) * (this.getBbWidth() * 0.5D + 0.6D), this.getY() + 0.1D,
                this.getZ() + Mth.cos(yaw) * (this.getBbWidth() * 0.5D + 0.6D));
        int k = 0;
        while (k <= (int) MAX_LEAP_UP && !this.level().getBlockState(base.above(k)).getCollisionShape(this.level(), base.above(k)).isEmpty()) k++;
        if (k == 0 || k > (int) MAX_LEAP_UP) return 0.0D;
        // room to stand up there
        if (!this.level().getBlockState(base.above(k + 1)).getCollisionShape(this.level(), base.above(k + 1)).isEmpty()) return 0.0D;
        return k;
    }

    // =========================================================================== running down riders

    private void tickRiderChase(LivingEntity target) {
        if (!AtrociraptorConfig.riderChase() || this.isBaby() || !target.isPassenger()) return;
        if (this.tickCount % 20 == 0) this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, false));
        if (this.riderPounceCooldown > 0 || !this.onGround() || this.isActionLocked() || this.isInWater()) return;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (h > 3.0D && h < 11.0D && dy < 2.5D && dy > -3.0D && this.clearSight(target)) {
            ModLog.info("{} RUNS DOWN the rider {}", ModLog.who(this), ModLog.who(target));
            this.pounceAt(target);
            this.riderPounceCooldown = 50 + this.random.nextInt(40);
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        boolean rider = target != null && target.isPassenger();
        super.resolveAttack(action, target);
        if (action == IndominusAction.POUNCE && rider && AtrociraptorConfig.riderChase() && target.isAlive()) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.5D && this.random.nextInt(3) != 0) {
                ModLog.info("{} knocks {} out of the saddle", ModLog.who(this), ModLog.who(target));
                target.stopRiding();
            }
        }
    }

    // =========================================================================== lying in wait

    public boolean isLyingInWait() {
        return this.ambushTicks > 0;
    }

    private void endLyingInWait() {
        if (this.ambushTicks > 0) {
            this.ambushTicks = 0;
            this.setStalking(false);
        }
    }

    /** Cover at this spot: leaves, tall plants or deep shade around it. */
    private boolean inCover() {
        BlockPos p = this.blockPosition();
        int plants = 0;
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 1, 1))) {
            BlockState s = this.level().getBlockState(q);
            if (s.is(BlockTags.LEAVES) || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(BlockTags.FLOWERS)) plants++;
        }
        return plants >= 2 || this.level().getMaxLocalRawBrightness(p) < 7;
    }

    private void tickLyingInWait() {
        if (this.ambushTicks > 0) {
            if (this.getTarget() != null || this.isImprinted() || this.isInWater() || this.getBehaviourState() == IndominusState.SLEEP) {
                this.endLyingInWait();
                return;
            }
            this.ambushTicks--;
            this.setStalking(true);
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            if (this.ambushTicks % 5 == 0) {
                LivingEntity prey = this.nearestPrey(12.0D);
                if (prey != null && this.distanceTo(prey) < 9.0D) {
                    this.endLyingInWait();
                    ModLog.info("{} BURSTS from cover at {}", ModLog.who(this), ModLog.who(prey));
                    this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false));
                    this.setTarget(prey);
                    double d = this.distanceTo(prey);
                    if (d > 3.5D && d < 8.0D && this.onGround() && this.clearSight(prey)) this.pounceAt(prey);
                    return;
                }
            }
            if (this.ambushTicks == 0) this.setStalking(false);
            return;
        }
        if (++this.ambushCheck < 60) return;
        this.ambushCheck = 0;
        if (!AtrociraptorConfig.ambush() || this.isBaby() || this.isImprinted() || this.getTarget() != null || !this.isHungry()
                || !this.onGround() || this.isInWater() || this.isRetreating() || this.getBehaviourState() == IndominusState.SLEEP
                || this.random.nextInt(3) != 0 || !this.inCover()) return;
        this.ambushTicks = 1200 + this.random.nextInt(1200);
        ModLog.info("{} LIES IN WAIT in cover", ModLog.who(this));
    }

    @Nullable
    private LivingEntity nearestPrey(double range) {
        AABB box = this.getBoundingBox().inflate(range, 4.0D, range);
        List<LivingEntity> all = this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !this.isSameSpecies(e) && this.isHuntable(e) && this.canAttack(e) && this.hasLineOfSight(e));
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : all) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator() || !this.canHuntPlayer(p))) continue;
            double d = this.distanceToSqr(e);
            if (d < bd) {
                bd = d;
                best = e;
            }
        }
        return best;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide()) this.endLyingInWait();
        return r;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.leapCooldown > 0) this.leapCooldown--;
        if (this.riderPounceCooldown > 0) this.riderPounceCooldown--;
        this.tickMark();
        LivingEntity t = this.getTarget();
        if (t != null && t.isAlive()) {
            this.tickLeap(t);
            this.tickRiderChase(t);
        }
        this.tickLyingInWait();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ambushTicks > 0) tag.putInt("AtroAmbush", this.ambushTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ambushTicks = tag.getInt("AtroAmbush");
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return AtrociraptorConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return AtrociraptorConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return AtrociraptorConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return AtrociraptorConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return AtrociraptorConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return AtrociraptorConfig.armor();
    }

    // =========================================================================== breeding

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Atrociraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ATROCIRAPTOR_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Atrociraptor baby = ModEntities.ATROCIRAPTOR.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** From its spawn egg (the lab is where they come from); a few at most close together. */
    public static boolean checkAtrociraptorSpawnRules(EntityType<Atrociraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Atrociraptor.class, new AABB(pos).inflate(96.0D)).size() < 4;
    }

    // =========================================================================== sounds

    @Override
    protected SoundEvent callSound() {
        return ModSounds.ATRO_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isCalling() ? ModSounds.ATRO_CALL.get() : ModSounds.ATRO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.ATRO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.ATRO_HISS.get();
            case STOMP, STAGGER -> ModSounds.ATRO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.ATRO_AMBIENT.get();
            case ALERT_SNAP -> null;                              // (the screech is played with it)
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLyingInWait() || this.isWatchingLaser()) return null;      // silent in cover, rapt on the dot
        SoundEvent s = super.getAmbientSound();
        if (s == null) return null;
        return this.getTarget() != null ? ModSounds.ATRO_HISS.get() : ModSounds.ATRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ATRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ATRO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ATRO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.ATRO_STEP_RUN.get() : ModSounds.ATRO_STEP.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : 0.97F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isHuntingMark()) data.putString("AtroMark", this.marked.getDisplayName().getString());
        if (this.isWatchingLaser()) data.putBoolean("AtroDot", true);
        if (this.isLyingInWait()) data.putBoolean("AtroWait", true);
        if (this.getTarget() != null && this.getTarget().isPassenger()) data.putBoolean("AtroRider", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        lines.add(Component.translatable("jade.prehistoricreborn.atrociraptor.colours",
                Component.translatable(this.colourLangKey())).withStyle(ChatFormatting.GRAY));
        if (data.contains("AtroMark")) lines.add(Component.translatable("jade.prehistoricreborn.atrociraptor.mark", data.getString("AtroMark")).withStyle(ChatFormatting.RED));
        if (data.getBoolean("AtroDot")) lines.add(Component.translatable("jade.prehistoricreborn.atrociraptor.dot").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("AtroWait")) lines.add(Component.translatable("jade.prehistoricreborn.atrociraptor.waiting").withStyle(ChatFormatting.DARK_GREEN));
        if (data.getBoolean("AtroRider")) lines.add(Component.translatable("jade.prehistoricreborn.atrociraptor.rider").withStyle(ChatFormatting.RED));
    }
}
