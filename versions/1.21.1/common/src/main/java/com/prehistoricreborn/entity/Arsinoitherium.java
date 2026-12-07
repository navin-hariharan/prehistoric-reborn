package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreWaterRefugeGoal;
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
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Arsinoitherium zitteli, the great two-horned EMBRITHOPOD of the Late Eocene - Early Oligocene Fayum (Egypt; also
 * Arabia, and A. giganteum in Ethiopia): a MAMMAL - a distant cousin of the elephants, hyraxes and sea cows - about
 * 1.75 m at the shoulder and 3 m long, built like a heavy rhinoceros, with a huge pair of HOLLOW horns joined at their
 * roots over the nose and a small pair of knobs behind them. It lived in the wet, heavily vegetated lowland forests,
 * the coastal swamps and the edges of the MANGROVES of the Fayum's Eocene coast (the same shores as Walking with Beasts'
 * "Whale Killer"; the BBC "Sea Monsters" special and its fact file: "gentle giant of Eocene mangrove swamps", small
 * groups, much time in the water, very selective browsing). On the shared herbivore brain ({@link HerbivoreDinosaur}:
 * browsing, herds with a leader, keeping watch, defending its calves, territory, imprinting) and the shared quadruped
 * rig (QuadrupedModel + ArsinoitheriumPoser). Its own:
 * <ul>
 *   <li><b>The horn butt and the SHOVE</b>: its pillar legs were built for pushing through swamp, not for a fast charge
 *       - it fights up close, driving its horns into an enemy and SHOVING it back several blocks (a smaller creature is
 *       bowled over); its short rushes end in the same shove.</li>
 *   <li><b>Horn contests</b>: rival males show their horns side-on and toss them, bellowing; the smaller show backs
 *       down - an even match CLASHES horns, head to head, shoving and twisting until one gives way.</li>
 *   <li><b>The territorial bellow</b>: now and then an adult male gives a deep, resonant bellow that carries far (that
 *       the hollow horns, connected to the sinuses, worked as resonators is a SPECULATION); other herds answer, a rival
 *       male comes to contest it, and a hunter that isn't starving and isn't bigger than it is warned off.</li>
 *   <li><b>The foot-drum alarm</b>: the one that spots a predator drums the ground with its fore feet - a low-frequency
 *       alarm (its cochlea was tuned to low sounds, like an elephant's: it may have used seismic signals) - and herd
 *       mates far out of sight turn to watch.</li>
 *   <li><b>Wading and wallowing</b> (semi-aquatic habits were suggested from its forelimbs, though isotopes say mostly
 *       land): on a warm day it wades into shallow water or wallows in mud and comes out wet and muddy (the wet-hide
 *       overlay, drying slowly); it SWIMS well (a strong paddler: no detour round a river) and takes to deep water to
 *       escape land predators.</li>
 *   <li><b>A choosy browser</b>: leaves above all - it prefers mangrove leaves and propagules and lily pads to anything
 *       else - and fruit; it grazes little.</li>
 *   <li>Small herds; calves imprint; the females' horns are smaller and more upright (the specimens with smaller, more
 *       erect horns may be females). Four natural colourings: Fayum, Mangrove, Saddle and Red Clay.</li>
 * </ul>
 */
public class Arsinoitherium extends HerbivoreDinosaur {

    /** Renderer scale: ~2.5 blocks to the top of the withers, ~4.3 blocks from the nose to the rump (true scale). */
    public static final float ARSINO_MODEL_SCALE = 0.7F;
    public static final String[] VARIANT_NAMES = {"fayum", "mangrove", "saddle", "red_clay"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] WET_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    /** What it is showing (synced: the poser's horn display, the clash and the bellow pose). */
    public static final byte DISPLAY_NONE = 0, DISPLAY_THREAT = 1, DISPLAY_CONTEST = 2, DISPLAY_CLASH = 3, DISPLAY_BELLOW = 4;
    private static final EntityDataAccessor<Byte> DATA_DISPLAY = SynchedEntityData.defineId(Arsinoitherium.class, EntityDataSerializers.BYTE);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/arsinoitherium/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            WET_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_wet.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation wetFor(int variant) {
        return WET_TEXTURES[Mth.clamp(variant, 0, WET_TEXTURES.length - 1)];
    }

