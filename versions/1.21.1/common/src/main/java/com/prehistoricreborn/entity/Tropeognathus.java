package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.TropeognathusFlightGoal;
import com.prehistoricreborn.entity.ai.TropeognathusLekGoal;
import com.prehistoricreborn.entity.ecology.FoodChain;
import com.prehistoricreborn.entity.ecology.FoodChainRules;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.entity.mount.FlyingMount;
import com.prehistoricreborn.entity.mount.FlyingMount.FlightProfile;
import com.prehistoricreborn.entity.sound.HearingRules;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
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
 * Tropeognathus mesembrinus: the great ornithocheirid pterosaur of the Early Cretaceous of Brazil (the Romualdo
 * Formation, ~110 million years ago) - with ~8.2 m of wing the largest flier of its time south of the equator (~8.3
 * blocks here: more than the Pteranodon, less than the Quetzalcoatlus). A flying reptile, not a dinosaur, but it shares
 * the mod's animal base, so eggs, the lab, genes and Jade all work. Its own model on the shared pterosaur rig: the long
 * toothed snout with the rounded keel crests on the tip of the upper jaw and under the chin, the big interlocking
 * fish-grab teeth, long narrow wings. It is the animal of Walking with Dinosaurs' "Giant of the Skies" (called
 * "Ornithocheirus" there).
 * <ul>
 *   <li><b>The ocean soarer</b> (albatross-style dynamic soaring - Witton, Pterosaurs 2013): over the sea it swoops
 *       down to the waves and wheels up into the wind again and again, hardly beating its wings, and gets its breath
 *       back on the wing; over land it has to flap and tires. It rests on the sea when it must and launches from the
 *       water (Habib &amp; Cunningham 2010).</li>
 *   <li><b>Skim-fishing</b>: hungry, it flies low over open water, the keel under its chin cutting the surface (the
 *       keels as stabilisers: Wellnhofer's hypothesis), and snaps up the fish it meets with the interlocking teeth -
 *       fish entities near the surface, or a catch of its own.</li>
 *   <li><b>The quad launch</b>: a crouch on its folded wings, a vault off the arms and one big downstroke.</li>
 *   <li><b>The long voyage</b> (Walking with Dinosaurs' migration): now and then a healthy adult sets out over the
 *       sea to a far fishing ground and flies back to its colony.</li>
 *   <li><b>The lek</b> (Walking with Dinosaurs' Cantabria): grown males at their colony with others of their kind
 *       come into colour - the keels flush red (the renderer's flush overlay) - and display to the females: drawn up,
 *       head tossing, jaws clapping, wings mantled. Two males in colour <b>slap their keel crests together</b>
 *       (TropeognathusLekGoal) until one gives way; the winner takes the centre of the lek and a female watching him
 *       comes to him.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}, small prey only): hungry, it stoops on a chicken, a rabbit, a frog or
 *       a hatchling - never anything near its own size, never a player.</li>
 *   <li>It sits out thunderstorms on the ground, preens its fuzz, takes to the air to escape a big predator, and bites
 *       back at a player who attacks it - it never hunts people. A hatchling glides down from heights. Not tameable,
 *       not a mount.</li>
 * </ul>
 * Sexes: males are bigger, with tall keels that flush in the breeding season; females smaller, with low keels.
 */
public class Tropeognathus extends IndominusRex implements SnatchingFlier, com.prehistoricreborn.entity.mount.TamedFlier,
        net.minecraft.world.entity.OwnableEntity, net.minecraft.world.entity.PlayerRideableJumping {

    public static final String[] VARIANT_NAMES = {"giant_of_the_skies", "gannet", "sooty", "santana"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/tropeognathus/" + VARIANT_NAMES[i];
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

    /** The keels in display colour (drawn translucent over the hide: the renderer's flush layer). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** Renderer scale: a male ~8.3 blocks of wingspan, ~2.3 blocks to the top of the keel standing; a female ~88 %. */
    public static final float MALE_SCALE = 0.42F;
    public static final float FEMALE_SCALE = 0.37F;

    private static final EntityDataAccessor<Integer> DATA_TROPEO = SynchedEntityData.defineId(Tropeognathus.class, EntityDataSerializers.INT);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_FEMALE = 8, F_DISPLAY = 16, F_SKIM = 32, F_SLAP = 64,
            F_COLOUR = 128, F_SOARING = 256, F_SHELTER = 512, F_VOYAGE = 1024, F_FLOATING = 2048, F_SWALLOW = 4096, F_DUEL = 8192;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Tropeognathus.class, EntityDataSerializers.BYTE);
    /** Tamed (FlierTaming): its owner, and the saddle / sit flags. */
    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_TAME_OWNER =
            SynchedEntityData.defineId(Tropeognathus.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Tropeognathus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_TAME_FLAGS = SynchedEntityData.defineId(Tropeognathus.class, EntityDataSerializers.BYTE);
    private static final FlightProfile RIDDEN = new FlightProfile(0.8D, 1.25D, 2.2D, 0.11D, 0.8D, 3200.0D);
    /** The snatch: small prey only, always in the toothed jaws (grip point measured on the model's carrying pose (50.4 px ahead, 13.3 up):
     *  TropeognathusPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.4F, MALE_SCALE, true, 1.0F,
            3.4F, 1.3F, 50.4F, 13.3F, 1.0D, 9.0D, 1.1D, 0.6D, 18.0D, 0.35F, 0.8F, 0.0F, 2, 1.2D);

    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Its colony (where it hatched or first stood): the lek, and where its flights and voyages come back to. */
    @Nullable
    private BlockPos home;
    /** Server: flight stamina (soaring over the sea gives it back, flapping costs; it recovers on the ground / water). */
    private float stamina = 1.0F;
    private int escapeTicks;
    @Nullable
    private LivingEntity escapeFrom;
    private int swallowTicks;
    // ---- the lek
    private int colourTicks;
    private int colourCooldown = 1200;
    private int displayTicks;
    private int slapTicks;
    private int preenIn = 600;
    /** (set in registerGoals, which runs inside the Mob constructor: no initializer here) */
    @Nullable
    private TropeognathusLekGoal lekGoal;
    @Nullable
    private TropeognathusFlightGoal flightGoal;
    // ---- client: smoothed poses
    public float displayAnim, displayAnimO;
    public float slapAnim, slapAnimO;
    public float skimAnim, skimAnimO;
    public float flushAnim, flushAnimO;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Tropeognathus(EntityType<? extends Tropeognathus> type, Level level) {
        super(type, level);
        this.xpReward = 14;
        // the head out on the long neck, the neck, the stub of a tail (adult offsets in blocks at the Indominus' scale;
        // TropeognathusModel: head centre ~58 units ahead and ~58 up standing on its folded wings)
        this.placePart("head", 4.35F, 4.35F);
        this.placePart("neck", 2.6F, 4.0F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createTropeognathusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 54.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        com.prehistoricreborn.entity.mount.FlierTaming.define(builder, DATA_TAME_OWNER, DATA_TAME_FLAGS);
        builder.define(DATA_STAMINA, 1.0F);
        builder.define(DATA_TROPEO, 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        com.prehistoricreborn.entity.mount.FlierPetGoals.addTo(this, this.goalSelector, this.targetSelector);   // (tamed: ridden, sit, follow, defend)
        // no ambushes from cover: it fishes from the air and snatches small prey off the ground
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.flightGoal = new TropeognathusFlightGoal(this);
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 12.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, this.flightGoal);
        this.lekGoal = new TropeognathusLekGoal(this);
        this.goalSelector.addGoal(5, this.lekGoal);
    }

    @Nullable
    public TropeognathusLekGoal getLekGoal() {
        return this.lekGoal;
    }

    // =========================================================================== identity & body

    @Override
    public boolean isSmallDinosaur() {
        return false;
    }

    /** Any adult of its kind is a possible mate (the lek decides who). */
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
        return "Tropeognathus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.isDueling()) return name + " (crest duel)";
        if (this.isDisplaying()) return name + " (lek display)";
        if (this.isSkimming()) return name + " (skim-fishing)";
        if (this.isSheltering()) return name + " (sitting out the storm)";
        if (this.isFloating()) return name + " (resting on the sea)";
        if (this.isVoyaging()) return name + " (on a long voyage)";
        if (this.isSoaring()) return name + " (soaring over the sea)";
        if (this.isFlying()) return name + (this.isGliding() ? " (gliding)" : " (flying)");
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

    /** Its wingbeat (an albatross-like soarer: few, slow strokes). */
    @Override
    public float wingbeatRate() {
        return 0.8F;
    }

    @Override
    public float modelScale() {
        return (this.isFemale() ? FEMALE_SCALE : MALE_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The male's keels are tall, the female's low. */
    @Override
    public float crestScale() {
        return this.isFemale() ? 0.55F : 1.0F;
    }

    /** On the ground it walks on all fours, on the knuckles of its folded wings. */
    @Override
    public boolean knuckleWalks() {
        return true;
    }

    @Override
    public boolean isFemale() {
        return this.level().isClientSide() ? this.tFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setTFlag(F_FEMALE, !male);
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

    /** A sea bird's eyes: it spots fish and prey from far up. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() ? range * 1.4D : range;
    }

    /** Never sleeps on the wing (nor while it sits out a storm on the sea). */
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

    // =========================================================================== flags

    private boolean tFlag(int f) {
        return (this.entityData.get(DATA_TROPEO) & f) != 0;
    }

    private void setTFlag(int f, boolean on) {
        int b = this.entityData.get(DATA_TROPEO);
        int n = on ? b | f : b & ~f;
        if (n != b) this.entityData.set(DATA_TROPEO, n);
    }

    @Override
    public boolean isFlying() {
        return this.tFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.tFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.tFlag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setTFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 1.6F, 0.85F + this.random.nextFloat() * 0.1F);
        this.setTFlag(F_DIVING, diving);
    }

    /** Skimming the surface of the water, the lower jaw cutting it (synced: the model's skim pose). */
    public boolean isSkimming() {
        return this.tFlag(F_SKIM);
    }

    public void setSkimming(boolean skim) {
        this.setTFlag(F_SKIM, skim);
    }

    /** Dynamic soaring over the sea: gliding, wheeling up and swooping to the waves, its breath coming back. */
    public boolean isSoaring() {
        return this.tFlag(F_SOARING);
    }

    /** Out on a long voyage over the sea (to a far fishing ground, then home). */
    public boolean isVoyaging() {
        return this.tFlag(F_VOYAGE);
    }

    public void setVoyaging(boolean voyaging) {
        this.setTFlag(F_VOYAGE, voyaging);
    }

    /** Down on the ground (or the sea) while a thunderstorm passes. */
    public boolean isSheltering() {
        return this.tFlag(F_SHELTER);
    }

    /** Resting on the water, wings folded, riding the swell. */
    public boolean isFloating() {
        return this.tFlag(F_FLOATING);
    }

    /** In breeding colour: the keels flushed red (synced: the renderer's flush layer). */
    public boolean isInColour() {
        return this.tFlag(F_COLOUR);
    }

    /** The lek display: drawn up, head tossing, jaws clapping, wings mantled (synced: the model's display pose). */
    public boolean isDisplaying() {
        return this.tFlag(F_DISPLAY);
    }

    /** Swinging its head at a rival to slap their keels together (synced: the model's slap). */
    public boolean isSlapping() {
        return this.tFlag(F_SLAP);
    }

    /** In a crest duel at the lek. */
    public boolean isDueling() {
        return this.tFlag(F_DUEL);
    }

    public void setDueling(boolean duel) {
        this.setTFlag(F_DUEL, duel);
    }

    public boolean isSwallowing() {
        return this.tFlag(F_SWALLOW);
    }

    public void startDisplay(int ticks) {
        this.displayTicks = ticks;
        this.setTFlag(F_DISPLAY, true);
        this.getNavigation().stop();
    }

    public void stopDisplay() {
        this.displayTicks = 0;
        this.slapTicks = 0;
        this.setTFlag(F_DISPLAY | F_SLAP | F_DUEL, false);
    }

    /** One slap of the head: the keels swing at the rival (the model's slap pose lasts ~12 ticks). */
    public void slap() {
        this.slapTicks = 12;
        this.setTFlag(F_SLAP, true);
    }

    /** Can it put on the lek display now? A grown male in colour, on the ground, with nothing better to do. */
    public boolean canDisplay() {
        return IndominusConfig.tropeoLek() && !this.isBaby() && !this.isFlying() && !this.isInWater() && this.getTarget() == null
                && !this.isSleeping() && !this.isActionLocked() && this.escapeTicks <= 0 && !this.isSheltering() && this.getCarried() == null;
    }

    /** Is it at its colony (the lek)? */
    public boolean atLek() {
        return this.home != null && this.home.distSqr(this.blockPosition()) < 40.0D * 40.0D;
    }

    // =========================================================================== flight

    public void startFlying() {
        this.setTFlag(F_FLYING, true);
        this.setTFlag(F_GLIDING | F_DIVING | F_SKIM | F_FLOATING, false);
        this.setNoGravity(true);
        this.getNavigation().stop();
        if (this.isDisplaying()) this.stopDisplay();
    }

    public void stopFlying() {
        this.setTFlag(F_FLYING | F_GLIDING | F_DIVING | F_SKIM | F_SOARING, false);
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
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.3F, (this.isFemale() ? 0.9F : 0.82F) + this.random.nextFloat() * 0.1F);
    }

    /**
     * The quad launch: a crouch on all fours, then it vaults off its arms - one big downstroke and it is up (off the
     * water too: the same vault off the surface, spray flying).
     */
    @Override
    public void takeOff() {
        if (this.isFlying()) return;
        boolean water = this.isInWater();
        ModLog.debug("{} QUAD LAUNCH{}", ModLog.who(this), water ? " off the water" : "");
        this.playAction(IndominusAction.POUNCE);                          // (the crouch and spring, arms thrown forward)
        this.startFlying();
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        Vec3 v = this.getDeltaMovement();
        double up = this.isBaby() ? 0.5D : water ? 0.95D : 1.05D;
        this.setDeltaMovement(v.x + look.x * 0.4D, up, v.z + look.z * 0.4D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.flyTarget = this.position().add(look.scale(8.0D)).add(0.0D, 9.0D, 0.0D);
        this.playFlapSound();
        this.playVanilla("entity.ender_dragon.flap", 1.1F, 0.75F + this.random.nextFloat() * 0.1F);
        if (this.level() instanceof ServerLevel sl) {
            if (water) {
                sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 40, 1.2D, 0.2D, 1.2D, 0.2D);
                this.playVanilla("entity.generic.splash", 1.0F, 0.9F);
            } else {
                sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2D, this.getZ(), 16, 1.0D, 0.1D, 1.0D, 0.04D);
            }
        }
    }

    /** Falling: the wings open and it glides (a hatchling too - pterosaurs could fly almost from the egg). */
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
        ModLog.debug("{} LANDS{}", ModLog.who(this), this.isInWater() ? " on the sea" : "");
        this.stopFlying();
        this.setVoyaging(false);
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

    /** Open water under it (the top of the column is water): the sea, a lake, a wide river. */
    public boolean waterBelow(double x, double z) {
        BlockPos top = BlockPos.containing(x, this.groundBelow(x, z) - 1, z);
        return this.level().getFluidState(top).is(FluidTags.WATER);
    }

    /** Over water deep and wide enough to fish / soar over (the column is water at least two deep). */
    public boolean overSea() {
        return this.waterBelow(this.getX(), this.getZ()) && this.waterBelow(this.getX() + 6.0D, this.getZ())
                && this.waterBelow(this.getX() - 6.0D, this.getZ()) && this.waterBelow(this.getX(), this.getZ() + 6.0D)
                && this.waterBelow(this.getX(), this.getZ() - 6.0D);
    }

    /** The direction the sea wind blows (it drifts slowly with the day; the dynamic soarer wheels across it). */
    public double windAngle() {
        long t = this.level().getDayTime();
        return (t / 24000L) * 2.399D + Math.sin(t / 3000.0D) * 0.6D;
    }

    /**
     * Its own flight: steers toward the fly target. Over the sea it soars (dynamic soaring: it glides even while it
     * climbs gently - the wind gradient over the waves lifts it - and gets its breath back); over land it glides when
     * it can and flaps to climb. It turns wide, like the big soarer it is.
     */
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
            if (this.getY() - ground < 3.0D && target.y > ground + 1.5D) want = want.add(0.0D, 0.3D, 0.0D);
        }
        boolean sea = IndominusConfig.tropeoDynamicSoaring() && this.overSea() && load < 0.3F;
        if (this.stamina < 0.05F && want.y > 0.0D && !sea) want = new Vec3(want.x, -0.05D, want.z);   // worn out: down it comes
        want = com.prehistoricreborn.entity.flight.AirborneHabits.meander(this, want, dist, this.isDiving());   // (a slow weave: no ruler-straight flight)
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.2D : this.isSkimming() ? 0.12D : 0.075D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 8.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        boolean glide = !this.isDiving() && load < 0.05F
                && (this.isSkimming() || sea && want.y < 0.35D && v.length() > 0.25D || v.y < 0.05D && want.y < 0.1D && v.length() > 0.3D)
                && (this.isSkimming() || !com.prehistoricreborn.entity.flight.AirborneHabits.flapBout(this));                             // (now and then a few strong beats, then on it glides)
        this.setGliding(glide);
        this.setTFlag(F_SOARING, sea && glide && !this.isSkimming());
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 20 - Math.round(6.0F * load);
        }
        // stamina: the sea wind gives it back; gliding over land costs little, flapping costs (more with a load)
        this.setFlightStamina(this.stamina + (sea && glide ? 0.0008F : glide ? -0.0002F : -0.0012F * (1.0F + load)));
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
        return false;                                       // it has wings
    }

    // =========================================================================== skim-fishing

    /** Hungry (or hurt), grown, and not busy: it goes fishing. */
    public boolean wantsToFish() {
        return IndominusConfig.tropeoSkimFishing() && !this.isBaby() && this.getCarried() == null
                && (this.wantsFood() || this.needsHealing()) && !this.isSheltering();
    }

    /**
     * Skimming: the chin keel in the water, jaws open. A fish near the surface ahead of the jaws is snapped up (a real
     * fish entity - or, now and then, one of its own: the sea is full of them). Returns whether it caught one.
     */
    public boolean skimTick() {
        if (!(this.level() instanceof ServerLevel sl)) return false;
        Vec3 jaw = this.position().add(this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).scale(1.6D * this.sizeScale() / MODEL_SCALE));
        if (this.tickCount % 2 == 0) {
            sl.sendParticles(ParticleTypes.SPLASH, jaw.x, this.getY() + 0.1D, jaw.z, 4, 0.15D, 0.05D, 0.15D, 0.1D);
            sl.sendParticles(ParticleTypes.BUBBLE, jaw.x, this.getY() - 0.2D, jaw.z, 1, 0.1D, 0.05D, 0.1D, 0.0D);
        }
        if (this.tickCount % 10 == 0) this.playVanilla("entity.generic.swim", 0.5F, 1.4F + this.random.nextFloat() * 0.2F);
        List<LivingEntity> fish = this.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(jaw, jaw).inflate(2.2D, 1.6D, 2.2D),
                e -> e.isAlive() && (e instanceof AbstractFish || e instanceof Squid) && e.getBbWidth() <= 1.0F);
        if (!fish.isEmpty()) {
            LivingEntity f = fish.get(0);
            ModLog.info("{} snaps up {} skimming", ModLog.who(this), ModLog.who(f));
            f.hurt(this.damageSources().mobAttack(this), 100.0F);
            this.caught();
            return true;
        }
        if (this.random.nextInt(70) == 0) {                                 // (a fish it met that no-one else could see)
            ModLog.info("{} catches a fish skimming", ModLog.who(this));
            this.caught();
            return true;
        }
        return false;
    }

    private void caught() {
        this.playSound(ModSounds.TROPEO_ATTACK.get(), 1.0F, this.getVoicePitch() * 1.1F);
        this.playAction(IndominusAction.SWALLOW);
        this.playVanilla("entity.generic.splash", 0.8F, 1.3F);
        this.swallowTicks = 30;
        this.setTFlag(F_SWALLOW, true);
        this.onAte();
        this.heal(4.0F);
    }

    // =========================================================================== what it goes for

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Fish, the smallest animals (chickens, rabbits, frogs...), the young of others and the smallest dinosaurs. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !this.wantsFood() && !this.needsHealing()) return false;
        if (entity instanceof AbstractFish) return true;
        if (!HearingRules.isFoodAnimal(entity)) return false;
        if (entity instanceof IndominusRex r) {
            if (r instanceof Tropeognathus || r.isAlly(this)) return false;
            return (r.isBaby() || r.isSmallDinosaur()) && r.getBbWidth() <= 0.8F && r.getBbHeight() <= 1.0F;
        }
        if (entity instanceof Mob m && m.isBaby()) return entity.getBbWidth() <= 0.9F;
        return FoodChain.preyTier(entity) == FoodChainRules.PreyTier.SMALL;
    }

    /**
     * Small prey when it is hungry; whatever attacks it (a player too - config); never a player otherwise, never its
     * own kind (they settle things at the lek).
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.taming().spares(e)) return false;                        // its owner, their animals
        if (this.taming().isTame() && e instanceof Player && e != this.getTarget()) return false;   // (only one it defends against)
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (e instanceof Tropeognathus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return super.isHuntable(e);
    }

    /** A fish-eater: it never hunts people - it only bites back at one who attacks it. */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        return IndominusConfig.tropeoDefendsItself() && this.provokedBy(entity);
    }

    /** From the air it reaches fish at the surface. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof AbstractFish) return !e.isUnderWater() || e.getY() > e.level().getSeaLevel() - 2;
        return super.canReach(e);
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.tropeoDefendsItself();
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
        return other instanceof Tropeognathus && other != this;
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
        return IndominusConfig.tropeoSnatch();
    }

    /** Never a player: far too big for a fish-eater's jaws. */
    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        if (this.taming().isTame()) return false;                       // (a tamed one leaves people and pets be)
        return !this.isDisplaying() && this.escapeTicks <= 0 && !this.isSwallowing() && !this.isSkimming() && !this.isSheltering();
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
        this.playSound(ModSounds.TROPEO_ATTACK.get(), 1.6F, this.getVoicePitch());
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
        this.snatch().positionVictim(passenger, callback);                 // in its teeth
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
                    new com.prehistoricreborn.entity.mount.FlierTaming.Settings(this::isFood, IndominusConfig::flymountTropeoTaming,
                            IndominusConfig::flymountTropeoRiding, 4, 6, 4.6D, 4.45D, 0.42D));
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
        if (this.isDisplaying()) this.stopDisplay();
        // a big predator: it takes to the air and gets away (it would rather fly than fight)
        if (source.getEntity() instanceof IndominusRex predator && !(predator instanceof Tropeognathus) && !this.isFlying()
                && (predator.getBbWidth() * predator.getBbHeight() > this.getBbWidth() * this.getBbHeight() || this.getHealth() < this.getMaxHealth() * 0.5F)) {
            this.escapeFrom = predator;
            this.escapeTicks = 300;
            ModLog.info("{} takes to the air to escape {}", ModLog.who(this), ModLog.who(predator));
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

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.taming().tick();
        if (this.level().isClientSide()) {
            this.displayAnimO = this.displayAnim;
            this.slapAnimO = this.slapAnim;
            this.skimAnimO = this.skimAnim;
            this.flushAnimO = this.flushAnim;
            this.displayAnim = Mth.approach(this.displayAnim, this.isDisplaying() ? 1.0F : 0.0F, 0.08F);
            this.slapAnim = Mth.approach(this.slapAnim, this.isSlapping() ? 1.0F : 0.0F, 0.2F);
            this.skimAnim = Mth.approach(this.skimAnim, this.isSkimming() ? 1.0F : 0.0F, 0.07F);
            this.flushAnim = Mth.approach(this.flushAnim, this.isInColour() ? 1.0F : 0.0F, 0.01F);   // (blood rises slowly)
            this.snatch().clientTick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.taming().serverTick()) return;                         // a rider flies it
        if (this.home == null) this.home = this.blockPosition();
        if (this.escapeTicks > 0 && --this.escapeTicks == 0) this.escapeFrom = null;
        if (this.swallowTicks > 0 && --this.swallowTicks == 0) this.setTFlag(F_SWALLOW, false);
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setTFlag(F_DISPLAY, false);
        if (this.slapTicks > 0 && --this.slapTicks == 0) this.setTFlag(F_SLAP, false);
        this.snatch().serverTick();
        this.breedingColour();
        // ---- a thunderstorm: it comes down and sits it out
        boolean storm = IndominusConfig.tropeoStormShelter() && this.level().isThundering() && !this.isBaby();
        if (storm != this.isSheltering()) {
            this.setTFlag(F_SHELTER, storm);
            if (storm) ModLog.info("{} sits out the storm", ModLog.who(this));
        }
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && this.fallDistance > 3.0F
                && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isInWater() && !this.isDiving() && !this.isSkimming()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.3D, 0.0D));   // it beats up off the water
            }
            this.steer();
        } else {
            // ---- resting on the sea: it floats high, wings folded, and gets its breath back
            boolean afloat = this.isInWater() && !this.isBaby();
            this.setTFlag(F_FLOATING, afloat);
            if (afloat) {
                double surface = this.getY() + this.getFluidHeight(FluidTags.WATER);
                Vec3 v = this.getDeltaMovement();
                double lift = this.getY() + 0.25D < surface ? 0.06D : 0.0D;
                this.setDeltaMovement(v.x * 0.8D, Math.max(v.y * 0.6D + lift, -0.05D), v.z * 0.8D);
            }
            if (this.stamina < 1.0F) this.setFlightStamina(this.stamina + (this.isSleeping() ? 0.003F : afloat ? 0.0015F : 0.0012F));
            // preening its fuzz (Walking with Dinosaurs: the fleas), now and then when it has nothing to do
            if (--this.preenIn <= 0) {
                this.preenIn = 900 + this.random.nextInt(1800);
                if (!afloat && this.getTarget() == null && !this.isDisplaying() && !this.isActionLocked() && !this.isSleeping()) {
                    this.playAction(IndominusAction.GROOM);
                }
            }
        }
    }

    /**
     * The breeding colour: a grown male at his colony with others of his kind about comes into colour - the keels
     * flush red over a few seconds - for a couple of minutes; then it fades and he rests from the lek a while.
     */
    private void breedingColour() {
        if (this.colourCooldown > 0) this.colourCooldown--;
        if (this.colourTicks > 0) {
            if (--this.colourTicks == 0 || this.isBaby() || this.isFemale() || !IndominusConfig.tropeoLek()) {
                this.colourTicks = 0;
                this.colourCooldown = 2400 + this.random.nextInt(3600);
                this.setTFlag(F_COLOUR, false);
            }
            return;
        }
        if (this.tickCount % 40 != 0 || this.colourCooldown > 0 || this.isBaby() || this.isFemale() || !IndominusConfig.tropeoLek()
                || this.isFlying() || !this.atLek() || this.wantsFood() || this.getAge() != 0) {
            return;
        }
        List<Tropeognathus> others = this.level().getEntitiesOfClass(Tropeognathus.class, this.getBoundingBox().inflate(32.0D, 12.0D, 32.0D),
                o -> o != this && o.isAlive() && !o.isBaby());
        if (others.isEmpty()) return;
        this.colourTicks = 2400 + this.random.nextInt(1200);
        this.setTFlag(F_COLOUR, true);
        this.playSound(ModSounds.TROPEO_CALL.get(), 2.4F, this.getVoicePitch());
        ModLog.info("{} comes into colour at the lek ({} others about)", ModLog.who(this), others.size());
    }

    /** The winner of a crest duel (or a male whose display won a female) takes the centre of the lek. */
    public void takeLekCentre() {
        this.home = this.blockPosition();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.tropeoNaturalBreeding();
    }

    public boolean lekBreeding() {
        return IndominusConfig.tropeoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.tropeoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.tropeoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.tropeoArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Tropeognathus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Tropeognathus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Tropeognathus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TROPEOGNATHUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Tropeognathus baby = ModEntities.TROPEOGNATHUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Tropeognathus t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            baby.home = this.home;
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkTropeognathusSpawnRules(EntityType<Tropeognathus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Tropeognathus.class, new AABB(pos).inflate(128.0D)).size() < 4;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.taming().save(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        tag.putInt("ColourCooldown", this.colourCooldown);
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
        this.setTFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setTFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.setFlightStamina(tag.getFloat("FlightStamina"));
        if (tag.contains("ColourCooldown")) this.colourCooldown = tag.getInt("ColourCooldown");
        this.home = tag.contains("HomeX") ? new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")) : null;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isDisplaying() ? ModSounds.TROPEO_DISPLAY.get() : ModSounds.TROPEO_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.TROPEO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.TROPEO_THREAT.get();
            case POUNCE, STOMP, STAGGER, SWALLOW, GROOM -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.TROPEO_CHICK.get() : ModSounds.TROPEO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.6F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        if (this.isBaby()) return ModSounds.TROPEO_CHICK.get();
        if (this.isDisplaying()) return ModSounds.TROPEO_DISPLAY.get();
        return this.isFlying() && this.random.nextInt(3) == 0 || this.isInColour() && this.random.nextInt(2) == 0
                ? ModSounds.TROPEO_CALL.get() : ModSounds.TROPEO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TROPEO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TROPEO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : this.isFemale() ? 1.08F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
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
        return this.stepType().getPitch() * (0.85F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.2F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.18F * this.stepType().getVolume();
    }
}
