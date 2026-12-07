package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Mamenchisaurus - the longest neck of any animal that ever lived (Late Jurassic Sichuan, China): about HALF of its ~26
 * blocks at the true scale, nineteen neck vertebrae, carried rising forward with the head ~10 blocks up and ~13 in front
 * of it. Built on the shared sauropod body ({@link SauropodDinosaur}: neck/tail hitboxes, rearing, the thud,
 * hand-feeding, the sneeze, the herd song...). Its own:
 * <ul>
 *   <li><b>The long reach</b>: it feeds over a huge area from one spot - standing still, the neck swings out to plants
 *       up to ~14 blocks away in a wide arc in front and to the sides; it reaches ACROSS what it can't walk over: from a
 *       river bank it feeds on the far bank, over a ravine, over a fence or a wall. (Real life: the point of so long a
 *       neck was to crop a wide circle of plants without moving the heavy body.)</li>
 *   <li><b>Bamboo</b>: its favourite food (and the horsetails, ferns and cycads of its time): it crops whole stalks
 *       from the top of a bamboo grove, eats bamboo from your hand, and a mouthful of bamboo does it more good than
 *       anything else.</li>
 *   <li><b>The tail club</b> (its Sichuan relatives Omeisaurus and Shunosaurus had one): the tail swing ends in a small
 *       bony club - what the club catches is struck hard (bones broken, a big hunter staggered); the thick of the tail
 *       just shoves.</li>
 *   <li><b>The lookout</b>: from ~10 blocks up it sees a long way (it keeps watch over 56 blocks); a predator it spots
 *       sets off its alarm bellow, which warns EVERY plant-eater round about, not just its own herd (Jurassic World
 *       Evolution's mixed paddocks; The Lost World's plains herds).</li>
 *   <li><b>The roundup</b> (The Lost World: the InGen hunters' vehicles tearing through the herd, the bike ridden
 *       between its legs): riders and vehicles racing through the herd, or under its belly, panic it - it rears up and
 *       bellows and the whole herd STAMPEDES away, trampling whatever small stands in the way; it runs rather than
 *       fights. Fire and explosions do the same.</li>
 *   <li><b>Calves under the herd</b>: a hatchling in danger runs to the nearest adult and keeps under its belly - and
 *       a hunter can't get at it there.</li>
 *   <li>Four colour schemes: Sorna (The Lost World), Sichuan, Bamboo and Monsoon; a calf takes a parent's.</li>
 * </ul>
 */
public class Mamenchisaurus extends SauropodDinosaur {

