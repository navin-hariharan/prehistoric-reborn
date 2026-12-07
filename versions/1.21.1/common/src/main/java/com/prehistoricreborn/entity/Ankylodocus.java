package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Ankylodocus - a genetically engineered hybrid of Ankylosaurus and Diplodocus (Jurassic World: The Game, 2015; Jurassic
 * World Evolution's Secrets of Dr. Wu, 2018; Evolution 2's Secret Species Pack, 2024; Evolution 3): "the largest
 * bioengineered species ... sharp spikes on its back and a clubbed tail for defence; its defensive capabilities are
 * unrivalled". A ~28-block Diplodocus clad in an Ankylosaurus' armour, built on the shared sauropod body
 * ({@link SauropodDinosaur}: neck/tail hitboxes, browsing the tree tops, the thud, hand-feeding, the herd song...). Its own:
 * <ul>
 *   <li><b>The flail</b> ({@link ClubFightGoal}, {@link AnkylodocusClub}): the Ankylosaurus' tail club on the end of a
 *       Diplodocus' whip. It doesn't charge: it plants itself and turns its flank and back to the enemy, then swings -
 *       the tail curls round to the far side, a wave runs down all 15 joints and the club at the end of 12 blocks of
 *       tail arrives last and fastest, sweeping low across behind it. What the CLUB actually passes through (on the
 *       timeline the client animates) takes a crushing blow, is hurled the way it was travelling and gets a BROKEN
 *       BONE (each blow deepens it); a big predator struck on the leg STAGGERS. The thick of the tail it sweeps across
 *       on the way just knocks things aside (the Diplodocus' sweep).</li>
 *   <li><b>Chainmail armour</b> (JW: The Game: "like chainmail for this otherwise gentle giant"): osteoderms over the
 *       head, neck, back, flanks and tail - very high armour; blows from above and the sides are blunted and arrows
 *       mostly glance off the plates. Its BELLY is bare: something under it striking up hurts it far more.</li>
 *   <li><b>Spikes that bite back</b>: whatever bites or claws at it up close gets a mouthful of the spikes along its back,
 *       flanks and tail - hurt in turn, a predator torn and bleeding.</li>
 *   <li><b>The warning swing</b>: a predator prowling round it (not yet attacking) sees the club swung through the air
 *       with a bellow - ordinary predators usually think better of it and leave; a starving one or a lab hybrid does not.</li>
 *   <li><b>Unrivalled defence</b>: nothing hunts a healthy adult - only a starving lab hybrid, and only one that finds it
 *       alone and badly hurt. It stands its ground against everything, the hybrids included, and never flees. Its calves
 *       are prey like any calves.</li>
 *   <li><b>A heavy giant</b>: every footfall shakes the ground (dust, a camera tremble close by); too heavy for the
 *       Diplodocus' tripod, it only half-rears - to reach the leaves and for the stomp.</li>
 *   <li>A gentle giant otherwise (it is a herbivore, defensive, never a killer: no lab hybrid's temper - it was made a
 *       plant-eater): browses the tree tops (tree ferns and conifers: any leaves), crops ferns below; alone or in groups
 *       of up to three (Evolution); only from the lab - no natural spawns.</li>
 *   <li>Four colour schemes: Wu (Evolution: Secrets of Dr. Wu), Game (JW: The Game's green), Ironclad and Rust; a calf
 *       takes a parent's.</li>
 * </ul>
 */
public class Ankylodocus extends SauropodDinosaur {

    /** Renderer scale: ~27 blocks from the nose to the club, ~3.5 blocks at the hips, ~5.5 to the tips of the back spikes. */
    public static final float ANKYDOC_MODEL_SCALE = 1.7F;
    public static final String[] VARIANT_NAMES = {"wu", "game", "ironclad", "rust"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale, measured from the model (geometry_ankylodocus.py / AnkydocHarness). */
    private static final SauropodBody BODY = new SauropodBody(2.8F, 3.5F, 10.2F, 4.7F, 9.0F, 9.3F, 6.8F,
            -1.65F, 3.4F, -2.55F, 3.9F, 12.2F, 1.1F, 1.8F, 1.1F, 1.6F, 0.5F);
    private static final EntityDataAccessor<Boolean> DATA_CLUB_STANCE = SynchedEntityData.defineId(Ankylodocus.class, EntityDataSerializers.BOOLEAN);
    /** Entity events (vanilla's are all >= 0): a club swing to its left or right. */
    private static final byte EVENT_CLUB_LEFT = -50, EVENT_CLUB_RIGHT = -51;
    /** The root of the tail, behind the centre of the body (model units: tail1's pivot). */
    private static final float TAIL_BASE_Z = 24.0F;
    /** Where it wants its enemy for a swing: this many degrees off straight back, seen from the root of its tail... */
    private static final float CLUB_ANGLE = 40.0F;
    /** ...and this far from it (model units): on the ring the club sweeps through at the strike. */
    private static final float CLUB_RING;
    /** How high under it a blow counts as striking the belly (blocks, adult): the belly is ~2.3 blocks up. */
    private static final double BELLY_HEIGHT = 2.2D;

    static {
        float[] p = AnkylodocusClub.clubPoint(0.52F, 1, new float[3]);
        CLUB_RING = (float) Math.sqrt(p[0] * p[0] + (p[2] - TAIL_BASE_Z) * (p[2] - TAIL_BASE_Z));
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/ankylodocus/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the club swing in progress (ticks into it, -1 none; ticked on the server and, for the animation, on the
    //      client), its side (+1 its left); what it is aimed at and has struck; the facing it holds
    private int clubTicks = -1;
    private int clubSide = 1;
    @Nullable
    private LivingEntity clubTarget;
    private final List<LivingEntity> clubStruck = new ArrayList<>();
    private final float[][] points = AnkylodocusClub.newPoints();
    private final float[][] prevPoints = AnkylodocusClub.newPoints();
    private float clubYaw;
    private int clubCooldown;
    private boolean swingIsWarning;
    private int warnCooldown = 200;
    // ---- the spikes biting back
    private int lastSpikedId = -1;
    private int lastSpikedTick = -100;

    public Ankylodocus(EntityType<? extends Ankylodocus> type, Level level) {
        super(type, level);
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createAnkylodocusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 320.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 18.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** Its neck is carried out level (the Diplodocus'): a little bend takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 1.0F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new ClubFightGoal(this));          // (before the shared HerbivoreDefendGoal, 3)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLUB_STANCE, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Ankylodocus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isRearing() ? name + " (reared up)" : name;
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
        return ANKYDOC_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is tiny next to the adult (a sauropod egg was the size of a football). */
    @Override
    protected float babyFactor() {
        return 0.14F;
    }

    /** No arms to swipe with: the club, the weight, the rear-up stomp. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.0F;
    }

    /** Alone, in pairs or threes (Jurassic World Evolution 2: a social group of 1 - 3). */
    @Override
    public int maxHerdSize() {
        return 3;
    }

    @Override
    public double herdRadius() {
        return 32.0D;
    }

    /** Not territorial: it ignores players who leave it alone. */
    @Override
    public boolean territorial() {
        return false;
    }

    /** Leaves (tree ferns, conifers - any), ferns, and the usual plant food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SPRUCE_SAPLING) || stack.is(Items.MOSS_BLOCK);
    }

    /**
     * Unrivalled defence: a calf is prey like any calf; an adult only for a starving lab hybrid big enough to take on a
     * sauropod - and only when it finds it alone and badly hurt.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return super.isQuarryFor(predator);
        if (!predator.killsOnSight() || predator.getBbWidth() < 2.4F || !predator.isHungry()) return false;
        return this.getHealth() < this.getMaxHealth() * 0.25F && this.herdSize(32.0D) <= 1;
    }

    /** True blocks per adult block for this animal now (hatchlings are tiny; the SCALE attribute). */
    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    // =========================================================================== the chainmail armour, the spikes

    /**
     * Where the blow landed: on its belly (struck from underneath) or on the armour. The armour blunts blows from above
     * and the sides and turns arrows aside; damage that ignores armour (magic, starving, falling...) is unaffected.
     */
    private float armourFactor(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        if (from == null || source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_FALL)) return 1.0F;
        if (this.underBelly(from)) return 1.5F;                                 // the bare belly
        if (this.isBaby()) return 0.85F;                                       // (a calf's osteoderms are not yet fused)
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return 0.3F;              // arrows glance off the plates
        return 0.7F;
    }

    /** Is this point under the belly (between its legs, below the bare underside)? */
    private boolean underBelly(Vec3 from) {
        double dx = from.x - this.getX();
        double dz = from.z - this.getZ();
        return from.y < this.getY() + BELLY_HEIGHT * this.k() && dx * dx + dz * dz < Mth.square(this.getBbWidth() * 0.6D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        float factor = this.armourFactor(source);
        boolean deflected = factor <= 0.3F && source.is(DamageTypeTags.IS_PROJECTILE);
        if (factor > 1.0F) ModLog.debug("{} struck on the BELLY ({}x)", ModLog.who(this), ModLog.num(factor, 1));
        boolean result = super.hurt(source, amount * factor);
        if (deflected) {
            this.level().playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.8D, this.getZ(), SoundEvents.SHIELD_BLOCK,
                    SoundSource.NEUTRAL, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
        }
        if (result && this.isAlive() && factor <= 1.0F && IndominusConfig.ankydocSpikes()) this.spikesBiteBack(source, amount);
        return result;
    }

    /** A bite or a blow up close (not at the belly): the spikes along its back, flanks and tail hurt the attacker back. */
    private void spikesBiteBack(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof LivingEntity a) || source.getDirectEntity() != a || a == this || source.is(DamageTypes.THORNS)) return;
        if (a instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (this.distanceTo(a) > 4.0D + this.getBbWidth() + a.getBbWidth()) return;               // (melee reach only)
        if (a.getId() == this.lastSpikedId && this.tickCount - this.lastSpikedTick < 10) return;
        this.lastSpikedId = a.getId();
        this.lastSpikedTick = this.tickCount;
        float dmg = (float) IndominusConfig.ankydocSpikeDamage() + Math.min(5.0F, amount * 0.15F);
        if (this.isBaby()) dmg *= 0.3F;
        if (dmg <= 0.0F) return;
        ModLog.info("{} - {} gets a mouthful of SPIKES ({})", ModLog.who(this), ModLog.who(a), ModLog.num(dmg, 1));
        a.hurt(this.damageSources().thorns(this), dmg);
        if (a.isAlive() && a instanceof IndominusRex r && !r.isHerbivore() && !this.isBaby()) {
            a.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);    // torn on the spikes: it bleeds
        }
    }

    // =========================================================================== the flail: the club on the end of the whip

    /**
     * Swings the club (server): wind-up, the whip of the strike, follow-through - {@link AnkylodocusClub#DURATION} ticks
     * on the timeline the client animates (the side is sent with the start, as an entity event), planted and side-on
     * throughout. The club and the tail strike whatever they actually sweep through ({@link #tickClub}).
     *
     * @param target  what it swings at (may be null: a swing at whatever is there, or the warning)
     * @param side    +1 the club sweeps to its left, -1 to its right
     * @param warning a swing through the air at a prowling predator (the deterrent)
     */
    public void swingClub(@Nullable LivingEntity target, int side, boolean warning) {
        if (this.level().isClientSide() || this.clubTicks >= 0 || this.isRearing() || this.isDeadOrDying()) return;
        this.clubTicks = 0;
        this.clubSide = side >= 0 ? 1 : -1;
        this.clubTarget = target;
        this.swingIsWarning = warning;
        this.clubStruck.clear();
        this.clubYaw = this.getYRot();
        this.yBodyRot = this.clubYaw;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, this.clubSide > 0 ? EVENT_CLUB_LEFT : EVENT_CLUB_RIGHT);
        SoundEvent grunt = this.soundFor(warning ? IndominusAction.SNARL : IndominusAction.TAIL_WHIP);
        if (grunt != null) {
            this.playSound(grunt, this.volumeFor(IndominusAction.TAIL_WHIP), this.getVoicePitch() * (this.isBaby() ? 1.5F : 1.0F));
        }
        ModLog.info("{} swings its TAIL CLUB to the {}{}{}", ModLog.who(this), this.clubSide > 0 ? "left" : "right",
                target == null ? "" : " at " + ModLog.who(target), warning ? " - a WARNING" : "");
        this.useStamina(12.0F);
        this.clubCooldown = AnkylodocusClub.DURATION + 16 + this.random.nextInt(16) + (this.isExhausted() ? 30 : 0);
    }

    /** A swing is under way - on the server, or being drawn on the client. */
    public boolean isSwingingClub() {
        return this.clubTicks >= 0;
    }

    /** Client: progress 0..1 of the swing being drawn (-1: none), and its side. */
    public float clubProgress(float partialTick) {
        return this.clubTicks < 0 ? -1.0F : Math.min(1.0F, (this.clubTicks + partialTick) / AnkylodocusClub.DURATION);
    }

    public int clubSide() {
        return this.clubSide;
    }

    /** Facing side-on to its enemy, the club toward it (synced: the body holds still while the head watches it). */
    public boolean inClubStance() {
        return this.entityData.get(DATA_CLUB_STANCE);
    }

    void setClubStance(boolean stance) {
        if (stance != this.inClubStance()) this.entityData.set(DATA_CLUB_STANCE, stance);
    }

    /** The swing in progress (server): held still and side-on; the club and the tail strike what they sweep through. */
    private void tickClub() {
        if (this.clubCooldown > 0) this.clubCooldown--;
        if (this.clubTicks < 0) return;
        if (this.isDeadOrDying()) {
            this.endClub();
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        this.setYRot(this.clubYaw);
        this.yBodyRot = this.clubYaw;
        int k = this.clubTicks;
        float t0 = (k - 1.0F) / AnkylodocusClub.DURATION;
        float t1 = (float) k / AnkylodocusClub.DURATION;
        if (k >= 1 && t1 > AnkylodocusClub.HIT_FROM && t0 < AnkylodocusClub.HIT_TO) {
            this.sweepClub(Math.max(t0, AnkylodocusClub.HIT_FROM), Math.min(t1, AnkylodocusClub.HIT_TO));
        }
        if (k == Math.round(AnkylodocusClub.RELEASE * AnkylodocusClub.DURATION)) {          // the whoosh of the club going past
            Vec3 c = this.clubWorld(AnkylodocusClub.RELEASE, this.clubSide);
            this.level().playSound(null, c.x, c.y, c.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, this.isBaby() ? 0.4F : 2.0F,
                    this.isBaby() ? 1.2F : 0.45F);
        }
        if (++this.clubTicks > AnkylodocusClub.DURATION) this.endClub();
    }

    private void endClub() {
        if (this.swingIsWarning) this.deterPredators();
        this.clubTicks = -1;
        this.clubTarget = null;
        this.swingIsWarning = false;
        this.clubStruck.clear();
    }

    /** The club's centre in the world at progress t of a swing toward `side` (from where it stands, side-on). */
    private Vec3 clubWorld(float t, int side) {
        AnkylodocusClub.tailPoints(t, side, this.points);
        float[] c = this.points[AnkylodocusClub.JOINTS];
        return this.modelToWorld(c[0], c[1], c[2]);
    }

    /** A point of the model (model units: x its left, y down with the ground at 24, z back) in the world. */
    private Vec3 modelToWorld(float x, float y, float z) {
        double s = this.sizeScale() / 16.0D;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double lx = Mth.cos(yaw), lz = Mth.sin(yaw);             // its left
        double bx = Mth.sin(yaw), bz = -Mth.cos(yaw);            // straight back
        return new Vec3(this.getX() + (lx * x + bx * z) * s, this.getY() + (AnkylodocusClub.GROUND_Y - y) * s,
                this.getZ() + (lz * x + bz * z) * s);
    }

    /**
     * The club and the tail sweep from progress `from` to `to`: everything the club passes through is struck, what the
     * thick of the tail meets on the way is knocked aside (each once a swing; the club's blow first).
     */
    private void sweepClub(float from, float to) {
        double s = this.sizeScale() / 16.0D;
        double reach = 150.0D * s;
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 3.0D, reach),
                this::clubCanStrike);
        if (near.isEmpty()) return;
        double rw = AnkylodocusClub.CLUB_HALF_WIDTH * s + 0.1D;
        double rh = AnkylodocusClub.CLUB_HALF_HEIGHT * s + 0.15D;
        Vec3 base = this.modelToWorld(0.0F, -12.0F, TAIL_BASE_Z);         // the root of the tail (for walls in the way)
        AnkylodocusClub.tailPoints(from, this.clubSide, this.prevPoints);
        int steps = 8;
        int n = AnkylodocusClub.JOINTS;
        for (int i = 1; i <= steps; i++) {
            float t = from + (to - from) * i / steps;
            AnkylodocusClub.tailPoints(t, this.clubSide, this.points);
            // the club: what it passes through takes the blow
            Vec3 a = this.modelToWorld(this.prevPoints[n][0], this.prevPoints[n][1], this.prevPoints[n][2]);
            Vec3 b = this.modelToWorld(this.points[n][0], this.points[n][1], this.points[n][2]);
            for (LivingEntity e : near) {
                if (this.clubStruck.contains(e) || !e.isAlive()) continue;
                AABB box = e.getBoundingBox().inflate(rw, rh, rw);
                if (!box.contains(b) && box.clip(a, b).isEmpty()) continue;
                if (!this.strikeClear(base, e)) continue;
                this.clubStruck.add(e);
                this.clubHit(e, b.subtract(a), b);
            }
            // the thick of the tail, from the 4th joint out: a shove
            for (int j = 3; j < n; j++) {
                Vec3 p = this.modelToWorld(this.points[j][0], this.points[j][1], this.points[j][2]);
                Vec3 q = this.modelToWorld(this.points[j + 1 < n ? j + 1 : n][0], this.points[j + 1 < n ? j + 1 : n][1],
                        this.points[j + 1 < n ? j + 1 : n][2]);
                double hw = AnkylodocusClub.TAIL_HALF_WIDTH[j] * s + 0.1D;
                for (LivingEntity e : near) {
                    if (this.clubStruck.contains(e) || !e.isAlive()) continue;
                    AABB box = e.getBoundingBox().inflate(hw, hw, hw);
                    if (!box.contains(p) && box.clip(p, q).isEmpty()) continue;
                    if (!this.strikeClear(base, e)) continue;
                    this.clubStruck.add(e);
                    Vec3 pp = this.modelToWorld(this.prevPoints[j][0], this.prevPoints[j][1], this.prevPoints[j][2]);
                    this.tailShove(e, p.subtract(pp));
                }
            }
            for (int j = 0; j <= n; j++) System.arraycopy(this.points[j], 0, this.prevPoints[j], 0, 3);
        }
    }

    /** What the club may strike: its target, its enemies - never its own kind, calves or friend; nothing at all on a warning. */
    private boolean clubCanStrike(LivingEntity e) {
        if (e == this || !e.isAlive() || this.isFriend(e) || this.swingIsWarning) return false;     // (a warning strikes nothing)
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r && this.isSameSpecies(r)) return false;
        return e == this.clubTarget || e == this.getTarget() || this.isHuntable(e);
    }

    /**
     * The club lands: a crushing blow, the victim hurled the way the club was travelling, a BROKEN BONE (each blow
     * deepens it) - and a big predator struck on the leg STAGGERS.
     */
    private void clubHit(LivingEntity e, Vec3 sweep, Vec3 at) {
        ModLog.info("{} TAIL CLUB hits {}", ModLog.who(this), ModLog.who(e));
        float before = e.getHealth() + e.getAbsorptionAmount();
        this.hurtOne(e, 1.9F, 0.0F);                                     // (thrown below, along the swing)
        boolean landed = !e.isAlive() || e.getHealth() + e.getAbsorptionAmount() < before;
        if (!landed) return;
        this.level().playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL,
                this.isBaby() ? 0.5F : 2.2F, this.isBaby() ? 1.3F : 0.4F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, this.isBaby() ? 3 : 16, 0.4D, 0.4D, 0.4D, 0.25D);
            if (!this.isBaby()) sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (!e.isAlive() || this.isBaby()) return;
        // hurled the way the club was travelling, and out from the animal
        Vec3 out = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
        Vec3 along = new Vec3(sweep.x, 0.0D, sweep.z);
        Vec3 dir = (along.lengthSqr() > 1.0E-6D ? along.normalize().scale(0.75D) : Vec3.ZERO)
                .add(out.lengthSqr() > 1.0E-6D ? out.normalize().scale(0.5D) : Vec3.ZERO);
        if (dir.lengthSqr() > 1.0E-6D) {
            dir = dir.normalize();
            e.knockback(2.4F, -dir.x, -dir.z);
            e.push(0.0D, 0.25D, 0.0D);
            e.hurtMarked = true;
        }
        if (IndominusConfig.ankydocClubBreaksBones()) {
            MobEffectInstance old = e.getEffect(ModEffects.BROKEN_BONE.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            e.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 260 + 80 * lvl, lvl), this);
            if (e instanceof IndominusRex big && !big.isHerbivore() && !big.isBaby()) {
                ModLog.info("{} STAGGERS - its leg struck by the club", ModLog.who(big));
                big.playAction(IndominusAction.STAGGER);
            }
        }
    }

    /** The thick of the tail sweeping across: knocked aside (the Diplodocus' sweep, not the club's blow). */
    private void tailShove(LivingEntity e, Vec3 sweep) {
        ModLog.info("{} TAIL SWEEP knocks {} aside", ModLog.who(this), ModLog.who(e));
        this.hurtOne(e, 0.5F, 0.0F);
        if (!e.isAlive() || this.isBaby()) return;
        Vec3 along = new Vec3(sweep.x, 0.0D, sweep.z);
        if (along.lengthSqr() > 1.0E-6D) {
            along = along.normalize();
            e.knockback(1.4F, -along.x, -along.z);
            e.hurtMarked = true;
        }
    }

    // ---- aiming: where the target is, seen from the root of its tail

    /** Where the target is relative to the root of the tail: {sideways (+ = its left), back, height} in model units. */
    private float[] fromTailBase(Entity e) {
        double s = this.sizeScale() / 16.0D;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
        float x = (float) ((dx * Mth.cos(yaw) + dz * Mth.sin(yaw)) / s);
        float z = (float) ((dx * Mth.sin(yaw) - dz * Mth.cos(yaw)) / s);
        return new float[] {x, z - TAIL_BASE_Z, (float) ((e.getY() - this.getY()) / s)};
    }

    /**
     * Which way would a swing land on it from where it stands: +1 (to its left), -1 (to its right) or 0 (out of reach).
     * Follows the club's real path (AnkylodocusClub) through the striking part of the swing, at the target's height.
     */
    public int clubSideFor(LivingEntity target) {
        if (!target.isAlive() || this.isRearing()) return 0;
        float[] rel = this.fromTailBase(target);
        int first = rel[0] > 0.0F ? 1 : rel[0] < 0.0F ? -1 : this.clubSide;
        if (Math.abs(rel[0]) < 8.0F) first = -this.clubSide;        // straight behind: back and forth, left then right
        for (int side : new int[] {first, -first}) {
            if (this.clubPathReaches(target, rel, side)) return side;
        }
        return 0;
    }

    private boolean clubPathReaches(LivingEntity target, float[] rel, int side) {
        double s = this.sizeScale() / 16.0D;
        float half = (float) (target.getBbWidth() * 0.5D / s) + AnkylodocusClub.CLUB_HALF_WIDTH;
        float bottom = rel[2], top = rel[2] + (float) (target.getBbHeight() / s);
        float[] p = new float[3];
        for (int i = 0; i <= 10; i++) {
            float t = AnkylodocusClub.HIT_FROM + (AnkylodocusClub.HIT_TO - AnkylodocusClub.HIT_FROM) * i / 10.0F;
            AnkylodocusClub.clubPoint(t, side, p);
            float dx = p[0] - rel[0], dz = p[2] - TAIL_BASE_Z - rel[1];
            float height = AnkylodocusClub.GROUND_Y - p[1];
            if (dx * dx + dz * dz <= half * half && height + AnkylodocusClub.CLUB_HALF_HEIGHT >= bottom
                    && height - AnkylodocusClub.CLUB_HALF_HEIGHT <= top) return true;
        }
        return false;
    }

    /** Is it within the swing of the club (either way)? */
    @Override
    public boolean canWhip(LivingEntity target) {
        return this.clubSideFor(target) != 0;
    }

    /**
     * Turns (planted, pivoting on its feet) so the target is off its flank behind it, where the club comes round to -
     * on the given side. Returns how many degrees it still has to turn.
     */
    float turnFlankToward(LivingEntity target, int side, float maxStep) {
        float yaw = this.getYRot();
        double s = this.sizeScale() / 16.0D;
        double bx = this.getX() + Mth.sin(yaw * Mth.DEG_TO_RAD) * TAIL_BASE_Z * s;
        double bz = this.getZ() - Mth.cos(yaw * Mth.DEG_TO_RAD) * TAIL_BASE_Z * s;
        float bearing = (float) (Mth.atan2(target.getZ() - bz, target.getX() - bx) * Mth.RAD_TO_DEG) - 90.0F;
        float want = bearing - 180.0F - side * CLUB_ANGLE;
        float next = Mth.approachDegrees(yaw, want, maxStep);
        this.setYRot(next);
        this.yBodyRot = next;
        return Mth.wrapDegrees(want - next);
    }

    /** How far the target is from the ring the club sweeps (model units; - inside it, too close to the hips). */
    float clubRingError(LivingEntity target) {
        float[] rel = this.fromTailBase(target);
        double s = this.sizeScale() / 16.0D;
        float r = (float) Math.sqrt(rel[0] * rel[0] + rel[1] * rel[1]) - (float) (target.getBbWidth() * 0.5D / s);
        return r - CLUB_RING;
    }

    @Override
    public boolean isAttacking() {
        return super.isAttacking() || this.clubTicks >= 0;
    }

    /** No other action starts over a swing (the swing itself holds it still: tickClub). */
    @Override
    public boolean isActionLocked() {
        return super.isActionLocked() || this.clubTicks >= 0 && !this.level().isClientSide();
    }

    /** Every tail swing is the club swing; every other attack as usual (the "headbutt" up close: the rear-up stomp). */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (action == IndominusAction.TAIL_WHIP) {
            if (this.isAttacking() || this.isRearing()) return;
            int side = this.clubSideFor(target);
            this.swingClub(target, side != 0 ? side : this.fromTailBase(target)[0] >= 0.0F ? 1 : -1, false);
            return;
        }
        super.startAttack(action, target);
    }

    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.TAIL_WHIP && !this.level().isClientSide()) {
            this.swingClub(null, this.random.nextBoolean() ? 1 : -1, false);
            return;
        }
        super.playAction(action);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CLUB_LEFT || id == EVENT_CLUB_RIGHT) {
            this.clubTicks = 0;
            this.clubSide = id == EVENT_CLUB_LEFT ? 1 : -1;
            return;
        }
        super.handleEntityEvent(id);
    }

    /** Side-on and swinging, the body stays put while the head watches the enemy (vanilla turns the body to the head). */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new StanceBodyControl(this);
    }

    // =========================================================================== the warning swing

    /**
     * A predator coming: the herd brain alarms and squares up; an Ankylodocus also warns it off - the club swung through
     * the air toward it with a bellow. Ordinary predators usually think better of it (deterPredators).
     */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isBaby() || this.warnCooldown > 0 || this.getTarget() != null || !IndominusConfig.ankydocWarningSwing()) return;
        if (this.isActionLocked() || this.isAttacking() || this.isRearing()) return;
        float[] rel = this.fromTailBase(predator);
        this.swingClub(predator, rel[0] >= 0.0F ? 1 : -1, true);
        this.warnCooldown = 300 + this.random.nextInt(200);
    }

    /** After a warning swing: ordinary predators prowling round it usually give up (not starving ones, never hybrids). */
    private void deterPredators() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                p -> p.isAlive() && !p.isHerbivore() && !p.isBaby() && !p.killsOnSight())) {
            LivingEntity quarry = p.getTarget();
            boolean herd = quarry instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (quarry != null && !herd) continue;
            float chance = p.isHungry() ? 0.35F : 0.8F;
            if (this.random.nextFloat() < chance) {
                ModLog.info("{} is DETERRED by {}'s club", ModLog.who(p), ModLog.who(this));
                if (quarry != null) {
                    p.setTarget(null);
                    p.ignoreTarget(quarry, 600);
                }
                p.ignoreTarget(this, 600);
            }
        }
    }

    // =========================================================================== the ground shakes

    /** Client, on each footfall of an adult: dust at its feet, the camera of anyone close by trembles. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        if (this.level().isClientSide() && !this.isBaby() && IndominusConfig.ankydocGroundShake()) {
            SauropodDinosaur.thudListener.accept(this, 0.25F + 0.25F * strength);
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                double r = this.getBbWidth() * 0.5D;
                for (int i = 0; i < 8; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + Math.cos(a) * r,
                            this.getY() + 0.1D, this.getZ() + Math.sin(a) * r, (this.random.nextDouble() - 0.5D) * 0.2D, 0.15D,
                            (this.random.nextDouble() - 0.5D) * 0.2D);
                }
            }
        }
        return this.footstepSound();
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.clubTicks >= 0 && ++this.clubTicks > AnkylodocusClub.DURATION) this.clubTicks = -1;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.warnCooldown > 0) this.warnCooldown--;
        this.tickClub();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.ankydocNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.ankydocMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.ankydocAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.ankydocArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Ankylodocus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ankylodocus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ankylodocus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ANKYLODOCUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ankylodocus baby = ModEntities.ANKYLODOCUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ankylodocus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever made in the lab and hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAnkylodocusSpawnRules(EntityType<Ankylodocus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Ankylodocus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.ANKYDOC_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.ANKYDOC_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        boolean calf = this.isBaby();
        return switch (action) {
            case ROAR -> calf ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> calf ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> calf ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_THREAT.get();
            case STOMP, STAGGER -> ModSounds.ANKYDOC_STEP.get();
            case CHIRP -> ModSounds.ANKYDOC_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> calf ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> 3.0F;
            case TAIL_WHIP -> 2.5F;
            case RUMBLE -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** A bellow, not a predator's roar: it doesn't freeze players. */
    @Override
    protected boolean roarShakesPlayers() {
        return false;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.ANKYDOC_RUMBLE.get();
    }

    @Override
    protected float softAmbientShare() {
        return 0.5F;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ANKYDOC_CALF.get() : ModSounds.ANKYDOC_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ANKYDOC_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 2.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ANKYDOC_STEP.get();
    }

    /** The heaviest footfalls after the Dreadnoughtus'. */
    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 1.8F;
    }

    // =========================================================================== goals

    /**
     * Side-on and swinging: the body stays where the animal turned it (the server's facing) while the head turns to
     * watch the enemy over its shoulder - vanilla would swing a standing mob's body round to wherever its head looks.
     */
    static final class StanceBodyControl extends BodyRotationControl {
        private final Ankylodocus rex;

        StanceBodyControl(Ankylodocus rex) {
            super(rex);
            this.rex = rex;
        }

        @Override
        public void clientTick() {
            if (this.rex.inClubStance() || this.rex.isSwingingClub()) {
                this.rex.yBodyRot = this.rex.getYRot();
                this.rex.yHeadRot = Mth.rotateIfNecessary(this.rex.yHeadRot, this.rex.yBodyRot, (float) this.rex.getMaxHeadYRot());
                return;
            }
            super.clientTick();
        }
    }

    /**
     * Fighting back with the flail (it replaces the shared HerbivoreDefendGoal for an adult): it doesn't charge or chase.
     * It closes in; once the enemy is near it plants itself and turns its flank and back to it - pivoting on its feet,
     * edging forward or backing up until the enemy stands on the ring the club sweeps through, 10 blocks and more behind
     * it - and swings, toward the side the enemy is on (straight behind: back and forth). Something right in front of it
     * gets the rear-up stomp. Like every herbivore it drives the enemy off rather than hunting it down: once it is far
     * from where the fight started, or out of sight a while, it bellows and lets it go.
     */
    static final class ClubFightGoal extends Goal {
        private final Ankylodocus rex;
        private Vec3 home = Vec3.ZERO;
        private int unseen;
        private int repath;
        private int stompCooldown;
        /** Ticks close to the enemy without a swing (it is out of reach: up on a ledge, flying...). */
        private int stalemate;

        ClubFightGoal(Ankylodocus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.rex.getTarget();
            return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isRetreating() && !this.rex.isFleeing()
                    && !this.rex.isInWater() && this.rex.getBehaviourState() != IndominusState.SUBMIT
                    && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.home = this.rex.position();
            this.unseen = 0;
            this.repath = 0;
            this.stalemate = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.SNARL);      // the warning bellow: here it comes
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.rex.getTarget();
            if (t == null) return;
            if (this.stompCooldown > 0) this.stompCooldown--;
            this.unseen = this.rex.hasLineOfSight(t) ? 0 : this.unseen + 1;
            float s = this.rex.sizeScale() / ANKYDOC_MODEL_SCALE;
            double chase = 32.0D * s;
            if (this.unseen > 160 || this.stalemate > 300
                    || t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 16.0D * 16.0D
                    || this.rex.distanceToSqr(t) > 56.0D * 56.0D) {
                ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
                this.rex.setTarget(null);
                this.rex.setClubStance(false);
                if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
                return;
            }
            this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (this.rex.isSwingingClub()) {                       // planted for the swing (tickClub holds it)
                this.rex.setClubStance(true);
                this.stalemate = 0;
                return;
            }
            if (this.rex.isAttacking() || this.rex.isRearing()) return;     // (the stomp)
            double dist = Math.sqrt(this.rex.distanceToSqr(t.getX(), this.rex.getY(), t.getZ())) - t.getBbWidth() * 0.5D;
            // in the club's path: swing (toward the side it is on)
            int side = this.rex.clubSideFor(t);
            if (side != 0) {
                this.rex.setClubStance(true);
                this.rex.getNavigation().stop();
                if (this.rex.clubCooldown <= 0) this.rex.swingClub(t, side, false);
                return;
            }
            // right in front of it: up on its hind legs and down on it (the shared sauropod stomp)
            if (dist < 6.0D * s && this.stompCooldown <= 0 && this.rex.isFacing(t.getX(), t.getZ(), 40.0F)) {
                this.rex.getNavigation().stop();
                this.rex.startAttack(IndominusAction.HEADBUTT, t);
                this.stompCooldown = 60 + this.rex.getRandom().nextInt(30);
                return;
            }
            // near: plant itself and turn its flank and back to it, then get the distance right
            if (dist < 20.0D * s) {
                this.stalemate++;
                this.rex.setClubStance(true);
                this.rex.getNavigation().stop();
                float[] rel = this.rex.fromTailBase(t);
                int toward = rel[0] > 0.0F ? 1 : -1;
                float left = this.rex.turnFlankToward(t, toward, 4.0F);
                if (Math.abs(left) < 35.0F) {
                    float ring = this.rex.clubRingError(t);
                    if (ring < -10.0F) {
                        this.rex.getMoveControl().strafe(0.7F, 0.0F);       // too close in to the hips: walk on a little
                    } else if (ring > 6.0F) {
                        this.rex.getMoveControl().strafe(-0.6F, 0.0F);      // short of the club: back up toward it
                    }
                }
                return;
            }
            // far: go to it
            this.stalemate = 0;
            this.rex.setClubStance(false);
            if (--this.repath <= 0) {
                this.repath = 15;
                this.rex.getNavigation().moveTo(t, SPEED_TROT);
            }
        }

        @Override
        public void stop() {
            this.rex.setClubStance(false);
            this.rex.getNavigation().stop();
        }
    }
}
