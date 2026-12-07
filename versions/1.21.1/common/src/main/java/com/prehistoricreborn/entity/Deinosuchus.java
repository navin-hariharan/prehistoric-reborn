package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.ai.StealthRules;
import com.prehistoricreborn.entity.swim.SwimController;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * Deinosuchus - the "terror crocodile": NOT a dinosaur but a giant ALLIGATOROID of the Late Cretaceous (82-73 million
 * years ago) coasts and estuaries on both sides of the Western Interior Seaway, ~10.5 m long and ~5 t - bigger than any
 * living crocodilian; its bite marks are on hadrosaur and tyrannosauroid bones and on turtle shells. It runs on the shared
 * animal base (IndominusRex: senses, hunting, eggs, genes, Jade) and the shared quadruped rig, laid out as a crocodile
 * (DeinosuchusPoser). A natural predator ({@link #killsOnSight()} false) that goes for players on sight, with:
 * <ul>
 *   <li><b>The ambush from the water</b> (the fossils' "ambushed prey at the water's edge"; Jurassic World Evolution 3's
 *       Deinosuchus "lurks beneath the water before striking"; The Isle's lunge from the depths): hungry, it swims to a
 *       spot off the bank and LIES IN WAIT with only its eyes and nostrils out - all but invisible (seen only close and
 *       looked at straight on: {@link #isSeenBy}); whatever comes down to the water's edge to drink, or swims, gets the
 *       LUNGE out of the water and the jaws.</li>
 *   <li><b>The jaw hold, the drag under and the DEATH ROLL</b> (a 2014 study: it could roll as crocodiles do; The Isle:
 *       grab, drag into deep water, hold until it drowns): it seizes what it can hold (people, villagers, animals up to a
 *       horse, the small and the young dinosaurs) and drags it to the water - in deep water it takes it UNDER (it drowns:
 *       a player loses breath fast) and spins in death rolls that tear at it (and leave it dizzy). Hurt it hard enough
 *       and it lets go.</li>
 *   <li><b>The shell crusher</b> (its short, blunt rear teeth; Bothremys shells with its bite marks): its bite goes
 *       partly THROUGH armour and wears the armour down, cracks a raised shield aside, crushes turtles (their scutes left
 *       behind) and bites hard into armoured dinosaurs.</li>
 *   <li><b>Basking</b>: fed, in the sunshine, it hauls out on a bank near the water and lies with its JAWS AGAPE
 *       (crocodiles gape to cool off) - it heals a little.</li>
 *   <li><b>The bellow and the water dance</b> (alligators): in the morning, and when another of its kind is about, it
 *       arches its back in the shallows, head and tail up, and BELLOWS - the infrasound makes the water dance on its back
 *       in a spray - then slaps its jaws on the water; others of its kind answer.</li>
 *   <li><b>The nest mound</b>: a breeding pair lays near the water and the female heaps vegetation round the eggs (moss
 *       on the ground beside them), then GUARDS the nest - she hisses at anything that comes near and attacks. The
 *       HATCHLINGS chirp; a hurt hatchling's cries bring the adults of its family; the mother CARRIES hatchlings in her
 *       jaws down to the water.</li>
 *   <li><b>Slow on land, fast in the water</b> (The Isle: the slowest on land, one of the fastest submerged): a high
 *       walk on land and the belly crawl as it slides into the water; in the water it is twice as fast as on land. It
 *       snaps fish in the shallows (the shared RiverFishing) and takes turtles, fish and whatever drinks.</li>
 *   <li>Four hides: Olive (the alligator's), Dark Swamp, Muddy Brown and Estuarine (the saltwater crocodile's tan and
 *       black); a hatchling wears a parent's. Male and female; never tamed, no mount.</li>
 * </ul>
 */
public class Deinosuchus extends IndominusRex {

    /** Renderer scale: the back ~1.7 blocks up, ~12.5 blocks from snout to tail tip (~10.5 m). */
    public static final float DSUCH_MODEL_SCALE = 1.35F;
    /** A hatchling's model scale: ~0.75 blocks from snout to tail (real hatchlings ~25-30 cm; kept a little larger so it
     *  stays visible and clickable) - small enough for the mother to carry in the front of her jaws. */
    public static final float DSUCH_BABY_SCALE = 0.06F;
    /** A hatchling's hitbox scale (0.33 x 0.26 blocks): a touch larger than the model so it can still be hit. */
    public static final float DSUCH_BABY_HITBOX = 0.15F;
    /** The hides, by variant id (textures/entity/deinosuchus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"olive", "dark_swamp", "muddy_brown", "estuarine"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Byte> DATA_CROC = SynchedEntityData.defineId(Deinosuchus.class, EntityDataSerializers.BYTE);
    /** Synced pose flags (DATA_CROC). */
    private static final int F_LURK = 1, F_BASK = 2, F_ROLL = 4, F_BELLOW = 8, F_CARRY = 16, F_CRAWL = 32;

    /** How far (blocks, adult) it looks for a place to lie in wait, and how close a quarry must come for the lunge. */
    public static final double LURK_SEARCH = 20.0D;
    public static final double LUNGE_RANGE = 7.0D;
    /** The share of the target's armour its bite goes through (the shell crusher). */
    private static final float ARMOUR_PIERCE = 0.6F;
    /** Its bite on a turtle or a heavily armoured dinosaur: the blunt rear teeth crack shells. */
    private static final float SHELL_BITE = 2.5F;
    /** How long a death roll lasts (ticks) and the bite of each turn. */
    private static final int ROLL_TICKS = 30;
    private static final float ROLL_BITE = 0.35F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/deinosuchus/" + VARIANT_NAMES[i];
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

    // ---- client-side smoothing for the renderer and the poser
    public float lurkAnim, lurkAnimO, baskAnim, baskAnimO, bellowAnim, bellowAnimO, carryAnim, carryAnimO, crawlAnim, crawlAnimO;
    /** The death roll: the body's spin about its long axis (radians, client), and how far into a roll it is (0..1). */
    public float rollAngle, rollAngleO, rollAnim, rollAnimO;

    // ---- the ambush from the water
    @Nullable
    private BlockPos lurkSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean ambushBite;
    // ---- the jaw hold, the drag, the death roll
    @Nullable
    private LivingEntity heldPrey;
    private int holdTicks;
    private float escapeDamage;
    private boolean pendingGrab;
    private int grabCooldown = 60;
    private int rollTicks;
    private int rollCooldown;
    // ---- basking, the bellow
    private int baskCooldown = 600;
    private int bellowTicks;
    private int bellowCooldown = 1200;
    // ---- the nest, the hatchlings
    @Nullable
    private BlockPos moundAt;
    private int nestCheck = 40;
    @Nullable
    private Deinosuchus carried;
    private int carryTicks;
    private int carryCooldown = 600;
    @Nullable
    private BlockPos carryTo;
    private int babyCheck = 20;
    // ---- fishing
    private RiverFishing fishing;

    public Deinosuchus(EntityType<? extends Deinosuchus> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the long, low head and the short neck in front, the long tail dragged behind (adult offsets, at the
        // Indominus' scale: x1.125 here)
        this.placePart("head", 3.8F, 0.8F);
        this.placePart("neck", 2.5F, 0.9F);
        this.placePart("tail_base", -3.0F, 0.7F);
        this.placePart("tail_mid", -4.7F, 0.45F);
        this.placePart("tail_tip", -6.4F, 0.25F);
    }

    public static AttributeSupplier.Builder createDeinosuchusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 130.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CROC, (byte) 0);
    }

    private boolean crocFlag(int bit) {
        return (this.entityData.get(DATA_CROC) & bit) != 0;
    }

    private void setCrocFlag(int bit, boolean on) {
        byte b = this.entityData.get(DATA_CROC);
        byte n = (byte) (on ? b | bit : b & ~bit);
        if (n != b) this.entityData.set(DATA_CROC, n);
    }

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    /** It snaps fish out of the water with a sideways jerk of its long jaws. */
    private static final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return IndominusConfig.dsuchFishing();
        }

        @Override
        public float adultModelScale() {
            return DSUCH_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.DSUCH_ATTACK.get();
        }

        @Override
        public double range() {
            return 16.0D;
        }

        @Override
        public double strikeAhead() {
            return 4.4D;
        }

        @Override
        public double reach() {
            return 2.2D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 30;
        }

        @Override
        public double mouthAhead() {
            return 4.4D;
        }

        @Override
        public double mouthUp() {
            return 0.85D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the water";
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
        this.goalSelector.addGoal(3, new HatchlingCarryGoal(this));
        this.goalSelector.addGoal(4, new LurkGoal(this));
        this.goalSelector.addGoal(5, new BaskGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Deinosuchus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDeathRolling()) return name + " (death roll!)";
        if (this.heldPrey != null) return name + " (prey in its jaws)";
        if (this.isLurking()) return name + " (lying in wait in the water)";
        if (this.isBasking()) return name + " (basking, jaws agape)";
        if (this.isBellowing()) return name + " (bellowing)";
        if (this.carried != null) return name + " (carrying a hatchling)";
        if (this.fishing().isFishing()) return name + " (fishing)";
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
        return DSUCH_MODEL_SCALE * (this.isBaby() ? DSUCH_BABY_SCALE : 1.0F);
    }

    /** A hatchling's hitbox matches its tiny model (see DSUCH_BABY_SCALE), not the shared 0.3 baby scale. */
    @Override
    public float getAgeScale() {
        return this.isBaby() ? DSUCH_BABY_HITBOX : 1.0F;
    }

    /** No chromatophores: its stealth is the water (see isSeenBy). */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** It doesn't stalk through the undergrowth: it lies in wait in the water instead. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** Four short legs: it bites (and rolls); a sweep of the heavy tail when something is behind it. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canStomp(LivingEntity target) {
        return false;
    }

    /** Holding prey (or a fish, or a hatchling) in its jaws: the model's jaw-hold pose. */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    @Override
    public int getMaxAirSupply() {
        return 4800;                                      // a crocodile holds its breath for many minutes
    }

    /** In the water it reaches swimmers too (turtles, dolphins, squid, the drowned - and swimmers like you). */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof WaterAnimal && e.isInWater() && this.isInWater() && !this.isBaby()) return e.getBbWidth() > 0.5F;
        return super.canReach(e);
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food, defends its nest and fights back - it doesn't kill all it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * People: on sight ([aggression] carnivoresAttackPlayers, the default) - a big carnivore; with that off, only when it
     * is hungry, when they come near its nest, or when they attack it. Hatchlings never do.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!this.attackPlayersConfig() || this.isBaby()) return false;
        if (this.provokedBy(entity) || entity == this.getTarget()) return true;
        if (!super.canHuntPlayer(entity)) return false;
        return IndominusConfig.carnivoresAttackPlayers() || this.wantsFood() || this.nearNest(entity, 10.0D);
    }

    /** Raw meat and fish by hand. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.BEEF)
                || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON) || stack.is(Items.CHICKEN) || stack.is(Items.RABBIT)
                || super.isFood(stack);
    }

    /** Pairs with any adult of the other sex. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    // =========================================================================== stealth: only the eyes and nostrils out

    /**
     * Lying in wait in the water, only its eyes and nostrils are above the surface: it is made out only close up and
     * looked at almost straight on (players ~9 blocks, animals at the bank ~6 - they come to drink all the same).
     */
    @Override
    public boolean isSeenBy(LivingEntity t) {
        if (!this.isLurking() || !this.isInWater()) return super.isSeenBy(t);
        if (t.isSleeping() || t.isSpectator() || t.isDeadOrDying() || this.isInvisible()) return false;
        if (t.hasEffect(MobEffects.BLINDNESS) || t.hasEffect(MobEffects.DARKNESS)) return false;
        boolean player = t instanceof Player;
        double range = (player ? 9.0D : 6.0D) * (t.hasEffect(MobEffects.NIGHT_VISION) ? 1.2D : 1.0D);
        Vec3 eye = t instanceof IndominusRex r ? r.eyePoint() : t.getEyePosition();
        Vec3 look = t.getViewVector(1.0F);
        Vec3 head = this.headCenter();
        double[] points = {head.x, head.y + 0.3D, head.z};
        return StealthRules.seesAny(eye.x, eye.y, eye.z, look.x, look.y, look.z, points, range, StealthRules.CAMO_VIEW_HALF_ANGLE + 10.0D,
                (fx, fy, fz, tx, ty, tz) -> this.level().clip(new ClipContext(new Vec3(fx, fy, fz), new Vec3(tx, ty, tz),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, t)).getType() == HitResult.Type.MISS);
    }

    // =========================================================================== state (synced flags)

    public boolean isLurking() {
        return this.crocFlag(F_LURK);
    }

    public boolean isBasking() {
        return this.crocFlag(F_BASK);
    }

    public boolean isDeathRolling() {
        return this.crocFlag(F_ROLL);
    }

    public boolean isBellowing() {
        return this.crocFlag(F_BELLOW);
    }

    public boolean isCarryingHatchling() {
        return this.crocFlag(F_CARRY);
    }

    /** Crawling on its belly (sliding into the water, creeping up a bank to lie in wait). */
    public boolean isCrawling() {
        return this.crocFlag(F_CRAWL);
    }

    @Nullable
    public LivingEntity getHeldPrey() {
        return this.heldPrey;
    }

    /** Dragging its prey under: it takes the water's depth into its own hands (SwimController stands aside). */
    public boolean controlsOwnDepth() {
        return this.heldPrey != null && this.isInWater();
    }

    /** (The float goal never hops it up while it drags its prey under.) */
    @Override
    public double getFluidJumpThreshold() {
        return this.controlsOwnDepth() ? 1000.0D : super.getFluidJumpThreshold();
    }

    // =========================================================================== the ambush from the water

    /** Lurk goal: hungry (or hurt), with water near - a spot in the water just off a bank. */
    boolean wantsToLurk() {
        if (!IndominusConfig.dsuchAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.isBasking() || this.heldPrey != null
                || this.carried != null || this.fishing().isFishing() || this.getBehaviourState() != IndominusState.IDLE
                || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos spot = this.findLurkSpot();
        if (spot == null) return false;
        this.lurkSpot = spot;
        this.lurkTicks = 1600 + this.random.nextInt(1200);
        ModLog.info("{} slips into the water to lie in wait at {}", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(spot)));
        return true;
    }

    /** A water surface block deep enough to float in, with dry bank 2-4 blocks away (where animals come to drink). */
    @Nullable
    private BlockPos findLurkSpot() {
        BlockPos home = this.blockPosition();
        int r = (int) LURK_SEARCH;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 64; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, this.random.nextInt(7) - 3, this.random.nextInt(2 * r + 1) - r);
            if (!this.level().getFluidState(p).is(FluidTags.WATER) || this.level().getFluidState(p.above()).is(FluidTags.WATER)) continue;
            if (!this.level().getFluidState(p.below()).is(FluidTags.WATER)) continue;         // at least two deep
            if (!this.bankNear(p, 4)) continue;
            double d = p.distSqr(home);
            if (d < bestD) {
                bestD = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Dry, standable ground (a bank) within {@code r} blocks of this water block, about level with the surface. */
    private boolean bankNear(BlockPos water, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (Math.abs(dx) + Math.abs(dz) < 2) continue;
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos q = water.offset(dx, dy, dz);
                    if (this.level().getFluidState(q).isEmpty() && this.level().getBlockState(q.below()).isFaceSturdy(this.level(), q.below(), Direction.UP)
                            && this.level().getBlockState(q).getCollisionShape(this.level(), q).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Lurk goal, each tick: swim to the spot, then float there still, only the eyes out; the lunge at what comes near. */
    void tickLurk() {
        if (this.lurkSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.lurkSpot);
        if (!this.isLurking()) {
            boolean near = this.position().multiply(1.0D, 0.0D, 1.0D).distanceToSqr(spot.multiply(1.0D, 0.0D, 1.0D)) < 2.0D * 2.0D;
            if (near && this.isInWater()) {
                ModLog.info("{} LIES IN WAIT in the water - only its eyes and nostrils above the surface", ModLog.who(this));
                this.setCrocFlag(F_LURK, true);
                this.setCrocFlag(F_CRAWL, false);
            } else {
                // the belly crawl down the bank into the water
                this.setCrocFlag(F_CRAWL, !this.isInWater() && this.bankNear(this.blockPosition(), 2));
                if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
                return;
            }
        }
        if (!this.isInWater()) {                              // drifted out of it: back to the spot
            this.setCrocFlag(F_LURK, false);
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
        // facing the nearest bank, where they come to drink
        if (this.lurkTicks % 40 == 0) {
            Vec3 bank = this.nearestBank(this.blockPosition(), 5);
            if (bank != null) this.getLookControl().setLookAt(bank.x, bank.y, bank.z, 10.0F, 10.0F);
        }
        if (this.lurkTicks % 5 != 0) return;
        double reach = LUNGE_RANGE * this.sizeScale() / DSUCH_MODEL_SCALE;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach + 2.0D, 3.0D, reach + 2.0D),
                        e -> e != this && e.isAlive() && !(e instanceof Deinosuchus d && (d.isClanmate(this) || !d.isQuarryFor(this)))
                                && this.byTheWater(e) && this.isHuntable(e) && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null && this.distanceTo(quarry) < reach + quarry.getBbWidth() + 1.5D) this.lunge(quarry);
    }

    @Nullable
    private Vec3 nearestBank(BlockPos from, int r) {
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(from.offset(-r, 0, -r), from.offset(r, 1, r))) {
            if (this.level().getFluidState(q).isEmpty() && this.level().getBlockState(q.below()).isFaceSturdy(this.level(), q.below(), Direction.UP)
                    && this.level().getBlockState(q).getCollisionShape(this.level(), q).isEmpty()) {
                double d = q.distSqr(from);
                if (d < bestD) {
                    bestD = d;
                    best = Vec3.atBottomCenterOf(q);
                }
            }
        }
        return best;
    }

    /** At the water's edge (drinking, wading) or in the water. */
    private boolean byTheWater(LivingEntity e) {
        if (e.isInWater()) return true;
        BlockPos p = e.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -2, -2), p.offset(2, 0, 2))) {
            if (this.level().getFluidState(q).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Out of the water in a burst, jaws first: the first bite is a seize if it can hold it. */
    private void lunge(LivingEntity quarry) {
        ModLog.info("{} LUNGES out of the water at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 700;
        this.ambushBite = true;
        this.revealTo(quarry);
        this.setTarget(quarry);
        this.setCharging(true);
        Vec3 dir = quarry.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() > 1.0E-4D) {
            dir = dir.normalize().scale(0.9D);
            this.setDeltaMovement(this.getDeltaMovement().add(dir.x, 0.45D, dir.z));
            this.hurtMarked = true;
        }
        this.turnBodyToward(quarry.getX(), quarry.getZ(), 90.0F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 1.5D, 0.4D, 1.5D, 0.2D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 1.0D, this.getZ(), 16, 1.0D, 0.2D, 1.0D, 0.05D);
        }
        if (this.grabbable(quarry)) this.pendingGrab = true;
        this.startAttack(IndominusAction.BITE, quarry);
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkSpot != null && timedOut) ModLog.debug("{} gives up lying in wait", ModLog.who(this));
        this.setCrocFlag(F_LURK, false);
        this.setCrocFlag(F_CRAWL, false);
        this.lurkTicks = 0;
        this.lurkSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== the jaw hold, the drag, the death roll

    /** Small enough to hold in its jaws: people, villagers, animals up to a horse, the small / young dinosaurs. */
    private boolean grabbable(LivingEntity e) {
        if (!IndominusConfig.dsuchDeathRoll() || this.isBaby() || !e.isAlive() || e.isPassenger() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r) return r.isBaby() || dwarfs(this, r) && r.getBbWidth() <= 2.0F;
        return e.getBbWidth() <= 2.0F && e.getBbHeight() <= 2.6F;
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.isBaby() || this.heldPrey != null || this.grabCooldown > 0 || !this.grabbable(target)) return false;
        if (!this.inArc(target, 7.0D, 40.0F, false) || this.random.nextInt(3) != 0) return false;
        ModLog.info("{} lunges to seize {} in its jaws", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 45.0F);
        this.pendingGrab = true;
        this.startAttack(IndominusAction.BITE, target);
        this.grabCooldown = 160 + this.random.nextInt(120);
        return true;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushBite && action == IndominusAction.BITE;
        if (ambush) this.ambushBite = false;
        if (action == IndominusAction.BITE && this.pendingGrab) {
            this.pendingGrab = false;
            if (target != null && this.grabbable(target) && this.inArc(target, 8.0D, 50.0F, false)) {
                this.crackShield(target);
                this.seize(target, ambush);
                return;
            }
            ModLog.debug("{} jaw grab missed {} - a plain bite", ModLog.who(this), ModLog.who(target));
        }
        if (action == IndominusAction.BITE && target != null && target.isAlive() && this.inArc(target, 8.0D, 45.0F, false)) {
            this.crackShield(target);
        }
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (target == null || this.getLastHurtMob() != target || target.getHealth() >= before || !target.isAlive()) return;
        if (action != IndominusAction.BITE) return;
        if (ambush && target.isAlive()) {                                    // the lunge from the water: x1.5
            target.invulnerableTime = 0;                                      // (the same blow: past the hurt cooldown)
            this.hurtOne(target, 0.5F, 0.2F);
        }
        if (target.isAlive()) this.crush(target, ambush ? 1.5F : 1.0F);
    }

    /** The jaws close on it: it is held (and bitten). */
    private void seize(LivingEntity target, boolean ambush) {
        this.heldPrey = target;
        this.holdTicks = 200 + this.random.nextInt(100);
        this.escapeDamage = 0.0F;
        this.rollCooldown = 20 + this.random.nextInt(20);
        this.setHoldingPrey(true);
        this.setCharging(false);
        this.hurtOne(target, ambush ? 1.1F : 0.7F, 0.0F);
        if (target.isAlive()) this.crush(target, 0.7F);
        this.grabCooldown = 200;
        ModLog.info("{} SEIZES {} in its jaws{}", ModLog.who(this), ModLog.who(target), ambush ? " (from the water)" : "");
    }

    /** Where what it holds hangs: in the middle of its long jaws, swinging with each roll and shake. */
    private Vec3 mouthPoint() {
        float s = this.sizeScale() / DSUCH_MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);
        double side = this.isDeathRolling() ? 0.0D : Mth.sin(this.tickCount * 0.5F) * 0.25D;
        return this.position().add(fx * 4.4D * s + rx * side * s, 0.95D * s, fz * 4.4D * s + rz * side * s);
    }

    private void tickHold() {
        LivingEntity prey = this.heldPrey;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator()) || prey.distanceToSqr(this) > 20.0D * 20.0D) {
            this.release(false);
            return;
        }
        Vec3 mouth = this.mouthPoint().subtract(0.0D, prey.getBbHeight() * 0.5D, 0.0D);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey instanceof ServerPlayer sp) {
            sp.teleportTo(mouth.x, mouth.y, mouth.z);
        } else {
            prey.moveTo(mouth.x, mouth.y, mouth.z, prey.getYRot(), prey.getXRot());
        }
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        boolean water = this.isInWater();
        if (water && IndominusConfig.dsuchDrownPrey()) {
            // the drag under: down toward the bottom (two blocks under the surface at least), the prey with it
            this.getNavigation().stop();
            double surface = SwimController.surfaceY(this.level(), this.position(), this.getBbHeight() + 3.0D);
            double bottom = SwimController.bottomY(this.level(), this.position(), 12);
            if (!Double.isNaN(surface)) {
                double want = Math.max(bottom + 0.1D, surface - this.getBbHeight() - 1.2D);
                double err = want - this.getY();
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x * 0.8D, v.y + (Mth.clamp(err * 0.1D, -0.08D, 0.06D) - v.y) * 0.4D, v.z * 0.8D);
            }
            if (prey.isUnderWater() && !prey.canBreatheUnderwater() && prey.getAirSupply() > 0) {
                prey.setAirSupply(Math.max(0, prey.getAirSupply() - 6));      // the struggle under water: it runs out of breath fast
            }
        } else if (!water) {
            // on land: it backs off toward the water, dragging the prey with it
            if (this.holdTicks % 20 == 0) {
                Vec3 to = this.nearestWater(12);
                if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_WALK * 0.8D);
                else this.getNavigation().stop();
            }
        }
        // the death roll
        if (this.rollTicks > 0) {
            this.rollTicks--;
            if (this.rollTicks % 10 == 5) {
                this.hurtOne(prey, ROLL_BITE, 0.0F);
                if (prey.isAlive()) prey.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0), this);
                if (this.level() instanceof ServerLevel sl && (water || prey.isInWater())) {
                    sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 24, 1.6D, 0.3D, 1.6D, 0.2D);
                    sl.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.5D, this.getZ(), 12, 1.2D, 0.5D, 1.2D, 0.1D);
                }
            }
            if (this.rollTicks == 0) {
                this.setCrocFlag(F_ROLL, false);
                this.rollCooldown = 35 + this.random.nextInt(30);
            }
        } else if (IndominusConfig.dsuchDeathRoll() && --this.rollCooldown <= 0 && !this.isBaby()) {
            ModLog.info("{} DEATH ROLL with {} in its jaws", ModLog.who(this), ModLog.who(prey));
            this.rollTicks = ROLL_TICKS;
            this.setCrocFlag(F_ROLL, true);
            this.playSound(ModSounds.DSUCH_DEATH_ROLL.get(), 2.0F, this.getVoicePitch());
        }
        if (--this.holdTicks % 25 == 0 && this.holdTicks > 0 && this.rollTicks == 0) this.hurtOne(prey, 0.15F, 0.0F);   // the crushing grip
        if (this.holdTicks <= 0) {
            ModLog.info("{} lets go of {} at last", ModLog.who(this), ModLog.who(prey));
            this.release(true);
        }
    }

    @Nullable
    private Vec3 nearestWater(int r) {
        BlockPos from = this.blockPosition();
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(from.offset(-r, -3, -r), from.offset(r, 2, r))) {
            if (this.level().getFluidState(q).is(FluidTags.WATER) && this.level().getFluidState(q.below()).is(FluidTags.WATER)) {
                double d = q.distSqr(from);
                if (d < bestD) {
                    bestD = d;
                    best = Vec3.atBottomCenterOf(q);
                }
            }
        }
        return best;
    }

    /** Lets go: dropped (it was hurt badly enough / the prey died) or flung aside with a twist of the head. */
    private void release(boolean fling) {
        LivingEntity prey = this.heldPrey;
        this.heldPrey = null;
        this.setHoldingPrey(false);
        this.rollTicks = 0;
        this.setCrocFlag(F_ROLL, false);
        if (prey == null) return;
        if (fling && prey.isAlive()) {
            float yaw = (this.yBodyRot + (this.random.nextBoolean() ? 70.0F : -70.0F)) * Mth.DEG_TO_RAD;
            prey.setDeltaMovement(-Mth.sin(yaw) * 0.9D, 0.4D, Mth.cos(yaw) * 0.9D);
            prey.hurtMarked = true;
        } else if (prey.isAlive()) {
            ModLog.info("{} drops {}", ModLog.who(this), ModLog.who(prey));
        }
    }

    // =========================================================================== the shell crusher

    /** Its jaws crack a raised shield aside: down for 5 s, and it takes the damage. */
    private void crackShield(LivingEntity target) {
        if (!IndominusConfig.dsuchShellCrusher() || this.isBaby() || !(target instanceof Player p) || !p.isBlocking() || p.isCreative()) return;
        ItemStack shield = p.getUseItem();
        if (!shield.isEmpty() && shield.isDamageableItem()) shield.hurtAndBreak(16, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
        p.getCooldowns().addCooldown(Items.SHIELD, 100);
        p.stopUsingItem();
        this.level().broadcastEntityEvent(p, (byte) 30);
        ModLog.info("{} CRACKS the shield of {} aside with its jaws", ModLog.who(this), ModLog.who(p));
    }

    /**
     * After a bite landed: armour counts for less (part of the bite goes on through it), the armour is worn down; a
     * turtle's shell or an armoured dinosaur's osteoderms are cracked by the blunt rear teeth (a much harder bite).
     */
    private void crush(LivingEntity target, float mul) {
        if (!IndominusConfig.dsuchShellCrusher() || this.isBaby() || !target.isAlive()) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        float bite = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * mul;
        boolean shell = target instanceof Turtle || target instanceof IndominusRex r && r.getArmorValue() >= 8;
        if (shell) {
            target.invulnerableTime = 0;
            target.hurt(this.damageSources().indirectMagic(this, this), bite * (SHELL_BITE - 1.0F) * 0.5F);
            ModLog.info("{} CRUNCHES through the shell / armour of {}", ModLog.who(this), ModLog.who(target));
            if (target instanceof Turtle && !target.isAlive() && this.level() instanceof ServerLevel && this.random.nextBoolean()) {
                target.spawnAtLocation(new ItemStack(Items.TURTLE_SCUTE));
            }
            return;
        }
        int armour = target.getArmorValue();
        if (armour <= 0) return;
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float kept = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(target, bite, this.damageSources().mobAttack(this), armour, toughness);
        float through = (bite - kept) * ARMOUR_PIERCE;
        if (through > 0.25F) {
            target.invulnerableTime = 0;
            target.hurt(this.damageSources().indirectMagic(this, this), through);
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = target.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.isDamageableItem() && this.random.nextBoolean()) stack.hurtAndBreak(2 + this.random.nextInt(4), target, slot);
        }
        if (target.isAlive() && this.random.nextInt(3) == 0 && target.getEffect(ModEffects.LACERATION.delegate()) == null) {
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100, 0), this);
        }
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide()) return result;
        if (this.isLurking()) this.endLurk(false);
        if (this.isBasking()) this.setCrocFlag(F_BASK, false);
        if (amount >= 3.0F) this.fishing().drop();
        this.fishing().abandon();
        if (this.carried != null && amount >= 2.0F) this.dropHatchling();
        // it holds on like a vice: what it holds has to hurt it a lot (or something has to land a huge blow) to get free
        if (this.heldPrey != null) {
            if (source.getEntity() == this.heldPrey) this.escapeDamage += amount;
            if (this.escapeDamage >= 16.0F || amount >= 25.0F) {
                ModLog.info("{} is forced to let go of {}", ModLog.who(this), ModLog.who(this.heldPrey));
                this.release(false);
            }
        }
        // a hatchling's cries bring the adults of its family
        if (this.isBaby() && this.isAlive() && source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof Deinosuchus)
                && IndominusConfig.dsuchNestGuard()) {
            this.playSound(ModSounds.DSUCH_HATCHLING.get(), 1.4F, this.getVoicePitch());
            for (Deinosuchus adult : this.level().getEntitiesOfClass(Deinosuchus.class, this.getBoundingBox().inflate(32.0D),
                    d -> d.isAlive() && !d.isBaby() && d.isClanmate(this) && d.getTarget() == null)) {
                if (attacker instanceof Player p && (p.isCreative() || p.isSpectator())) break;
                ModLog.info("{} answers the distress call of {} - it comes for {}", ModLog.who(adult), ModLog.who(this), ModLog.who(attacker));
                adult.revealTo(attacker);
                adult.setTarget(attacker);
            }
        }
        return result;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        this.fishing().abandon();
        if (this.isBasking()) this.setCrocFlag(F_BASK, false);
        if (this.isLurking() && target != null && !this.ambushBite) this.endLurk(false);
    }

    // =========================================================================== basking: jaws agape in the sun

    /** In direct sunshine: day, open sky above, no rain. */
    private boolean inSun() {
        BlockPos up = BlockPos.containing(this.getX(), this.getBoundingBox().maxY + 0.5D, this.getZ());
        return this.level().isDay() && this.level().canSeeSky(up) && !this.level().isRainingAt(up);
    }

    boolean wantsToBask() {
        if (!IndominusConfig.dsuchBasking() || this.baskCooldown > 0 || this.getTarget() != null || this.wantsFood() || this.isLurking()
                || this.heldPrey != null || this.carried != null || this.isFleeing() || this.isRetreating() || this.isInLove()
                || this.getBehaviourState() != IndominusState.IDLE || !this.level().isDay() || this.level().isRaining()
                || this.level().getDayTime() % 24000L > 10000L) {
            return false;
        }
        this.baskCooldown = 400;
        return true;
    }

    /** A sunny spot on dry ground beside the water (a bank). */
    @Nullable
    Vec3 findBaskSpot() {
        BlockPos home = this.blockPosition();
        for (int i = 0; i < 32; i++) {
            BlockPos p = home.offset(this.random.nextInt(25) - 12, this.random.nextInt(5) - 2, this.random.nextInt(25) - 12);
            if (!this.level().getFluidState(p).isEmpty() || !this.level().getBlockState(p.below()).isFaceSturdy(this.level(), p.below(), Direction.UP)
                    || !this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty() || !this.level().canSeeSky(p.above(2))) {
                continue;
            }
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, -2, -3), p.offset(3, 0, 3))) {
                if (this.level().getFluidState(q).is(FluidTags.WATER)) return Vec3.atBottomCenterOf(p);
            }
        }
        return null;
    }

    void setBasking(boolean basking) {
        this.setCrocFlag(F_BASK, basking);
    }

    // =========================================================================== the bellow and the water dance

    private void tickBellow() {
        if (this.bellowTicks > 0) {
            this.bellowTicks--;
            this.getNavigation().stop();
            this.claimState();
            if (this.level() instanceof ServerLevel sl && this.isInWater() && this.bellowTicks % 3 == 0 && this.bellowTicks > 12) {
                // the infrasound: the water over its back "dances" - a spray of droplets standing up off the surface
                float s = this.sizeScale() / DSUCH_MODEL_SCALE;
                double surface = SwimController.surfaceY(this.level(), this.position(), this.getBbHeight() + 2.0D);
                float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
                for (int k = -2; k <= 2; k++) {
                    double f = k * 0.9D * s;
                    double x = this.getX() - Mth.sin(yaw) * f, z = this.getZ() + Mth.cos(yaw) * f;
                    sl.sendParticles(ParticleTypes.SPLASH, x, (Double.isNaN(surface) ? this.getY() + 1.2D : surface) + 0.1D, z, 6, 0.5D * s, 0.05D, 0.5D * s, 0.0D);
                    if (this.random.nextInt(3) == 0) {
                        sl.sendParticles(ParticleTypes.FALLING_WATER, x, (Double.isNaN(surface) ? this.getY() + 1.2D : surface) + 0.6D, z, 3, 0.4D * s, 0.3D, 0.4D * s, 0.0D);
                    }
                }
            }
            if (this.bellowTicks == 6) {                     // the jaw slap on the water to finish
                this.playSound(ModSounds.DSUCH_HEADSLAP.get(), 2.2F, this.getVoicePitch());
                if (this.level() instanceof ServerLevel sl) {
                    Vec3 h = this.headCenter();
                    sl.sendParticles(ParticleTypes.SPLASH, h.x, h.y, h.z, 30, 0.8D, 0.2D, 0.8D, 0.25D);
                }
            }
            if (this.bellowTicks == 0) this.setCrocFlag(F_BELLOW, false);
            return;
        }
        if (--this.bellowCooldown > 0) return;
        this.bellowCooldown = 100;
        if (!IndominusConfig.dsuchBellow() || this.isBaby() || this.getTarget() != null || this.heldPrey != null || this.isLurking()
                || this.isSleeping() || !this.isInWater() || this.carried != null || this.isActionLocked()) {
            return;
        }
        long time = this.level().getDayTime() % 24000L;
        boolean morning = time > 23000L || time < 2500L;
        boolean rival = this.level().getEntitiesOfClass(Deinosuchus.class, this.getBoundingBox().inflate(40.0D),
                d -> d != this && d.isAlive() && !d.isBaby() && !d.isClanmate(this)).size() > 0;
        if (!morning && !rival && this.random.nextInt(8) != 0) return;
        this.bellow(true);
    }

    /** Arches its back in the water, head and tail up, and bellows; others of its kind may answer. */
    public void bellow(boolean chorus) {
        ModLog.info("{} BELLOWS - the water dances on its back", ModLog.who(this));
        this.bellowTicks = 80;
        this.bellowCooldown = 2400 + this.random.nextInt(2400);
        this.setCrocFlag(F_BELLOW, true);
        this.playSound(ModSounds.DSUCH_BELLOW.get(), 4.0F, this.getVoicePitch());
        if (!chorus) return;
        for (Deinosuchus other : this.level().getEntitiesOfClass(Deinosuchus.class, this.getBoundingBox().inflate(64.0D),
                d -> d != this && d.isAlive() && !d.isBaby() && d.bellowTicks == 0 && d.isInWater() && d.getTarget() == null)) {
            other.bellowCooldown = Math.min(other.bellowCooldown, 40 + this.random.nextInt(80));
        }
    }

    // =========================================================================== the nest mound, the hatchlings

    /** Lays near the water (a mound on the bank), if there is any. */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        for (int i = 0; i < 40; i++) {
            BlockPos p = origin.offset(this.random.nextInt(13) - 6, this.random.nextInt(5) - 2, this.random.nextInt(13) - 6);
            if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-5, -2, -5), p.offset(5, 0, 5))) {
                if (level.getFluidState(q).is(FluidTags.WATER)) return p;
            }
        }
        return super.findNestSpot(level);
    }

    private boolean nearNest(Entity e, double r) {
        BlockPos nest = this.getNestPos();
        return nest != null && e.distanceToSqr(Vec3.atCenterOf(nest)) < r * r;
    }

    /** Every second: heap the mound round fresh eggs; the female guards the nest - hisses at intruders, then attacks. */
    private void tickNest() {
        if (--this.nestCheck > 0) return;
        this.nestCheck = 20;
        BlockPos nest = this.getNestPos();
        if (nest == null || this.isBaby() || !IndominusConfig.dsuchNestGuard()) return;
        if (!(this.level().getBlockState(nest).getBlock() instanceof com.prehistoricreborn.block.IndominusEggBlock)) return;
        if (!nest.equals(this.moundAt) && this.isFemale()) this.heapMound(nest);
        if (!this.isFemale() || this.getTarget() != null || this.heldPrey != null) return;
        // stay near it
        if (this.distanceToSqr(Vec3.atCenterOf(nest)) > 14.0D * 14.0D && this.getBehaviourState() == IndominusState.IDLE
                && !this.isLurking() && this.getNavigation().isDone()) {
            this.getNavigation().moveTo(nest.getX() + 0.5D, nest.getY(), nest.getZ() + 0.5D, SPEED_WALK);
            return;
        }
        LivingEntity intruder = this.level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(nest).inflate(7.0D, 3.0D, 7.0D),
                        e -> e != this && e.isAlive() && !(e instanceof Deinosuchus d && d.isClanmate(this))
                                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && !(e instanceof WaterAnimal)
                                && (e instanceof Player || e instanceof net.minecraft.world.entity.npc.AbstractVillager || e instanceof IndominusRex
                                || e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof Animal && e.getBbWidth() > 0.6F))
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(Vec3.atCenterOf(nest)))).orElse(null);
        if (intruder == null || !this.canAttack(intruder)) return;
        ModLog.info("{} GUARDS its nest: hisses at {}", ModLog.who(this), ModLog.who(intruder));
        this.getLookControl().setLookAt(intruder, 30.0F, 30.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
        this.revealTo(intruder);
        if (this.isLurking()) this.endLurk(false);
        if (this.isBasking()) this.setCrocFlag(F_BASK, false);
        this.setTarget(intruder);
    }

    /** The mound: rotting vegetation heaped round the eggs - moss on the free ground beside them (nothing is replaced). */
    private void heapMound(BlockPos nest) {
        this.moundAt = nest;
        if (!IndominusConfig.dsuchNestMound() || !this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return;
        int placed = 0;
        for (BlockPos q : BlockPos.betweenClosed(nest.offset(-1, 0, -1), nest.offset(1, 0, 1))) {
            if (q.equals(nest) || !this.level().isEmptyBlock(q)) continue;
            BlockPos below = q.below();
            if (!this.level().getBlockState(below).isFaceSturdy(this.level(), below, Direction.UP)) continue;
            this.level().setBlock(q.immutable(), this.random.nextInt(4) == 0 ? Blocks.FERN.defaultBlockState() : Blocks.MOSS_CARPET.defaultBlockState(), 3);
            placed++;
        }
        ModLog.info("{} heaps a NEST MOUND round its eggs at {} ({} blocks of vegetation)", ModLog.who(this), nest.toShortString(), placed);
    }

    /** Carry goal: a female with a hatchling of her family on land near water - she takes it down to the water in her jaws. */
    @Nullable
    Deinosuchus findHatchlingToCarry() {
        if (!IndominusConfig.dsuchNestGuard() || this.isBaby() || !this.isFemale() || this.carryCooldown > 0 || this.getTarget() != null
                || this.heldPrey != null || this.isLurking() || this.isSleeping() || this.getBehaviourState() != IndominusState.IDLE) {
            return null;
        }
        this.carryCooldown = 200;
        Deinosuchus baby = this.level().getEntitiesOfClass(Deinosuchus.class, this.getBoundingBox().inflate(16.0D),
                        d -> d.isAlive() && d.isBaby() && d.isClanmate(this) && !d.isInWater() && !d.isPassenger() && d.onGround()
                                && d.carriedBy() == null).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (baby == null) return null;
        Vec3 water = baby.nearestWaterFor(10);
        if (water == null) return null;
        this.carryTo = BlockPos.containing(water);
        return baby;
    }

    @Nullable
    private Vec3 nearestWaterFor(int r) {
        return this.nearestWater(r);
    }

    @Nullable
    private Deinosuchus carrier;

    @Nullable
    Deinosuchus carriedBy() {
        return this.carrier != null && this.carrier.isAlive() && this.carrier.carried == this ? this.carrier : null;
    }

    void pickUp(Deinosuchus baby) {
        this.carried = baby;
        baby.carrier = this;
        this.carryTicks = 0;
        this.setCrocFlag(F_CARRY, true);
        this.playSound(ModSounds.DSUCH_HATCHLING.get(), 1.0F, 1.6F);
        ModLog.info("{} picks up {} gently in its jaws", ModLog.who(this), ModLog.who(baby));
    }

    /** Carry goal, each tick (carrying): the hatchling in the front of the jaws; down to the water, then let go. */
    boolean tickCarry() {
        Deinosuchus baby = this.carried;
        if (baby == null || !baby.isAlive() || !baby.isBaby() || this.carryTo == null || ++this.carryTicks > 600) {
            this.dropHatchling();
            return false;
        }
        float s = this.sizeScale() / DSUCH_MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        // (the carry pose, measured on the model: the lower jaw's top ~0.82 blocks up between 4.4 and 5.1 blocks ahead,
        // the upper jaw ~0.2 above it - the ~0.75-block hatchling lies lengthwise between them, its snout at the jaw tip)
        Vec3 tip = this.position().add(-Mth.sin(yaw) * 4.75D * s, 0.82D * s, Mth.cos(yaw) * 4.75D * s);
        baby.setDeltaMovement(Vec3.ZERO);
        baby.fallDistance = 0.0F;
        baby.moveTo(tip.x, tip.y, tip.z, this.yBodyRot, 0.0F);
        baby.yBodyRot = this.yBodyRot;
        baby.yHeadRot = this.yBodyRot;
        baby.getNavigation().stop();
        if (this.isInWater() && this.carryTicks > 20) {
            ModLog.info("{} lets {} go in the water", ModLog.who(this), ModLog.who(baby));
            this.dropHatchling();
            return false;
        }
        if (this.carryTicks % 10 == 1 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(this.carryTo.getX() + 0.5D, this.carryTo.getY(), this.carryTo.getZ() + 0.5D, SPEED_WALK);
        }
        return true;
    }

    void dropHatchling() {
        if (this.carried != null) this.carried.carrier = null;
        this.carried = null;
        this.carryTo = null;
        this.carryCooldown = 1200 + this.random.nextInt(1200);
        this.setCrocFlag(F_CARRY, false);
    }

    /** Hatchlings chirp now and then (calling the mother); she answers with a soft grunt. */
    private void tickHatchling() {
        if (!this.isBaby() || --this.babyCheck > 0) return;
        this.babyCheck = 400 + this.random.nextInt(400);
        if (this.isSilent() || this.random.nextInt(2) != 0 || com.prehistoricreborn.entity.sound.VoiceGate.herdHushed(this)) return;
        this.playSound(ModSounds.DSUCH_HATCHLING.get(), 0.8F, this.getVoicePitch());
        Deinosuchus mother = this.level().getEntitiesOfClass(Deinosuchus.class, this.getBoundingBox().inflate(24.0D),
                d -> d.isAlive() && !d.isBaby() && d.isFemale() && d.isClanmate(this)).stream().findFirst().orElse(null);
        if (mother != null && mother.getTarget() == null && !mother.isActionLocked()) mother.playAction(IndominusAction.RUMBLE);
    }

    // =========================================================================== ticking

    /** A hatchling held in its mother's jaws does not walk, fall or get pushed: she places it each tick (tickCarry). */
    @Override
    public void travel(Vec3 input) {
        if (!this.level().isClientSide() && this.carriedBy() != null) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        super.travel(input);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.lurkAnimO = this.lurkAnim;
            this.baskAnimO = this.baskAnim;
            this.bellowAnimO = this.bellowAnim;
            this.carryAnimO = this.carryAnim;
            this.crawlAnimO = this.crawlAnim;
            this.rollAnimO = this.rollAnim;
            this.rollAngleO = this.rollAngle;
            this.lurkAnim = Mth.approach(this.lurkAnim, this.isLurking() ? 1.0F : 0.0F, 0.05F);
            this.baskAnim = Mth.approach(this.baskAnim, this.isBasking() ? 1.0F : 0.0F, 0.04F);
            this.bellowAnim = Mth.approach(this.bellowAnim, this.isBellowing() ? 1.0F : 0.0F, 0.08F);
            this.carryAnim = Mth.approach(this.carryAnim, this.isCarryingHatchling() ? 1.0F : 0.0F, 0.1F);
            this.crawlAnim = Mth.approach(this.crawlAnim, this.isCrawling() ? 1.0F : 0.0F, 0.06F);
            this.rollAnim = Mth.approach(this.rollAnim, this.isDeathRolling() ? 1.0F : 0.0F, 0.2F);
            // the death roll: a full turn every ~0.6 s while it rolls; otherwise it settles the right way up again
            if (this.rollAnim > 0.0F) {
                this.rollAngle += 0.55F * this.rollAnim;
            } else {
                float rest = Math.round(this.rollAngle / Mth.TWO_PI) * Mth.TWO_PI;
                this.rollAngle = Mth.approach(this.rollAngle, rest, 0.4F);
            }
            if (Math.abs(this.rollAngle) > 1000.0F) {
                this.rollAngle %= Mth.TWO_PI;
                this.rollAngleO = this.rollAngle;
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.grabCooldown > 0) this.grabCooldown--;
        if (this.baskCooldown > 0) this.baskCooldown--;
        if (this.carryCooldown > 0) this.carryCooldown--;
        if (this.getTarget() == null) this.ambushBite = false;
        if (this.isCharging() && (this.onGround() || this.isInWater()) && this.getTarget() == null) this.setCharging(false);
        this.fishing().tick();
        this.tickHold();
        this.tickBellow();
        this.tickNest();
        this.tickHatchling();
        // the belly slide: crawling where land meets water (out of the lurk)
        if (!this.isLurking() && this.lurkSpot == null && this.isCrawling()) this.setCrocFlag(F_CRAWL, false);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.heldPrey != null) this.release(false);
        if (this.carried != null) this.dropHatchling();
        super.remove(reason);
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.dsuchAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.dsuchAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.dsuchNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dsuchMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dsuchAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dsuchArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Deinosuchus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Deinosuchus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int hide = mate instanceof Deinosuchus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DEINOSUCHUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, hide);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Deinosuchus baby = ModEntities.DEINOSUCHUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Deinosuchus d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkDeinosuchusSpawnRules(EntityType<Deinosuchus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DsuchLurkCooldown", this.lurkCooldown);
        tag.putInt("DsuchBellowCooldown", this.bellowCooldown);
        if (this.moundAt != null) tag.putLong("DsuchMound", this.moundAt.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("DsuchLurkCooldown");
        if (tag.contains("DsuchBellowCooldown")) this.bellowCooldown = tag.getInt("DsuchBellowCooldown");
        this.moundAt = tag.contains("DsuchMound") ? BlockPos.of(tag.getLong("DsuchMound")) : null;
    }

    // =========================================================================== sounds (the Deinosuchus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case BITE, ROAR, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY -> ModSounds.DSUCH_HATCHLING.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.DSUCH_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.DSUCH_ATTACK.get();
            case HISS, STARTLE, FRILL_DISPLAY -> ModSounds.DSUCH_HISS.get();
            case SNARL -> ModSounds.DSUCH_THREAT.get();
            case CHIRP, NUZZLE, EGG_NUDGE, RUMBLE, YAWN -> ModSounds.DSUCH_AMBIENT.get();
            case STOMP, STAGGER -> ModSounds.DSUCH_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL, STARTLE -> 1.6F;
            case RUMBLE, YAWN, NUZZLE, EGG_NUDGE, CHIRP -> 0.8F;
            default -> super.volumeFor(action) * 0.8F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking()) return null;                         // silent while it lies in wait
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.DSUCH_HATCHLING.get();
        return ModSounds.DSUCH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.DSUCH_HATCHLING.get() : ModSounds.DSUCH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DSUCH_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.06F + (this.isBaby() ? 1.3F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return ModSounds.DSUCH_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.5F;
    }

    // =========================================================================== goals

    /** The ambush from the water: swim to a spot off a bank, lie in wait with only the eyes out, then the lunge. */
    static final class LurkGoal extends Goal {
        private final Deinosuchus croc;
        private int check;

        LurkGoal(Deinosuchus croc) {
            this.croc = croc;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 40;
            return this.croc.isAlive() && this.croc.wantsToLurk();
        }

        @Override
        public boolean canContinueToUse() {
            return this.croc.isAlive() && this.croc.lurkSpot != null && this.croc.getTarget() == null && !this.croc.isRetreating()
                    && this.croc.heldPrey == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.croc.tickLurk();
        }

        @Override
        public void stop() {
            if (this.croc.lurkSpot != null) this.croc.endLurk(false);
        }
    }

    /** Basking: fed, on a sunny day, it hauls out on a bank by the water and lies with its jaws agape. */
    static final class BaskGoal extends Goal {
        private final Deinosuchus croc;
        @Nullable
        private Vec3 spot;
        private int ticks;
        private int check;

        BaskGoal(Deinosuchus croc) {
            this.croc = croc;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 60;
            if (!this.croc.wantsToBask()) return false;
            this.spot = this.croc.findBaskSpot();
            return this.spot != null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            ModLog.debug("{} goes to bask on the bank", ModLog.who(this.croc));
        }

        @Override
        public boolean canContinueToUse() {
            Deinosuchus c = this.croc;
            return c.getTarget() == null && !c.isFleeing() && !c.isRetreating() && c.level().isDay() && !c.level().isRaining()
                    && !c.wantsFood() && this.ticks < 4800 && c.heldPrey == null
                    && (c.getBehaviourState() == IndominusState.IDLE || c.getBehaviourState() == IndominusState.REST);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Deinosuchus c = this.croc;
            this.ticks++;
            if (this.spot != null && !c.isBasking() && c.position().distanceToSqr(this.spot) > 1.5D) {
                if (this.ticks > 500) {
                    this.ticks = 4800;
                    return;
                }
                if (this.ticks % 20 == 1 || c.getNavigation().isDone()) c.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, SPEED_WALK);
                return;
            }
            c.getNavigation().stop();
            if (!c.isBasking()) {
                ModLog.info("{} BASKS on the bank, jaws agape", ModLog.who(c));
                c.setBasking(true);
                c.setBehaviourState(IndominusState.REST);
            }
            c.claimState();
            if (this.ticks % 100 == 0 && c.inSun() && c.getHealth() < c.getMaxHealth()) c.heal(1.0F);     // the sun's warmth
        }

        @Override
        public void stop() {
            Deinosuchus c = this.croc;
            if (c.isBasking()) {
                c.setBasking(false);
                if (c.getBehaviourState() == IndominusState.REST) {
                    c.setBehaviourState(IndominusState.IDLE);
                    c.playAction(IndominusAction.GET_UP);
                }
            }
            this.spot = null;
            this.check = 400;
        }
    }

    /** The mother carries a hatchling of her family down to the water in her jaws. */
    static final class HatchlingCarryGoal extends Goal {
        private final Deinosuchus croc;
        @Nullable
        private Deinosuchus baby;
        private int check;
        private int ticks;

        HatchlingCarryGoal(Deinosuchus croc) {
            this.croc = croc;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 100;
            this.baby = this.croc.findHatchlingToCarry();
            return this.baby != null;
        }

        @Override
        public void start() {
            this.ticks = 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.baby != null && this.baby.isAlive() && this.croc.getTarget() == null && this.ticks < 900
                    && (this.croc.carried != null || this.croc.carryTo != null);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Deinosuchus c = this.croc;
            this.ticks++;
            if (this.baby == null) return;
            if (c.carried == null) {
                if (this.baby.carriedBy() != null || this.baby.isInWater()) {
                    this.baby = null;
                    c.dropHatchling();
                    return;
                }
                c.getLookControl().setLookAt(this.baby, 30.0F, 30.0F);
                if (c.distanceTo(this.baby) < 4.5F * c.sizeScale() / DSUCH_MODEL_SCALE + 1.0F) {
                    c.getNavigation().stop();
                    c.pickUp(this.baby);
                } else if (this.ticks % 15 == 1 || c.getNavigation().isDone()) {
                    c.getNavigation().moveTo(this.baby, SPEED_WALK);
                }
                return;
            }
            if (!c.tickCarry()) this.baby = null;
        }

        @Override
        public void stop() {
            if (this.croc.carried != null) this.croc.dropHatchling();
            this.croc.carryTo = null;
            this.baby = null;
        }
    }
}
