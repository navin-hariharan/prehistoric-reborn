package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.MoganopterusFlightGoal;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.entity.mount.FlyingMount;
import com.prehistoricreborn.entity.mount.FlyingMount.FlightProfile;
import com.prehistoricreborn.entity.ecology.FoodChain;
import com.prehistoricreborn.entity.ecology.FoodChainRules;
import com.prehistoricreborn.registry.ModBlocks;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Moganopterus zhuiana: the big fishing pterosaur of the Early Cretaceous lakes of the Yixian Formation (Liaoning,
 * China; Lü et al. 2012) - a skull ~95 cm long, the largest of any toothed pterosaur, on a long slender neck, and ~7
 * blocks of wingspan (the original estimate; later work suggests it was smaller). Its jaws are extremely long, thin and
 * straight, lined from the tip back to the end of the long nasoantorbital opening with ~60 long needle teeth that
 * interlock when it closes them: a fish trap. Not a dinosaur, not tameable, not a mount; it shares the mod's animal
 * base, so eggs, the lab, genes and Jade all work. Its own model on the shared pterosaur rig (the Pteranodon's recipe).
 * <ul>
 *   <li><b>A fish specialist</b>: it lives on fish, and only snaps up the smallest animals besides (frogs, tadpoles,
 *       chickens, rabbits, the young of others). It never hunts players.</li>
 *   <li><b>Wading</b> ({@link RiverFishing}, the heron's way): hungry - or now and then just peckish - it walks into the
 *       shallows, draws its neck down into an S over the water, the head pointing straight down, stands motionless
 *       over a fish... and strikes, flicking it out crosswise in the needle teeth, and swallows it.</li>
 *   <li><b>Skim-fishing</b>: it flies out low over a lake or river, drops its long lower jaw into the water and skims
 *       along, the needle teeth sweeping up the fish it meets, then climbs away.</li>
 *   <li><b>Soaring</b>: by day it rides the thermals over the warm shores like the Quetzalcoatlus, circling up with
 *       its wings held still, and glides off across its lakes; it vaults into the air off all four limbs (the quad
 *       launch) and catches the air when it falls.</li>
 *   <li><b>The colony</b>: it roosts and nests with others of its kind on high places by the water (cliffs, treetops),
 *       comes back to its colony from its fishing flights, and the colony answers one another's calls.</li>
 *   <li><b>Defending itself and its nest</b>: a stranger that comes close to its eggs or young first gets the gape -
 *       the needle-toothed jaws thrown wide - and then the teeth; whatever hurts it gets them too. A big predator
 *       going for it is fled, into the air.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}, small prey only): hungry, it may stoop on a frog, a chicken or a rabbit
 *       out in the open and carry it off in the tips of its jaws - never anything near its own size, never a player.</li>
 * </ul>
 * Sexes: the male's parietal crest is longer; a female's is a short low ridge.
 */
