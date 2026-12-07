package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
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
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Metriacanthosaurus parkeri, the "moderately-spined lizard" of the Oxford Clay (Late Jurassic England, ~8 m): an
 * allosauroid cousin of Yangchuanosaurus with neural spines about one and a half times the height of its vertebrae - a
 * low ridge, a hump, along its back. In the Jurassic Park films it is an embryo in InGen's cold storage on Isla Nublar;
 * Jurassic World exhibited it; Jurassic World Evolution 1 and 2 make it an aggressive, mostly solitary carnivore that
 * lives alone or in pairs, leaps onto medium-sized prey and settles disputes in head-shoving matches. Built on the
 * shared senses and AI (eyesight-only targeting, hearing, touch, retreat-heal-return, nests and eggs); a natural
 * predator that goes for a player as soon as it sees one, with:
 * <ul>
 *   <li><b>The ridge display</b>: squaring up to a rival or a quarry a little way off, it turns side-on, raises the
 *       ridge along its back - flushed with blood, bright - and hisses. A smaller predator that sees it backs down;
 *       small creatures nearby scatter.</li>
 *   <li><b>Territory, alone or in pairs</b> (Jurassic World Evolution): it holds a home range. A mate shares it; any
 *       other adult Metriacanthosaurus that comes in is met with the display and then a <b>head-shoving contest</b>
 *       (Evolution 2): skull against skull, shove after shove, until one gives way and is driven out - a contest, not a
 *       fight to the death. At dusk it calls from its range.</li>
 *   <li><b>The forest ambush and leap</b>: it hunts in dense forest; under the trees, creeping up on a quarry that
 *       hasn't seen it, it springs from cover onto it (Evolution: it leaps onto medium-sized prey) - a heavy landing
 *       that bowls the quarry over.</li>
 *   <li><b>Semi-nocturnal</b>: it hunts from dusk through the night, sees well in the dark, and rests through the
 *       middle of the day.</li>
 *   <li>Rivals: the other big carnivores; four colour schemes (Evolution's Woodland, Vivid, Coastal and Taiga in this
 *       mod's own reading); a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed.
 */
public class Metriacanthosaurus extends IndominusRex {

    /** Renderer scale: hips ~2 blocks up, ~10 blocks from snout to tail tip (the Allosaurus is ~11). */
    public static final float METRIA_MODEL_SCALE = 0.72F;
    /** The colour schemes, by variant id (textures/entity/metriacanthosaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"woodland", "vivid", "coastal", "taiga"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/metriacanthosaurus/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            FLUSH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_flush.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The ridge's display flush (drawn translucent over the hide while the ridge is raised). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** The ridge is raised (display / contest): synced for the model and the flush layer. */
    private static final EntityDataAccessor<Boolean> DATA_RIDGE = SynchedEntityData.defineId(Metriacanthosaurus.class, EntityDataSerializers.BOOLEAN);

    /** How far the display scatters small creatures / makes a smaller predator back down. */
    private static final double DISPLAY_RANGE = 16.0D;
    /** Its home range (radius, blocks) and how far it notices an intruder in it. */
    public static final double TERRITORY = 32.0D;
    /** The head-shoving contest: shoves before the challenger decides (at most) and the shove's push. */
    private static final int MAX_SHOVES = 6;
    private static final float SHOVE_PUSH = 1.1F;
    /** The leap from cover: range (blocks, adult) and damage (x the bite). */
    private static final double LEAP_MIN = 4.0D, LEAP_MAX = 11.0D;
    private static final float LEAP_DAMAGE = 1.4F;

    // ---- the display
    private int displayTicks;
    private int displayCooldown = 80;
    @Nullable
    private LivingEntity displayedAt;
    // ---- territory and the contest
    @Nullable
    private BlockPos home;
    private int territoryCooldown = 100;
    @Nullable
    private Metriacanthosaurus contestFoe;
    private boolean challenger;
    private int contestTicks;
    private int shoveCooldown;
    private int shoves;
    private float shoveScore;
    private boolean pendingShove;
    private long lastDuskCall = -1L;
    // ---- the leap
    private int leapCooldown = 60;
    private boolean pendingLeap;

    public Metriacanthosaurus(EntityType<? extends Metriacanthosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the deep head on its S-curved neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.2F, 4.25F);
        this.placePart("neck", 3.4F, 3.6F);
        this.placePart("tail_base", -2.6F, 2.4F);
        this.placePart("tail_mid", -4.25F, 2.1F);
        this.placePart("tail_tip", -6.45F, 1.95F);
    }

    public static AttributeSupplier.Builder createMetriacanthosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 95.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RIDGE, false);
    }

    // =========================================================================== identity & body

    /** A natural predator: it hunts for food and goes for players it sees, but doesn't attack everything. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Metriacanthosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.contestFoe != null) return name + " (head-shoving contest)";
        if (this.isFrillFlared()) return name + " (ridge display)";
        return name;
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
        return METRIA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores: no camouflage. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** The back ridge raised (the model reads it as the "frill": the ridge stands up and flushes). */
    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_RIDGE);
    }

    /** In a head-shoving contest with another of its kind (Jade). */
    public boolean isContesting() {
        return this.contestFoe != null;
    }

    /** The centre of its home range, once it has settled (Jade, the harness). */
    @Nullable
    public BlockPos getHome() {
        return this.home;
    }

    // =========================================================================== senses: a night hunter

    /** It hunts from dusk through the night and rests through the middle of the day. */
    @Override
    public boolean isRestTime() {
        if (!IndominusConfig.metriaNightStalker()) return super.isRestTime();
        long t = this.level().getDayTime() % 24000L;
        return t > 4000L && t < 9000L;
    }

    /** Eyes for the dusk and the dark: the night hides a creature from it much less than from the others. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        if (!IndominusConfig.metriaNightStalker()) return range;
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double normal = 0.55D + 0.45D * light / 15.0D;
        double night = 0.85D + 0.15D * light / 15.0D;
        return range * night / normal;
    }

    /** Under the trees: a forest biome, or leaves overhead (cover for the ambush). */
    public boolean inCover() {
        BlockPos pos = this.blockPosition();
        if (this.level().getBiome(pos).is(BiomeTags.IS_FOREST) || this.level().getBiome(pos).is(BiomeTags.IS_TAIGA)
                || this.level().getBiome(pos).is(BiomeTags.IS_JUNGLE)) {
            return true;
        }
        int leaves = 0;
        for (int dy = 2; dy <= 10 && leaves < 2; dy++) {
            for (int dx = -2; dx <= 2; dx += 2) {
                for (int dz = -2; dz <= 2; dz += 2) {
                    if (this.level().getBlockState(pos.offset(dx, dy, dz)).is(BlockTags.LEAVES)) leaves++;
                }
            }
        }
        return leaves >= 2;
    }

    // =========================================================================== temperament

    /**
     * Strangers of its own kind are not fought to the death: they are met with the display and the head-shoving
     * contest (see {@link #tickTerritory}). Big plant-eaters are prey, not rivals; the other big carnivores are rivals.
     */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Metriacanthosaurus) return false;
        return super.isRival(other);
    }

    // =========================================================================== the ridge display

    /** Side-on to whatever it is warning off, the ridge up and flushed, a hiss. */
    public void ridgeDisplay(@Nullable LivingEntity at) {
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 10;
        this.entityData.set(DATA_RIDGE, true);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        this.displayCooldown = 400 + this.random.nextInt(300);
        this.displayedAt = at;
        if (at != null) this.revealTo(at);
        ModLog.info("{} RAISES ITS RIDGE{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        double r = DISPLAY_RANGE * this.sizeScale() / MODEL_SCALE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive())) {
            if (e instanceof Metriacanthosaurus) continue;                                   // (its own kind: the contest)
            if (e instanceof IndominusRex d) {
                if (d.isAlly(this)) continue;
                if (d.isBaby() || d.isSmallDinosaur()) {
                    d.fleeFrom(this, 120);
                } else if (!d.isHerbivore() && this.isRival(d) && d.getTarget() == this && smallerThan(d, this)) {
                    // a smaller predator squaring up to it thinks better of it
                    ModLog.info("{} backs down from {}'s display", ModLog.who(d), ModLog.who(this));
                    d.beginSubmit(this, 80, true);
                    d.ignoreTarget(this, 400);
                }
            } else if (e instanceof Animal a && a.getBbWidth() < 1.2F
                    && !(a instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 16, 7, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.8D);
            }
        }
    }

    private static boolean smallerThan(LivingEntity a, LivingEntity b) {
        return a.getBbWidth() * a.getBbHeight() * a.getMaxHealth() < b.getBbWidth() * b.getBbHeight() * b.getMaxHealth();
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.getBehaviourState() == IndominusState.THREAT) this.displayTicks = Math.max(this.displayTicks, 10);
        if (this.contestFoe != null) this.displayTicks = Math.max(this.displayTicks, 6);     // (raised through a contest)
        if (this.displayTicks > 0) {
            this.displayTicks--;
            // side-on to what it displays at (a lateral display shows the whole ridge); the head still on it
            LivingEntity at = this.contestFoe != null ? this.contestFoe : this.displayedAt;
            if (at != null && at.isAlive() && this.isActionLocked() && this.contestFoe == null) {
                double yaw = Mth.atan2(at.getZ() - this.getZ(), at.getX() - this.getX()) * Mth.RAD_TO_DEG - 90.0D;
                float side = (this.getId() & 1) == 0 ? 70.0F : -70.0F;
                float want = (float) yaw + side;
                this.setYBodyRot(Mth.approachDegrees(this.yBodyRot, want, 6.0F));
                this.setYRot(this.yBodyRot);
                this.getLookControl().setLookAt(at, 30.0F, 30.0F);
            }
        }
        boolean on = this.displayTicks > 0 && this.isAlive() && !this.isBaby() && IndominusConfig.metriaRidgeDisplay();
        if (on != this.isFrillFlared()) this.entityData.set(DATA_RIDGE, on);
    }

    // =========================================================================== attacks: the display, the leap

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.pendingLeap) return true;                                       // (in the air: the hunt goal waits)
        if (!sees || this.isBaby() || this.isInWater() || this.isAttacking() || this.isActionLocked() || this.contestFoe != null) {
            return false;
        }
        float s = this.sizeScale() / MODEL_SCALE;
        // the leap from cover: under the trees, onto a quarry that hasn't seen it (or a medium-sized one in reach)
        if (IndominusConfig.metriaForestLeap() && this.leapCooldown <= 0 && this.onGround()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            double dy = target.getY() - this.getY();
            boolean medium = target.getBbWidth() <= 2.0F && target.getBbHeight() <= 3.0F;
            boolean unaware = !this.quarryAware(target);
            if (medium && h > LEAP_MIN * s && h < LEAP_MAX * s && Math.abs(dy) < 2.5D && this.clearSight(target)
                    && (unaware && this.inCover() || this.random.nextInt(unaware ? 2 : 5) == 0)) {
                this.leapAt(target, unaware);
                return true;
            }
        }
        // the display: once, as it squares up to a quarry that is still a little way off
        if (IndominusConfig.metriaRidgeDisplay() && this.displayCooldown <= 0 && target != this.displayedAt
                && dist > 8.0D * s && dist < 24.0D * s && this.quarryAware(target) && this.random.nextInt(3) == 0) {
            this.getNavigation().stop();
            this.ridgeDisplay(target);
            return true;
        }
        return false;
    }

    /** It springs at its quarry from cover: the body flung forward, jaws open, landing on it (tick 10). */
    public void leapAt(LivingEntity target, boolean fromCover) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} LEAPS{} onto {} ({} blocks)", ModLog.who(this), fromCover ? " from cover" : "", ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.9D, 6.0D, 12.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.15D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.pendingLeap = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.leapCooldown = 100 + this.random.nextInt(80);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE && this.pendingLeap) {
            this.pendingLeap = false;
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.0D) {
                ModLog.info("{} lands its LEAP on {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, LEAP_DAMAGE, 0.6F);
                if (target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);    // bowled over
                }
            } else {
                ModLog.debug("{} leap missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.HEADBUTT && this.pendingShove) {
            this.pendingShove = false;
            this.landShove();
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== territory and the head-shoving contest

    /**
     * Its home range: settled where it first grows up (or is hatched / placed). A mate shares it; any other adult of its
     * kind inside it is challenged. At dusk it calls from it.
     */
    private void tickTerritory() {
        if (this.isBaby()) return;
        if (this.home == null && this.territoryCooldown <= 600) {          // (one driven out settles once it has moved off)
            this.home = this.blockPosition();
            ModLog.info("{} settles a home range at {}", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(this.home)));
        }
        // the dusk call (once an evening, from its range)
        long day = this.level().getDayTime();
        long t = day % 24000L;
        if (t > 12000L && t < 13200L && day / 24000L != this.lastDuskCall && !this.isSleeping() && this.getTarget() == null
                && this.random.nextInt(40) == 0) {
            this.lastDuskCall = day / 24000L;
            this.playSound(ModSounds.METRIA_CALL.get(), 4.0F, this.getVoicePitch());
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            ModLog.info("{} CALLS at dusk from its range", ModLog.who(this));
        }
        if (this.territoryCooldown > 0) {
            this.territoryCooldown--;
            return;
        }
        this.territoryCooldown = 40;
        if (!IndominusConfig.metriaTerritorial() || this.contestFoe != null || this.getTarget() != null || this.isRetreating()
                || this.isSleeping() || this.getBehaviourState() == IndominusState.SUBMIT || this.distanceToSqr(Vec3.atCenterOf(this.home)) > TERRITORY * TERRITORY * 2.25D) {
            return;
        }
        for (Metriacanthosaurus other : this.level().getEntitiesOfClass(Metriacanthosaurus.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                m -> m != this && m.isAlive() && !m.isBaby() && !m.isAlly(this) && m.contestFoe == null
                        && m.distanceToSqr(Vec3.atCenterOf(this.home)) < TERRITORY * TERRITORY)) {
            if (!this.hasLineOfSight(other)) continue;
            // a lone one of the other sex may become its mate (they live alone or in pairs)
            if (this.tryCourt(other)) return;
            this.beginContest(other);
            return;
        }
    }

    /** The challenge: both raise their ridges, then shove head to head until one gives way. */
    private void beginContest(Metriacanthosaurus intruder) {
        ModLog.info("{} CHALLENGES {} in its range - a head-shoving contest", ModLog.who(this), ModLog.who(intruder));
        this.contestFoe = intruder;
        this.challenger = true;
        intruder.contestFoe = this;
        intruder.challenger = false;
        for (Metriacanthosaurus m : new Metriacanthosaurus[]{this, intruder}) {
            m.contestTicks = 400;
            m.shoves = 0;
            m.shoveScore = 0.0F;
            m.shoveCooldown = 30 + m.random.nextInt(10);
            if (m.isSleeping()) m.wakeUp();
            m.setTarget(null);
            m.setCharging(false);
            m.getNavigation().stop();
            m.ridgeDisplay(m == this ? intruder : this);
        }
        this.playSound(ModSounds.METRIA_THREAT.get(), 2.5F, this.getVoicePitch());
    }

    private void endContest(@Nullable Metriacanthosaurus winner) {
        Metriacanthosaurus foe = this.contestFoe;
        this.contestFoe = null;
        this.pendingShove = false;
        if (foe != null && foe.contestFoe == this) {
            foe.contestFoe = null;
            foe.pendingShove = false;
        }
        if (winner == null || foe == null) return;
        Metriacanthosaurus loser = winner == this ? foe : this;
        ModLog.info("{} WINS the head-shoving contest - {} gives way and is driven out", ModLog.who(winner), ModLog.who(loser));
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        winner.playSound(ModSounds.METRIA_ROAR.get(), 3.0F, winner.getVoicePitch());
        loser.beginSubmit(winner, 100, true);
        loser.fleeFrom(winner, 160);
        // driven out: it settles somewhere else, well away from the winner's range
        loser.home = null;
        loser.territoryCooldown = 1200;
        if (winner.home == null) winner.home = winner.blockPosition();
    }

    private void tickContest() {
        Metriacanthosaurus foe = this.contestFoe;
        if (foe == null) return;
        if (!foe.isAlive() || foe.contestFoe != this || !this.isAlive() || this.isRetreating() || foe.level() != this.level()
                || this.distanceToSqr(foe) > 40.0D * 40.0D || --this.contestTicks <= 0) {
            ModLog.debug("{} contest with {} breaks off", ModLog.who(this), ModLog.who(foe));
            this.endContest(null);
            return;
        }
        if (this.getTarget() != null) this.setTarget(null);
        float s = this.sizeScale() / MODEL_SCALE;
        double d = this.distanceTo(foe);
        double contact = 3.2D * s + 1.0D;
        this.getLookControl().setLookAt(foe, 30.0F, 30.0F);
        if (this.displayTicks > 8) return;                                         // (the displays first)
        if (d > contact) {
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(foe, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(foe.getX(), foe.getZ(), 15.0F);
        if (this.shoveCooldown > 0) {
            this.shoveCooldown--;
            return;
        }
        if (this.isActionLocked() || this.isAttacking()) return;
        this.shoveCooldown = 24 + this.random.nextInt(14);
        this.pendingShove = true;
        this.startAttack(IndominusAction.HEADBUTT, foe);
    }

    /** One shove lands: skull to skull, the foe pushed back; the stronger, fresher animal wins more of them. */
    private void landShove() {
        Metriacanthosaurus foe = this.contestFoe;
        if (foe == null || !foe.isAlive()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.distanceTo(foe) > 3.6D * s + 2.0D) return;
        // (no damage: a contest is not a fight - a knock back, no grudge)
        double dx = foe.getX() - this.getX();
        double dz = foe.getZ() - this.getZ();
        double mine = this.getHealth() / this.getMaxHealth() * this.getScale() * (0.75D + 0.5D * this.random.nextDouble());
        double theirs = foe.getHealth() / foe.getMaxHealth() * foe.getScale() * (0.75D + 0.5D * foe.random.nextDouble());
        boolean won = mine >= theirs;
        foe.knockback(SHOVE_PUSH * (won ? 1.0D : 0.45D), -dx, -dz);
        foe.hasImpulse = true;
        this.shoveScore += won ? 1.0F : 0.0F;
        this.shoves++;
        ModLog.debug("{} SHOVES {} ({}; {} of {})", ModLog.who(this), ModLog.who(foe), won ? "drives it back" : "is held",
                ModLog.num(this.shoveScore, 0), this.shoves);
        Metriacanthosaurus c = this.challenger ? this : foe;
        Metriacanthosaurus i = this.challenger ? foe : this;
        int total = c.shoves + i.shoves;
        if (total >= 4 && Math.abs(c.shoveScore - i.shoveScore) >= 2.0F || total >= MAX_SHOVES * 2) {
            Metriacanthosaurus winner = c.shoveScore > i.shoveScore ? c : i.shoveScore > c.shoveScore ? i
                    : c.getHealth() / c.getMaxHealth() >= i.getHealth() / i.getMaxHealth() ? c : i;
            c.endContest(winner);
        }
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        // something else attacks it mid-contest: the contest is off
        if (this.contestFoe != null && source.getEntity() != this.contestFoe && source.getEntity() instanceof LivingEntity) {
            this.endContest(null);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.leapCooldown > 0) this.leapCooldown--;
        if (this.pendingLeap && !this.isAttacking()) this.pendingLeap = false;
        this.tickDisplay();
        this.tickTerritory();
        this.tickContest();
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.home != null) {
            tag.putInt("MetriaHomeX", this.home.getX());
            tag.putInt("MetriaHomeY", this.home.getY());
            tag.putInt("MetriaHomeZ", this.home.getZ());
        }
        tag.putLong("MetriaDuskCall", this.lastDuskCall);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MetriaHomeX")) {
            this.home = new BlockPos(tag.getInt("MetriaHomeX"), tag.getInt("MetriaHomeY"), tag.getInt("MetriaHomeZ"));
        }
        if (tag.contains("MetriaDuskCall")) this.lastDuskCall = tag.getLong("MetriaDuskCall");
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.metriaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.metriaAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.metriaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.metriaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.metriaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.metriaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Metriacanthosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Metriacanthosaurus;     // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Metriacanthosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.METRIACANTHOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Metriacanthosaurus baby = ModEntities.METRIACANTHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Metriacanthosaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMetriacanthosaurusSpawnRules(EntityType<Metriacanthosaurus> type, ServerLevelAccessor level,
                                                            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Metriacanthosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.METRIA_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP, POUNCE -> ModSounds.METRIA_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> ModSounds.METRIA_THREAT.get();
            case RUMBLE -> ModSounds.METRIA_GROWL.get();
            case STOMP, STAGGER -> ModSounds.METRIA_STEP.get();
            case CHIRP -> this.isBaby() ? ModSounds.METRIA_CHIRP.get() : ModSounds.METRIA_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.METRIA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.2F;
            case FRILL_DISPLAY -> 2.6F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.METRIA_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.METRIA_CHIRP.get();
        // at night, out on the hunt, a low growl now and then
        return this.level().isNight() && this.random.nextInt(3) == 0 ? ModSounds.METRIA_GROWL.get() : ModSounds.METRIA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.METRIA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.METRIA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.METRIA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
