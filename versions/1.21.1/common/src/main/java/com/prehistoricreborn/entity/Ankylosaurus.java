package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
 * Ankylosaurus magniventris, the armoured "living tank" of the latest Cretaceous - on the shared herbivore brain
 * ({@link HerbivoreDinosaur}: grazing, herds, keeping watch, defending its calves, imprinting) and the shared quadruped
 * rig (QuadrupedModel). Its own:
 * <ul>
 *   <li><b>Osteoderm armour</b>: a pavement of bony plates over the head, neck, back, flanks and tail (very high
 *       armour). Blows from above and the sides are blunted further, and arrows and thrown things mostly glance off the
 *       plates - but the BELLY is bare: a blow from underneath (something small enough to get under it, or striking up
 *       at it from below) hurts much more.</li>
 *   <li><b>It hunkers down</b> (Jurassic World: it tucks in when the Indominus comes for it): with a predator close,
 *       threatening it or fighting it, it crouches low to the ground with its head tucked, guarding the belly - slower,
 *       harder still to hurt, impossible to flip - and swings its club from there.</li>
 *   <li><b>The tail club</b> ({@link ClubFightGoal}, {@link AnkylosaurusClub}): it doesn't charge. It plants itself
 *       and turns its flank and back to the enemy, then swings - a wind-up with the tail curled round to the far side,
 *       the strike sweeping the club low and flat across its back to the enemy's side, at leg height, and the
 *       follow-through - left or right, standing or hunkered. The club itself is the weapon: what it actually sweeps
 *       through (on the timeline the client animates) takes heavy damage, is thrown the way the club was travelling
 *       and gets a BROKEN BONE (slower, weaker jumps; each blow deepens it - big clubs could break bone); a big
 *       predator struck on the leg STAGGERS.</li>
 *   <li><b>Flipped</b> (Jurassic World: the Indominus flips it over to get at the belly): a big predator can roll a
 *       standing (not hunkered) Ankylosaurus onto its back - helpless for a few seconds, legs flailing, its belly taking
 *       double damage - until it heaves itself upright.</li>
 *   <li><b>The stampede</b> (Fallen Kingdom: the herd fleeing the eruption): explosions, fire and lava send the herd
 *       stampeding away together, bowling over whatever smaller is in the way.</li>
 *   <li><b>Club contests</b> (palaeontology: the fossil ankylosaur Zuul has flank spikes broken and healed - injuries
 *       from other ankylosaurs' clubs): rival males stand side by side and swing at each other's flanks until one gives
 *       way. A contest, not a fight to the death.</li>
 *   <li><b>Bumpy</b> (Camp Cretaceous): a calf imprints on the player who hatches or first feeds it, follows them about,
 *       PLAYS with them (hops, nuzzles, wags its little club), loves fruit - and butts away small things (compys,
 *       monsters) that hurt its friend. Hatchlings' clubs are tiny (juvenile ankylosaurids had barely any).</li>
 *   <li>A peaceful low grazer: ferns, grass, flowers, berry bushes, fallen fruit - nothing above a block or so. Not
 *       territorial (it ignores players who leave it be); small herds. Hard prey: hunters take a calf, a badly hurt adult,
 *       or one on its back.</li>
 *   <li>Four colour schemes: Nublar (the films), Rust, Scollard and Ash; a calf takes a parent's.</li>
 * </ul>
 */
public class Ankylosaurus extends HerbivoreDinosaur {

    /** Renderer scale: ~7.5 blocks from the beak to the club, ~1.8 blocks to the top of the back, ~2.3 wide with the spikes. */
    public static final float ANKY_MODEL_SCALE = 0.8F;
    public static final String[] VARIANT_NAMES = {"nublar", "rust", "scollard", "ash"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_HUNKER = SynchedEntityData.defineId(Ankylosaurus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FLIPPED = SynchedEntityData.defineId(Ankylosaurus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CLUB_STANCE = SynchedEntityData.defineId(Ankylosaurus.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation HUNKER_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "ankylosaurus_hunker");
    /** Entity events (vanilla's are all >= 0): a club swing / a calf's wag, to its left or right. */
    private static final byte EVENT_CLUB_LEFT = -40, EVENT_CLUB_RIGHT = -41, EVENT_WAG_LEFT = -42, EVENT_WAG_RIGHT = -43;
    /** The root of the tail, behind the centre of the body (model units: tail1's pivot). */
    private static final float TAIL_BASE_Z = 29.0F;
    /** Where it wants its enemy for a swing: this many degrees off straight back, seen from the root of its tail... */
    private static final float CLUB_ANGLE = 40.0F;
    /** ...and this far from it (model units): on the ring the club sweeps through at the strike. */
    private static final float CLUB_RING;
    /** How high under it a blow counts as striking the belly (blocks, adult). */
    private static final double BELLY_HEIGHT = 0.8D;

    static {
        float[] p = AnkylosaurusClub.clubPoint(0.5F, 1, 0.0F, new float[3]);
        CLUB_RING = (float) Math.sqrt(p[0] * p[0] + (p[2] - TAIL_BASE_Z) * (p[2] - TAIL_BASE_Z));
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/ankylosaurus/" + VARIANT_NAMES[i];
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

    // ---- hunkering down
    private int hunkerTicks;
    private int predatorScan;
    private boolean predatorClose;
    // ---- on its back
    private int flippedTicks;
    private int flipCooldown;
    // ---- the stampede
    private int stampedeTicks;
    private Vec3 stampedeFrom = Vec3.ZERO;
    private int fireScan;
    private int trampleCooldown;
    // ---- club contests between rival males
    @Nullable
    private Ankylosaurus contestRival;
    private int contestTicks;
    private int contestBlows;
    private int contestCooldown = 2400;
    // ---- a calf at play
    private int playCooldown = 400;
    // ---- the tail club: the swing in progress (ticks into it, -1 none; ticked on the server and, for the animation,
    //      on the client), its side (+1 its left), a calf's wag; what it is aimed at and has struck; the facing it holds
    private int clubTicks = -1;
    private int clubSide = 1;
    private boolean clubWag;
    @Nullable
    private LivingEntity clubTarget;
    private final List<LivingEntity> clubStruck = new ArrayList<>();
    private float clubYaw;
    private int clubCooldown;
    // ---- client: eased amounts for the renderer (crouch, roll onto its back)
    public float hunkerAnim, hunkerAnimO, flipAnim, flipAnimO;

    public Ankylosaurus(EntityType<? extends Ankylosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        // the broad head held low, the short neck, the long stiff tail with the club (adult offsets, x0.67 in game)
        this.placePart("head", 3.75F, 1.1F);
        this.placePart("neck", 2.85F, 1.4F);
        this.placePart("tail_base", -3.0F, 1.6F);
        this.placePart("tail_mid", -5.0F, 1.5F);
        this.placePart("tail_tip", -6.9F, 1.4F);
    }

    public static AttributeSupplier.Builder createAnkylosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.19D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 16.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HUNKER, false);
        builder.define(DATA_FLIPPED, false);
        builder.define(DATA_CLUB_STANCE, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FlippedGoal(this));
        this.goalSelector.addGoal(1, new StampedeGoal(this));
        this.goalSelector.addGoal(2, new ClubFightGoal(this));          // (before the shared HerbivoreDefendGoal, 3)
        this.goalSelector.addGoal(3, new CalfDefendGoal(this));
        this.goalSelector.addGoal(1, new ClubContestGoal(this));        // (a swing's action lock must not end it)
        this.goalSelector.addGoal(9, new CalfPlayGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Ankylosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFlipped()) return name + " (on its back)";
        if (this.isHunkered()) return name + " (hunkered down)";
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
        return ANKY_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its tail club. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** Crouched low over its belly (synced: the renderer lowers the body and tucks the head). */
    public boolean isHunkered() {
        return this.entityData.get(DATA_HUNKER);
    }

    /** Rolled onto its back by a predator (synced: the renderer rolls the model over). */
    public boolean isFlipped() {
        return this.entityData.get(DATA_FLIPPED);
    }

    public boolean inClubContest() {
        return this.contestRival != null;
    }

    public boolean isStampeding() {
        return this.stampedeTicks > 0;
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    /** Not territorial: it ignores players who leave it alone. */
    @Override
    public boolean territorial() {
        return false;
    }

    /** A low grazer: ferns, grass, flowers, berry bushes - nothing more than a block or so up. */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.GROUND;
    }

    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 12.0D;
    }

    /** Fruit and berries (Bumpy sniffed out the ripe fruit), ferns, moss and the usual plant food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || isFruit(stack) || stack.is(Items.MOSS_BLOCK) || stack.is(Items.POTATO);
    }

    private static boolean isFruit(ItemStack stack) {
        return stack.is(Items.APPLE) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.MELON_SLICE)
                || stack.is(Items.CHORUS_FRUIT);
    }

    /**
     * Would a hungry predator take it? A calf, yes (as for every herbivore). An adult in its armour hardly ever: only when
     * it is on its back, badly hurt, or alone and the hunter is starving and at least twice its size.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isFlipped()) return true;
        if (this.isBaby()) return super.isQuarryFor(predator);
        if (this.getHealth() < this.getMaxHealth() * 0.35F) return true;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        return theirs >= mine * 2.0F && predator.isHungry() && this.herdSize(20.0D) <= 1;
    }

    // =========================================================================== the osteoderm armour

    /**
     * Where the blow landed: on its back, on its belly (struck from underneath, or anywhere while it is on its back)
     * or on the armour. The armour blunts blows from above and the sides and turns arrows aside; damage that ignores
     * armour (magic, starving, drowning, falling...) is unaffected.
     */
    private float armourFactor(DamageSource source) {
        if (this.isFlipped()) return 2.0F;
        Vec3 from = source.getSourcePosition();
        if (from == null || source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_FALL)) return 1.0F;
        float s = this.sizeScale() / ANKY_MODEL_SCALE;
        double dx = from.x - this.getX();
        double dz = from.z - this.getZ();
        boolean under = from.y < this.getY() + BELLY_HEIGHT * s && dx * dx + dz * dz < Mth.square(this.getBbWidth() * 0.6D);
        if (under && !this.isHunkered()) return 1.6F;                          // the soft belly
        if (this.isBaby()) return 0.85F;                                       // (a calf's osteoderms are not yet fused)
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return 0.25F;             // arrows glance off the plates
        return this.isHunkered() ? 0.45F : 0.65F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        float factor = this.armourFactor(source);
        boolean deflected = factor <= 0.25F && source.is(DamageTypeTags.IS_PROJECTILE);
        if (factor > 1.0F) ModLog.debug("{} struck on the BELLY ({}x)", ModLog.who(this), ModLog.num(factor, 1));
        boolean result = super.hurt(source, amount * factor);
        if (deflected) {
            this.level().playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.8D, this.getZ(), SoundEvents.SHIELD_BLOCK,
                    SoundSource.NEUTRAL, 0.9F, 0.7F + this.random.nextFloat() * 0.2F);
        }
        if (!result || !this.isAlive()) return result;
        if (this.isFlipped() && this.flippedTicks > 20) this.flippedTicks = Math.max(20, this.flippedTicks - 4);  // it struggles harder
        Entity attacker = source.getEntity();
        if (attacker instanceof IndominusRex predator && this.canBeFlippedBy(predator)) {
            float chance = 0.12F;
            if (predator.killsOnSight()) chance += 0.18F;                      // the lab hybrids work out the weak spot
            if (this.isExhausted() || this.getHealth() < this.getMaxHealth() * 0.4F) chance += 0.15F;
            if (this.random.nextFloat() < chance) this.flip(predator);
        } else if (source.is(DamageTypeTags.IS_EXPLOSION) && amount > 10.0F && !this.isHunkered() && !this.isBaby()
                && IndominusConfig.ankyCanBeFlipped() && this.flipCooldown <= 0 && this.random.nextFloat() < 0.3F) {
            this.flip(null);
        }
        if (attacker instanceof IndominusRex r && !r.isHerbivore() && IndominusConfig.ankyHunker()) this.hunkerTicks = 80;
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)) this.startStampede(source.getSourcePosition());
        return result;
    }

    // =========================================================================== on its back

    private boolean canBeFlippedBy(IndominusRex predator) {
        if (!IndominusConfig.ankyCanBeFlipped() || this.isBaby() || this.isFlipped() || this.flipCooldown > 0) return false;
        if (predator.isHerbivore() || predator.isBaby() || this.isSameSpecies(predator)) return false;
        if (this.isHunkered() && !this.isExhausted()) return false;            // crouched low, there's nothing to get under
        float mine = this.getBbWidth() * this.getBbHeight();
        return predator.getBbWidth() * predator.getBbHeight() >= mine * 1.2F;
    }

    /** Rolled onto its back: helpless for a few seconds, legs in the air, its bare belly exposed. */
    public void flip(@Nullable LivingEntity by) {
        if (this.isFlipped()) return;
        ModLog.info("{} is FLIPPED onto its back{}", ModLog.who(this), by == null ? "" : " by " + ModLog.who(by));
        this.flippedTicks = 90 + this.random.nextInt(50);
        this.entityData.set(DATA_FLIPPED, true);
        this.hunkerTicks = 0;
        this.getNavigation().stop();
        this.playAction(IndominusAction.STAGGER);
    }

    private void tickFlipped() {
        if (this.flipCooldown > 0) this.flipCooldown--;
        if (!this.isFlipped()) return;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (this.flippedTicks % 30 == 0 && !this.isActionLocked()) this.playAction(IndominusAction.HISS);
        if (--this.flippedTicks <= 0 || this.isInWater()) {
            ModLog.info("{} heaves itself back onto its feet", ModLog.who(this));
            this.entityData.set(DATA_FLIPPED, false);
            this.flipCooldown = 300;
            this.playAction(IndominusAction.GET_UP);
        }
    }

    // =========================================================================== hunkering down

    private void tickHunker() {
        if (--this.predatorScan <= 0) {
            this.predatorScan = 10;
            this.predatorClose = !this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(10.0D, 4.0D, 10.0D),
                    this::isPredator).isEmpty();
        }
        boolean wanted = IndominusConfig.ankyHunker() && !this.isBaby() && !this.isFlipped() && !this.isStampeding()
                && !this.isSleeping() && (this.predatorClose || this.getBehaviourState() == IndominusState.THREAT
                || this.getTarget() instanceof IndominusRex t && !t.isHerbivore());
        if (wanted) this.hunkerTicks = Math.max(this.hunkerTicks, 40);
        if (this.hunkerTicks > 0) this.hunkerTicks--;
        boolean hunkered = this.hunkerTicks > 0 && !this.isFlipped();
        if (hunkered != this.isHunkered()) {
            if (hunkered) ModLog.info("{} HUNKERS DOWN over its belly", ModLog.who(this));
            this.entityData.set(DATA_HUNKER, hunkered);
        }
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean slowed = speed.hasModifier(HUNKER_ID);
            if (hunkered && !slowed) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(HUNKER_ID, -0.55D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!hunkered && slowed) {
                speed.removeModifier(HUNKER_ID);
            }
        }
    }

    // =========================================================================== the tail club

    /**
     * Swings the club (server): wind-up, strike, follow-through - {@link AnkylosaurusClub#DURATION} ticks on the
     * timeline the client animates (the side is sent with the start, as an entity event), planted and side-on
     * throughout. The club strikes whatever it actually sweeps through ({@link #tickClub}).
     *
     * @param target what it swings at (may be null: a lash at whatever is there)
     * @param side   +1 the club sweeps to its left, -1 to its right
     * @param wag    a calf's playful wag: the same tail, no blow
     */
    public void swingClub(@Nullable LivingEntity target, int side, boolean wag) {
        if (this.level().isClientSide() || this.clubTicks >= 0 || this.isFlipped() || this.isDeadOrDying()) return;
        this.clubTicks = 0;
        this.clubSide = side >= 0 ? 1 : -1;
        this.clubWag = wag;
        this.clubTarget = target;
        this.clubStruck.clear();
        this.clubYaw = this.getYRot();
        this.yBodyRot = this.clubYaw;
        this.getNavigation().stop();
        byte event = wag ? (this.clubSide > 0 ? EVENT_WAG_LEFT : EVENT_WAG_RIGHT) : (this.clubSide > 0 ? EVENT_CLUB_LEFT : EVENT_CLUB_RIGHT);
        this.level().broadcastEntityEvent(this, event);
        SoundEvent grunt = this.soundFor(IndominusAction.TAIL_WHIP);         // the grunt as it winds up (a calf's bleat)
        if (grunt != null) {
            this.playSound(grunt, this.volumeFor(IndominusAction.TAIL_WHIP), this.getVoicePitch() * (this.isBaby() ? 1.5F : 1.0F));
        }
        if (wag) return;
        ModLog.info("{} swings its TAIL CLUB to the {}{}", ModLog.who(this), this.clubSide > 0 ? "left" : "right",
                target == null ? "" : " at " + ModLog.who(target));
        this.useStamina(10.0F);
        this.clubCooldown = AnkylosaurusClub.DURATION + 12 + this.random.nextInt(14) + (this.isExhausted() ? 30 : 0);
    }

    /** A swing (or a calf's wag) is under way - on the server, or being drawn on the client. */
    public boolean isSwingingClub() {
        return this.clubTicks >= 0;
    }

    /** Client: progress 0..1 of the swing being drawn (-1: none), its side, and whether it is a calf's wag. */
    public float clubProgress(float partialTick) {
        return this.clubTicks < 0 ? -1.0F : Math.min(1.0F, (this.clubTicks + partialTick) / AnkylosaurusClub.DURATION);
    }

    public int clubSide() {
        return this.clubSide;
    }

    public boolean clubIsWag() {
        return this.clubWag;
    }

    /** Hunkered down, eased (0..1, smoothed) - the same on both sides, so the server's club is the one drawn. */
    public float hunkerAmount(float partialTick) {
        float h = Mth.clamp(Mth.lerp(partialTick, this.hunkerAnimO, this.hunkerAnim), 0.0F, 1.0F);
        return h * h * (3.0F - 2.0F * h);
    }

    /** Facing side-on to its enemy, the club toward it (synced: the body holds still while the head watches it). */
    public boolean inClubStance() {
        return this.entityData.get(DATA_CLUB_STANCE);
    }

    void setClubStance(boolean stance) {
        if (stance != this.inClubStance()) this.entityData.set(DATA_CLUB_STANCE, stance);
    }

    /** The swing in progress (server): held still and side-on; the club strikes what it sweeps through. */
    private void tickClub() {
        if (this.clubCooldown > 0) this.clubCooldown--;
        if (this.clubTicks < 0) return;
        if (this.isFlipped() || this.isDeadOrDying()) {
            this.endClub();
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        this.setYRot(this.clubYaw);
        this.yBodyRot = this.clubYaw;
        int k = this.clubTicks;
        if (!this.clubWag) {
            float t0 = (k - 1.0F) / AnkylosaurusClub.DURATION;
            float t1 = (float) k / AnkylosaurusClub.DURATION;
            if (k >= 1 && t1 > AnkylosaurusClub.HIT_FROM && t0 < AnkylosaurusClub.HIT_TO) {
                this.sweepClub(Math.max(t0, AnkylosaurusClub.HIT_FROM), Math.min(t1, AnkylosaurusClub.HIT_TO));
            }
            if (k == Math.round(AnkylosaurusClub.RELEASE * AnkylosaurusClub.DURATION)) {       // the whoosh of the release
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, this.isBaby() ? 0.4F : 1.4F, this.isBaby() ? 1.2F : 0.55F);
            }
        }
        if (++this.clubTicks > AnkylosaurusClub.DURATION) this.endClub();
    }

    private void endClub() {
        this.clubTicks = -1;
        this.clubTarget = null;
        this.clubStruck.clear();
    }

    /** The club's centre in the world at progress t of a swing toward `side` (from where it stands, side-on). */
    private Vec3 clubWorld(float t, int side, float[] tmp) {
        AnkylosaurusClub.clubPoint(t, side, this.hunkerAmount(1.0F), tmp);
        return this.modelToWorld(tmp[0], tmp[1], tmp[2]);
    }

    /** A point of the model (model units: x its left, y down with the ground at 24, z back) in the world. */
    private Vec3 modelToWorld(float x, float y, float z) {
        double s = this.sizeScale() / 16.0D;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double lx = Mth.cos(yaw), lz = Mth.sin(yaw);             // its left
        double bx = Mth.sin(yaw), bz = -Mth.cos(yaw);            // straight back
        return new Vec3(this.getX() + (lx * x + bx * z) * s, this.getY() + (AnkylosaurusClub.GROUND_Y - y) * s,
                this.getZ() + (lz * x + bz * z) * s);
    }

    /** The club sweeps from progress `from` to `to`: everything it passes through is struck (once a swing). */
    private void sweepClub(float from, float to) {
        double s = this.sizeScale() / 16.0D;
        double rw = AnkylosaurusClub.CLUB_HALF_WIDTH * s + 0.1D;
        double rh = AnkylosaurusClub.CLUB_HALF_HEIGHT * s + 0.15D;
        double reach = 100.0D * s;
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 2.0D, reach),
                this::clubCanStrike);
        if (near.isEmpty()) return;
        float[] tmp = new float[3];
        Vec3 base = this.modelToWorld(0.0F, -6.0F, 29.0F);              // the root of the tail (for walls in the way)
        Vec3 prev = this.clubWorld(from, this.clubSide, tmp);
        int steps = 8;
        for (int i = 1; i <= steps; i++) {
            float t = from + (to - from) * i / steps;
            Vec3 at = this.clubWorld(t, this.clubSide, tmp);
            Vec3 sweep = at.subtract(prev);
            for (LivingEntity e : near) {
                if (this.clubStruck.contains(e) || !e.isAlive()) continue;
                AABB box = e.getBoundingBox().inflate(rw, rh, rw);
                if (!box.contains(at) && box.clip(prev, at).isEmpty()) continue;
                if (!this.strikeClear(base, e)) continue;
                this.clubStruck.add(e);
                this.clubHit(e, sweep, at);
            }
            prev = at;
        }
    }

    /** What the club may strike: its target, its enemies, a contest rival - never its herd, calves or friend. */
    private boolean clubCanStrike(LivingEntity e) {
        if (e == this || !e.isAlive() || this.isFriend(e)) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e == this.contestRival) return true;
        if (e instanceof Ankylosaurus) return false;
        return e == this.clubTarget || e == this.getTarget() || this.isHuntable(e);
    }

    /**
     * The club lands: a heavy blow, the victim thrown the way the club was travelling, a BROKEN BONE (each blow
     * deepens it) - and a big predator struck on the leg STAGGERS. A contest rival only takes a bruise.
     */
    private void clubHit(LivingEntity e, Vec3 sweep, Vec3 at) {
        if (e == this.contestRival && this.contestRival != null) {
            this.contestRival.takeContestBlow(this);
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.6F);
            return;
        }
        ModLog.info("{} TAIL CLUB hits {}", ModLog.who(this), ModLog.who(e));
        float before = e.getHealth() + e.getAbsorptionAmount();
        this.hurtOne(e, 1.9F, 0.0F);                                     // (thrown below, along the swing)
        boolean landed = !e.isAlive() || e.getHealth() + e.getAbsorptionAmount() < before;
        if (!landed) return;
        this.level().playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL,
                this.isBaby() ? 0.5F : 1.6F, this.isBaby() ? 1.3F : 0.5F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, this.isBaby() ? 3 : 12, 0.25D, 0.25D, 0.25D, 0.2D);
        }
        if (!e.isAlive() || this.isBaby()) return;
        // thrown the way the club was travelling, and out from the animal
        Vec3 out = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
        Vec3 along = new Vec3(sweep.x, 0.0D, sweep.z);
        Vec3 dir = (along.lengthSqr() > 1.0E-6D ? along.normalize().scale(0.75D) : Vec3.ZERO)
                .add(out.lengthSqr() > 1.0E-6D ? out.normalize().scale(0.5D) : Vec3.ZERO);
        if (dir.lengthSqr() > 1.0E-6D) {
            dir = dir.normalize();
            e.knockback(this.isHunkered() ? 1.4F : 1.9F, -dir.x, -dir.z);
            e.hurtMarked = true;
        }
        if (IndominusConfig.ankyClubBreaksBones()) {
            MobEffectInstance old = e.getEffect(ModEffects.BROKEN_BONE.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            e.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 240 + 80 * lvl, lvl), this);
            if (e instanceof IndominusRex big && !big.isHerbivore() && !big.isBaby()) {
                ModLog.info("{} STAGGERS - its leg struck by the club", ModLog.who(big));
                big.playAction(IndominusAction.STAGGER);
            }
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
     * Follows the club's real path (AnkylosaurusClub) through the striking part of the swing, at the target's height.
     */
    public int clubSideFor(LivingEntity target) {
        if (!target.isAlive() || this.isFlipped()) return 0;
        float[] rel = this.fromTailBase(target);
        int first = rel[0] > 0.0F ? 1 : rel[0] < 0.0F ? -1 : this.clubSide;
        if (Math.abs(rel[0]) < 6.0F) first = -this.clubSide;        // straight behind: back and forth, left then right
        for (int side : new int[] {first, -first}) {
            if (this.clubPathReaches(target, rel, side)) return side;
        }
        return 0;
    }

    private boolean clubPathReaches(LivingEntity target, float[] rel, int side) {
        double s = this.sizeScale() / 16.0D;
        float half = (float) (target.getBbWidth() * 0.5D / s) + AnkylosaurusClub.CLUB_HALF_WIDTH;
        float bottom = rel[2], top = rel[2] + (float) (target.getBbHeight() / s);
        float h = this.hunkerAmount(1.0F);
        float[] p = new float[3];
        for (int i = 0; i <= 8; i++) {
            float t = AnkylosaurusClub.HIT_FROM + (AnkylosaurusClub.HIT_TO - AnkylosaurusClub.HIT_FROM) * i / 8.0F;
            AnkylosaurusClub.clubPoint(t, side, h, p);
            float dx = p[0] - rel[0], dz = p[2] - TAIL_BASE_Z - rel[1];
            float height = AnkylosaurusClub.GROUND_Y - p[1];
            if (dx * dx + dz * dz <= half * half && height + AnkylosaurusClub.CLUB_HALF_HEIGHT >= bottom
                    && height - AnkylosaurusClub.CLUB_HALF_HEIGHT <= top) return true;
        }
        return false;
    }

    /** Is it within the swing of the club (either way)? */
    @Override
    public boolean canWhip(LivingEntity target) {
        return this.clubSideFor(target) != 0;
    }

    /**
     * Turns (planted, pivoting on its feet) so the target is off its flank behind it, where the club comes round to
     * - on the given side. Returns how many degrees it still has to turn.
     */
    float turnFlankToward(LivingEntity target, int side, float maxStep) {
        // the bearing of the target from the root of the tail, and the facing that puts it CLUB_ANGLE off straight back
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
        return super.isAttacking() || this.clubTicks >= 0 && !this.clubWag;
    }

    /** No other action starts over a swing (the swing itself holds it still: tickClub). */
    @Override
    public boolean isActionLocked() {
        return super.isActionLocked() || this.clubTicks >= 0 && !this.clubWag && !this.level().isClientSide();
    }

    /** Every tail swing is the club swing (a calf's is a playful wag); every other attack as usual (not on its back). */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (this.isFlipped()) return;
        if (action == IndominusAction.TAIL_WHIP) {
            if (this.isAttacking()) return;
            int side = this.clubSideFor(target);
            this.swingClub(target, side != 0 ? side : this.fromTailBase(target)[0] >= 0.0F ? 1 : -1, this.isBaby());
            return;
        }
        super.startAttack(action, target);
    }

    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.TAIL_WHIP && !this.level().isClientSide()) {
            this.swingClub(null, this.random.nextBoolean() ? 1 : -1, this.isBaby());
            return;
        }
        super.playAction(action);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CLUB_LEFT || id == EVENT_CLUB_RIGHT || id == EVENT_WAG_LEFT || id == EVENT_WAG_RIGHT) {
            this.clubTicks = 0;
            this.clubSide = id == EVENT_CLUB_LEFT || id == EVENT_WAG_LEFT ? 1 : -1;
            this.clubWag = id == EVENT_WAG_LEFT || id == EVENT_WAG_RIGHT;
            return;
        }
        super.handleEntityEvent(id);
    }

    /** Side-on and swinging, the body stays put while the head watches the enemy (vanilla turns the body to the head). */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new StanceBodyControl(this);
    }

    /** The other attacks (the calf's butt, the head swipe up close): never while on its back. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying() || this.isFlipped()) return;
        super.resolveAttack(action, target);
    }

    // =========================================================================== club contests (Zuul)

    private boolean contestReady() {
        return IndominusConfig.ankyClubContests() && this.isAlive() && !this.isBaby() && !this.isFemale() && this.contestRival == null
                && this.contestCooldown <= 0 && this.getTarget() == null && !this.isFlipped() && !this.isHunkered()
                && !this.isStampeding() && !this.isFleeing() && !this.isSleeping() && !this.isLethargic()
                && this.getBehaviourState() == IndominusState.IDLE && !this.isActionLocked() && !this.isHungry();
    }

    private void startContest(Ankylosaurus rival) {
        ModLog.info("{} and {} begin a CLUB CONTEST", ModLog.who(this), ModLog.who(rival));
        this.contestRival = rival;
        rival.contestRival = this;
        this.contestTicks = rival.contestTicks = 600;
        this.contestBlows = rival.contestBlows = 0;
        this.playAction(IndominusAction.SNARL);
        rival.playAction(IndominusAction.SNARL);
    }

    private void endContest() {
        Ankylosaurus r = this.contestRival;
        this.contestRival = null;
        this.contestTicks = 0;
        this.contestCooldown = 3600 + this.random.nextInt(2400);
        if (r != null && r.contestRival == this) r.endContest();
    }

    /** A rival's club on its flank: a bruise, not a wound - after four it gives way and walks off. */
    void takeContestBlow(Ankylosaurus from) {
        this.rawHurt(this.damageSources().mobAttack(from), 1.0F);
        this.playAction(IndominusAction.FLINCH);
        Vec3 side = new Vec3(this.getX() - from.getX(), 0.0D, this.getZ() - from.getZ());
        if (side.lengthSqr() > 1.0E-4D) this.push(side.normalize().x * 0.3D, 0.0D, side.normalize().z * 0.3D);
        if (++this.contestBlows >= 4) {
            ModLog.info("{} GIVES WAY to {} - the contest is over", ModLog.who(this), ModLog.who(from));
            from.playAction(IndominusAction.ROAR);
            this.endContest();
            Vec3 away = this.fleePoint(from.position(), 14);
            if (away != null) this.getNavigation().moveTo(away.x, away.y, away.z, SPEED_WALK);
        }
    }

    // =========================================================================== the stampede (Fallen Kingdom)

    /** Explosions, fire, lava: the herd stampedes away from it, all together. */
    public void startStampede(@Nullable Vec3 from) {
        if (from == null || !IndominusConfig.ankyStampede() || this.isStampeding() || this.isFlipped() || !this.isAlive()) return;
        ModLog.info("{} STAMPEDES away from {}", ModLog.who(this), ModLog.pos(from));
        this.stampedeTicks = 160 + this.random.nextInt(60);
        this.stampedeFrom = from;
        this.hunkerTicks = 0;
        if (this.contestRival != null) this.endContest();
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(this.isBaby() ? IndominusAction.CHIRP : IndominusAction.ROAR, true);
        for (Ankylosaurus a : this.level().getEntitiesOfClass(Ankylosaurus.class, this.getBoundingBox().inflate(24.0D),
                a -> a != this && a.isAlive() && !a.isStampeding())) {
            a.startStampede(from);
        }
    }

    private void tickStampede() {
        if (this.trampleCooldown > 0) this.trampleCooldown--;
        if (--this.fireScan <= 0) {
            this.fireScan = 40;
            if (IndominusConfig.ankyStampede() && !this.isStampeding()) {
                Vec3 fire = this.isOnFire() || this.isInLava() ? this.position() : this.nearbyFire(6);
                if (fire != null) this.startStampede(fire);
            }
        }
        if (this.stampedeTicks <= 0) return;
        this.stampedeTicks--;
        // bowling over whatever smaller stands in its way
        if (this.isBaby() || this.trampleCooldown > 0 || this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) return;
        Vec3 dir = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize();
        AABB ahead = this.getBoundingBox().move(dir.scale(1.2D)).inflate(0.3D, 0.0D, 0.3D);
        float mine = this.getBbWidth() * this.getBbHeight();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, ahead,
                e -> e != this && e.isAlive() && !(e instanceof Ankylosaurus) && !this.isFriend(e)
                        && e.getBbWidth() * e.getBbHeight() < mine * 0.6F && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            ModLog.info("{} bowls over {}", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 0.35F, 1.8F);
            e.push(dir.x * 0.6D, 0.35D, dir.z * 0.6D);
            e.hurtMarked = true;
            this.trampleCooldown = 10;
        }
    }

    /** The nearest fire or lava within this many blocks (null if none). */
    @Nullable
    private Vec3 nearbyFire(int r) {
        BlockPos c = this.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dy = -2; dy <= 3; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    p.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    BlockState s = this.level().getBlockState(p);
                    if (s.is(BlockTags.FIRE) || s.getFluidState().is(FluidTags.LAVA)) return Vec3.atCenterOf(p);
                }
            }
        }
        return null;
    }

    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide()) return;
        double d = this.position().distanceTo(pos);
        if (kind == SoundKind.EXPLOSION && d < 48.0D || kind == SoundKind.FUSE && d < 8.0D) this.startStampede(pos);
    }

    // =========================================================================== Bumpy: fruit, petting, play

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isFruit(stack) && this.isBaby() && !this.level().isClientSide() && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.3D, this.getZ(), 3, 0.3D, 0.2D, 0.3D, 0.0D);
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        // eased on both sides: the server swings the club from the same crouch the client draws
        this.hunkerAnimO = this.hunkerAnim;
        this.flipAnimO = this.flipAnim;
        this.hunkerAnim = Mth.approach(this.hunkerAnim, this.isHunkered() ? 1.0F : 0.0F, 0.08F);
        this.flipAnim = Mth.approach(this.flipAnim, this.isFlipped() ? 1.0F : 0.0F, this.isFlipped() ? 0.12F : 0.06F);
        if (this.level().isClientSide() && this.clubTicks >= 0 && ++this.clubTicks > AnkylosaurusClub.DURATION) this.clubTicks = -1;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.contestCooldown > 0) this.contestCooldown--;
        if (this.playCooldown > 0) this.playCooldown--;
        this.tickFlipped();
        this.tickHunker();
        this.tickStampede();
        this.tickClub();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.ankyNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.ankyMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.ankyAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.ankyArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Ankylosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ankylosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ankylosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ANKYLOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ankylosaurus baby = ModEntities.ANKYLOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ankylosaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAnkylosaurusSpawnRules(EntityType<Ankylosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Flipped", this.isFlipped() ? this.flippedTicks : 0);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.flippedTicks = tag.getInt("Flipped");
        if (this.flippedTicks > 0) this.entityData.set(DATA_FLIPPED, true);
    }

    // =========================================================================== sounds (the Ankylosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        boolean calf = this.isBaby();
        return switch (action) {
            case ROAR -> calf ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> calf ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_ATTACK.get();
            case STARTLE, HISS, SNARL, FRILL_DISPLAY -> calf ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_THREAT.get();
            case STOMP, STAGGER, GET_UP -> ModSounds.ANKY_STEP.get();
            case CHIRP -> ModSounds.ANKY_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> calf ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 1.8F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ANKY_CALF.get() : ModSounds.ANKY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ANKY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.9F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ANKY_STEP.get();
    }

    // =========================================================================== goals

    /** On its back: nothing else moves it (no walking, no turning, no swinging) until it heaves itself over. */
    static final class FlippedGoal extends Goal {
        private final Ankylosaurus rex;

        FlippedGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.rex.isFlipped();
        }

        @Override
        public void start() {
            this.rex.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.rex.getNavigation().stop();
        }
    }

    /**
     * Side-on and swinging: the body stays where the animal turned it (the server's facing) while the head turns to
     * watch the enemy over its shoulder - vanilla would swing a standing mob's body round to wherever its head looks,
     * i.e. back to face the enemy.
     */
    static final class StanceBodyControl extends BodyRotationControl {
        private final Ankylosaurus rex;

        StanceBodyControl(Ankylosaurus rex) {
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
     * Fighting back, the ankylosaur way (it replaces the shared HerbivoreDefendGoal for an adult): it doesn't charge or
     * chase. It closes in; once the enemy is near it plants itself and turns its flank and back to it - pivoting on its
     * feet, edging forward or backing up until the enemy stands on the ring its club sweeps through - and swings,
     * left or right toward the side the enemy is on (straight behind: back and forth). Something right at its head gets
     * a butt of the armoured head while it turns. Like every herbivore it drives the enemy off rather than hunting it
     * down: once it is far from where the fight started, or out of sight a while, it bellows and lets it go.
     */
    static final class ClubFightGoal extends Goal {
        private final Ankylosaurus rex;
        private Vec3 home = Vec3.ZERO;
        private int unseen;
        private int repath;
        private int buttCooldown;
        /** Ticks close to the enemy without a swing (it is out of reach: up on a ledge, flying...). */
        private int stalemate;

        ClubFightGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.rex.getTarget();
            return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isFlipped() && !this.rex.isStampeding()
                    && !this.rex.isRetreating() && !this.rex.isFleeing() && !this.rex.isInWater()
                    && this.rex.getBehaviourState() != IndominusState.SUBMIT && this.rex.getBehaviourState() != IndominusState.SLEEP;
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
            LivingEntity t = this.rex.getTarget();
            if (t != null && !this.rex.isActionLocked()) this.rex.playAction(IndominusAction.SNARL);    // the snort: here it comes
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.rex.getTarget();
            if (t == null) return;
            if (this.buttCooldown > 0) this.buttCooldown--;
            this.unseen = this.rex.hasLineOfSight(t) ? 0 : this.unseen + 1;
            double chase = 20.0D + 6.0D * this.rex.sizeScale();
            if (this.unseen > 120 || this.stalemate > 240
                    || t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 10.0D * 10.0D
                    || this.rex.distanceToSqr(t) > 48.0D * 48.0D) {
                ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
                this.rex.setTarget(null);
                if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
                return;
            }
            this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (this.rex.isSwingingClub()) {                       // planted for the swing (tickClub holds it)
                this.rex.setClubStance(true);
                this.stalemate = 0;
                return;
            }
            if (this.rex.isAttacking()) return;                     // (the butt)
            float s = this.rex.sizeScale() / ANKY_MODEL_SCALE;
            double dist = Math.sqrt(this.rex.distanceToSqr(t.getX(), this.rex.getY(), t.getZ())) - t.getBbWidth() * 0.5D;
            // in the club's path: swing (toward the side it is on)
            int side = this.rex.clubSideFor(t);
            if (side != 0) {
                this.rex.setClubStance(true);
                this.rex.getNavigation().stop();
                if (this.rex.clubCooldown <= 0) this.rex.swingClub(t, side, false);
                return;
            }
            // right at its head: a butt with the armoured head while it turns
            if (dist < 3.6D * s && this.buttCooldown <= 0 && this.rex.isFacing(t.getX(), t.getZ(), 40.0F)) {
                this.rex.getNavigation().stop();
                this.rex.startAttack(IndominusAction.HEADBUTT, t);
                this.buttCooldown = 30 + this.rex.getRandom().nextInt(15);
                return;
            }
            // close: plant itself and turn its flank and back to it, then get the distance right
            if (dist < 6.5D * s) {
                this.stalemate++;
                this.rex.setClubStance(true);
                this.rex.getNavigation().stop();
                float[] rel = this.rex.fromTailBase(t);
                int toward = rel[0] > 0.0F ? 1 : -1;
                float left = this.rex.turnFlankToward(t, toward, this.rex.isHunkered() ? 5.0F : 9.0F);
                if (Math.abs(left) < 30.0F) {
                    float ring = this.rex.clubRingError(t);
                    if (ring < -8.0F) {
                        this.rex.getMoveControl().strafe(0.7F, 0.0F);       // too close in to the hips: edge forward
                    } else if (ring > 6.0F) {
                        this.rex.getMoveControl().strafe(-0.7F, 0.0F);      // short of the club: back up toward it
                    }
                }
                return;
            }
            // far: go to it
            this.stalemate = 0;
            this.rex.setClubStance(false);
            if (--this.repath <= 0) {
                this.repath = 10;
                this.rex.getNavigation().moveTo(t, this.rex.isHunkered() ? SPEED_WALK : SPEED_TROT);
            }
        }

        @Override
        public void stop() {
            this.rex.setClubStance(false);
            this.rex.getNavigation().stop();
        }
    }

    /** Running with the herd from the fire / the blast; the trampling is done in tickStampede. */
    static final class StampedeGoal extends Goal {
        private final Ankylosaurus rex;
        private int repath;

        StampedeGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.isStampeding() && !this.rex.isFlipped();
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
            Vec3 to = this.rex.fleePoint(this.rex.stampedeFrom, 20);
            if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, this.rex.isExhausted() ? SPEED_TROT : SPEED_RUN);
            if (!this.rex.isExhausted()) this.rex.useStamina(0.3F);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    /** Two rival males side by side, swinging their clubs at each other's flanks until one gives way. */
    static final class ClubContestGoal extends Goal {
        private final Ankylosaurus rex;
        private int swingCooldown;

        ClubContestGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.rex.contestRival != null) return this.rex.contestRival.isAlive();
            if (!this.rex.contestReady() || this.rex.getRandom().nextInt(400) != 0) return false;
            for (Ankylosaurus a : this.rex.level().getEntitiesOfClass(Ankylosaurus.class, this.rex.getBoundingBox().inflate(10.0D),
                    a -> a != this.rex && a.contestReady())) {
                this.rex.startContest(a);
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Ankylosaurus r = this.rex.contestRival;
            return r != null && r.isAlive() && this.rex.contestTicks > 0 && this.rex.getTarget() == null && !this.rex.isFlipped()
                    && !this.rex.isStampeding() && !this.rex.isFleeing();
        }

        @Override
        public void start() {
            this.swingCooldown = 30 + this.rex.getRandom().nextInt(30);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Ankylosaurus r = this.rex.contestRival;
            if (r == null) return;
            this.rex.contestTicks--;
            double dist = this.rex.distanceTo(r);
            if (dist > 6.0D) {
                this.rex.getNavigation().moveTo(r, SPEED_WALK);
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.getLookControl().setLookAt(r, 30.0F, 30.0F);
            if (this.rex.isSwingingClub()) return;
            // side-on, the club toward the rival's flank
            this.rex.setClubStance(true);
            int side = this.rex.clubSideFor(r);
            if (side == 0) {
                float[] rel = this.rex.fromTailBase(r);
                this.rex.turnFlankToward(r, rel[0] >= 0.0F ? 1 : -1, 6.0F);
            }
            if (--this.swingCooldown <= 0 && !this.rex.isActionLocked()) {
                this.swingCooldown = 40 + this.rex.getRandom().nextInt(40);
                if (side != 0) this.rex.swingClub(r, side, false);
                else if (this.rex.getRandom().nextInt(3) == 0) this.rex.playAction(IndominusAction.STOMP);
            }
        }

        @Override
        public void stop() {
            if (this.rex.contestRival != null) this.rex.endContest();
            this.rex.setClubStance(false);
            this.rex.getNavigation().stop();
        }
    }

    /** Bumpy: a calf that imprinted on a player trots up to them now and then to play - hops, nuzzles, wags its club. */
    static final class CalfPlayGoal extends Goal {
        private final Ankylosaurus rex;
        private int ticks;

        CalfPlayGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || this.rex.playCooldown > 0 || this.rex.getTarget() != null || this.rex.isFleeing()
                    || this.rex.isStampeding() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.isActionLocked()) return false;
            Player friend = this.rex.getFriend();
            return friend != null && friend.isAlive() && this.rex.distanceToSqr(friend) < 16.0D * 16.0D && this.rex.getRandom().nextInt(60) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            Player friend = this.rex.getFriend();
            return this.ticks > 0 && friend != null && friend.isAlive() && this.rex.getTarget() == null && !this.rex.isFleeing();
        }

        @Override
        public void start() {
            this.ticks = 140;
            ModLog.info("{} comes to PLAY with {}", ModLog.who(this.rex), this.rex.getFriendName());
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Player friend = this.rex.getFriend();
            if (friend == null) return;
            this.ticks--;
            this.rex.getLookControl().setLookAt(friend, 30.0F, 30.0F);
            if (this.rex.distanceToSqr(friend) > 2.5D * 2.5D) {
                if (this.ticks % 10 == 0) this.rex.getNavigation().moveTo(friend, SPEED_TROT);
                return;
            }
            this.rex.getNavigation().stop();
            if (this.ticks % 25 == 0 && !this.rex.isActionLocked()) {
                switch (this.rex.getRandom().nextInt(3)) {
                    case 0 -> {
                        if (this.rex.onGround()) this.rex.setDeltaMovement(this.rex.getDeltaMovement().add(0.0D, 0.35D, 0.0D));   // a hop
                        this.rex.playAction(IndominusAction.CHIRP);
                    }
                    case 1 -> this.rex.playAction(IndominusAction.NUZZLE);
                    default -> this.rex.playAction(IndominusAction.TAIL_WHIP);             // wagging its little club (no blow)
                }
                if (this.rex.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HEART, this.rex.getX(), this.rex.getY() + this.rex.getBbHeight() + 0.3D, this.rex.getZ(),
                            1, 0.2D, 0.1D, 0.2D, 0.0D);
                }
            }
        }

        @Override
        public void stop() {
            this.rex.playCooldown = 900 + this.rex.getRandom().nextInt(900);
            this.rex.getNavigation().stop();
        }
    }

    /** Bumpy chasing off the compys: a calf butts away a small creature that is hurting the player it imprinted on. */
    static final class CalfDefendGoal extends Goal {
        private final Ankylosaurus rex;
        @Nullable
        private LivingEntity foe;
        private int cooldown;
        private int ticks;

        CalfDefendGoal(Ankylosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || this.rex.isFlipped()) return false;
            Player friend = this.rex.getFriend();
            if (friend == null || this.rex.distanceToSqr(friend) > 16.0D * 16.0D) return false;
            LivingEntity a = friend.getLastHurtByMob();
            if (a == null || !a.isAlive() || a == this.rex || friend.tickCount - friend.getLastHurtByMobTimestamp() > 100) return false;
            if (a instanceof Ankylosaurus || a.getBbWidth() * a.getBbHeight() > 2.5F) return false;      // (small things only)
            if (a instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
            this.foe = a;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.foe != null && this.foe.isAlive() && this.ticks > 0 && this.rex.distanceToSqr(this.foe) < 20.0D * 20.0D;
        }

        @Override
        public void start() {
            this.ticks = 200;
            if (this.foe != null) ModLog.info("{} defends {} from {}", ModLog.who(this.rex), this.rex.getFriendName(), ModLog.who(this.foe));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity f = this.foe;
            if (f == null) return;
            this.ticks--;
            if (this.cooldown > 0) this.cooldown--;
            this.rex.getLookControl().setLookAt(f, 30.0F, 30.0F);
            if (this.rex.distanceTo(f) > 1.6D + f.getBbWidth() * 0.5D) {
                if (this.ticks % 8 == 0) this.rex.getNavigation().moveTo(f, SPEED_RUN);
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(f.getX(), f.getZ(), 20.0F);
            if (this.cooldown <= 0 && !this.rex.isAttacking()) {
                this.cooldown = 25;
                this.rex.startAttack(IndominusAction.HEADBUTT, f);
            }
        }

        @Override
        public void stop() {
            this.foe = null;
            this.rex.getNavigation().stop();
        }
    }
}
