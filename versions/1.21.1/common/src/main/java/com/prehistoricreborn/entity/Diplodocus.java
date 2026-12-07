package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Diplodocus - one of the longest dinosaurs (Late Jurassic Morrison Formation), ~26 blocks from the nose to the tip of
 * its whip-like tail at the true scale, slender and far lighter than an Apatosaurus of its length. Built on the shared
 * sauropod body ({@link SauropodDinosaur}: neck/tail hitboxes, rearing, the thud, hand-feeding, the herd song...). Its own:
 * <ul>
 *   <li><b>The whip crack</b> (Myhrvold &amp; Currie's "supersonic sauropods"): the tail swing reaches a long way
 *       behind it - the whole 13-block tail sweeps round, and what the thin lash at its end catches is struck with a
 *       CRACK: double damage, thrown far, a player left reeling (nausea). The near, thick part of the tail just shoves.</li>
 *   <li><b>The warning crack</b>: a predator prowling round the herd (not yet attacking) is answered by a crack of the
 *       tail in the air - an ordinary predator usually thinks better of it and gives up its quarry; a starving one or a
 *       lab hybrid does not.</li>
 *   <li><b>The tripod</b>: it rears right up on its hind legs with the tail as the third leg of a tripod - much higher
 *       than a Brachiosaurus rears - to reach leaves, to tower over a predator in front of it, and to come down with
 *       its THUMB CLAWS on an enemy (the stomp leaves it bleeding).</li>
 *   <li><b>Feeding</b>: the long neck held out level sweeps a wide arc from one spot - grazing ferns and grass all round
 *       it without taking a step; and its peg teeth RAKE a branch: one bite of leaves strips the leaves round it too.</li>
 *   <li><b>Walking with Dinosaurs</b>: big herds (up to 12); eggs laid in a clutch at the forest edge and LEFT - the
 *       parents don't tend them; the hatchlings live hidden in the forest: a calf in danger (or without adults) runs
 *       for the cover of the trees, and a hatchling hiding still under the canopy is not spotted by a hunter until it is
 *       close.</li>
 *   <li>Four colour schemes: Titans (Walking with Dinosaurs), Morrison, Fernwood and Seismo; a calf takes a parent's.</li>
 * </ul>
 */
public class Diplodocus extends SauropodDinosaur {

    /** Renderer scale: ~26 blocks from the nose to the tip of the tail, ~3.5 blocks at the hips. */
    public static final float DIPLO_MODEL_SCALE = 1.7F;
    public static final String[] VARIANT_NAMES = {"titans", "morrison", "fernwood", "seismo"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale, measured from the model (geometry_diplodocus.py / DiploHarness). */
    private static final SauropodBody BODY = new SauropodBody(2.8F, 3.5F, 10.2F, 4.7F, 9.0F, 9.3F, 6.8F,
            -1.65F, 3.4F, -2.55F, 3.9F, 13.0F, 1.7F, 1.4F, 1.0F, 1.5F, 0.95F);
    private static final EntityDataAccessor<Float> DATA_SWEEP = SynchedEntityData.defineId(Diplodocus.class, EntityDataSerializers.FLOAT);
    /** Where the lash starts (fraction of the tail's reach): beyond it a whip hit is the crack. */
    private static final float LASH = 0.55F;

    // ---- the whip
    private int crackDelay = -1;
    private boolean crackIsWarning;
    private int warnCooldown = 200;
    // ---- the neck sweep
    private int sweepTicks;
    private int sweepSide = 1;
    // ---- client
    public float sweepAnim, sweepAnimO;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/diplodocus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/diplodocus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Diplodocus(EntityType<? extends Diplodocus> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createDiplodocusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** Its neck is carried out level: a little bend takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 1.0F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new HideInForestGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SWEEP, 0.0F);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Diplodocus";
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
        return DIPLO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is tiny next to the adult (a sauropod egg was the size of a football). */
    @Override
    protected float babyFactor() {
        return 0.14F;
    }

    /** No arms to swipe with: the tail, the weight, the thumb claws when it rears. */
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
        return 12;
    }

    @Override
    public double herdRadius() {
        return 28.0D;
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

    /** The tip of the lash (where the crack happens), at rest. */
    public Vec3 tailTip() {
        return this.along(this.body().tailF() - this.body().tailLength(), this.body().tailTipU() + 0.5F);
    }

    private double whipReach() {
        return (this.body().tailLength() + 2.5D) * this.k();
    }

    // =========================================================================== the whip crack

    /** Within the sweep of the tail: behind it and to the sides, as far as the lash reaches. */
    @Override
    public boolean canWhip(LivingEntity target) {
        if (!target.isAlive() || target == this) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        if (dist > this.whipReach() || Math.abs(target.getY() - this.getY()) > 5.0D * this.k() + 1.0D) return false;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + 180.0F);
        if (Math.abs(diff) > (dist < 3.0D * this.k() ? 110.0F : 75.0F)) return false;
        return this.strikeClear(this.along(this.body().tailF(), this.body().tailU()), target);
    }

    /** The tail lands: the thick of it shoves, the lash at its end CRACKS - double damage, thrown far, left reeling. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action != IndominusAction.TAIL_WHIP) {
            super.resolveAttack(action, target);
            return;
        }
        double reach = this.whipReach();
        boolean cracked = false;
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach + 1.0D, 3.0D, reach + 1.0D),
                e -> e != this && e.isAlive() && (e == target || this.isHuntable(e))
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity e : hits) {
            if (!this.canWhip(e)) continue;
            double d = Math.sqrt(e.distanceToSqr(this.getX(), e.getY(), this.getZ())) - e.getBbWidth() * 0.5D;
            boolean lash = !this.isBaby() && d > reach * LASH && IndominusConfig.diploWhipCrack();
            if (lash) {
                ModLog.info("{} WHIP CRACK hits {} ({} blocks behind)", ModLog.who(this), ModLog.who(e), ModLog.num(d, 1));
                this.hurtOne(e, 2.0F, 3.5F);
                cracked = true;
                if (e.isAlive()) {
                    e.push(0.0D, 0.3D, 0.0D);
                    e.hurtMarked = true;
                    if (e instanceof Player) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
                }
            } else {
                ModLog.info("{} TAIL SWEEP hits {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 0.9F, 2.4F);
            }
        }
        this.crack(cracked ? 1.0F : 0.8F);
    }

    /** The crack of the whiplash: a sharp bang at the tip of the tail, a puff and a ring of dust. */
    public void crack(float strength) {
        if (!(this.level() instanceof ServerLevel sl) || this.isBaby()) return;
        Vec3 tip = this.tailTip();
        SoundEvent bang = VanillaSounds.get("entity.firework_rocket.large_blast");
        if (bang != null) this.level().playSound(null, tip.x, tip.y, tip.z, bang, this.getSoundSource(), 3.5F * strength, 1.7F + this.random.nextFloat() * 0.2F);
        SoundEvent snap = VanillaSounds.get("entity.firework_rocket.blast");
        if (snap != null) this.level().playSound(null, tip.x, tip.y, tip.z, snap, this.getSoundSource(), 2.5F * strength, 2.0F);
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, tip.x, tip.y, tip.z, 3, 0.6D, 0.2D, 0.6D, 0.0D);
        sl.sendParticles(ParticleTypes.EXPLOSION, tip.x, tip.y, tip.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.sendParticles(ParticleTypes.CLOUD, tip.x, tip.y, tip.z, 12, 0.4D, 0.15D, 0.4D, 0.12D);
    }

    /** A crack of the tail in the air, at nothing: the warning. */
    public void warningCrack(LivingEntity at) {
        if (this.isBaby() || this.isActionLocked() || this.isAttacking() || this.crackDelay >= 0) return;
        ModLog.info("{} cracks its tail at {} - a WARNING", ModLog.who(this), ModLog.who(at));
        this.playAction(IndominusAction.TAIL_WHIP);
        this.crackDelay = IndominusAction.TAIL_WHIP.hitTick;
        this.crackIsWarning = true;
        this.warnCooldown = 300 + this.random.nextInt(200);
    }

    /** After a warning crack: ordinary predators prowling round the herd usually give up (not starving ones, never hybrids). */
    private void deterPredators() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                p -> p.isAlive() && !p.isHerbivore() && !p.isBaby() && !p.killsOnSight())) {
            LivingEntity quarry = p.getTarget();
            boolean herd = quarry instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (quarry != null && !herd) continue;
            float chance = p.isHungry() ? 0.35F : 0.75F;
            if (this.random.nextFloat() < chance) {
                ModLog.info("{} is DETERRED by {}'s whip crack", ModLog.who(p), ModLog.who(this));
                if (quarry != null) {
                    p.setTarget(null);
                    p.ignoreTarget(quarry, 600);
                }
                p.ignoreTarget(this, 600);
            }
        }
    }

    /**
     * A predator coming: the herd brain alarms and squares up; a Diplodocus also warns it off - side-on or behind, the
     * whip crack; straight in front and close, up on its hind legs in the tripod, towering over it.
     */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isBaby() || this.warnCooldown > 0 || this.isFleeing() || this.getTarget() != null || !IndominusConfig.diploWarningCrack()) return;
        if (this.isFacing(predator.getX(), predator.getZ(), 45.0F) && this.distanceTo(predator) < 14.0D * this.k() + 2.0D) {
            if (this.beginRear(RearMode.CALL, predator, 40)) {
                ModLog.info("{} rears up in the TRIPOD at {}", ModLog.who(this), ModLog.who(predator));
                if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);    // the bellow from up there
                this.warnCooldown = 300 + this.random.nextInt(200);
            }
            return;
        }
        this.warningCrack(predator);
    }

    /** The thumb claws: a rear-up stomp that lands rakes it open (bleeding). */
    @Override
    protected void thud(float strength, @Nullable LivingEntity aimed) {
        boolean inReach = aimed != null && aimed.isAlive() && this.canRearStrike(aimed);
        float before = aimed != null ? aimed.getHealth() : 0.0F;
        super.thud(strength, aimed);
        if (inReach && aimed.getHealth() < before) {
            ModLog.info("{} THUMB CLAWS {}", ModLog.who(this), ModLog.who(aimed));
            aimed.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140, 0), this);
        }
    }

    // =========================================================================== feeding: the sweep, raking branches

    @Override
    protected void onGrazed(BlockState plant) {
        if (this.isBaby()) return;
        if (plant.is(BlockTags.LEAVES)) {
            this.rakeBranch();
        } else if (IndominusConfig.diploSweepFeeding() && this.sweepTicks <= 0) {
            this.sweepTicks = 120;
            this.sweepSide = this.random.nextBoolean() ? 1 : -1;
            ModLog.debug("{} sweeps its neck across the ground", ModLog.who(this));
        }
    }

    /** Peg teeth raking a branch: the leaves round the bite are stripped too (a stick or a sapling falls now and then). */
    private void rakeBranch() {
        if (!this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos h = BlockPos.containing(this.headCenter());
        int stripped = 0;
        for (BlockPos p : BlockPos.betweenClosed(h.offset(-2, -2, -2), h.offset(2, 2, 2))) {
            if (stripped >= 3) break;
            if (this.random.nextInt(3) != 0 || !this.level().getBlockState(p).is(BlockTags.LEAVES)) continue;
            if (this.level().destroyBlock(p.immutable(), false, this)) stripped++;
        }
        if (stripped > 0) {
            ModLog.debug("{} rakes a branch bare ({} more leaves)", ModLog.who(this), stripped);
            if (this.random.nextInt(4) == 0) this.spawnAtLocation(new ItemStack(this.random.nextBoolean() ? Items.STICK : Items.OAK_SAPLING), 0.0F);
        }
    }

    /** Server: the neck sweeps out to one side and back across, cropping the ferns and grass in reach without a step. */
    private void tickSweep() {
        if (this.sweepTicks <= 0) {
            if (this.entityData.get(DATA_SWEEP) != 0.0F) this.entityData.set(DATA_SWEEP, 0.0F);
            return;
        }
        if (this.getTarget() != null || this.isFleeing() || this.isRearing() || this.hurtTime > 0 || this.isInWater()) {
            this.sweepTicks = 0;
            if (this.getBehaviourState() == IndominusState.FEED) this.setBehaviourState(IndominusState.IDLE);
            return;
        }
        this.sweepTicks--;
        IndominusState st = this.getBehaviourState();
        if (st != IndominusState.FEED && st != IndominusState.IDLE) {
            this.sweepTicks = 0;
            return;
        }
        if (st != IndominusState.FEED) this.setBehaviourState(IndominusState.FEED);
        this.claimState();
        this.getNavigation().stop();
        // the arc: out to one side, across to the other, back to the middle
        float t = 1.0F - this.sweepTicks / 120.0F;
        float sweep = this.sweepSide * Mth.sin(t * Mth.TWO_PI);
        this.entityData.set(DATA_SWEEP, sweep);
        float yaw = (this.yBodyRot + sweep * 55.0F) * Mth.DEG_TO_RAD;
        double reach = 8.0D * this.k();
        Vec3 aim = new Vec3(this.getX() - Mth.sin(yaw) * reach, this.getY(), this.getZ() + Mth.cos(yaw) * reach);
        this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 20.0F, 30.0F);
        if (this.sweepTicks % 20 == 10) {
            BlockPos plant = this.plantNear(BlockPos.containing(aim));
            if (plant != null) {
                if (!this.isActionLocked()) this.playAction(IndominusAction.TEAR);
                if (this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) this.level().destroyBlock(plant, false, this);
                this.onAte();
            }
        }
        if (this.sweepTicks == 0) {
            this.entityData.set(DATA_SWEEP, 0.0F);
            if (!this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
            this.setBehaviourState(IndominusState.IDLE);
        }
    }

    @Nullable
    private BlockPos plantNear(BlockPos at) {
        for (int i = 0; i < 12; i++) {
            int x = at.getX() + this.random.nextInt(5) - 2;
            int z = at.getZ() + this.random.nextInt(5) - 2;
            int top = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(top - this.getBlockY()) > 3) continue;
            BlockPos p = new BlockPos(x, top, z);
            BlockState s = this.level().getBlockState(p);
            if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN) || s.is(BlockTags.FLOWERS)) return p;
        }
        return null;
    }

    /** Client: the sweep of the neck (-1 .. 1, smoothed). */
    public float neckSweep(float pt) {
        return Mth.lerp(pt, this.sweepAnimO, this.sweepAnim);
    }

    // =========================================================================== hatchlings: hidden in the forest

    /** Is there forest canopy over this spot (leaves within a few blocks above)? */
    public boolean coveredAt(BlockPos pos) {
        for (int dy = 1; dy <= 7; dy++) {
            if (this.level().getBlockState(pos.above(dy)).is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    /** A hatchling keeping still under the trees. */
    public boolean isHidden() {
        return this.isBaby() && this.getDeltaMovement().horizontalDistanceSqr() < 0.003D && this.coveredAt(this.blockPosition());
    }

    /** A hatchling hiding under the canopy is only found by a hunter that comes close. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isHidden() && IndominusConfig.diploHatchlingsHide() && predator.distanceTo(this) > 5.0D) return false;
        return super.isQuarryFor(predator);
    }

    private boolean adultsNear(double range) {
        return !this.level().getEntitiesOfClass(Diplodocus.class, this.getBoundingBox().inflate(range), d -> this.isSameSpecies(d) && d.isAlive() && !d.isBaby()).isEmpty();
    }

    /** A calf in danger - or without adults - runs for the cover of the trees and keeps still there (Walking with Dinosaurs). */
    static final class HideInForestGoal extends Goal {
        private final Diplodocus rex;
        @Nullable
        private BlockPos cover;
        private int ticks;
        private int cooldown;

        HideInForestGoal(Diplodocus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || !IndominusConfig.diploHatchlingsHide() || this.rex.isSleeping()) return false;
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            boolean danger = this.rex.isFleeing();
            if (!danger && (this.rex.getRandom().nextInt(200) != 0 || this.rex.adultsNear(32.0D))) return false;
            if (this.rex.coveredAt(this.rex.blockPosition())) {
                this.cover = this.rex.blockPosition();
            } else {
                this.cover = this.findCover();
            }
            if (this.cover == null) this.cooldown = 100;
            return this.cover != null;
        }

        @Nullable
        private BlockPos findCover() {
            BlockPos o = this.rex.blockPosition();
            LivingEntity from = this.rex.getRunningFrom();
            BlockPos best = null;
            double bestScore = Double.MAX_VALUE;
            for (int i = 0; i < 40; i++) {
                int x = o.getX() + this.rex.getRandom().nextInt(33) - 16;
                int z = o.getZ() + this.rex.getRandom().nextInt(33) - 16;
                int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(y - o.getY()) > 4) continue;
                BlockPos p = new BlockPos(x, y, z);
                if (!this.rex.coveredAt(p) || !this.rex.level().getBlockState(p).isAir()) continue;
                double score = p.distSqr(o);
                if (from != null && from.distanceToSqr(Vec3.atCenterOf(p)) < from.distanceToSqr(this.rex)) score += 400.0D;   // not toward it
                if (score < bestScore) {
                    bestScore = score;
                    best = p;
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            BlockPos c = this.cover;
            if (c != null) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, this.rex.isFleeing() ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK);
                ModLog.info("{} runs for the cover of the trees", ModLog.who(this.rex));
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.cover != null && this.ticks < 400 && this.rex.isAlive() && this.rex.isBaby();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos c = this.cover;
            if (c == null) return;
            if (this.rex.blockPosition().distSqr(c) <= 2.0D || this.rex.coveredAt(this.rex.blockPosition()) && this.ticks > 20) {
                this.rex.getNavigation().stop();                      // hidden: keep still
                if (!this.rex.isFleeing() && this.ticks > 200) this.cover = null;
            } else if (this.ticks % 20 == 0) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, this.rex.isFleeing() ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK);
            }
        }

        @Override
        public void stop() {
            this.cover = null;
            this.cooldown = 200;
        }
    }

    // =========================================================================== nesting: a clutch at the forest edge, left

    /** The forest edge: open sky over the spot, trees close by. */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos o = this.blockPosition();
        for (int i = 0; i < 40; i++) {
            BlockPos p = o.offset(this.random.nextInt(17) - 8, this.random.nextInt(3) - 1, this.random.nextInt(17) - 8);
            if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) || !level.canSeeSky(p)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (this.coveredAt(p.relative(d, 3)) || this.coveredAt(p.relative(d, 5))) return p;
            }
        }
        return super.findNestSpot(level);
    }

    /** A clutch of eggs at the forest edge - and then the parents move on (they never tend the nest). */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        super.spawnChildFromBreeding(level, mate);
        BlockPos nest = this.getNestPos();
        if (nest == null) return;
        BlockState egg = level.getBlockState(nest);
        int more = 1 + this.random.nextInt(2);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (more <= 0) break;
            BlockPos p = nest.relative(d);
            if (level.isEmptyBlock(p) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) && egg.getBlock() instanceof IndominusEggBlock) {
                level.setBlock(p, this.eggFor(mate, this.random), 3);
                if (mate instanceof IndominusRex other && this.getGenes() != null && other.getGenes() != null) {
                    com.prehistoricreborn.genetics.NestGenes.get(level).put(p, this.getGenes(), other.getGenes());
                }
                more--;
            }
        }
        ModLog.info("{} laid a clutch at the forest edge at {} - and the herd moves on", ModLog.who(this), nest.toShortString());
        this.setNestPos(null);
        if (mate instanceof IndominusRex other) other.setNestPos(null);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.warnCooldown > 0) this.warnCooldown--;
        if (this.crackDelay >= 0 && --this.crackDelay < 0) {
            this.crack(0.8F);
            if (this.crackIsWarning) this.deterPredators();
            this.crackIsWarning = false;
        }
        this.tickSweep();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.sweepAnimO = this.sweepAnim;
            this.sweepAnim += (this.entityData.get(DATA_SWEEP) - this.sweepAnim) * 0.2F;
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.diploNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.diploMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.diploAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.diploArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Diplodocus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DIPLODOCUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Diplodocus baby = ModEntities.DIPLODOCUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Diplodocus d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkDiplodocusSpawnRules(EntityType<Diplodocus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Diplodocus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.DIPLO_CALF.get() : ModSounds.DIPLO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.DIPLO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.DIPLO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.DIPLO_CALF.get() : ModSounds.DIPLO_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.DIPLO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.DIPLO_CALF.get() : ModSounds.DIPLO_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.DIPLO_STEP.get();
            case CHIRP -> ModSounds.DIPLO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.DIPLO_CALF.get() : ModSounds.DIPLO_RUMBLE.get();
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
        return ModSounds.DIPLO_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.DIPLO_CALF.get() : ModSounds.DIPLO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DIPLO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DIPLO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 2.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.DIPLO_STEP.get();
    }

}