    /**
     * How big this animal's great horns are (x the model's) - fixed for each animal by its UUID and its sex, so every
     * client draws it the same: a male's 0.9-1.15, a female's smaller (0.72-0.85; the poser also stands them up more).
     */
    public static float hornScale(UUID id, boolean female) {
        long h = id.getLeastSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getMostSignificantBits();
        float u = ((h >>> 36) & 0xFFFF) / 65535.0F;
        return female ? 0.72F + 0.13F * u : 0.9F + 0.25F * u;
    }

    /** (Made on first use where needed.) */
    @Nullable
    private Arsinoitherium contestPartner;
    private int contestCooldown = 2400;
    private boolean contestLocked;
    /** The territorial bellow: ticks to the next one, ticks the bellow pose is still held, an answer to give. */
    private int bellowTimer = 1800;
    private int bellowTicks;
    private int answerIn;
    private int drumCooldown;
    /** Wading / wallowing (WallowGoal), for the logs and Jade. */
    private boolean wallowing;
    /** Client: how wet / muddy its hide is (the wet overlay), this tick and the last; and the eased clash / bellow poses. */
    private float wetness, wetnessO;
    private float clashAnim, clashAnimO, bellowAnim, bellowAnimO;

    public Arsinoitherium(EntityType<? extends Arsinoitherium> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.setPathfindingMalus(PathType.WATER, 0.0F);              // at home in the water: no detour round a river
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
        // the long, low head with the horns, the short neck, the short hanging tail (adult offsets in blocks at the
        // Indominus' scale)
        this.placePart("head", 3.95F, 1.9F);
        this.placePart("neck", 3.05F, 2.2F);
        this.placePart("tail_base", -2.75F, 2.7F);
        this.placePart("tail_mid", -2.95F, 2.0F);
        this.placePart("tail_tip", -3.05F, 1.5F);
    }

