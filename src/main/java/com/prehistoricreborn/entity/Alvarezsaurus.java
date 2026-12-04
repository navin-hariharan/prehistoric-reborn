package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Alvarezsaurus calvoi - named by Jose Bonaparte in 1991 for the historian Don Gregorio Alvarez - a small alvarezsaurid
 * of the Late Cretaceous Bajo de la Carpa Formation (Neuquen, Patagonia, ~86-83 million years ago): ~1-1.4 m long,
 * about half of it tail, ~3 kg, on long runner's legs with a long metatarsus. Its relatives (Mononykus, Shuvuuia) had
 * very short, powerfully built arms ending in one enlarged thumb claw - a digging tool for tearing into insect nests,
 * as an anteater does - a small skull with tiny teeth, owl-like hearing and big eyes for foraging at night (Choiniere et
 * al. 2021). Prehistoric Planet ("Deserts") shows a barn-owl-coloured alvarezsaurid. Built on the shared senses and AI,
 * a small insectivore ({@link #killsOnSight()} is false) that keeps to the small hunters' rule with players:
 * <ul>
 *   <li><b>The insect digger</b>: it scratches and claws into the ground (dirt, coarse dirt, podzol, rooted dirt, mud,
 *       grass) after termites and beetle grubs - the one-claw dig, dust flying, a snuffle - and eats what it finds.
 *       Cosmetic: the ground is not changed.</li>
 *   <li><b>The silverfish hunter</b>: its keen ears hear silverfish inside infested stone; it claws the block open
 *       (only with mobGriefing on: the block turns back into its plain stone) and snaps up the silverfish that bolts
 *       out. It hunts silverfish, endermites and tadpoles - nothing bigger.</li>
 *   <li><b>A night forager</b>: active at night (it sleeps by day), it sees well in the dark and hears faint sounds
 *       from half again as far as the others.</li>
 *   <li><b>Skittish</b>: anything big that comes for it (or comes close) sends it bolting, jinking aside with a hop
 *       when the pursuer closes in; its flock's alarm call sets every one of them near by running.</li>
 *   <li><b>Small flocks</b>. With players it keeps to the small hunters' rule ({@link IndominusRex#smallHunterMayAttack}:
 *       a flock of [aggression] smallCarnivorePackSize takes on a healthy player, a lone one only a hurt or sleeping
 *       one); otherwise it bolts - and a cornered, hurt one bites and claws back.</li>
 *   <li>A male and a female lay a clutch of small eggs. Four colour schemes: Barn Owl (Prehistoric Planet), Neuquen,
 *       Nightjar and Ochre - all feathered, with an owl-like facial disc.</li>
 * </ul>
 */
public class Alvarezsaurus extends IndominusRex {

    /** Renderer scale: hips ~0.41 blocks up, ~1.3 blocks from snout to tail tip, the head ~0.6 blocks up. */
    public static final float ALVA_MODEL_SCALE = 0.143F;
    /** The colour schemes, by variant id (textures/entity/alvarezsaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"barn_owl", "neuquen", "nightjar", "ochre"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/alvarezsaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/alvarezsaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How far it notices a big animal coming for it, and how close one may come before it bolts anyway. */
    public static final double WARY_RANGE = 14.0D;
    public static final double TOO_CLOSE = 6.0D;
    /** How far its flock hears the alarm call. */
    public static final double ALARM_RANGE = 14.0D;
    /** How far it looks for ground to dig in, and for silverfish in infested stone. */
    public static final int DIG_SEARCH = 6;
    public static final int INFESTED_SEARCH = 8;
    /** Its own kind within this range count as its flock. */
    public static final double GROUP_RANGE = 16.0D;
    /** How much further than the others it hears faint sounds (owl-like ears). */
    public static final float KEEN_EARS = 1.5F;

    // ---- the escape
    @Nullable
    private LivingEntity boltFrom;
    private int jinkSide = 1;
    private int hopCooldown;
    // ---- digging
    @Nullable
    private BlockPos digAt;
    private boolean digInfested;
    private int digTicks;
    private int digStrikes;
    private int digCooldown = 200;
    // ---- wariness
    private int waryCooldown;
    private int alarmCooldown;
    private int groupNear = 1;

    public Alvarezsaurus(EntityType<? extends Alvarezsaurus> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        // the small head on the slender neck, the long thin tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.4F, 2.55F);
        this.placePart("neck", 2.05F, 2.35F);
        this.placePart("tail_base", -2.05F, 2.1F);
        this.placePart("tail_mid", -3.6F, 2.0F);
        this.placePart("tail_tip", -5.2F, 1.85F);
    }

    public static AttributeSupplier.Builder createAlvarezsaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)                  // a long-legged runner
                .add(Attributes.ATTACK_DAMAGE, 1.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.55D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);               // ~3 kg: it drops off ledges unhurt
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);   // an insect-eater: it never lies in wait
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Alvarezsaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isBolting()) return name + " (bolting)";
        if (this.isDigging()) return name + " (digging for insects)";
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
        return ALVA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    @Override
    public boolean holdsInJaws() {
        return true;
    }

    @Override
    public boolean stalksLow() {
        return true;
    }

    // =========================================================================== senses: a night forager

    /** It forages by night and sleeps by day ([alvarezsaurus] nocturnal). */
    @Override
    public boolean isRestTime() {
        return IndominusConfig.alvaNocturnal() ? !this.level().isNight() : super.isRestTime();
    }

    /** Big eyes: it sees almost as well in the dark as by day. */
    @Override
    public double sightRange(LivingEntity e) {
        double vis = e.getVisibilityPercent(this);
        if (e.isInvisible()) vis = Math.max(vis, 0.3D);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double range = VISION_RANGE * 0.6D * vis * (0.85D + 0.15D * light / 15.0D);
        if (e.isShiftKeyDown() || e.isSteppingCarefully()) range *= 0.6D;
        return range;
    }

    /** Owl-like ears: faint sounds carry half again as far for it. */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, IndominusConfig.alvaKeenEars() ? volume * KEEN_EARS : volume, kind);
    }

    // =========================================================================== temperament

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Alvarezsaurus && other != this || super.isAlly(other);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Alvarezsaurus) return false;
        return super.isRival(other);
    }

    /**
     * Players: the small hunters' rule ([aggression] carnivoresAttackPlayers / smallCarnivorePackSize /
     * smallCarnivoreHurtFraction) - its flock takes on a healthy player, a lone one only a hurt or sleeping one.
     * Otherwise a player is a danger it bolts from (a cornered one still bites back - see #hurt).
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (entity instanceof Player p) return this.canHunt() && IndominusRex.smallHunterMayAttack(p, this.groupNear);
        return super.canHuntPlayer(entity);
    }

    public int groupSize() {
        return this.groupNear;
    }

    /** Anything much bigger than it that could hurt it. */
    public boolean isBigThreat(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof Alvarezsaurus) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && !this.canHuntPlayer(p);   // (its flock's quarry: no bolting)
        if (e instanceof SmallPetDinosaur pet && !pet.isBaby() && !dwarfsMe(pet)) return false;
        if (e instanceof IndominusRex r) return !r.isBaby() && dwarfsMe(r);
        return e.getBbWidth() * e.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 2.0F
                && com.prehistoricreborn.entity.ecology.FoodChain.isHostileFoe(e);
    }

    private boolean dwarfsMe(LivingEntity e) {
        return this.getBbWidth() * this.getBbHeight() < e.getBbWidth() * e.getBbHeight() * 0.6F;
    }

    // =========================================================================== skittish: the bolt and the flock alarm

    public boolean isBolting() {
        return this.isFleeing();
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        boolean was = this.isFleeing();
        super.fleeFrom(predator, ticks);
        this.boltFrom = predator;
        if (!was && this.isFleeing()) {
            this.stopDigging();
            if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.STARTLE);
            this.soundAlarm(predator);
        }
    }

    /** The alarm call: every one of its flock that hears it bolts from the same danger. */
    private void soundAlarm(LivingEntity danger) {
        if (!IndominusConfig.alvaFlockAlarm() || this.alarmCooldown > 0 || this.isBaby() && this.random.nextBoolean()) return;
        this.alarmCooldown = 100;
        this.playSound(ModSounds.ALVA_ALARM.get(), 1.0F, this.getVoicePitch());
        for (Alvarezsaurus a : this.level().getEntitiesOfClass(Alvarezsaurus.class, this.getBoundingBox().inflate(ALARM_RANGE, 6.0D, ALARM_RANGE),
                x -> x != this && x.isAlive() && !x.isFleeing())) {
            a.alarmCooldown = 60 + a.random.nextInt(40);                 // (they don't all call at once)
            if (a.isSleeping()) a.wakeUp();
            a.setTarget(null);
            a.fleeFrom(danger, 80 + a.random.nextInt(60));
        }
        ModLog.info("{} sounds the alarm at {}", ModLog.who(this), ModLog.who(danger));
    }

    /** While it runs: when the pursuer is right on its tail it jinks aside with a sideways hop. */
    private void tickBolt() {
        if (this.hopCooldown > 0) this.hopCooldown--;
        LivingEntity p = this.boltFrom;
        if (!this.isFleeing() || p == null || !p.isAlive()) return;
        Vec3 away = this.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D);
        if (away.lengthSqr() < 1.0E-4D) return;
        away = away.normalize();
        if (this.hopCooldown <= 0 && this.onGround() && !this.isInWater() && this.distanceTo(p) < 3.0D + p.getBbWidth() * 0.5D) {
            this.jinkSide = this.random.nextBoolean() ? 1 : -1;
            Vec3 side = new Vec3(-away.z, 0.0D, away.x);
            Vec3 hop = side.scale(this.jinkSide * 0.5D).add(away.scale(0.25D));
            this.setDeltaMovement(hop.x, 0.4D, hop.z);
            this.hasImpulse = true;
            this.hopCooldown = 25 + this.random.nextInt(15);
            ModLog.debug("{} JINKS aside from {}", ModLog.who(this), ModLog.who(p));
        }
    }

    /** Every second: count its flock; anything big coming for it (or coming close) - it bolts. */
    private void tickWary() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.waryCooldown > 0) {
            this.waryCooldown--;
            return;
        }
        this.waryCooldown = 20;
        this.groupNear = 1 + this.level().getEntitiesOfClass(Alvarezsaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                c -> c != this && c.isAlive() && !c.isBaby()).size();
        if (this.isFleeing() || this.isSleeping() && this.random.nextInt(3) != 0) return;
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(WARY_RANGE, 6.0D, WARY_RANGE),
                this::isBigThreat);
        LivingEntity worst = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : near) {
            boolean huntingMe = e instanceof Mob m && m.getTarget() == this;
            double d = this.distanceTo(e);
            boolean player = e instanceof Player;
            if (player && !(d < 4.5D || d < 9.0D && e.getDeltaMovement().horizontalDistanceSqr() > 0.03D && movingAt(e))) continue;
            if (!player && !huntingMe && d > TOO_CLOSE + e.getBbWidth()) continue;
            if (!player && !huntingMe && !this.canSee(e, false) && d > 4.0D) continue;
            if (d < best) {
                best = d;
                worst = e;
            }
        }
        if (worst == null) return;
        ModLog.info("{} bolts from {}", ModLog.who(this), ModLog.who(worst));
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() != null) this.setTarget(null);
        this.fleeFrom(worst, 100 + this.random.nextInt(60));
    }

    private boolean movingAt(LivingEntity e) {
        Vec3 v = e.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
        Vec3 to = this.position().subtract(e.position()).multiply(1.0D, 0.0D, 1.0D);
        return v.lengthSqr() > 1.0E-4D && to.lengthSqr() > 1.0E-4D && v.normalize().dot(to.normalize()) > 0.7D;
    }

    // =========================================================================== hunting: insects and tiny things only

    /** Silverfish, endermites, tadpoles - the food chain's smallest prey; nothing as big as a chicken or a rabbit. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!super.isPrey(entity)) return false;
        return entity.getBbWidth() * entity.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 0.6F;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && (target instanceof Silverfish || target instanceof Endermite)) {
            this.playAction(IndominusAction.SWALLOW);
            this.onAte();
        }
    }

    // =========================================================================== the insect digger

    public boolean isDigging() {
        return this.digAt != null && this.digTicks > 0;
    }

    private static boolean diggable(BlockState s) {
        return s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.MUD)
                || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.MYCELIUM) || s.is(Blocks.PACKED_MUD);
    }

    private boolean grief() {
        return this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /**
     * Idle and peckish (at its active time, or hungry): it picks a patch of earth near by - or infested stone, whose
     * silverfish its ears pick up - goes there and digs with its thumb claw.
     */
    private void tickDig() {
        if (this.digCooldown > 0) this.digCooldown--;
        if (this.digAt != null) {
            this.tickDigging();
            return;
        }
        if (!IndominusConfig.alvaDigging() || this.digCooldown > 0 || this.getTarget() != null || this.isFleeing() || this.isSleeping()
                || this.isActionLocked() || this.getBehaviourState() != IndominusState.IDLE || this.isInWater()) return;
        boolean peckish = this.isHungry() || this.wantsFood() || !this.isRestTime() && this.random.nextInt(3) == 0;
        if (!peckish) {
            this.digCooldown = 200;
            return;
        }
        this.digCooldown = 160 + this.random.nextInt(200);
        BlockPos here = this.blockPosition();
        // silverfish in infested stone first (it can hear them); only with mobGriefing, as it claws the block open
        if (IndominusConfig.alvaSilverfishDigging() && this.grief() && !this.isBaby()) {
            for (BlockPos p : BlockPos.betweenClosed(here.offset(-INFESTED_SEARCH, -3, -INFESTED_SEARCH), here.offset(INFESTED_SEARCH, 2, INFESTED_SEARCH))) {
                if (this.level().getBlockState(p).getBlock() instanceof InfestedBlock && this.exposed(p)) {
                    this.startDig(p.immutable(), true);
                    return;
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            BlockPos p = here.offset(this.random.nextInt(DIG_SEARCH * 2 + 1) - DIG_SEARCH, 0, this.random.nextInt(DIG_SEARCH * 2 + 1) - DIG_SEARCH);
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos q = p.offset(0, dy - 1, 0);
                if (diggable(this.level().getBlockState(q)) && this.level().getBlockState(q.above()).getCollisionShape(this.level(), q.above()).isEmpty()) {
                    this.startDig(q.immutable(), false);
                    return;
                }
            }
        }
    }

    /** Some face of the block is open air (it can reach it). */
    private boolean exposed(BlockPos p) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (d == net.minecraft.core.Direction.DOWN) continue;
            if (this.level().getBlockState(p.relative(d)).getCollisionShape(this.level(), p.relative(d)).isEmpty()) return true;
        }
        return false;
    }

    private void startDig(BlockPos at, boolean infested) {
        this.digAt = at;
        this.digInfested = infested;
        this.digTicks = 400;                     // the time it gives itself to get there and dig
        this.digStrikes = 0;
        ModLog.debug("{} goes to dig at {} ({})", ModLog.who(this), at, infested ? "silverfish" : "insects");
    }

    private void stopDigging() {
        this.digAt = null;
        this.digTicks = 0;
        this.digStrikes = 0;
    }

    private void tickDigging() {
        BlockPos at = this.digAt;
        if (at == null) return;
        BlockState state = this.level().getBlockState(at);
        boolean still = this.digInfested ? state.getBlock() instanceof InfestedBlock : diggable(state);
        if (--this.digTicks <= 0 || !still || this.getTarget() != null || this.isFleeing() || this.isSleeping() || this.isInWater()) {
            this.stopDigging();
            return;
        }
        Vec3 c = Vec3.atCenterOf(at);
        Vec3 stand = this.digInfested ? c : c.add(0.0D, 0.5D, 0.0D);
        double h = Math.sqrt(Mth.square(this.getX() - stand.x) + Mth.square(this.getZ() - stand.z));
        if (h > 1.3D || Math.abs(this.getY() - stand.y) > 1.6D) {
            if (this.digTicks % 20 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(stand.x, stand.y, stand.z, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        if (this.isActionLocked()) return;
        // the one-claw dig: a strike, dust and clods flying, a snuffle into the hole
        this.playAction(IndominusAction.SCRATCH);
        this.digStrikes++;
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), c.x, at.getY() + 1.02D, c.z, 10, 0.25D, 0.1D, 0.25D, 0.08D);
            sl.playSound(null, at, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 0.5F, 1.2F);
            if (this.random.nextBoolean()) this.playSound(ModSounds.ALVA_SNUFFLE.get(), 0.5F, this.getVoicePitch());
        }
        if (this.digStrikes < 3) return;
        if (this.digInfested) {
            this.openInfested(at, state);
        } else if (this.random.nextInt(3) != 0) {               // a nest found: termites, ants, grubs
            ModLog.debug("{} digs out insects at {}", ModLog.who(this), at);
            this.playAction(IndominusAction.CHEW);
            if (this.random.nextInt(2) == 0) this.onAte();          // a good find: half a meal
        }
        this.stopDigging();
    }

    /** It claws the infested stone open (it is plain stone again) and the silverfish inside bolts out - into its jaws. */
    private void openInfested(BlockPos at, BlockState state) {
        if (!(this.level() instanceof ServerLevel sl) || !(state.getBlock() instanceof InfestedBlock inf) || !this.grief()) return;
        sl.setBlock(at, inf.hostStateByInfested(state), 3);
        Silverfish fish = EntityType.SILVERFISH.create(sl);
        if (fish == null) return;
        Vec3 out = Vec3.atCenterOf(at).add(this.position().subtract(Vec3.atCenterOf(at)).normalize().scale(0.6D));
        fish.moveTo(out.x, Math.max(out.y, this.getY()), out.z, this.random.nextFloat() * 360.0F, 0.0F);
        sl.addFreshEntity(fish);
        fish.spawnAnim();
        this.setTarget(fish);
        ModLog.info("{} claws open infested stone at {} - a silverfish!", ModLog.who(this), at);
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.stopDigging();
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity la && la != this && this.isBigThreat(la)) {
            // cornered and hurt it bites and claws back; otherwise it bolts
            boolean cornered = this.getHealth() < this.getMaxHealth() * 0.4F && this.distanceTo(la) < 2.0D && this.random.nextInt(3) == 0;
            if (cornered && IndominusConfig.alvaFightsBack()) {
                ModLog.info("{} is cornered - it fights back at {}", ModLog.who(this), ModLog.who(la));
                this.setTarget(la);
                this.playAction(IndominusAction.HISS);
            } else {
                if (this.getTarget() == la) this.setTarget(null);
                this.fleeFrom(la, 160);
            }
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickWary();
        this.tickBolt();
        this.tickDig();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.alvaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.alvaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.alvaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.alvaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Alvarezsaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Alvarezsaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Alvarezsaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ALVAREZSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Alvarezsaurus baby = ModEntities.ALVAREZSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Alvarezsaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAlvarezsaurusSpawnRules(EntityType<Alvarezsaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AlvaDigCooldown", this.digCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.digCooldown = tag.getInt("AlvaDigCooldown");
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/alvarezsaurus)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.ALVA_CHIRP.get() : ModSounds.ALVA_CALL.get();
            case BITE, CLAW_SWIPE, TAIL_WHIP, POUNCE, GRAB -> ModSounds.ALVA_ATTACK.get();
            case HEADBUTT, HISS, SNARL, FRILL_DISPLAY -> ModSounds.ALVA_THREAT.get();
            case STARTLE -> ModSounds.ALVA_ALARM.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> this.isBaby() ? ModSounds.ALVA_CHIRP.get() : ModSounds.ALVA_CALL.get();
            case SCRATCH, CHEW -> ModSounds.ALVA_SNUFFLE.get();
            case RUMBLE, YAWN -> ModSounds.ALVA_AMBIENT.get();
            case STOMP, STAGGER -> ModSounds.ALVA_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.2F;
            case HISS, SNARL, HEADBUTT, FRILL_DISPLAY, STARTLE -> 0.9F;
            case SCRATCH, CHEW -> 0.4F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isBolting()) return this.random.nextInt(3) == 0 ? ModSounds.ALVA_ALARM.get() : null;
        if (this.isDigging()) return ModSounds.ALVA_SNUFFLE.get();
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.ALVA_CHIRP.get();
        return this.random.nextInt(5) == 0 ? ModSounds.ALVA_CALL.get() : ModSounds.ALVA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ALVA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ALVA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.75F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.4F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ALVA_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.ALVA_STEP_RUN.get() : ModSounds.ALVA_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.25F * speed + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected float footstepVolume() {
        return 0.1F;
    }
}