    /** Renderer scale: ~26 blocks from the nose to the club, ~3.5 blocks at the hips, the head ~10 blocks up. */
    public static final float MAMEN_MODEL_SCALE = 1.7F;
    public static final String[] VARIANT_NAMES = {"sorna", "sichuan", "bamboo", "monsoon"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale, measured from the model (geometry_mamenchisaurus.py / MamenHarness). */
    private static final SauropodBody BODY = new SauropodBody(2.55F, 3.75F, 13.5F, 9.9F, 14.0F, 11.0F, 13.0F,
            -1.6F, 3.45F, -2.7F, 3.85F, 8.9F, 2.2F, 1.5F, 1.1F, 1.5F, 0.5F);
    private static final EntityDataAccessor<Float> DATA_NECK_YAW = SynchedEntityData.defineId(Mamenchisaurus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_STAMPEDE = SynchedEntityData.defineId(Mamenchisaurus.class, EntityDataSerializers.BOOLEAN);
    /** Where the club starts (fraction of the tail's reach): beyond it a tail hit is a club hit. */
    private static final float CLUB = 0.62F;

    // ---- the lookout
    private int sentinelCooldown = 100;
    // ---- the stampede (the roundup)
    private int stampedeTicks;
    private Vec3 stampedeFrom = Vec3.ZERO;
    private int trampleCooldown;
    private int roundupScan;
    private int fireScan;
    // ---- client
    public float neckYawAnim, neckYawAnimO;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mamenchisaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mamenchisaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Mamenchisaurus(EntityType<? extends Mamenchisaurus> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createMamenchisaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 260.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** The neck rises forward at ~35 degrees: less bend than a Brachiosaurus' to reach the ground, more than a Diplodocus'. */
    @Override
    public float neckDownBend() {
        return 1.22F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new StampedeGoal(this));
        this.goalSelector.addGoal(1, new CalfShelterGoal(this));
        this.goalSelector.addGoal(6, new ReachFeedGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_NECK_YAW, 0.0F);
        builder.define(DATA_STAMPEDE, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Mamenchisaurus";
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
        return MAMEN_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is tiny next to the adult (a sauropod egg was the size of a football). */
    @Override
    protected float babyFactor() {
        return 0.14F;
    }

    /** No arms to swipe with: the tail club, the weight, the rear-up stomp. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.0F;
    }

    @Override
    public int maxHerdSize() {
        return 10;
    }

    @Override
    public double herdRadius() {
        return 28.0D;
    }

    /** It sees a long way from up there: the lookout of the plains. */
    @Override
    public double watchRange() {
        return IndominusConfig.mamenSentinel() ? 56.0D : 40.0D;
    }

    /** Bamboo (its favourite), sugar cane, leaves, and the usual plant food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.BAMBOO) || stack.is(Items.SUGAR_CANE) || super.isFood(stack);
    }

    /** True blocks per adult block for this animal now (hatchlings are tiny; the SCALE attribute). */
    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    private Vec3 along(float forward, float up) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float k = this.k();
        return new Vec3(this.getX() - Mth.sin(yaw) * forward * k, this.getY() + up * k, this.getZ() + Mth.cos(yaw) * forward * k);
    }

    /** How far out the neck reaches its head to feed (blocks, now). */
    public double neckReachBlocks() {
        return BODY.lowF() * this.k();
    }

    // =========================================================================== the tail club

    /** The club, at rest. */
    public Vec3 clubPoint() {
        return this.along(BODY.tailF() - BODY.tailLength(), BODY.tailTipU());
    }

    private double tailReach() {
        return (BODY.tailLength() + 2.0D) * this.k();
    }

    /** Within the sweep of the tail: behind it and to the sides, as far as the club reaches. */
    @Override
    public boolean canWhip(LivingEntity target) {
        if (!target.isAlive() || target == this) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        if (dist > this.tailReach() || Math.abs(target.getY() - this.getY()) > 4.0D * this.k() + 1.0D) return false;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + 180.0F);
        if (Math.abs(diff) > (dist < 3.0D * this.k() ? 110.0F : 80.0F)) return false;
        return this.strikeClear(this.along(BODY.tailF(), BODY.tailU()), target);
    }

    /** The tail lands: the thick of it shoves; the CLUB at its end strikes hard - bones break, a big hunter staggers. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action != IndominusAction.TAIL_WHIP) {
            super.resolveAttack(action, target);
            return;
        }
        double reach = this.tailReach();
        boolean clubbed = false;
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach + 1.0D, 3.0D, reach + 1.0D),
                e -> e != this && e.isAlive() && (e == target || this.isHuntable(e))
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity e : hits) {
            if (!this.canWhip(e)) continue;
            double d = Math.sqrt(e.distanceToSqr(this.getX(), e.getY(), this.getZ())) - e.getBbWidth() * 0.5D;
            if (!this.isBaby() && d > reach * CLUB) {
                this.clubHit(e);
                clubbed = true;
            } else {
                ModLog.info("{} TAIL SWEEP hits {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 0.9F, 2.2F);
            }
        }
        if (clubbed && this.level() instanceof ServerLevel sl) {
            Vec3 c = this.clubPoint();
            SoundEvent crack = VanillaSounds.get("entity.zombie.attack_wooden_door");
            if (crack != null) this.level().playSound(null, c.x, c.y, c.z, crack, this.getSoundSource(), 2.0F, 0.6F);
            SoundEvent bone = VanillaSounds.get("block.bone_block.break");
            if (bone != null) this.level().playSound(null, c.x, c.y, c.z, bone, this.getSoundSource(), 2.5F, 0.7F);
            sl.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 14, 0.5D, 0.4D, 0.5D, 0.2D);
        }
    }

    private void clubHit(LivingEntity e) {
        ModLog.info("{} TAIL CLUB hits {}", ModLog.who(this), ModLog.who(e));
        this.hurtOne(e, 1.8F, 3.0F);
        if (!e.isAlive()) return;
        Vec3 side = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
        if (side.lengthSqr() > 1.0E-4D) side = side.normalize();
        e.push(side.x * 0.6D, 0.3D, side.z * 0.6D);
        e.hurtMarked = true;
        if (!IndominusConfig.mamenTailClub()) return;
        MobEffectInstance old = e.getEffect(ModEffects.BROKEN_BONE.delegate());
        int lvl = old == null ? 0 : Math.min(1, old.getAmplifier() + 1);
        e.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 200 + 60 * lvl, lvl), this);
        if (e instanceof Player) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0), this);
        if (e instanceof IndominusRex big && !big.isHerbivore() && !big.isBaby() && !big.isActionLocked()) {
            ModLog.info("{} STAGGERS - struck by the club", ModLog.who(big));
            big.playAction(IndominusAction.STAGGER);
        }
    }

    // =========================================================================== the lookout: the alarm for every plant-eater

    /** A predator spotted from up there: the herd brain's alarm, and its bellow warns every plant-eater round about. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isBaby() || this.sentinelCooldown > 0 || !IndominusConfig.mamenSentinel()) return;
        this.sentinelCooldown = 300 + this.random.nextInt(200);
        ModLog.info("{} keeps the LOOKOUT: bellows the alarm at {}", ModLog.who(this), ModLog.who(predator));
        this.playSound(ModSounds.MAMEN_ALARM.get(), 5.0F, 0.95F + this.random.nextFloat() * 0.1F);
        int warned = 0;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(48.0D, 12.0D, 48.0D),
                h -> h != this && h.isAlive() && !this.isSameSpecies(h))) {
            if (h.fleesFromPredators() || h.isLethargic()) h.fleeFrom(predator, 160);
            else h.watch(predator);
            warned++;
        }
        if (warned > 0) ModLog.info("{}'s alarm warns {} other plant-eaters", ModLog.who(this), warned);
    }

    // =========================================================================== the roundup (The Lost World): the stampede

    public boolean isStampeding() {
        return this.level().isClientSide() ? this.entityData.get(DATA_STAMPEDE) : this.stampedeTicks > 0;
    }

    /** Riders, vehicles, fire, a blast: the herd runs together, away from it. */
    public void startStampede(@Nullable Vec3 from) {
        if (from == null || !IndominusConfig.mamenRoundupPanic() || this.stampedeTicks > 0 || !this.isAlive()) return;
        ModLog.info("{} STAMPEDES away from {}", ModLog.who(this), ModLog.pos(from));
        this.stampedeTicks = 160 + this.random.nextInt(80);
        this.stampedeFrom = from;
        this.entityData.set(DATA_STAMPEDE, true);
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() != null) this.setTarget(null);           // it runs rather than fights
        if (!this.isActionLocked()) this.playAction(this.isBaby() ? IndominusAction.CHIRP : IndominusAction.ROAR, true);
        for (Mamenchisaurus m : this.level().getEntitiesOfClass(Mamenchisaurus.class, this.getBoundingBox().inflate(32.0D),
                m -> m != this && m.isAlive() && m.stampedeTicks <= 0)) {
            m.startStampede(from);
        }
    }

    /**
     * Every half second: a rider or a vehicle racing through the herd - or right under its belly (the bike between its
     * legs) - panics it. Not the player it imprinted on, and not someone riding at a walk.
     */
    private void tickRoundup() {
        if (--this.roundupScan > 0) return;
        this.roundupScan = 10;
        if (this.stampedeTicks > 0 || this.isBaby() || !IndominusConfig.mamenRoundupPanic()) return;
        AABB belly = this.getBoundingBox().inflate(0.5D, 0.0D, 0.5D);
        double range = 10.0D * this.k() + 2.0D;
        for (Entity e : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(range, 4.0D, range),
                e -> e.isAlive() && !e.getPassengers().isEmpty())) {
            Entity rider = e.getFirstPassenger();
            if (rider == null || this.isFriend(rider) || rider instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (rider instanceof IndominusRex r && this.isSameSpecies(r)) continue;
            Vec3 v = e.getDeltaMovement();
            double speed = v.horizontalDistance();
            boolean under = e.getBoundingBox().intersects(belly);
            if (speed < (under ? 0.12D : 0.25D)) continue;
            ModLog.info("{} is PANICKED by {} riding {}", ModLog.who(this), rider.getName().getString(),
                    under ? "under its belly" : "through the herd");
            if (under) this.beginRear(RearMode.CALL, null, 10);
            this.startStampede(e.position());
            return;
        }
    }

    private void tickStampede() {
        if (this.trampleCooldown > 0) this.trampleCooldown--;
        if (--this.fireScan <= 0) {
            this.fireScan = 40;
            if (IndominusConfig.mamenRoundupPanic() && this.stampedeTicks <= 0 && (this.isOnFire() || this.isInLava())) {
                this.startStampede(this.position().add(this.random.nextGaussian(), 0.0D, this.random.nextGaussian()));
            }
        }
        if (this.stampedeTicks <= 0) return;
        if (--this.stampedeTicks <= 0) {
            this.entityData.set(DATA_STAMPEDE, false);
            return;
        }
        // bowling over whatever smaller stands in its way
        if (this.isBaby() || this.trampleCooldown > 0 || this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) return;
        Vec3 dir = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize();
        AABB ahead = this.getBoundingBox().move(dir.scale(1.5D)).inflate(0.4D, 0.0D, 0.4D);
        float mine = this.getBbWidth() * this.getBbHeight();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, ahead,
                e -> e != this && e.isAlive() && !(e instanceof Mamenchisaurus) && !this.isFriend(e)
                        && e.getBbWidth() * e.getBbHeight() < mine * 0.5F && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            ModLog.info("{} tramples {} in the stampede", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 0.5F, 2.2F);
            e.push(dir.x * 0.8D, 0.4D, dir.z * 0.8D);
            e.hurtMarked = true;
            this.trampleCooldown = 10;
        }
    }

