package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.MussaurusCohortGoal;
import com.prehistoricreborn.entity.ai.MussaurusFightGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDefendGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreFollowGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mussaurus patagonicus, the "mouse lizard" of the Laguna Colorada Formation (Santa Cruz, Patagonia; ~193 million years
 * ago, the earliest Jurassic) - an early sauropodomorph, a relative of the sauropods' ancestors: an adult ~6 m long and
 * about a ton (hips ~1.6 m up), named from its tiny hatchlings (Bonaparte & Vince 1979: skeletons ~20 cm long). Built on
 * the shared herbivore brain ({@link HerbivoreDinosaur}: herds, keeping watch, the alarm, imprinting chicks...) and the
 * shared biped rig (its own model, MussaurusModel + MussaurusPoser). Its own - what its fossils show:
 * <ul>
 *   <li><b>It grows from four legs onto two</b> (Otero et al. 2019, Scientific Reports: CT scans of hatchlings to adults
 *       showed the centre of mass of a hatchling lay so far forward - the big head, the long neck - that it could only
 *       walk on all fours; it moved back over the hips as the animal grew, and by about a year old it walked on two):
 *       a hatchling grows continuously ({@link #growth()}: its size and hitbox with it) - small and slow, it walks on all
 *       FOUR (its hands stepping with the opposite feet), then as it grows into a juvenile it rises onto its HIND LEGS
 *       for good (the client blends the gait by {@link #quadrupedWeight()}).</li>
 *   <li><b>Herds segregated by age</b> (Pol et al. 2021, Scientific Reports - the oldest evidence of herding in
 *       dinosaurs: 80+ skeletons and 100+ eggs at one site, eggs and hatchlings in one place, juveniles together in
 *       another - eleven of them died together - and adults alone or in pairs): the HATCHLINGS stay together in the
 *       CRECHE at the nesting ground where they hatched; the JUVENILES leave it and roam as their own cohort ("schools"),
 *       following the oldest of them (MussaurusCohortGoal); the ADULTS keep to themselves, alone, in pairs or small
 *       herds (the herbivores' herd goal: adults only).</li>
 *   <li><b>Communal nesting grounds</b> (the site was returned to, season after season): a female lays her eggs among
 *       the other Mussaurus nests near by, or back at the nesting ground she hatched at if it is near; the adults
 *       about the nests and the creche guard them - a hunter coming for the young is fought.</li>
 *   <li><b>A browser that rears up</b> (the long neck; the sauropodomorphs' leaf-shaped teeth): leaves on bushes and
 *       trees, ferns, grass; for leaves high up it rises on its hind legs, the tail a prop (the measured feeding
 *       envelope, MussaurusPoser). Hand-fed on leaves, ferns, berries, apples and greens.</li>
 *   <li><b>The big thumb claw</b> (every early sauropodomorph had one - a weapon held off the ground): an adult stands
 *       its ground (SoundResponse STAND_GROUND) and fights a hunter: first the REARING DISPLAY (up on its hind legs,
 *       arms raised, thumb claws out, bellowing), then the THUMB-CLAW swipe (a deep gash: bleeding - Laceration) at
 *       anything in front and the TAIL swipe at anything behind or beside it (MussaurusFightGoal). Hatchlings and
 *       juveniles run (PREY_FLEE): every hunter takes them.</li>
 *   <li>Not tameable, not a mount; a chick imprints on whoever hatches or feeds it (the herbivores' imprinting).</li>
 *   <li>Four skins: Laguna Colorada (the red beds), Striped (after the striped deco of the Mattel "Jurassic World"
 *       figure), Ashbed (the volcanic ash that dated the herd) and Steppe (a guanaco's colours).</li>
 * </ul>
 */
public class Mussaurus extends HerbivoreDinosaur {

    /** Renderer scale: hips ~1.6 blocks up, ~6.3 blocks from snout to tail tip, the head ~2.5 blocks up (3.6 reared up). */
    public static final float MUSS_MODEL_SCALE = 0.56F;
    /** A hatchling's size against an adult's (~1 block long), and a juvenile's at the end of its growing up. */
    public static final float HATCHLING_SIZE = 0.16F, JUVENILE_SIZE = 0.55F;
    /** Growth (0 = hatched, 1 = grown) at which it has risen onto its hind legs: the shift happens between these. */
    public static final float BIPED_FROM = 0.38F, BIPED_BY = 0.52F;
    public static final String[] VARIANT_NAMES = {"laguna_colorada", "striped", "ashbed", "steppe"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Float> DATA_GROWTH = SynchedEntityData.defineId(Mussaurus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Mussaurus.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation HATCHLING_SPEED_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "mussaurus_hatchling_speed");
    private static final int DISPLAY_TICKS = 40;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mussaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mussaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The share of the four-legged gait at this growth (1 = a hatchling on all fours, 0 = on two legs). */
    public static float quadrupedWeight(float growth) {
        float t = Mth.clamp((growth - BIPED_FROM) / (BIPED_BY - BIPED_FROM), 0.0F, 1.0F);
        return 1.0F - t * t * (3.0F - 2.0F * t);
    }

    // ---- the nesting ground (where it hatched: a hatchling's creche; where an adult comes back to lay)
    @Nullable
    private BlockPos nestingGround;
    // ---- the rearing display, the claw
    private int displayTicks;
    private int displayCooldown;
    private int swipeCooldown;
    @Nullable
    private LivingEntity swipeTarget;
    private float lastSizeSync = -1.0F;

    public Mussaurus(EntityType<? extends Mussaurus> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        // the small head on the long, upcurved neck; the long tail held out behind (adult offsets in blocks at the
        // Indominus' scale, from the idle pose)
        this.placePart("head", 5.6F, 5.4F);
        this.placePart("neck", 3.8F, 4.9F);
        this.placePart("tail_base", -2.3F, 3.6F);
        this.placePart("tail_mid", -4.3F, 3.5F);
        this.placePart("tail_tip", -6.6F, 3.5F);
    }

    public static AttributeSupplier.Builder createMussaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)          // a heavy browser: no runner
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GROWTH, 1.0F);
        builder.define(DATA_DISPLAY, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_GROWTH.equals(key)) this.refreshDimensions();
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it fights with its own weapons (the rearing display, the thumb claw, the tail)
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreDefendGoal);
        this.goalSelector.addGoal(3, new MussaurusFightGoal(this));
        // the young keep with their own age: the creche, then the juveniles' cohort (not the adults)
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreFollowGoal);
        this.goalSelector.addGoal(6, new MussaurusCohortGoal(this));
    }

    // =========================================================================== growing up: from four legs onto two

    /** 0 (just hatched) .. 1 (grown) - synced: its size and its gait follow it. */
    public float growth() {
        return this.entityData.get(DATA_GROWTH);
    }

    /** A hatchling still on all fours (in the creche). */
    public boolean isHatchling() {
        return this.isBaby() && this.growth() < BIPED_BY;
    }

    /** A young one grown onto its hind legs (it leaves the creche for the juveniles' cohort). */
    public boolean isJuvenile() {
        return this.isBaby() && this.growth() >= BIPED_BY;
    }

    /** 1 = on all fours (the hatchling), 0 = on two legs; between, rising as it grows. */
    public float quadrupedWeight() {
        return this.isBaby() ? quadrupedWeight(this.growth()) : 0.0F;
    }

    /** Its size against an adult's: a hatchling grows continuously, then the last growth spurt to adult size. */
    public float ageSize() {
        if (!this.isBaby()) return 1.0F;
        return Mth.lerp(Mth.clamp(this.growth(), 0.0F, 1.0F), HATCHLING_SIZE, JUVENILE_SIZE);
    }

    @Override
    public float modelScale() {
        return MUSS_MODEL_SCALE * this.ageSize();
    }

    @Override
    public float getAgeScale() {
        return this.ageSize();
    }

    /** Server: its growth from the vanilla age (a baby counts up from -24000 to 0), synced as it changes. */
    private void updateGrowth() {
        float g = this.isBaby() ? Mth.clamp(1.0F + this.getAge() / 24000.0F, 0.0F, 1.0F) : 1.0F;
        if (Math.abs(g - this.growth()) >= 0.01F || (g == 1.0F) != (this.growth() == 1.0F)) {
            boolean wasHatchling = this.isHatchling();
            this.entityData.set(DATA_GROWTH, g);
            this.refreshDimensions();
            if (wasHatchling && !this.isHatchling() && this.isBaby()) {
                ModLog.info("{} has grown onto its HIND LEGS (growth {}) - it leaves the creche", ModLog.who(this), ModLog.num(g, 2));
            }
        }
        // a hatchling is small and slow (its little legs); a juvenile walks at an adult's pace
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean slow = this.isHatchling();
            boolean has = speed.getModifier(HATCHLING_SPEED_ID) != null;
            if (slow && !has) {
                speed.addTransientModifier(new AttributeModifier(HATCHLING_SPEED_ID, IndominusConfig.mussHatchlingSpeed() - 1.0D,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!slow && has) {
                speed.removeModifier(HATCHLING_SPEED_ID);
            }
        }
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Mussaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) return name + " (rearing)";
        return this.isHatchling() ? name + " (hatchling)" : this.isJuvenile() ? name + " (juvenile)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    /** Up on its hind legs, arms raised, thumb claws out (synced: the model's display). */
    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying();
    }

    /** Its claws are its own (MussaurusFightGoal): never through the shared hunting code. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== the herbivore hooks

    /** The young run from hunters; a grown one stands its ground and fights. */
    @Override
    public boolean fleesFromPredators() {
        return this.isBaby();
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    /** A browser: leaves high up too (it rears up for them: the measured envelope). */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    @Override
    public int browseReach() {
        return 4;
    }

    /** Adults keep to themselves: alone, in pairs or small herds (adults only: the young keep their own company). */
    @Override
    public int maxHerdSize() {
        return IndominusConfig.mussHerdSize();
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    @Override
    public double watchRange() {
        return 28.0D;
    }

    /** Leaves, ferns, berries, apples and greens (also what it breeds on). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(ItemTags.LEAVES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.MOSS_BLOCK)
                || stack.is(Items.SUGAR_CANE) || stack.is(Items.BAMBOO) || stack.is(Items.VINE);
    }

    /** It crops, then chews with its leaf-shaped teeth. */
    @Override
    protected void onGrazed(BlockState plant) {
        if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.CHEW);
    }

    /** A young one runs from frightening sounds with its cohort (PREY_FLEE); a grown one faces them (STAND_GROUND). */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        com.prehistoricreborn.entity.sound.SoundResponse base = super.soundResponse();
        if (this.isBaby() && base == com.prehistoricreborn.entity.sound.SoundResponse.STAND_GROUND) {
            return com.prehistoricreborn.entity.sound.SoundResponse.PREY_FLEE;
        }
        return base;
    }

    // =========================================================================== the young: the creche and the cohort

    /** Where it hatched (a hatchling's creche) / the nesting ground it comes back to (null: none yet). */
    @Nullable
    public BlockPos getNestingGround() {
        return this.nestingGround;
    }

    public void setNestingGround(@Nullable BlockPos pos) {
        this.nestingGround = pos == null ? null : pos.immutable();
    }

    /** The juveniles of the cohort near it (itself not included). */
    public List<Mussaurus> cohortNear(double range) {
        return this.level().getEntitiesOfClass(Mussaurus.class, this.getBoundingBox().inflate(range, 8.0D, range),
                m -> m != this && this.isSameSpecies(m) && m.isAlive() && m.isJuvenile());
    }

    /** The hatchlings in the creche near it (itself not included). */
    public List<Mussaurus> crecheNear(double range) {
        return this.level().getEntitiesOfClass(Mussaurus.class, this.getBoundingBox().inflate(range, 6.0D, range),
                m -> m != this && this.isSameSpecies(m) && m.isAlive() && m.isHatchling());
    }

    /** How many keep together with it: its age group within the herd range (itself included) - Jade. */
    public int groupSize() {
        if (this.isHatchling()) return 1 + this.crecheNear(12.0D).size();
        if (this.isJuvenile()) return 1 + this.cohortNear(24.0D).size();
        return this.herdSize(this.herdRadius());
    }

    /** The cohort's leader: the oldest juvenile near (null: it leads, or is alone). */
    @Nullable
    public Mussaurus cohortLeader() {
        Mussaurus best = null;
        for (Mussaurus m : this.cohortNear(32.0D)) {
            if (m.getBornAt() < this.getBornAt() && (best == null || m.getBornAt() < best.getBornAt())) best = m;
        }
        return best;
    }

    // =========================================================================== the nesting ground

    /** Is there an egg of its own kind here (a cousin built on it lays its own eggs)? */
    protected boolean isOwnEgg(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.MUSSAURUS_EGG.get());
    }

    /**
     * The nesting ground: among the other Mussaurus nests near by (a few blocks from each, never on top of one) - or, if
     * none, back at the nesting ground it hatched at (if within reach) - else anywhere near.
     */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        if (IndominusConfig.mussColonyNesting()) {
            List<BlockPos> nests = new ArrayList<>();
            for (Mussaurus m : level.getEntitiesOfClass(Mussaurus.class, this.getBoundingBox().inflate(48.0D, 10.0D, 48.0D),
                    m -> m != this && this.isSameSpecies(m) && m.isAlive() && !m.isBaby())) {
                if (m.getNestPos() != null && this.isOwnEgg(level, m.getNestPos())) nests.add(m.getNestPos());
            }
            BlockPos centre = !nests.isEmpty() ? nests.get(this.random.nextInt(nests.size()))
                    : this.nestingGround != null && this.nestingGround.distSqr(this.blockPosition()) < 64.0D * 64.0D ? this.nestingGround : null;
            if (centre != null) {
                RandomSource r = this.random;
                for (int i = 0; i < 48; i++) {
                    double a = r.nextDouble() * Math.PI * 2.0D, dist = 2.5D + r.nextDouble() * 3.0D;
                    BlockPos p = centre.offset(Mth.floor(Math.cos(a) * dist), r.nextInt(5) - 2, Mth.floor(Math.sin(a) * dist));
                    if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
                    boolean clear = true;
                    for (BlockPos n : nests) clear &= n.distSqr(p) >= 2.0D * 2.0D;
                    if (clear) {
                        ModLog.info("{} lays at the NESTING GROUND ({} nests) at {}", ModLog.who(this), nests.size(), p.toShortString());
                        return p;
                    }
                }
            }
        }
        return super.findNestSpot(level);
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        super.spawnChildFromBreeding(level, mate);
        BlockPos nest = this.getNestPos();
        if (nest != null && this.nestingGround == null) this.nestingGround = nest.immutable();
    }

    // =========================================================================== the rearing display, the thumb claw

    /** Up on its hind legs, arms raised and spread, thumb claws out, bellowing (the start of a fight; at a threat). */
    public void startDisplay(@Nullable LivingEntity at) {
        if (this.level().isClientSide() || this.isBaby() || !IndominusConfig.mussRearingDisplay() || this.displayCooldown > 0) return;
        ModLog.info("{} REARS UP - thumb claws out{}", ModLog.who(this), at == null ? "" : " at " + ModLog.who(at));
        this.displayTicks = DISPLAY_TICKS;
        this.displayCooldown = 160 + this.random.nextInt(80);
        this.entityData.set(DATA_DISPLAY, true);
        this.getNavigation().stop();
        if (at != null) this.turnBodyToward(at.getX(), at.getZ(), 30.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        if (this.displayTicks == DISPLAY_TICKS - 12 && !this.isActionLocked()) this.playAction(IndominusAction.ROAR);
        if (--this.displayTicks <= 0) this.entityData.set(DATA_DISPLAY, false);
    }

    /** Still up in the display (the fight goal waits for it, then comes down swiping). */
    public boolean inDisplay() {
        return this.displayTicks > 0;
    }

    /** The thumb-claw swipe: a sweep of one arm (CLAW_SWIPE: lands on its hit frame). */
    public void swipe(LivingEntity target) {
        if (this.swipeCooldown > 0 || this.isActionLocked()) return;
        this.swipeCooldown = 24 + this.random.nextInt(12);
        this.swipeTarget = target;
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        this.startAttack(IndominusAction.CLAW_SWIPE, target);
    }

    /** The thumb claw's reach (blocks, a grown one; a bigger cousin built on it reaches further). */
    protected double clawReach() {
        return 2.4D;
    }

    public boolean canSwipe(LivingEntity target) {
        double reach = this.clawReach() * this.ageSize() + target.getBbWidth() * 0.5D;
        return this.swipeCooldown <= 0 && this.distanceTo(target) < reach + 1.0D && this.isFacing(target.getX(), target.getZ(), 50.0F);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.CLAW_SWIPE) {
            LivingEntity t = this.swipeTarget != null ? this.swipeTarget : target;
            this.swipeTarget = null;
            double reach = this.clawReach() * this.ageSize() + (t == null ? 0.0D : t.getBbWidth() * 0.5D) + 0.8D;
            if (t != null && t.isAlive() && !this.isDeadOrDying() && this.distanceTo(t) < reach) {
                ModLog.info("{} rakes {} with its THUMB CLAW", ModLog.who(this), ModLog.who(t));
                this.hurtOne(t, 1.0F, 0.9F);
                if (t.isAlive() && !this.isBaby() && IndominusConfig.mussThumbClawBleeds()) {
                    MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
                    int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
                    t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120 + 40 * lvl, lvl), this);   // a deep gash
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        // a young one hurt cries out: the adults near come for whoever did it
        if (this.isBaby() && source.getEntity() instanceof LivingEntity attacker && !this.isSameSpecies(attacker)
                && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            for (Mussaurus m : this.level().getEntitiesOfClass(Mussaurus.class, this.getBoundingBox().inflate(20.0D, 6.0D, 20.0D),
                    m -> this.isSameSpecies(m) && m.isAlive() && !m.isBaby())) {
                m.engage(attacker, 900);
            }
        }
        return result;
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.swipeCooldown > 0) this.swipeCooldown--;
        if (this.tickCount % 20 == 0 || this.lastSizeSync < 0.0F) {
            this.lastSizeSync = 0.0F;
            this.updateGrowth();
        }
        if (this.isBaby() && this.nestingGround == null) this.nestingGround = this.blockPosition();   // (a spawn-egg chick)
        this.tickDisplay();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.nestingGround != null) tag.put("MussNestingGround", NbtUtils.writeBlockPos(this.nestingGround));
        tag.putInt("MussDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.nestingGround = NbtUtils.readBlockPos(tag, "MussNestingGround").orElse(null);
        this.displayCooldown = tag.getInt("MussDisplayCooldown");
        this.lastSizeSync = -1.0F;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.mussNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.mussMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.mussAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.mussArmor();
    }

    // =========================================================================== breeding: a male and a female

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
        int colours = mate instanceof Mussaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MUSSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Mussaurus baby = ModEntities.MUSSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Mussaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMussaurusSpawnRules(EntityType<Mussaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Mussaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP, CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MUSS_CHIRP.get();
                case CLAW_SWIPE, TAIL_WHIP, STOMP, HEADBUTT, BITE -> ModSounds.MUSS_ATTACK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR, FRILL_DISPLAY, HISS, SNARL -> ModSounds.MUSS_THREAT.get();
            case CHIRP, ALERT_SNAP, STARTLE -> ModSounds.MUSS_ALARM.get();
            case CLAW_SWIPE, TAIL_WHIP, STOMP, HEADBUTT, BITE -> ModSounds.MUSS_ATTACK.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.MUSS_CALL.get();
            case YAWN -> ModSounds.MUSS_AMBIENT.get();
            case STAGGER -> ModSounds.MUSS_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case FRILL_DISPLAY, HISS, ROAR -> 2.0F;
            case CHIRP, ALERT_SNAP -> 1.8F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.MUSS_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.MUSS_CALL.get() : ModSounds.MUSS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MUSS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MUSS_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F + 0.5F * this.growth() : 1.3F;
    }

    @Override
    public float getVoicePitch() {
        float young = this.isBaby() ? 1.0F + 0.5F * (1.0F - this.growth()) : 1.0F;
        return young + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MUSS_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