    public static AttributeSupplier.Builder createArsinoitheriumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.6D)       // a strong paddler (outswims the land hunters)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, DISPLAY_NONE);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Arsinoitherium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return switch (this.getDisplay()) {
            case DISPLAY_CONTEST -> name + " (horn contest)";
            case DISPLAY_CLASH -> name + " (clashing horns)";
            case DISPLAY_BELLOW -> name + " (bellowing)";
            default -> this.wallowing ? name + (this.isInWater() ? " (wading)" : " (wallowing)")
                    : this.isCharging() ? name + " (rushing)" : name;
        };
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
        return ARSINO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its horns and its weight. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    public byte getDisplay() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** Showing its horns (the threat, a contest, the clash, the bellow): drives the animation state's display weight. */
    @Override
    public boolean isFrillFlared() {
        return this.getDisplay() != DISPLAY_NONE || this.getBehaviourState() == IndominusState.THREAT || this.isCharging();
    }

    public boolean inContest() {
        return this.getDisplay() == DISPLAY_CONTEST || this.getDisplay() == DISPLAY_CLASH;
    }

    public boolean isClashing() {
        return this.getDisplay() == DISPLAY_CLASH;
    }

    public boolean isBellowing() {
        return this.getDisplay() == DISPLAY_BELLOW;
    }

    public boolean isWallowing() {
        return this.wallowing;
    }

    /** Client: 0..1 how wet and muddy its hide is (the renderer's wet overlay). */
    public float wetness(float pt) {
        return Mth.lerp(pt, this.wetnessO, this.wetness);
    }

    /** Client: 0..1 eased weights of the clash and the bellow poses (ArsinoitheriumPoser). */
    public float clashAnim(float pt) {
        return Mth.lerp(pt, this.clashAnimO, this.clashAnim);
    }

    public float bellowAnim(float pt) {
        return Mth.lerp(pt, this.bellowAnimO, this.bellowAnim);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.wetnessO = this.wetness;
            boolean soaking = this.isInWaterOrRain() || this.getBlockStateOn().is(Blocks.MUD)
                    || this.level().getBlockState(this.blockPosition()).is(Blocks.MUD);
            // soaked in a few ticks; dries over about a minute and a half
            this.wetness = soaking ? Math.min(1.0F, this.wetness + 0.08F) : Math.max(0.0F, this.wetness - 1.0F / 1800.0F);
            this.clashAnimO = this.clashAnim;
            this.bellowAnimO = this.bellowAnim;
            byte d = this.getDisplay();
            this.clashAnim = d == DISPLAY_CLASH ? Math.min(1.0F, this.clashAnim + 0.1F) : Math.max(0.0F, this.clashAnim - 0.1F);
            this.bellowAnim = d == DISPLAY_BELLOW ? Math.min(1.0F, this.bellowAnim + 0.1F) : Math.max(0.0F, this.bellowAnim - 0.07F);
        }
    }

    private void updateDisplay() {
        byte d = DISPLAY_NONE;
        if (this.isAlive() && !this.isBaby()) {
            if (this.contestPartner != null) d = this.contestLocked ? DISPLAY_CLASH : DISPLAY_CONTEST;
            else if (this.bellowTicks > 0) d = DISPLAY_BELLOW;
            else if (this.getBehaviourState() == IndominusState.THREAT || this.isCharging() || this.getTarget() != null) d = DISPLAY_THREAT;
        }
        if (d != this.getDisplay()) this.entityData.set(DATA_DISPLAY, d);
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this) {
            @Override
            public boolean canUse() {
                return IndominusConfig.arsinoWaterRefuge() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new ContestGoal(this));
        this.goalSelector.addGoal(8, new WallowGoal(this));
    }

    /** It fights up close: short rushes and the horn butt that shoves (HerbivoreDefendGoal's HEADBUTT style). */
    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.HEADBUTT;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.arsinoTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.arsinoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.5D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** A browser: leaves, shoots and fruit up to about 2 blocks up (its head is carried low: the measured envelope). */
    @Override
    public int browseReach() {
        return 2;
    }

    /** (Its rivals show their horns first - ContestGoal - and only clash over an even match.) */
    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** Small groups (the BBC's "small groups"). */
    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 14.0D;
    }

    /** A short rush ends in a butt and a shove - its legs weren't made for a fast charge. */
    @Override
    public float chargeDamage() {
        return 1.3F;
    }

    /** A choosy browser: mangrove leaves and propagules first, then lily pads and the other water plants. */
    @Override
    public int extraPlantAppeal(BlockState state) {
        if (state.is(Blocks.MANGROVE_LEAVES) || state.is(Blocks.MANGROVE_PROPAGULE)) return 10;
        if (state.is(Blocks.LILY_PAD)) return 8;
        if (state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)) return 6;
        return 0;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.MANGROVE_PROPAGULE) || stack.is(Items.MANGROVE_LEAVES) || stack.is(Items.LILY_PAD)
                || stack.is(Items.OAK_LEAVES) || stack.is(Items.JUNGLE_LEAVES) || stack.is(Items.GLOW_BERRIES);
    }

    // =========================================================================== the horn butt and the shove

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isDeadOrDying()) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 55.0F, false)
                    && this.distanceTo(target) < 3.5D * s + 2.0D + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 1.25F, 1.0F);
                if (target.isAlive()) this.shove(target, 1.0F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A rush that reaches its target: the gore, then the shove. */
    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (t.isAlive()) this.shove(t, 0.8F);
    }

    /**
     * Shoves the target back: a big push straight away from it, harder the heavier it is next to the target; a
     * smaller creature is bowled over (slowed hard for a moment). A calf only nudges.
     */
    void shove(LivingEntity t, float strength) {
        if (!IndominusConfig.arsinoShove() || this.level().isClientSide()) return;
        Vec3 d = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        d = d.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : d.normalize();
        double mine = this.getBbWidth() * this.getBbWidth() * this.getBbHeight();
        double theirs = Math.max(0.05D, t.getBbWidth() * t.getBbWidth() * t.getBbHeight());
        double ratio = Mth.clamp(Math.cbrt(mine / theirs), 0.4D, 1.6D);
        double push = (this.isBaby() ? 0.25D : 1.15D) * ratio * strength * (1.0D - 0.6D * t.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (push < 0.05D) return;
        t.push(d.x * push, 0.25D + 0.1D * push, d.z * push);
        t.hurtMarked = true;
        boolean bowled = !this.isBaby() && theirs < mine * 0.6D;
        if (bowled) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3), this);
        ModLog.info("{} SHOVES {} back{}", ModLog.who(this), ModLog.who(t), bowled ? " - bowled over" : "");
    }

    // =========================================================================== the foot-drum alarm

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (!IndominusConfig.arsinoFootDrum() || this.isBaby() || this.drumCooldown > 0 || this.level().isClientSide()) return;
        this.drumCooldown = 300;
        if (!this.isActionLocked()) this.playAction(IndominusAction.STOMP);
        int alerted = 0;
        for (Arsinoitherium a : this.level().getEntitiesOfClass(Arsinoitherium.class, this.getBoundingBox().inflate(40.0D, 12.0D, 40.0D),
                a -> a != this && a.isAlive() && a.getTarget() == null && a.getBehaviourState() != IndominusState.THREAT)) {
            a.drumCooldown = Math.max(a.drumCooldown, 200);                  // (they don't all drum it on again)
            a.watch(predator);
            alerted++;
        }
        ModLog.info("{} DRUMS the ground at {} - {} herd mates alerted", ModLog.who(this), ModLog.who(predator), alerted);
    }

    // =========================================================================== the territorial bellow

    /** A deep, resonant bellow (ROAR) that carries far; `answer`: an answer to another's (it doesn't call others on). */
    void bellow(boolean answer) {
        if (this.isActionLocked()) return;
        this.playAction(IndominusAction.ROAR);
        this.bellowTicks = 50;
        if (!(this.level() instanceof ServerLevel sl)) return;
        double r = IndominusConfig.arsinoBellowRadius();
        ModLog.info("{} {} (heard to {} blocks)", ModLog.who(this), answer ? "ANSWERS with a bellow" : "BELLOWS over its territory", (int) r);
        if (answer) return;
        int answers = 0, rivals = 0;
        for (Arsinoitherium a : sl.getEntitiesOfClass(Arsinoitherium.class, this.getBoundingBox().inflate(r, 24.0D, r),
                a -> a != this && a.isAlive() && !a.isBaby() && a.getTarget() == null && a.getBehaviourState() != IndominusState.SLEEP)) {
            double d = a.distanceTo(this);
            if (d > r) continue;
            boolean sameHerd = d < this.herdRadius() * 1.5D;
            if (!a.isFemale() && !this.isFemale() && d < 32.0D && ContestGoal.fit(a) && ContestGoal.fit(this)) {
                a.contestCooldown = 0;                                       // a rival male: comes to contest it
                this.contestCooldown = 0;
                a.getNavigation().moveTo(this, SPEED_WALK);
                a.getLookControl().setLookAt(this, 30.0F, 30.0F);
                rivals++;
            } else if (!sameHerd && a.answerIn <= 0 && a.random.nextInt(2) == 0) {
                a.answerIn = 30 + a.random.nextInt(60);                      // another herd answers
                answers++;
            }
        }
        // a hunter that isn't starving and isn't bigger than it is warned off
        double warn = r / 3.0D;
        for (IndominusRex p : sl.getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(warn),
                p -> p.isAlive() && !p.isHerbivore() && !p.killsOnSight() && !p.isHungry() && !p.isBaby()
                        && p.getBehaviourState() != IndominusState.SUBMIT)) {
            if (p.getBbWidth() * p.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.2F) continue;
            LivingEntity pt = p.getTarget();
            if (pt instanceof Arsinoitherium || pt == null && p.distanceTo(this) < 16.0D) {
                ModLog.info("{} is WARNED off by the bellow of {}", ModLog.who(p), ModLog.who(this));
                p.beginSubmit(this, 60, true);
            }
        }
        if (answers + rivals > 0) ModLog.debug("{}: {} answer, {} rival(s) come", ModLog.who(this), answers, rivals);
    }

    private void tickBellow() {
        if (this.bellowTicks > 0) this.bellowTicks--;
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isBaby() && this.getTarget() == null) this.bellow(true);
        if (--this.bellowTimer > 0) return;
        this.bellowTimer = 2400 + this.random.nextInt(3600);
        if (!IndominusConfig.arsinoBellow() || this.isBaby() || this.isFemale() || this.getTarget() != null || this.isLethargic()
                || this.getBehaviourState() != IndominusState.IDLE || this.isFleeing()) return;
        this.bellow(false);
    }

    /** A warned intruder gets the bellow too (the horns turned on it). */
    @Override
    public void addEnemy(LivingEntity e, int ticks) {
        super.addEnemy(e, ticks);
        if (e instanceof Player && !this.isBaby() && this.bellowTicks <= 0 && this.random.nextInt(3) == 0 && !this.level().isClientSide()) {
            this.bellow(true);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.contestPartner != null && (this.tickCount + this.getId()) % 20 == 0
                && (this.contestPartner.isRemoved() || !this.contestPartner.isAlive() || this.contestPartner.contestPartner != this)) {
            this.contestPartner = null;                                                  // (the other one is gone: the contest is off)
        }
        if (this.contestCooldown > 0) this.contestCooldown--;
        if (this.drumCooldown > 0) this.drumCooldown--;
        this.tickBellow();
        this.updateDisplay();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.arsinoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.arsinoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.arsinoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.arsinoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Arsinoitherium && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Arsinoitherium;
    }

    /** A mammal: the "egg" is the lab's embryo pod (as the Smilodon's), standing in for a birth. */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Arsinoitherium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ARSINOITHERIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Arsinoitherium baby = ModEntities.ARSINOITHERIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Arsinoitherium s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ContestCooldown", this.contestCooldown);
        tag.putInt("BellowTimer", this.bellowTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ContestCooldown")) this.contestCooldown = tag.getInt("ContestCooldown");
        if (tag.contains("BellowTimer")) this.bellowTimer = tag.getInt("BellowTimer");
    }

    // =========================================================================== spawning

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkArsinoitheriumSpawnRules(EntityType<Arsinoitherium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                        BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Arsinoitherium recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.ARSINO_CALF.get() : ModSounds.ARSINO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.ARSINO_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.ARSINO_CALF.get() : ModSounds.ARSINO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.ARSINO_STEP.get();
            case CHIRP -> ModSounds.ARSINO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.ARSINO_CALF.get()
                    : this.isInLove() ? ModSounds.ARSINO_MATE.get() : ModSounds.ARSINO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? 1.0F : 4.0F;                         // (the bellow carries far)
            case HISS, SNARL, FRILL_DISPLAY -> 1.6F;
            case STOMP -> 2.0F;                                              // (the foot drum)
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.ARSINO_CALF.get();
        return this.isInLove() ? ModSounds.ARSINO_MATE.get() : ModSounds.ARSINO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ARSINO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ARSINO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ARSINO_STEP.get();
    }

    // =========================================================================== goals

    /**
     * Rival males: a horn contest. They square up, then take turns showing their horns side-on and tossing them, with
     * a bellow - most contests end there, the smaller show backing down; an even match comes to CLASHING horns: head to
     * head, shoving and twisting, until one gives way. Nobody is killed: a contest that drags on, or leaves either of
     * them hurt, ends.
     */
    static final class ContestGoal extends Goal {
        private final Arsinoitherium rex;
        @Nullable
        private Arsinoitherium rival;
        private int ticks;
        private int clashes;
        private boolean done;

        ContestGoal(Arsinoitherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        static boolean fit(Arsinoitherium h) {
            IndominusState s = h.getBehaviourState();
            return h.isAlive() && !h.isBaby() && !h.isFemale() && h.contestPartner == null && h.contestCooldown <= 0 && !h.isLethargic()
                    && h.getHealth() > h.getMaxHealth() * 0.75F && h.getTarget() == null && !h.isInLove() && !h.isFleeing()
                    && (s == IndominusState.IDLE || s == IndominusState.FEED || s == IndominusState.ALERT);
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.arsinoHornContests() || !fit(this.rex) || this.rex.getRandom().nextInt(300) != 0) return false;
            for (Arsinoitherium h : this.rex.level().getEntitiesOfClass(Arsinoitherium.class, this.rex.getBoundingBox().inflate(16.0D),
                    h -> h != this.rex && fit(h))) {
                this.rival = h;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Arsinoitherium r = this.rival;
            return !this.done && r != null && r.isAlive() && r.contestPartner == this.rex && this.ticks < 600 && this.rex.getTarget() == null
                    && r.getTarget() == null && this.rex.getHealth() > this.rex.getMaxHealth() * 0.6F && r.getHealth() > r.getMaxHealth() * 0.6F
                    && !this.rex.isFleeing() && !r.isFleeing() && this.rex.getBehaviourState() != IndominusState.SUBMIT;
        }

        @Override
        public void start() {
            Arsinoitherium r = this.rival;
            if (r == null) return;
            ModLog.info("{} and {} square up - a HORN CONTEST", ModLog.who(this.rex), ModLog.who(r));
            this.ticks = 0;
            this.clashes = 0;
            this.done = false;
            this.rex.contestPartner = r;
            r.contestPartner = this.rex;
            this.rex.contestLocked = false;
            r.contestLocked = false;
            this.rex.setBehaviourState(IndominusState.THREAT);
            r.setBehaviourState(IndominusState.THREAT);
            this.rex.playAction(IndominusAction.FRILL_DISPLAY);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        /** How good a show it makes: its health, boldness and its horns (bigger horns look bigger). */
        private static float show(Arsinoitherium c) {
            return c.getHealth() / c.getMaxHealth() + c.getBoldness() * 0.3F + 0.5F * (hornScale(c.getUUID(), false) - 0.9F)
                    + c.getRandom().nextFloat() * 0.25F;
        }

        @Override
        public void tick() {
            Arsinoitherium r = this.rival;
            if (r == null) return;
            this.ticks++;
            this.rex.claimState();
            r.setBehaviourState(IndominusState.THREAT);              // (it owns the rival's state for the contest)
            r.getNavigation().stop();
            r.turnBodyToward(this.rex.getX(), this.rex.getZ(), 8.0F);
            r.getLookControl().setLookAt(this.rex, 30.0F, 30.0F);
            this.rex.getLookControl().setLookAt(r, 30.0F, 30.0F);
            double gap = (this.rex.getBbWidth() + r.getBbWidth()) * 0.5D + 2.5D * this.rex.sizeScale();
            double d = Math.sqrt(this.rex.distanceToSqr(r));
            if (!this.rex.contestLocked) {
                // the display: a few lengths apart, each in turn showing its horns side-on and tossing them, bellowing
                if (d > gap + 5.0D) {
                    this.rex.getNavigation().moveTo(r, 0.5D);
                } else {
                    this.rex.getNavigation().stop();
                    this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
                }
                if (this.ticks % 40 == 10) {
                    Arsinoitherium shower = (this.ticks / 40) % 2 == 0 ? this.rex : r;
                    if (!shower.isActionLocked()) shower.playAction(IndominusAction.FRILL_DISPLAY);
                }
                if (this.ticks == 90) {
                    Arsinoitherium caller = this.rex.getRandom().nextBoolean() ? this.rex : r;
                    caller.bellow(true);
                }
                if (this.ticks >= 170) {
                    float mine = show(this.rex), theirs = show(r);
                    if (Math.abs(mine - theirs) > 0.15F) {
                        this.decide(mine >= theirs ? this.rex : r, "the horn display");
                    } else {
                        ModLog.info("{} and {} are an even match - they CLASH HORNS", ModLog.who(this.rex), ModLog.who(r));
                        this.rex.contestLocked = true;
                        r.contestLocked = true;
                        this.ticks = 0;
                    }
                }
                return;
            }
            // clashing horns: head to head, they shove and twist - one gains a little ground, then the other
            if (d > gap + 0.5D) {
                this.rex.getNavigation().moveTo(r, 0.6D);
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
            if (this.ticks % 30 == 0) {
                Arsinoitherium pusher = (this.clashes % 2 == 0) ? this.rex : r;
                Arsinoitherium pushed = pusher == this.rex ? r : this.rex;
                pusher.playAction(IndominusAction.HEADBUTT);
                Vec3 dir = pushed.position().subtract(pusher.position());
                dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(dir.x, 0.0D, dir.z).normalize();
                pushed.push(dir.x * 0.35D, 0.0D, dir.z * 0.35D);
                pushed.rawHurt(pushed.damageSources().mobAttack(pusher), 0.8F);
                this.clashes++;
            }
            if (this.clashes >= 5 + this.rex.getRandom().nextInt(4)) {
                float mine = this.rex.getHealth() / this.rex.getMaxHealth() + this.rex.getBoldness() * 0.2F + this.rex.getRandom().nextFloat() * 0.2F;
                float theirs = r.getHealth() / r.getMaxHealth() + r.getBoldness() * 0.2F + r.getRandom().nextFloat() * 0.2F;
                this.decide(mine >= theirs ? this.rex : r, "clashing horns");
            }
        }

        private void decide(Arsinoitherium winner, String how) {
            Arsinoitherium r = this.rival;
            if (r == null) return;
            Arsinoitherium loser = winner == this.rex ? r : this.rex;
            ModLog.info("{} wins the contest ({}) - {} backs down", ModLog.who(winner), how, ModLog.who(loser));
            loser.setBehaviourState(IndominusState.IDLE);
            winner.setBehaviourState(IndominusState.IDLE);
            loser.beginSubmit(winner, 120, true);
            winner.bellow(true);
            this.done = true;
        }

        @Override
        public void stop() {
            Arsinoitherium r = this.rival;
            if (r != null) {
                r.contestPartner = null;
                r.contestLocked = false;
                r.contestCooldown = 3000 + r.getRandom().nextInt(3000);
                if (r.getBehaviourState() == IndominusState.THREAT) r.setBehaviourState(IndominusState.IDLE);
            }
            this.rex.contestPartner = null;
            this.rex.contestLocked = false;
            this.rex.contestCooldown = 3000 + this.rex.getRandom().nextInt(3000);
            if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
            this.rival = null;
        }
    }

    /**
     * Wading and wallowing: on a warm day (a warm biome by day, or any rain) a rested animal with nothing better to do
     * walks to shallow water close by and stands in it, cooling off and browsing the water plants - or to a patch of
     * mud and lies down in it to wallow - then comes out wet and muddy (the renderer's wet overlay, drying slowly) and
     * shakes itself.
     */
    static final class WallowGoal extends Goal {
        private static final int SEARCH = 16;
        private final Arsinoitherium rex;
        @Nullable
        private BlockPos spot;
        private boolean mud;
        private int ticks, stay, cooldown = 600;

        WallowGoal(Arsinoitherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        private boolean warm() {
            Level l = this.rex.level();
            if (l.isRaining()) return true;
            return l.isDay() && l.getBiome(this.rex.blockPosition()).value().getBaseTemperature() >= 0.7F;
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!IndominusConfig.arsinoWading() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null
                    || this.rex.isFleeing() || this.rex.isInLove() || this.rex.isLethargic() || this.rex.getRandom().nextInt(80) != 0) {
                return false;
            }
            this.cooldown = 1200 + this.rex.getRandom().nextInt(1800);
            if (!this.warm()) return false;
            this.spot = this.find();
            return this.spot != null;
        }

        /** Shallow water (1-2 deep, a firm bottom) or a mud block open to the sky's air, close by. */
        @Nullable
        private BlockPos find() {
            Level l = this.rex.level();
            BlockPos at = this.rex.blockPosition();
            RandomSource r = this.rex.getRandom();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int i = 0; i < 160; i++) {
                BlockPos p = at.offset(r.nextInt(SEARCH * 2 + 1) - SEARCH, r.nextInt(7) - 3, r.nextInt(SEARCH * 2 + 1) - SEARCH);
                boolean isMud = l.getBlockState(p.below()).is(Blocks.MUD) && l.getBlockState(p).isAir() && l.getBlockState(p.above()).isAir();
                boolean shallow = l.getFluidState(p).is(FluidTags.WATER) && l.getBlockState(p.below()).isSolid()
                        && (l.getBlockState(p.above()).isAir()
                        || l.getFluidState(p.above()).is(FluidTags.WATER) && l.getBlockState(p.above(2)).isAir());
                if (!isMud && !shallow) continue;
                double d = p.distSqr(at);
                if (d < bestD) {
                    bestD = d;
                    best = p;
                    this.mud = isMud;
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.stay = 300 + this.rex.getRandom().nextInt(400);
            BlockPos p = this.spot;
            if (p == null) return;
            ModLog.info("{} goes {} at {}", ModLog.who(this.rex), this.mud ? "to WALLOW in the mud" : "WADING", ModLog.pos(Vec3.atBottomCenterOf(p)));
            this.rex.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && this.ticks < this.stay + 400 && this.rex.getTarget() == null && !this.rex.isFleeing()
                    && this.rex.getBehaviourState() != IndominusState.THREAT && this.rex.getBehaviourState() != IndominusState.SUBMIT
                    && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public void tick() {
            BlockPos p = this.spot;
            if (p == null) return;
            this.ticks++;
            double d = this.rex.position().distanceToSqr(Vec3.atBottomCenterOf(p));
            if (!this.rex.wallowing) {
                boolean arrived = this.mud ? d < 2.0D * 2.0D : d < 2.5D * 2.5D || this.rex.isInWater() && d < 4.0D * 4.0D;
                if (arrived) {
                    this.rex.wallowing = true;
                    this.rex.getNavigation().stop();
                    this.ticks = 0;
                    if (this.mud) this.rex.setBehaviourState(IndominusState.REST);    // lies down in the mud
                } else if (this.ticks % 40 == 0) {
                    this.rex.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, SPEED_WALK);
                } else if (this.ticks > 400) {
                    this.spot = null;                                               // (can't get there)
                }
                return;
            }
            this.rex.getNavigation().stop();
            if (this.mud) this.rex.claimState();                                // (it owns the REST state while it wallows)
            if (!this.mud && this.ticks % 90 == 45 && !this.rex.isActionLocked()) {
                this.rex.playAction(this.rex.getRandom().nextBoolean() ? IndominusAction.LOOK_AROUND : IndominusAction.CHEW);
            }
            if (this.ticks >= this.stay) this.spot = null;
        }

        @Override
        public void stop() {
            boolean was = this.rex.wallowing;
            this.rex.wallowing = false;
            if (this.rex.getBehaviourState() == IndominusState.REST) this.rex.setBehaviourState(IndominusState.IDLE);
            if (was && !this.rex.isActionLocked()) this.rex.playAction(IndominusAction.SHAKE);   // shakes the water and mud off
            this.spot = null;
        }
    }
}