    /** While it stampedes it doesn't turn to fight. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        return this.stampedeTicks <= 0 && super.isHuntable(e);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isAlive()
                && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION))) {
            Vec3 from = source.getSourcePosition();
            this.startStampede(from != null ? from : this.position().add(this.random.nextGaussian(), 0.0D, this.random.nextGaussian()));
        }
        return r;
    }

    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide()) return;
        if (kind == SoundKind.EXPLOSION && this.position().distanceTo(pos) < 48.0D) this.startStampede(pos);
    }

    // =========================================================================== calves keep under the adults

    /** A calf standing under an adult's belly. */
    public boolean isSheltered() {
        if (!this.isBaby()) return false;
        AABB me = this.getBoundingBox();
        return !this.level().getEntitiesOfClass(Mamenchisaurus.class, me.inflate(4.0D, 2.0D, 4.0D),
                m -> m.isAlive() && !m.isBaby() && m.getBoundingBox().inflate(0.3D, 0.0D, 0.3D).contains(this.getX(), m.getY() + 0.1D, this.getZ())).isEmpty();
    }

    /** A calf sheltering under an adult can't be got at - unless the hunter is right on it. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (IndominusConfig.mamenCalvesShelter() && this.isSheltered() && predator.distanceTo(this) > 2.5D) return false;
        return super.isQuarryFor(predator);
    }

    @Nullable
    private Mamenchisaurus nearestAdult(double range) {
        Mamenchisaurus best = null;
        double bestD = range * range;
        for (Mamenchisaurus m : this.level().getEntitiesOfClass(Mamenchisaurus.class, this.getBoundingBox().inflate(range),
                m -> m.isAlive() && !m.isBaby())) {
            double d = m.distanceToSqr(this);
            if (d < bestD) {
                bestD = d;
                best = m;
            }
        }
        return best;
    }

    /** A calf in danger runs to the nearest adult and keeps under its belly, moving with it. */
    static final class CalfShelterGoal extends Goal {
        private final Mamenchisaurus rex;
        @Nullable
        private Mamenchisaurus adult;
        private int ticks;