public class Moganopterus extends IndominusRex implements SnatchingFlier, com.prehistoricreborn.entity.mount.TamedFlier,
        net.minecraft.world.entity.OwnableEntity, net.minecraft.world.entity.PlayerRideableJumping {

    public static final String[] VARIANT_NAMES = {"yixian", "heron", "gannet", "ashfall"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/moganopterus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/moganopterus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: a male ~7 blocks of wingspan, ~2.3 blocks to the top of the head standing, the head ~1 block
     *  long; a female ~90 % of that. */
    public static final float MALE_SCALE = 0.37F;
    public static final float FEMALE_SCALE = 0.33F;

    private static final EntityDataAccessor<Byte> DATA_MOGA = SynchedEntityData.defineId(Moganopterus.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_FEMALE = 8, F_SKIM = 16, F_THERMAL = 32, F_GAPE = 64, F_FISHING = 128;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Moganopterus.class, EntityDataSerializers.BYTE);
    /** Tamed (FlierTaming): its owner, and the saddle / sit flags. */
    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_TAME_OWNER =
            SynchedEntityData.defineId(Moganopterus.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Moganopterus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_TAME_FLAGS = SynchedEntityData.defineId(Moganopterus.class, EntityDataSerializers.BYTE);
    private static final FlightProfile RIDDEN = new FlightProfile(0.72D, 1.1D, 1.9D, 0.1D, 0.75D, 2600.0D);
    /** The snatch: small prey only, always in the tips of the jaws (grip point measured on the model's carrying pose:
     *  MoganopterusPoser / the anim harness, carry_beak). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.3F, MALE_SCALE, true, 1.0F,
            2.0F, 2.0F, 70.0F, 18.0F, 0.7D, 8.0D, 1.0D, 0.6D, 18.0D, 0.4F, 0.7F, 0.0F, 2, 1.2D);
    /** How long one skim run lasts at most (ticks). */
    public static final int SKIM_TICKS = 120;

    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Its colony: where it hatched (or first stood, or the colony of the first of its kind it met). */
    @Nullable
    private BlockPos home;
    private float stamina = 1.0F;
    private int escapeTicks;
    @Nullable
    private LivingEntity escapeFrom;
    /** Skim-fishing: ticks until it may go again, and the catch it has made this run. */
    private int skimCooldown = 400;
    private int skimCatchIn;
    // ---- the nest / young defence
    @Nullable
    private LivingEntity intruder;
    private int intruderTicks;
    private int gapeTicks;
    // ---- the colony's calls
    private int answerIn;
    private boolean perched;
    private int perchTicks;
    // ---- client: the poses, smoothed
    public float skimAnim, skimAnimO, fishAnim, fishAnimO, gapeAnim, gapeAnimO;
    /** (no initializers: registerGoals, inside the Mob constructor, already needs these - see fishing() / snatch()) */
    private FlightSnatch snatch;
    private RiverFishing fishing;
    private float flightLoad;

    public Moganopterus(EntityType<? extends Moganopterus> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        // the needle head far out on the long neck, the neck, the stub of a tail (adult offsets in blocks at the
        // Indominus' scale; MoganopterusModel: head centre ~56 units ahead and ~89 up)
        this.placePart("head", 4.2F, 6.7F);
        this.placePart("neck", 2.0F, 5.6F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createMoganopterusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 44.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        com.prehistoricreborn.entity.mount.FlierTaming.define(builder, DATA_TAME_OWNER, DATA_TAME_FLAGS);
        builder.define(DATA_STAMINA, 1.0F);
        builder.define(DATA_MOGA, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        com.prehistoricreborn.entity.mount.FlierPetGoals.addTo(this, this.goalSelector, this.targetSelector);   // (tamed: ridden, sit, follow, defend)
        // no ambushes from cover: it fishes, it doesn't stalk
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 12.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new MoganopterusFlightGoal(this));
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
    }

    // =========================================================================== wading: RiverFishing, the heron's way

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    public RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle(this));
        return this.fishing;
    }

    /** It stands still over the fish in the shallows, neck drawn down, then snaps it out with the needle teeth. */
    private static final class FishingStyle extends RiverFishing.Style {
        private final Moganopterus m;

        FishingStyle(Moganopterus m) {
            this.m = m;
        }

        @Override
        public boolean enabled() {
            return IndominusConfig.mogaWadeFishing() && !this.m.isFlying() && this.m.getCarried() == null;
        }

        @Override
        public float adultModelScale() {
            return MALE_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.MOGA_ATTACK.get();
        }

        @Override
        public double range() {
            return 18.0D;
        }

        @Override
        public double strikeAhead() {
            return 1.0D;                                                 // the long jaws reach far out ahead of it
        }

        @Override
        public double reach() {
            return 1.1D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 40;                                                   // a heron's patience
        }

        @Override
        public double mouthAhead() {
            return 3.1D;
        }

        @Override
        public double mouthUp() {
            return 4.2D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the water in its needle teeth";
        }

        @Override
        public int holdTicks() {
            return 30;
        }
    }

    /** It holds everything in its jaws (the template's jaw-hold, never the hand-hold). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** Standing in the fishing stance over the water (synced: the model's neck-down pose). */
    public boolean isFishingStance() {
        return this.mFlag(F_FISHING);
    }

    // =========================================================================== identity & body

    @Override
    public boolean isSmallDinosaur() {
        return false;
    }

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Moganopterus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.fishing().isHolding()) return name + " (eating a fish)";
        if (this.fishing().isFishing()) return name + " (fishing in the shallows)";
        if (this.isSkimming()) return name + " (skim-fishing)";
        if (this.isGaping()) return name + " (gaping)";
        if (this.isDiving()) return name + " (diving)";
        if (this.isRidingThermal()) return name + " (riding a thermal)";
        if (this.isFlying()) return name + (this.isGliding() ? " (soaring)" : " (flying)");
        if (this.perched) return name + " (perched)";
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

    /** Its wingbeat (long wings, slow strokes). */
    @Override
    public float wingbeatRate() {
        return 0.7F;
    }

    @Override
    public float modelScale() {
        return (this.isFemale() ? FEMALE_SCALE : MALE_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The male's parietal crest is long; the female's a short low ridge. */
    @Override
    public float crestScale() {
        return this.isFemale() ? 0.5F : 1.0F;
    }

    @Override
    public boolean knuckleWalks() {
        return true;
    }

    @Override
    public boolean isFemale() {
        return this.level().isClientSide() ? this.mFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setMFlag(F_FEMALE, !male);
    }

    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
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
    protected boolean roarShakesPlayers() {
        return false;
    }

    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** It scans the water from high up (and from a perch). */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() || this.perched ? range * 1.3D : range;
    }

    @Override
    public boolean isRestTime() {
        return !this.isFlying() && super.isRestTime();
    }

    @Nullable
    public BlockPos getHome() {
        return this.home;
    }

    public void setHome(@Nullable BlockPos home) {
        this.home = home;
    }

    public boolean isPerched() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        this.perched = perched;
        this.perchTicks = 0;
    }

    public int getPerchTicks() {
        return this.perchTicks;
    }

    // =========================================================================== flags

    private boolean mFlag(int f) {
        return (this.entityData.get(DATA_MOGA) & f) != 0;
    }

    private void setMFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_MOGA);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_MOGA, n);
    }

    @Override
    public boolean isFlying() {
        return this.mFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.mFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.mFlag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setMFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) {
            this.playSound(ModSounds.TEMP_DIVE.get(), 1.4F, 0.9F + this.random.nextFloat() * 0.1F);
        }
        this.setMFlag(F_DIVING, diving);
    }

    public boolean isRidingThermal() {
        return this.mFlag(F_THERMAL);
    }

    public void setRidingThermal(boolean thermal) {
        this.setMFlag(F_THERMAL, thermal);
    }

    /** Skimming low over the water, the lower jaw in it (synced: the model's skim pose). */
    public boolean isSkimming() {
        return this.mFlag(F_SKIM);
    }

    public void setSkimming(boolean skim) {
        if (skim && !this.isSkimming()) this.playVanilla("entity.generic.splash", 0.8F, 1.3F);
        this.setMFlag(F_SKIM, skim);
    }

    /** The gape: the needle-toothed jaws thrown wide (synced: the model's threat pose). */
    public boolean isGaping() {
        return this.mFlag(F_GAPE);
    }

    private void gape(int ticks) {
        if (!this.isGaping()) this.playAction(IndominusAction.HISS);
        this.gapeTicks = Math.max(this.gapeTicks, ticks);
        this.setMFlag(F_GAPE, true);
    }

    // =========================================================================== flight

    public void startFlying() {
        this.setMFlag(F_FLYING, true);
        this.setMFlag(F_GLIDING | F_DIVING | F_THERMAL | F_SKIM | F_FISHING | F_GAPE, false);
        this.setNoGravity(true);
        this.getNavigation().stop();
        this.perched = false;
        this.fishing().abandon();
    }

    public void stopFlying() {
        this.setMFlag(F_FLYING | F_GLIDING | F_DIVING | F_THERMAL | F_SKIM, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
    }

    @Override
    /** Server: the exact stamina; clients get a synced copy in steps of 1 % (a rider's client flies on it). */
    public float getFlightStamina() {
        return this.level().isClientSide() ? this.entityData.get(DATA_STAMINA) : this.stamina;
    }

    public void setFlightStamina(float stamina) {
        this.stamina = Mth.clamp(stamina, 0.0F, 1.0F);
        float synced = this.entityData.get(DATA_STAMINA);
        if (Math.abs(this.stamina - synced) >= 0.01F || this.stamina != synced && (this.stamina == 0.0F || this.stamina == 1.0F)) {
            this.entityData.set(DATA_STAMINA, this.stamina);
        }
    }

    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.2F, (this.isFemale() ? 0.95F : 0.88F) + this.random.nextFloat() * 0.1F);
    }

    /** The quad launch: a crouch on all fours, a spring off the arms, a downstroke - and it is up (from the water too). */
    @Override
    public void takeOff() {
        if (this.isFlying()) return;
        ModLog.debug("{} QUAD LAUNCH", ModLog.who(this));
        this.playAction(IndominusAction.POUNCE);
        this.startFlying();
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        Vec3 v = this.getDeltaMovement();
        double up = this.isBaby() ? 0.45D : this.isInWater() ? 0.95D : 1.0D;
        this.setDeltaMovement(v.x + look.x * 0.3D, up, v.z + look.z * 0.3D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.flyTarget = this.position().add(look.scale(6.0D)).add(0.0D, 8.0D, 0.0D);
        this.playFlapSound();
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(this.isInWater() ? ParticleTypes.SPLASH : ParticleTypes.POOF, this.getX(), this.getY() + 0.2D, this.getZ(),
                    16, 0.9D, 0.1D, 0.9D, 0.04D);
        }
    }

    public void catchAir() {
        this.startFlying();
        this.setGliding(true);
        this.resetFallDistance();
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = new Vec3(v.x, 0.0D, v.z);
        Vec3 ahead = flat.lengthSqr() > 1.0E-3D ? flat.normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.25D, Math.max(v.y, -0.25D), v.z + ahead.z * 0.25D);
        this.flyTarget = this.position().add(ahead.scale(10.0D)).add(0.0D, this.isBaby() ? -4.0D : 2.0D, 0.0D);
        this.flySpeed = 0.55D;
        this.caughtAir = true;
        this.playFlapSound();
    }

    public boolean consumeCaughtAir() {
        boolean c = this.caughtAir;
        this.caughtAir = false;
        return c;
    }

    @Override
    public void land() {
        if (!this.isFlying()) return;
        ModLog.debug("{} LANDS", ModLog.who(this));
        this.stopFlying();
    }

    @Override
    public void setFlyTarget(Vec3 target, double speed) {
        this.flyTarget = target;
        this.flySpeed = speed;
    }

    @Override
    public int groundBelow(double x, double z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    /** Whether the top of the column at (x, z) is water (a lake, a river, the sea). */
    public boolean waterAt(double x, double z) {
        BlockPos top = BlockPos.containing(x, this.groundBelow(x, z) - 1, z);
        return this.level().getFluidState(top).is(FluidTags.WATER);
    }

    /** Daylight, no rain: thermals rise off the warm shores (it soars over its lakes on them). */
    public boolean thermalsHere() {
        return this.level().isDay() && !this.level().isRaining();
    }

    public double thermalLift() {
        float temp = this.level().getBiome(this.blockPosition()).value().getBaseTemperature();
        return 0.08D + 0.04D * Mth.clamp((temp - 0.5F) / 1.5F, 0.0F, 1.0F);
    }

    /** Its own flight: steers toward the fly target, glides whenever it can; skimming, it holds just over the water. */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.3D * load);
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.15D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.45D * load), want.z);
        if (!this.isDiving() && !this.isSkimming()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 2.5D && target.y > ground + 1.5D) want = want.add(0.0D, 0.25D, 0.0D);
        }
        boolean thermal = this.isRidingThermal();
        if (this.stamina < 0.05F && want.y > 0.0D && !thermal) want = new Vec3(want.x, -0.05D, want.z);
        want = com.prehistoricreborn.entity.flight.AirborneHabits.meander(this, want, dist, this.isDiving());   // (a slow weave: no ruler-straight flight)
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.22D : this.isSkimming() ? 0.14D : 0.09D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 9.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        boolean glide = !this.isDiving() && load < 0.05F && (thermal || this.isSkimming() || v.y < 0.05D && want.y < 0.1D && v.length() > 0.3D)
                && (thermal || this.isSkimming() || !com.prehistoricreborn.entity.flight.AirborneHabits.flapBout(this));                             // (now and then a few strong beats, then on it glides)
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 18 - Math.round(5.0F * load);
        }
        this.setFlightStamina(this.stamina + (thermal ? 0.0007F : glide ? -0.0001F : -0.0009F * (1.0F + load)));
        this.resetFallDistance();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.taming().travel()) return;                               // its rider flies it
        if (this.getControllingPassenger() != null && !this.isFlying()) {
            super.travel(input);                                          // ...or walks it
            return;
        }
        if (this.isFlying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.97D));
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    // =========================================================================== skim-fishing

    /** Hungry (or peckish now and then), rested, its jaws free: it goes out skim-fishing. */
    public boolean wantsToSkim() {
        if (!IndominusConfig.mogaSkimFishing() || this.isBaby() || this.skimCooldown > 0 || this.getCarried() != null
                || this.fishing().isFishing() || this.getTarget() != null) return false;
        if (this.wantsFood() || this.needsHealing()) return true;
        if (this.random.nextInt(4) != 0) {                                     // fed: only now and then, for the sport of it
            this.skimCooldown = 600;
            return false;
        }
        return true;
    }

    public void skimDone(boolean caught) {
        this.setSkimming(false);
        this.skimCooldown = caught ? 600 + this.random.nextInt(600) : 200 + this.random.nextInt(200);
    }

    /**
     * Every tick of a skim run, the jaw in the water: a fish in reach of the jaw tip is caught (and swallowed on the
     * wing); otherwise now and then one it saw from above. Returns whether it caught one.
     */
    public boolean skimTick() {
        if (this.level().isClientSide()) return false;
        if (this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl) {
            Vec3 tip = this.jawTip();
            sl.sendParticles(ParticleTypes.SPLASH, tip.x, tip.y, tip.z, 4, 0.1D, 0.02D, 0.1D, 0.05D);
            sl.sendParticles(ParticleTypes.BUBBLE, tip.x, tip.y - 0.1D, tip.z, 2, 0.05D, 0.02D, 0.05D, 0.0D);
        }
        Vec3 tip = this.jawTip();
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class, new AABB(tip, tip).inflate(1.6D, 1.4D, 1.6D),
                f -> f.isAlive() && !(f instanceof net.minecraft.world.entity.animal.Pufferfish));
        if (!fish.isEmpty()) {
            AbstractFish f = fish.get(0);
            f.discard();
            this.ateFish("snaps up " + ModLog.who(f));
            return true;
        }
        if (--this.skimCatchIn <= 0) {
            this.skimCatchIn = 30 + this.random.nextInt(40);
            if (this.random.nextInt(5) < 2) {
                this.ateFish("sweeps up a fish from the surface");
                return true;
            }
        }
        return false;
    }

    public void resetSkimCatch() {
        this.skimCatchIn = 20 + this.random.nextInt(40);
    }

    private void ateFish(String how) {
        ModLog.info("{} {} - skim-fishing", ModLog.who(this), how);
        this.playSound(ModSounds.MOGA_ATTACK.get(), 1.2F, this.getVoicePitch());
        this.playVanilla("entity.generic.eat", 0.9F, 0.8F);
        if (this.level() instanceof ServerLevel sl) {
            Vec3 tip = this.jawTip();
            sl.sendParticles(ParticleTypes.SPLASH, tip.x, tip.y + 0.2D, tip.z, 20, 0.3D, 0.2D, 0.3D, 0.15D);
        }
        this.onAte();
        this.heal(2.0F);
    }

    /** Where the tip of its lower jaw is in the skim pose (MoganopterusPoser: ~75 px ahead, ~11 up at full size). */
    public Vec3 jawTip() {
        float s = this.sizeScale() / 16.0F;
        float r = this.yBodyRot * Mth.DEG_TO_RAD;
        double fwd = 75.0D * s;
        return this.position().add(-Mth.sin(r) * fwd, 11.0D * s, Mth.cos(r) * fwd);
    }

    // =========================================================================== what it goes for

    /**
     * A fish specialist: it goes for the smallest animals only when it is hungry (frogs, tadpoles, chickens, rabbits,
     * the young of others), and fights only what threatens it or its nest. Never its own kind; never a player it isn't
     * defending itself or its nest against.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.taming().spares(e)) return false;                        // its owner, their animals
        if (this.taming().isTame() && e instanceof Player && e != this.getTarget()) return false;   // (only one it defends against)
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (e instanceof Moganopterus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e == this.intruder && this.intruderTicks > 0 && this.getTarget() == e) return true;   // at its nest / its young
        if (e instanceof Player) return this.provokedBy(e);                    // only if it hurt it
        if (e instanceof AbstractFish) return false;                           // (fishing: RiverFishing / the skim)
        return super.isHuntable(e);
    }

    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        return false;
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Only the smallest animals (and the young of others): it can't tackle anything bigger with its needle jaws. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!super.isPrey(entity)) return false;
        if (entity instanceof IndominusRex r) return r.isBaby() && !(r instanceof Moganopterus);
        return entity instanceof Mob m && m.isBaby() || FoodChain.preyTier(entity) == FoodChainRules.PreyTier.SMALL
                && entity.getBbWidth() * entity.getBbHeight() <= 0.3F;
    }

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Moganopterus && other != this;
    }

    // =========================================================================== the snatch (FlightSnatch: small prey only)

    @Override
    public FlightSnatch snatch() {
        if (this.snatch == null) this.snatch = new FlightSnatch(this);
        return this.snatch;
    }

    @Override
    public SnatchProfile snatchProfile() {
        return SNATCH;
    }

    @Override
    public boolean snatchEnabled() {
        return IndominusConfig.mogaSnatch();
    }

    /** Never a player. */
    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        if (this.taming().isTame()) return false;                       // (a tamed one leaves people and pets be)
        return this.escapeTicks <= 0 && !this.isSkimming() && !this.fishing().isFishing() && this.intruder == null;
    }

    /** Only what is far smaller than itself and food (never a pet, never a player). */
    @Override
    public boolean prefersToSnatch(LivingEntity e) {
        if (e instanceof Player || e instanceof OwnableEntity o && o.getOwnerUUID() != null) return false;
        return FoodChain.isEdible(e) && FlightSnatch.weightOf(e) <= 0.3F;
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    @Nullable
    @Override
    public LivingEntity getCarried() {
        return this.taming().carried();                                   // (its rider isn't prey)
    }

    @Override
    public SnatchPhase getSnatchPhase() {
        return SnatchPhase.byId(this.entityData.get(DATA_SNATCH));
    }

    @Override
    public void setSnatchPhase(SnatchPhase phase) {
        this.entityData.set(DATA_SNATCH, (byte) phase.ordinal());
    }

    @Override
    public void snatchHurt(LivingEntity target, float damageMul) {
        this.hurtOne(target, damageMul, 0.0F);
    }

    @Override
    public void playSnatchCry() {
        this.playSound(ModSounds.MOGA_ATTACK.get(), 1.6F, this.getVoicePitch());
    }

    /** Its saddled owner steers it (FlierTaming); nobody else - what it carries least of all. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.taming().controller();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        if (this.taming().isRider(passenger)) {
            this.taming().positionRider(passenger, callback);              // its rider, on its back between the wings
            return;
        }
        this.snatch().positionVictim(passenger, callback);
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!this.taming().isRider(passenger)) this.snatch().onVictimAttached(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (this.taming().isRider(passenger)) return super.getDismountLocationForPassenger(passenger);
        return this.snatch().dismountSpot(passenger);
    }

    /** Its rider sits; what it carries hangs. */
    @Override
    public boolean shouldRiderSit() {
        return this.getCarried() == null;
    }

    @Override
    public boolean canRiderInteract() {
        return this.getCarried() != null;
    }

    @Override
    public void die(DamageSource source) {
        this.snatch().onDeath();
        this.fishing().drop();
        this.taming().dropSaddle();
        super.die(source);
    }

    // =========================================================================== taming and riding (FlierTaming)

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    private com.prehistoricreborn.entity.mount.FlierTaming taming;

    @Override
    public com.prehistoricreborn.entity.mount.FlierTaming taming() {
        if (this.taming == null) {
            this.taming = new com.prehistoricreborn.entity.mount.FlierTaming(this, DATA_TAME_OWNER, DATA_TAME_FLAGS,
                    new com.prehistoricreborn.entity.mount.FlierTaming.Settings(this::isFood, IndominusConfig::flymountMogaTaming,
                            IndominusConfig::flymountMogaRiding, 4, 6, 4.6D, 4.45D, 0.42D));
        }
        return this.taming;
    }

    @Nullable
    @Override
    public java.util.UUID getOwnerUUID() {
        return this.taming().ownerUUID();
    }

    public boolean isTame() {
        return this.taming().isTame();
    }

    @Override
    public FlightProfile flightProfile() {
        return RIDDEN;
    }

    @Override
    public void allowDismount(boolean allow) {
        this.taming().allowDismount(allow);
    }

    @Override
    public boolean dismountAllowed() {
        return this.taming().dismountAllowed();
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        net.minecraft.world.InteractionResult r = this.taming().interact(player, hand);
        return r != null ? r : super.mobInteract(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (!this.taming().handleEntityEvent(id)) super.handleEntityEvent(id);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return this.taming().spares(entity) || super.isAlliedTo(entity);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.taming().flight().steerRotation(player);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return this.taming().riddenInput(player);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * (player.isSprinting() ? 1.35F : 1.0F);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        this.taming().onPlayerJump(jumpPower);
    }

    @Override
    public boolean canJump() {
        return this.taming().canJump();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        this.taming().handleStartJump(jumpPower);
    }

    @Override
    public void handleStopJump() {
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        this.snatch().onHurt(source, amount);
        if (amount >= 3.0F) this.fishing().drop();                              // startled: the fish slips out
        this.fishing().pause(400);
        if (this.isSkimming()) this.skimDone(false);
        Entity src = source.getEntity();
        // something big going for it: up and away (it would rather fly than fight)
        if (src instanceof LivingEntity attacker && !(attacker instanceof Moganopterus) && !this.isFlying()
                && (attacker.getBbWidth() * attacker.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.5F
                || this.getHealth() < this.getMaxHealth() * 0.4F)) {
            this.escapeFrom = attacker;
            this.escapeTicks = 300;
            ModLog.info("{} takes to the air to escape {}", ModLog.who(this), ModLog.who(attacker));
        } else if (src instanceof LivingEntity attacker && !this.isFlying()) {
            this.gape(40);                                                       // a small attacker: the gape, then the teeth
        }
        return true;
    }

    public int getEscapeTicks() {
        return this.escapeTicks;
    }

    @Nullable
    public LivingEntity getEscapeFrom() {
        return this.escapeFrom;
    }

    public void endEscape() {
        this.escapeTicks = 0;
        this.escapeFrom = null;
    }

    // =========================================================================== the nest and the young

    /**
     * Anything not of its kind coming close to its eggs or its young (a player, a predator, a fox): first the gape and
     * a hiss, then - if it keeps coming or stays - the needle teeth. It never chases far from the nest.
     */
    private void watchNest() {
        if (!IndominusConfig.mogaNestDefence() || this.isBaby() || this.isFlying() || this.isSleeping()) {
            this.intruder = null;
            return;
        }
        Vec3 guard = null;
        BlockPos nest = this.getNestPos();
        if (nest != null) guard = Vec3.atCenterOf(nest);
        if (guard == null) {
            List<Moganopterus> young = this.level().getEntitiesOfClass(Moganopterus.class, this.getBoundingBox().inflate(10.0D),
                    m -> m.isBaby() && m.isAlive());
            if (!young.isEmpty()) guard = young.get(0).position();
        }
        if (guard == null) {
            this.intruder = null;
            return;
        }
        final Vec3 g = guard;
        LivingEntity near = null;
        double best = 7.0D * 7.0D;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(g, g).inflate(7.0D, 3.0D, 7.0D),
                e -> e.isAlive() && !(e instanceof Moganopterus) && !(e instanceof AbstractFish) && !e.isSpectator()
                        && !(e instanceof Player p && p.isCreative()) && e.getBbWidth() * e.getBbHeight() > 0.15F)) {
            double d = e.distanceToSqr(g);
            if (d < best) {
                best = d;
                near = e;
            }
        }
        if (near == null) {
            if (this.intruder != null && this.getTarget() == this.intruder) this.setTarget(null);
            this.intruder = null;
            this.intruderTicks = 0;
            return;
        }
        if (near != this.intruder) {
            this.intruder = near;
            this.intruderTicks = 0;
            ModLog.info("{} sees {} at its nest - the gape", ModLog.who(this), ModLog.who(near));
        }
        this.intruderTicks += 10;
        this.getLookControl().setLookAt(near, 30.0F, 30.0F);
        this.gape(30);
        // it stays (or comes closer): the teeth - unless it is something huge, which only gets the gape
        boolean huge = near.getBbWidth() * near.getBbWidth() * near.getBbHeight() > this.getBbWidth() * this.getBbWidth() * this.getBbHeight() * 2.0F;
        if (!huge && (this.intruderTicks > 50 || best < 3.0D * 3.0D) && this.getTarget() != near) {
            ModLog.info("{} goes for {} to defend its nest", ModLog.who(this), ModLog.who(near));
            this.fishing().abandon();
            this.setTarget(near);
        }
    }

    // =========================================================================== the colony

    /** Its colony: if it has none, it takes on the colony of the first adult of its kind it meets near by. */
    private void joinColony() {
        if (!IndominusConfig.mogaColony() || this.tickCount % 100 != 0) return;
        List<Moganopterus> near = this.level().getEntitiesOfClass(Moganopterus.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                m -> m != this && m.isAlive() && !m.isBaby() && m.getHome() != null);
        if (near.isEmpty()) return;
        Moganopterus other = near.get(0);
        if (this.home == null || this.home.distSqr(other.getHome()) > 64 * 64 && this.random.nextInt(4) == 0) {
            this.home = other.getHome();
            ModLog.debug("{} joins the colony at {}", ModLog.who(this), this.home.toShortString());
        }
    }

    /** It calls (a contact call to its colony): the others near by answer, one after another. */
    public void colonyCall() {
        this.playSound(ModSounds.MOGA_CALL.get(), 2.0F, this.getVoicePitch());
        if (!IndominusConfig.mogaColony()) return;
        for (Moganopterus m : this.level().getEntitiesOfClass(Moganopterus.class, this.getBoundingBox().inflate(48.0D),
                m -> m != this && m.isAlive() && !m.isSleeping())) {
            if (m.answerIn <= 0 && m.random.nextInt(3) != 0) m.answerIn = 20 + m.random.nextInt(60);
        }
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.taming().tick();
        if (this.level().isClientSide()) {
            this.skimAnimO = this.skimAnim;
            this.skimAnim = Mth.approach(this.skimAnim, this.isSkimming() ? 1.0F : 0.0F, 0.1F);
            this.fishAnimO = this.fishAnim;
            this.fishAnim = Mth.approach(this.fishAnim, this.isFishingStance() ? 1.0F : 0.0F, 0.08F);
            this.gapeAnimO = this.gapeAnim;
            this.gapeAnim = Mth.approach(this.gapeAnim, this.isGaping() ? 1.0F : 0.0F, 0.15F);
            this.snatch().clientTick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.taming().serverTick()) return;                         // a rider flies it
        if (this.home == null) this.home = this.blockPosition();
        if (this.skimCooldown > 0) this.skimCooldown--;
        if (this.escapeTicks > 0 && --this.escapeTicks == 0) this.escapeFrom = null;
        if (this.gapeTicks > 0 && --this.gapeTicks == 0) this.setMFlag(F_GAPE, false);
        if (this.perched) {
            this.perchTicks++;
            if (this.getTarget() != null || !this.onGround() || this.getNavigation().isInProgress()) this.perched = false;
        }
        this.fishing().tick();
        // the fishing stance: wading after a fish, or holding one up
        this.setMFlag(F_FISHING, !this.isFlying() && this.fishing().isFishing() && !this.fishing().isHolding()
                && this.getNavigation().isDone());
        this.snatch().serverTick();
        if (this.tickCount % 10 == 0) this.watchNest();
        this.joinColony();
        if (this.answerIn > 0 && --this.answerIn == 0) {
            this.playSound(ModSounds.MOGA_COLONY.get(), 1.6F, this.getVoicePitch());
        }
        if (this.getTarget() != null) this.fishing().abandon();
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && this.fallDistance > 3.0F
                && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isInWater() && !this.isDiving()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.25D, 0.0D));   // it beats up off the water
            }
            this.steer();
        } else if (this.stamina < 1.0F) {
            this.setFlightStamina(this.stamina + (this.isSleeping() ? 0.003F : 0.0012F));
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.mogaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.mogaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.mogaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.mogaArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Moganopterus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Moganopterus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Moganopterus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MOGANOPTERUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Moganopterus baby = ModEntities.MOGANOPTERUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Moganopterus q && this.random.nextBoolean() ? q.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            baby.home = this.home;
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkMoganopterusSpawnRules(EntityType<Moganopterus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Moganopterus.class, new AABB(pos).inflate(96.0D)).size() < 6;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.taming().save(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        if (this.home != null) {
            tag.putInt("HomeX", this.home.getX());
            tag.putInt("HomeY", this.home.getY());
            tag.putInt("HomeZ", this.home.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.taming().load(tag);
        this.setMFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setMFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.setFlightStamina(tag.getFloat("FlightStamina"));
        this.home = tag.contains("HomeX") ? new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")) : null;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.MOGA_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.MOGA_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.MOGA_THREAT.get();
            case POUNCE, STOMP, STAGGER, SWALLOW -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.MOGA_CHICK.get() : ModSounds.MOGA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.2F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null || this.fishing().isFishing()) return null;
        if (this.isBaby()) return ModSounds.MOGA_CHICK.get();
        if (this.isGaping()) return ModSounds.MOGA_THREAT.get();
        // a contact call to the colony now and then (they answer), else the soft croaks and the chatter of the roost
        if (!this.level().isClientSide() && this.random.nextInt(this.isFlying() ? 3 : 6) == 0) {
            this.colonyCall();
            return null;
        }
        return this.perched && this.random.nextBoolean() ? ModSounds.MOGA_COLONY.get() : ModSounds.MOGA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MOGA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MOGA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.3F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : this.isFemale() ? 1.07F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    public void playVanilla(String id, float volume, float pitch) {
        SoundEvent sound = com.prehistoricreborn.registry.VanillaSounds.get(id);
        if (sound != null) this.playSound(sound, volume, pitch);
    }

    // ---- footsteps: the step sound of whatever it walks on (four long, light limbs)

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.GRASS;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (0.9F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.18F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }
}