        CalfShelterGoal(Mamenchisaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || !IndominusConfig.mamenCalvesShelter() || this.rex.isSleeping()) return false;
            if (!this.rex.isFleeing() && !this.rex.isStampeding()) return false;
            this.adult = this.rex.nearestAdult(24.0D);
            return this.adult != null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            ModLog.info("{} runs for the shelter of {}", ModLog.who(this.rex), this.adult != null ? ModLog.who(this.adult) : "?");
        }

        @Override
        public boolean canContinueToUse() {
            Mamenchisaurus a = this.adult;
            return a != null && a.isAlive() && this.rex.isBaby() && this.ticks < 400
                    && (this.rex.isFleeing() || this.rex.isStampeding() || this.ticks < 120);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            Mamenchisaurus a = this.adult;
            if (a == null) return;
            if (this.ticks % 8 == 1 || this.rex.getNavigation().isDone()) {
                this.rex.getNavigation().moveTo(a.getX(), a.getY(), a.getZ(), IndominusRex.SPEED_RUN);
            }
        }

        @Override
        public void stop() {
            this.adult = null;
            this.rex.getNavigation().stop();
        }
    }

    /** Running with the herd from the riders / the fire / the blast; the trampling is done in tickStampede. */
    static final class StampedeGoal extends Goal {
        private final Mamenchisaurus rex;
        private int repath;

        StampedeGoal(Mamenchisaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.stampedeTicks > 0 && !this.rex.isRearing() && !this.rex.isBaby();
        }

        @Override
        public void start() {
            this.repath = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 10;
            Vec3 to = this.rex.fleePoint(this.rex.stampedeFrom, 28);
            if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, SPEED_RUN);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    // =========================================================================== the long reach: feeding from one spot

    /** Client: the neck swung out to one side to reach (-1 .. 1, smoothed). */
    public float neckYaw(float pt) {
        return Mth.lerp(pt, this.neckYawAnimO, this.neckYawAnim);
    }

    void setNeckYaw(float yaw) {
        if (Math.abs(this.entityData.get(DATA_NECK_YAW) - yaw) > 0.02F || yaw == 0.0F && this.entityData.get(DATA_NECK_YAW) != 0.0F) {
            this.entityData.set(DATA_NECK_YAW, yaw);
        }
    }

    /** How much it wants this plant (0 = not food), as far as its neck reaches. */
    int appeal(BlockState st, int above) {
        if (st.is(Blocks.BAMBOO)) return 10;
        if (st.is(Blocks.SUGAR_CANE)) return 7;
        if (st.getBlock() instanceof SweetBerryBushBlock) return st.getValue(SweetBerryBushBlock.AGE) >= 2 ? 8 : 0;
        if (st.is(BlockTags.LEAVES)) return above <= Mth.floor(BODY.highU() * this.k()) ? 7 : 0;
        if (st.is(Blocks.TALL_GRASS) || st.is(Blocks.LARGE_FERN) || st.is(Blocks.FERN)) return 6;
        if (st.is(Blocks.SHORT_GRASS)) return 4;
        if (st.is(BlockTags.FLOWERS)) return 3;
        return 0;
    }

    /** Is there something between it and there that it couldn't walk over - water, a drop, a wall? */
    boolean gapBetween(double x, double z) {
        int feet = this.getBlockY();
        for (double t = 0.3D; t < 0.85D; t += 0.2D) {
            int px = Mth.floor(Mth.lerp(t, this.getX(), x));
            int pz = Mth.floor(Mth.lerp(t, this.getZ(), z));
            int top = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
            BlockState surface = this.level().getBlockState(new BlockPos(px, top - 1, pz));
            if (!surface.getFluidState().isEmpty() || top < feet - 3 || top > feet + 2) return true;
        }
        return false;
    }

    /**
     * Feeding from one spot: hungry, it looks round for plants as far as its neck reaches - bamboo first - turns, swings
     * the neck out over them and crops them without taking a step; over water, a ravine or a wall as easily as over
     * open ground (and it likes what grows on the far side best).
     */
    static final class ReachFeedGoal extends Goal {
        private final Mamenchisaurus rex;
        @Nullable
        private BlockPos plant;
        private boolean across;
        private int ticks;
        private int eatTicks;
        private int scanCooldown = 40;

        ReachFeedGoal(Mamenchisaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean free() {
            return this.rex.getBehaviourState() == IndominusState.IDLE && this.rex.getTarget() == null && !this.rex.isActionLocked()
                    && !this.rex.isFleeing() && this.rex.stampedeTicks <= 0 && !this.rex.isRearing() && this.rex.onGround()
                    && !this.rex.isInWater() && !this.rex.isSleeping();
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 40 + this.rex.getRandom().nextInt(30);
            if (!IndominusConfig.mamenReachFeeding()) return false;
            if (!this.rex.wantsFood() && !this.rex.needsHealing() && this.rex.getRandom().nextInt(5) != 0) return false;
            if (!this.free() || this.rex.isLethargic()) return false;
            this.plant = this.find();
            return this.plant != null;
        }

        @Nullable
        private BlockPos find() {
            double reach = this.rex.neckReachBlocks();
            double min = reach * 0.55D;
            int feet = this.rex.getBlockY();
            int high = Mth.floor(BODY.highU() * this.rex.k());
            RandomSource r = this.rex.getRandom();
            BlockPos best = null;
            int bestScore = 0;
            boolean bestAcross = false;
            for (int i = 0; i < 56; i++) {
                float ang = (this.rex.yBodyRot + (r.nextFloat() * 2.0F - 1.0F) * 110.0F) * Mth.DEG_TO_RAD;
                double d = min + r.nextDouble() * (reach + 1.0D - min);
                double x = this.rex.getX() - Mth.sin(ang) * d;
                double z = this.rex.getZ() + Mth.cos(ang) * d;
                int top = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
                for (int y = top - 1; y >= top - 3; y--) {
                    int above = y - feet;
                    if (above < -6 || above > high) continue;
                    BlockPos p = BlockPos.containing(x, y, z);
                    BlockState st = this.rex.level().getBlockState(p);
                    int score = this.rex.appeal(st, above);
                    if (score <= 0) continue;
                    boolean gap = this.rex.gapBetween(x, z);
                    score = score * 4 + (gap ? 10 : 0) + r.nextInt(4);
                    if (score > bestScore) {
                        bestScore = score;
                        best = p;
                        bestAcross = gap;
                    }
                    break;
                }
            }
            this.across = bestAcross;
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.eatTicks = 0;
            this.rex.getNavigation().stop();
            BlockPos p = this.plant;
            if (p != null) {
                ModLog.debug("{} reaches out {} blocks for {}{}", ModLog.who(this.rex), ModLog.num(Math.sqrt(p.distToCenterSqr(this.rex.position())), 1),
                        this.rex.level().getBlockState(p).getBlock(), this.across ? " - ACROSS the gap" : "");
            }
        }

        @Override
        public boolean canContinueToUse() {
            BlockPos p = this.plant;
            if (p == null || this.rex.getTarget() != null || this.rex.isFleeing() || this.rex.stampedeTicks > 0 || this.rex.hurtTime > 0) return false;
            if (this.eatTicks == 0 && this.rex.appeal(this.rex.level().getBlockState(p), p.getY() - this.rex.getBlockY()) <= 0) return false;
            IndominusState s = this.rex.getBehaviourState();
            if (this.eatTicks > 0) return s == IndominusState.FEED && this.eatTicks <= com.prehistoricreborn.entity.herbivore.FeedingCycle.LENGTH;
            return s == IndominusState.IDLE && this.ticks < 160;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos p = this.plant;
            if (p == null) return;
            this.rex.claimState();
            this.rex.getNavigation().stop();
            Vec3 s = Vec3.atCenterOf(p);
            this.rex.getLookControl().setLookAt(s.x, s.y, s.z, 20.0F, 40.0F);
            float want = (float) (Mth.atan2(s.z - this.rex.getZ(), s.x - this.rex.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            float rel = Mth.wrapDegrees(want - this.rex.yBodyRot);
            if (Math.abs(rel) > 55.0F) this.rex.turnBodyToward(s.x, s.z, 3.0F);
            this.rex.setNeckYaw(Mth.clamp(rel / 60.0F, -1.0F, 1.0F));
            if (this.eatTicks == 0) {
                if (Math.abs(rel) <= 60.0F && this.ticks > 10) {
                    this.rex.setBehaviourState(IndominusState.FEED);
                    // within the reach its body plan gives (in front, not far out over a gap): the shared feeding
                    // animation puts the mouth on the plant; further out, the long-reach neck swing does
                    Vec3 bite = this.rex.feedTarget().bitePointOf(p);
                    double[] band = this.rex.feedReach(bite.y - this.rex.getY());
                    double d = Math.sqrt(Mth.square(bite.x - this.rex.getX()) + Mth.square(bite.z - this.rex.getZ()));
                    if (band != null && d <= band[1] + 1.0D && Math.abs(rel) < 35.0F) this.rex.feedTarget().setPlant(p);
                    this.eatTicks = 1;
                }
                return;
            }
            this.eatTicks++;
            // (the shared meal's ticks: the feeding animation bites, chews and swallows on them)
            int event = com.prehistoricreborn.entity.herbivore.FeedingCycle.eventAt(this.eatTicks - 1);
            if (event == 1) this.rex.playAction(IndominusAction.TEAR);    // crops a mouthful
            if (event == 2) this.rex.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.rex.playAction(IndominusAction.SWALLOW);
                this.eat(p);
            }
        }

        private void eat(BlockPos p) {
            Level level = this.rex.level();
            BlockState st = level.getBlockState(p);
            if (this.rex.appeal(st, p.getY() - this.rex.getBlockY()) <= 0) return;
            boolean grief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            boolean bamboo = st.is(Blocks.BAMBOO);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), p.getX() + 0.5D, p.getY() + 0.6D, p.getZ() + 0.5D,
                        12, 0.3D, 0.3D, 0.3D, 0.05D);
            }
            if (grief) {
                if (st.getBlock() instanceof SweetBerryBushBlock) {
                    level.setBlock(p, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else if (bamboo || st.is(Blocks.SUGAR_CANE)) {
                    // crops the top of the stalk: the topmost few segments
                    BlockPos top = p;
                    while (level.getBlockState(top.above()).is(st.getBlock()) && top.getY() < p.getY() + 16) top = top.above();
                    int n = bamboo ? 2 + this.rex.getRandom().nextInt(2) : 1;
                    for (int i = 0; i < n && level.getBlockState(top).is(st.getBlock()) && level.getBlockState(top.below()).is(st.getBlock()); i++) {
                        level.destroyBlock(top, false, this.rex);
                        top = top.below();
                    }
                } else {
                    level.destroyBlock(p, false, this.rex);
                }
            }
            this.rex.onAte();
            if (bamboo) {
                this.rex.heal(this.rex.getMaxHealth() * 0.1F);       // its favourite: does it the most good
                ModLog.debug("{} crops bamboo", ModLog.who(this.rex));
            }
            if (this.across) ModLog.info("{} feeds ACROSS the gap, {} blocks away, without a step", ModLog.who(this.rex),
                    ModLog.num(Math.sqrt(p.distToCenterSqr(this.rex.position())), 1));
            this.rex.onGrazed(st);
        }

        @Override
        public void stop() {
            this.rex.feedTarget().clear();
            if (this.rex.getBehaviourState() == IndominusState.FEED) this.rex.setBehaviourState(IndominusState.IDLE);
            this.rex.setNeckYaw(0.0F);
            this.plant = null;
            this.scanCooldown = 30 + this.rex.getRandom().nextInt(30);
        }
    }

    /** Hand-fed bamboo: its favourite - it heals more. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        boolean bamboo = player.getItemInHand(hand).is(Items.BAMBOO);
        net.minecraft.world.InteractionResult r = super.mobInteract(player, hand);
        if (bamboo && r.consumesAction() && !this.level().isClientSide()) {
            this.heal(this.getMaxHealth() * 0.05F);
            if (this.level() instanceof ServerLevel sl) {
                Vec3 h = this.headCenter();
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, h.x, h.y, h.z, 5, 0.4D, 0.3D, 0.4D, 0.0D);
            }
        }
        return r;
    }

    // =========================================================================== nesting: in the bamboo

    /** A nest among bamboo if there is a grove close by; otherwise wherever the herd brain picks. */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos o = this.blockPosition();
        for (int i = 0; i < 40; i++) {
            BlockPos p = o.offset(this.random.nextInt(17) - 8, this.random.nextInt(3) - 1, this.random.nextInt(17) - 8);
            if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, 0, -3), p.offset(3, 1, 3))) {
                if (level.getBlockState(q).is(Blocks.BAMBOO)) return p;
            }
        }
        return super.findNestSpot(level);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.sentinelCooldown > 0) this.sentinelCooldown--;
        this.tickRoundup();
        this.tickStampede();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.neckYawAnimO = this.neckYawAnim;
            this.neckYawAnim += (this.entityData.get(DATA_NECK_YAW) - this.neckYawAnim) * 0.12F;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SentinelCooldown", this.sentinelCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SentinelCooldown")) this.sentinelCooldown = tag.getInt("SentinelCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.mamenNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.mamenMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.mamenAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.mamenArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Mamenchisaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Mamenchisaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Mamenchisaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MAMENCHISAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Mamenchisaurus baby = ModEntities.MAMENCHISAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Mamenchisaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMamenchisaurusSpawnRules(EntityType<Mamenchisaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                        BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Mamenchisaurus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.MAMEN_CALF.get() : ModSounds.MAMEN_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.MAMEN_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.MAMEN_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.MAMEN_CALF.get() : ModSounds.MAMEN_ALARM.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.MAMEN_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.MAMEN_CALF.get() : ModSounds.MAMEN_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.MAMEN_STEP.get();
            case CHIRP -> ModSounds.MAMEN_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.MAMEN_CALF.get() : ModSounds.MAMEN_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case HISS, SNARL, RUMBLE -> 2.0F;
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
        return ModSounds.MAMEN_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.MAMEN_CALF.get() : ModSounds.MAMEN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MAMEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAMEN_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 2.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MAMEN_STEP.get();
    }
}
