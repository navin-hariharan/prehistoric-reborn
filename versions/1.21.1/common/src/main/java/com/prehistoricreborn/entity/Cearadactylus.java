package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.CearadactylusFlightGoal;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.npc.AbstractVillager;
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
import java.util.UUID;

/**
 * Cearadactylus atrox ("the cruel finger from Ceara"): a toothed pterosaur of the Early Cretaceous Santana / Romualdo
 * lagoons of north-eastern Brazil (~110 million years ago), ~4.5 m of wingspan (Crichton's novel gives it 5.5 m) and
 * ~15 kg. Not a dinosaur, a flying reptile - it shares the mod's animal base, so eggs, the lab, genes and Jade work. Its
 * own model on the Pteranodon's rig: a long, low skull with no crest, the jaws widening at the tip into a "rosette" of
 * huge interlocking fangs (a fish trap), a low keel under the lower jaw's tip, big eyes, a short coat of fibres.
 * <ul>
 *   <li><b>The skim</b> (real life: the rosette is a fish-grabbing tool; Jurassic World Evolution: it dips into the water
 *       to catch fish): hungry, it flies out over open water and makes long, low passes over the surface, jaws parted,
 *       the toothed tip slicing the water - and snaps up any fish it meets (a real one, or now and then one it saw from
 *       above). Then it climbs away to a perch to swallow it.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}), strictly small: hungry, it swoops on a chick, a rabbit, a frog or a
 *       fish flapping on the bank and carries it off in its jaws - never in its weak little feet - to eat at a perch.
 *       Never players, never someone's pet, nothing as big as itself.</li>
 *   <li><b>Perches high</b> (Jurassic World Evolution: it nests in tall trees and on cliffs): between flights it
 *       settles on a cliff top or a treetop, and comes back to its roost; on the ground it walks on all fours on its
 *       folded wings and takes off with the quad launch - a crouch and a vault off its arms.</li>
 *   <li><b>The colony and the nest</b> (Crichton's Jurassic Park: the aviary's Cearadactylus, "extremely aggressive",
 *       climbs to the top of the dome and dives on the people below): it is no hunter of people - but come near its eggs
 *       or chicks and it screeches a warning; stay, and it climbs and DIVES at you again and again, its colony call
 *       bringing every adult around to join in. Hit one, and the colony mobs you too.</li>
 *   <li><b>Wary of the big predators</b>: a big meat-eater coming close (or anything hitting it on the ground) and it
 *       launches into the air; it never picks a fight with a dinosaur.</li>
 * </ul>
 * Not tameable, not a mount (only the small pets and the Pteranodon are); lab-made only.
 */
public class Cearadactylus extends IndominusRex implements SnatchingFlier {

    public static final String[] VARIANT_NAMES = {"aviary", "santana", "heron", "tropicbird"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/cearadactylus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/cearadactylus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: ~0.7 blocks at the hips on all fours, ~4.6 blocks of wingspan, the jaws ~0.55 blocks long. */
    public static final float CEARA_MODEL_SCALE = 0.24F;
    public static final double COLONY_RANGE = 32.0D;
    /** How close you may come to its eggs or chicks before it warns you off. */
    public static final double NEST_RANGE = 8.0D;

    private static final EntityDataAccessor<Byte> DATA_CEARA = SynchedEntityData.defineId(Cearadactylus.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_SKIMMING = 8, F_SNAP = 16;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Cearadactylus.class, EntityDataSerializers.BYTE);
    /** The snatch: small animals only, always in the rosette of fangs at the tip of its jaws (grip point measured on the
     *  model's carrying pose: CearadactylusPoser / the anim harness, CearaHarness "beak grip"). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.13F, CEARA_MODEL_SCALE, true, 1.0F,
            4.0F, 2.0F, 18.9F, -1.1F, 0.7D, 7.0D, 0.95D, 0.5D, 18.0D, 0.6F, 0.7F, 0.0F, 2, 0.75D);

    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.55D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Flight stamina 0..1 (server): flapping costs it, gliding hardly anything (a soarer, unlike the Dimorphodon). */
    private float stamina = 1.0F;
    // ---- perching and the roost
    private boolean perched;
    private int perchTicks;
    @Nullable
    private BlockPos perchSpot;
    @Nullable
    private BlockPos roost;
    // ---- the colony's anger
    @Nullable
    private UUID angerAt;
    private int angerTicks;
    private int callCooldown;
    private boolean calling;
    // ---- nest watch
    @Nullable
    private UUID warned;
    private int warnTicks;
    private int fishCooldown = 300;
    private int snapTicks;
    /** A big predator it is flying away from (the flight goal's ESCAPE). */
    @Nullable
    private LivingEntity escapeFrom;
    private int skimCatches;
    /** Client: the skim pose and the jaw snap, smoothed. */
    private float skimO, skimV, snapO, snapV;
    private FlightSnatch snatch;
    private float flightLoad;

    public Cearadactylus(EntityType<? extends Cearadactylus> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        // the long jaws on the long neck, the stub of a tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.4F, 4.0F);
        this.placePart("neck", 2.6F, 3.8F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createCearadactylusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CEARA, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes from cover: it hunts from the air (the flight goal: the skim, the dive; the snatch)
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 10.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new CearadactylusFlightGoal(this));
    }

    // =========================================================================== identity & body

    /** Light (~15 kg): prey for the big predators, never their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural animal: a fish-eater that only fights for its nest, its colony or itself. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Cearadactylus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.isSkimming()) return name + " (skimming for fish)";
        if (this.isDiving()) return name + " (diving)";
        if (this.isFlying()) return name + (this.isGliding() ? " (gliding)" : " (flying)");
        return this.perched ? name + " (perched)" : name;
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
        return CEARA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** On the ground it walks on all fours, on the knuckles of its folded wings. */
    @Override
    public boolean knuckleWalks() {
        return true;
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

    /** Big eyes (Jurassic World Evolution: alert to predators): it sees far, further still from on high. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e) * 1.1D;
        return this.isFlying() || this.perched ? range * 1.25D : range;
    }

    /** Diurnal: it rests at night (never on the wing). */
    @Override
    public boolean isRestTime() {
        if (this.isFlying()) return false;
        long t = this.level().getDayTime() % 24000L;
        return t > 13000L && t < 23000L;
    }

    // =========================================================================== flags

    private boolean flag(int f) {
        return (this.entityData.get(DATA_CEARA) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_CEARA);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_CEARA, n);
    }

    @Override
    public boolean isFlying() {
        return this.flag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.flag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.flag(F_DIVING);
    }

    public boolean isSkimming() {
        return this.flag(F_SKIMMING);
    }

    public void setGliding(boolean gliding) {
        this.setFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 0.8F, 1.25F + this.random.nextFloat() * 0.15F);
        this.setFlag(F_DIVING, diving);
    }

    public void setSkimming(boolean skimming) {
        if (skimming != this.isSkimming()) ModLog.debug("{} {} skimming", ModLog.who(this), skimming ? "starts" : "stops");
        this.setFlag(F_SKIMMING, skimming);
        if (!skimming) this.skimCatches = 0;
    }

    /** Client: how far into the skimming pose (0..1). */
    public float skimAmount(float pt) {
        return Mth.lerp(pt, this.skimO, this.skimV);
    }

    /** Client: the snap of the jaws on a catch while skimming (0..1). */
    public float snapAmount(float pt) {
        return Mth.lerp(pt, this.snapO, this.snapV);
    }

    // =========================================================================== perching & the roost

    public boolean isPerched() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        this.perched = perched;
        this.perchTicks = 0;
        this.perchSpot = perched ? this.blockPosition() : null;
        if (perched && this.roost == null) this.roost = this.blockPosition();      // its first perch: its roost
    }

    public int getPerchTicks() {
        return this.perchTicks;
    }

    @Nullable
    public BlockPos getRoost() {
        return this.roost;
    }

    public void setRoost(@Nullable BlockPos roost) {
        this.roost = roost;
    }

    // =========================================================================== flight

    @Override
    public float getFlightStamina() {
        return this.stamina;
    }

    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.6F, 1.25F + this.random.nextFloat() * 0.2F);
    }

    /** A blast close by, or a fuse being lit: it launches into the air first and looks later. */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, com.prehistoricreborn.entity.sound.SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || this.isBaby() || this.isFlying() || this.isSleeping() || this.getTarget() != null
                || this.isNoAi() || !this.isAlive() || !IndominusConfig.cearaFlight()) return;
        double d2 = this.distanceToSqr(pos);
        if (kind == com.prehistoricreborn.entity.sound.SoundKind.EXPLOSION && d2 < 48.0D * 48.0D
                || kind == com.prehistoricreborn.entity.sound.SoundKind.FUSE && d2 < 8.0D * 8.0D) {
            this.takeOff();
        }
    }

    /**
     * The quad launch: a crouch on all four limbs, then it vaults off its arms and one deep downstroke has it in the air
     * (from a perch high up it simply opens its wings and drops off).
     */
    @Override
    public void takeOff() {
        if (this.isFlying()) return;
        boolean fromHeight = this.getY() - this.groundBelow(this.getX(), this.getZ()) > 2.5D;
        ModLog.debug("{} {}", ModLog.who(this), fromHeight ? "DROPS OFF ITS PERCH" : "QUAD LAUNCH");
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        look = look.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : look.normalize();
        if (!fromHeight) this.playAction(IndominusAction.POUNCE);              // (the crouch and spring, arms thrown forward)
        this.perched = false;
        this.perchSpot = null;
        this.getNavigation().stop();
        this.setFlag(F_FLYING, true);
        this.setFlag(F_GLIDING, fromHeight);
        this.setFlag(F_DIVING, false);
        this.setNoGravity(true);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x + look.x * 0.3D, fromHeight ? 0.05D : this.isInWater() ? 0.7D : 0.8D, v.z + look.z * 0.3D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.stamina -= fromHeight ? 0.01F : 0.06F;
        this.flyTarget = this.position().add(look.scale(6.0D)).add(0.0D, fromHeight ? 0.0D : 6.0D, 0.0D);
        this.playFlapSound();
        if (!fromHeight && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1D, this.getZ(), 10, 0.6D, 0.05D, 0.6D, 0.03D);
            if (this.isInWater()) sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2D, this.getZ(), 20, 0.6D, 0.1D, 0.6D, 0.2D);
        }
    }

    /** Falling (pushed off a ledge): the wings open and it glides. */
    public void catchAir() {
        this.perched = false;
        this.setFlag(F_FLYING, true);
        this.setFlag(F_GLIDING, true);
        this.setFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.resetFallDistance();
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = new Vec3(v.x, 0.0D, v.z);
        Vec3 ahead = flat.lengthSqr() > 1.0E-3D ? flat.normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.25D, Math.max(v.y, -0.2D), v.z + ahead.z * 0.25D);
        this.flyTarget = this.position().add(ahead.scale(8.0D));
        this.flySpeed = 0.5D;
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
        this.setFlag(F_FLYING | F_GLIDING | F_DIVING | F_SKIMMING, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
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

    /** Its flight: steers toward the fly target - long glides, a few deep wingbeats to climb or speed up; it clears the
     *  ground (except over the water while skimming) and climbs over what is in its way. */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.3D * load);
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.1D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.5D * load), want.z);
        if (!this.isDiving() && !this.isSkimming()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 1.5D && target.y > ground + 1.0D) want = want.add(0.0D, 0.2D, 0.0D);
        }
        if (this.stamina < 0.05F && want.y > -0.08D) want = new Vec3(want.x, -0.1D, want.z);     // worn out: down it comes
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.25D : this.isSkimming() ? 0.2D : 0.11D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // a soarer: it glides whenever it isn't climbing hard or laden (and holds its wings out stiff while skimming)
        boolean glide = !this.isDiving() && load < 0.05F && (this.isSkimming() || want.y < 0.06D && v.length() > 0.18D);
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 10 - Math.round(3.0F * load);
        }
        float cost = (glide ? 0.00025F : this.isDiving() ? 0.0004F : 0.0015F) * (1.0F + 0.8F * load);
        this.stamina = Math.max(0.0F, this.stamina - cost * (float) IndominusConfig.cearaStaminaCost());
        this.resetFallDistance();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isFlying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.97D));
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;                                       // wings, and hollow bones
    }

    // =========================================================================== what it goes for

    /**
     * Fish and small prey when hungry (or hurt); whatever angered it or its colony, or stays near its nest after the
     * warning (players: config). It never hunts people, villagers, its own kind or a dinosaur.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof Cearadactylus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isAngryAt(e) || this.provokedBy(e)) return !this.isBaby();
        if (this.isBaby()) return false;
        if (e instanceof Player || e instanceof AbstractVillager) return false;          // (only for the nest: angerAt)
        if (e instanceof IndominusRex r && this.isRival(r)) return false;
        return this.isPrey(e);
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Fish above all; frogs, tadpoles, chicks and rabbits, the young of small animals, the smallest dinosaurs' young. */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof AbstractFish) return IndominusConfig.cearaFishing() && this.canReach(e);
        if (e instanceof Tadpole) return true;
        if (e instanceof IndominusRex r) return r.isBaby() && !r.isAlly(this) && r.getBbWidth() <= 0.45F;
        if (!(e instanceof Animal a)) return false;
        if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) return false;
        if (e instanceof Frog || e instanceof Rabbit || e instanceof Chicken && a.isBaby()) return true;
        return a.isBaby() && e.getBbWidth() <= 0.5F && e.getBbHeight() <= 0.6F;
    }

    /** From the air it reaches what is at the surface of the water, or out in the open. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof AbstractFish) return !e.isUnderWater() || e.getY() > e.level().getSeaLevel() - 2;
        return !e.isUnderWater();
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Cearadactylus && other != this;
    }

    public boolean isAngryAt(@Nullable Entity e) {
        return e != null && this.angerTicks > 0 && e.getUUID().equals(this.angerAt);
    }

    public void angerAt(LivingEntity e, int ticks) {
        this.angerAt = e.getUUID();
        this.angerTicks = Math.max(this.angerTicks, ticks);
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.cearaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.calling) return;
        if (!this.isBaby() && this.callCooldown <= 0 && this.isAngryAt(target)) this.callColony(target);
    }

    /** The colony call: every adult around that isn't busy takes to the air and mobs the enemy. */
    public void callColony(LivingEntity enemy) {
        if (!enemy.isAlive() || enemy instanceof Cearadactylus) return;
        int joined = 0;
        if (IndominusConfig.cearaColonyMobbing()) {
            for (Cearadactylus mate : this.level().getEntitiesOfClass(Cearadactylus.class, this.getBoundingBox().inflate(COLONY_RANGE),
                    t -> t != this && t.isAlive() && !t.isBaby() && t.getTarget() == null)) {
                if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !IndominusConfig.cearaAttackPlayers())) continue;
                if (mate.isSleeping()) mate.wakeUp();
                mate.angerAt(enemy, 600);
                mate.calling = true;
                try {
                    mate.setTarget(enemy);
                } finally {
                    mate.calling = false;
                }
                mate.callCooldown = 200;
                joined++;
            }
        }
        this.screech();
        ModLog.info("{} CALLS - the colony mobs {} ({} join)", ModLog.who(this), ModLog.who(enemy), joined);
    }

    private void screech() {
        this.callCooldown = 200 + this.random.nextInt(100);
        if (this.isActionLocked() || this.isFlying()) {
            this.playSound(ModSounds.CEARA_CALL.get(), 2.5F, this.getVoicePitch());
            return;
        }
        this.calling = true;
        try {
            this.playAction(IndominusAction.ROAR);
        } finally {
            this.calling = false;
        }
    }

    // =========================================================================== attacks

    /** On the ground: a lunge with the long jaws (it keeps its distance with that reach). */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isFlying() || !this.onGround()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        if (h > 1.4D && h < 3.2D && target.getY() - this.getY() < 1.5D && this.random.nextInt(4) == 0) {
            this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
            this.setYRot(this.yBodyRot);
            this.setDeltaMovement(dx / h * 0.3D, 0.15D, dz / h * 0.3D);
            this.hasImpulse = true;
            this.startAttack(IndominusAction.BITE, target);
            return true;
        }
        return false;
    }

    /**
     * The end of a dive. Small prey is seized in the rosette; anything bigger gets a stab of the fangs as it sweeps past -
     * and a person a blow that knocks them off balance (slowed for a moment).
     */
    public void diveStrike(LivingEntity target) {
        ModLog.info("{} STRIKES {} from the air", ModLog.who(this), ModLog.who(target));
        this.playSound(ModSounds.CEARA_ATTACK.get(), 1.2F, this.getVoicePitch());
        boolean small = target.getBbWidth() <= 0.6F && target.getBbHeight() <= 0.7F && !(target instanceof Player);
        if (small) {
            this.hurtOne(target, 2.0F, 0.0F);
            if (target instanceof AbstractFish && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.3D, target.getZ(), 14, 0.3D, 0.1D, 0.3D, 0.2D);
            }
            if (!target.isAlive()) {
                this.playAction(IndominusAction.SWALLOW);
                this.onAte();
            }
            return;
        }
        this.hurtOne(target, 1.0F, 0.4F);
        if (target instanceof Player || target instanceof AbstractVillager) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && (target instanceof AbstractFish || target instanceof Tadpole)) this.onAte();
    }

    // =========================================================================== the skim

    public boolean wantsToFish() {
        return !this.isBaby() && IndominusConfig.cearaFishing() && this.fishCooldown <= 0 && this.wantsFood() && this.getCarried() == null;
    }

    /** Where the tip of its jaws is in the skimming pose (a little ahead of and below its chest). */
    public Vec3 jawTip() {
        Vec3 ahead = Vec3.directionFromRotation(0.0F, this.getYRot());
        return this.position().add(ahead.scale(1.5D * this.modelScale() / CEARA_MODEL_SCALE)).add(0.0D, -0.1D, 0.0D);
    }

    /**
     * One tick of a skimming pass: the rosette cuts the water (a wake of splashes); any fish it meets there is snapped
     * up. Returns true on a catch.
     */
    public boolean skimTick() {
        Vec3 tip = this.jawTip();
        if (this.level() instanceof ServerLevel sl && this.tickCount % 2 == 0) {
            sl.sendParticles(ParticleTypes.SPLASH, tip.x, tip.y + 0.05D, tip.z, 4, 0.1D, 0.02D, 0.1D, 0.1D);
            if (this.tickCount % 6 == 0) sl.sendParticles(ParticleTypes.BUBBLE, tip.x, tip.y - 0.2D, tip.z, 3, 0.15D, 0.05D, 0.15D, 0.02D);
        }
        if (this.tickCount % 8 == 0) this.playSound(net.minecraft.sounds.SoundEvents.GENERIC_SPLASH, 0.25F, 1.6F + this.random.nextFloat() * 0.3F);
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class, new AABB(tip, tip).inflate(1.2D, 1.0D, 1.2D),
                f -> f.isAlive() && f.getY() > f.level().getSeaLevel() - 3);
        if (fish.isEmpty()) return false;
        AbstractFish f = fish.get(0);
        f.hurt(this.damageSources().mobAttack(this), 100.0F);
        this.catchFish("snaps up " + ModLog.who(f));
        return true;
    }

    /** The end of a pass with nothing caught: now and then one it saw from above after all. */
    public boolean endSkimPass() {
        if (this.random.nextInt(5) < 2) {
            this.catchFish("snaps up a fish at the end of its pass");
            return true;
        }
        this.fishCooldown = Math.max(this.fishCooldown, 80);
        return false;
    }

    private void catchFish(String what) {
        this.snapTicks = 8;
        this.setFlag(F_SNAP, true);
        this.skimCatches++;
        this.fishCooldown = 500 + this.random.nextInt(700);
        this.playSound(ModSounds.CEARA_ATTACK.get(), 0.9F, this.getVoicePitch() * 1.1F);
        if (this.level() instanceof ServerLevel sl) {
            Vec3 tip = this.jawTip();
            sl.sendParticles(ParticleTypes.SPLASH, tip.x, tip.y + 0.1D, tip.z, 18, 0.3D, 0.1D, 0.3D, 0.25D);
        }
        this.onAte();
        ModLog.info("{} {}", ModLog.who(this), what);
    }

    @Nullable
    public LivingEntity takeEscapeFrom() {
        LivingEntity e = this.escapeFrom;
        this.escapeFrom = null;
        return e;
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        this.snatch().onHurt(source, amount);
        Entity src = source.getEntity();
        if (src instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Cearadactylus)
                && !(attacker instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
            boolean big = attacker.getBbWidth() > this.getBbWidth() * 1.6F && !(attacker instanceof Player);
            if (big) {
                // a big animal: it doesn't fight it - it gets out of reach, into the air
                if (!this.isFlying() && !this.isBaby() && IndominusConfig.cearaFlight()) {
                    this.escapeFrom = attacker;
                    this.takeOff();
                }
            } else {
                this.angerAt(attacker, 600);
                this.setTarget(attacker);
                if (this.callCooldown <= 0) this.callColony(attacker);
            }
        }
        return true;
    }

    // =========================================================================== the colony: the nest, the big predators

    /**
     * Someone near its eggs or chicks: it rears up and screeches at them first (THREAT); still there a few seconds later
     * and it goes for them - from the air, diving again and again (Crichton's aviary) - with the colony.
     */
    private void watchNest() {
        if (this.isBaby() || this.getTarget() != null || !IndominusConfig.cearaAttackPlayers() || (this.tickCount + this.getId()) % 20 != 0) return;
        if (this.warnTicks > 0) this.warnTicks -= 20;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0D),
                pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator())) {
            if (!this.nearNest(p)) continue;
            if (this.warned == null || !this.warned.equals(p.getUUID())) {
                this.warned = p.getUUID();
                this.warnTicks = 100;
                ModLog.info("{} warns {} off its nest", ModLog.who(this), ModLog.who(p));
                if (this.isFlying()) {
                    this.playSound(ModSounds.CEARA_THREAT.get(), 2.0F, this.getVoicePitch());
                } else {
                    this.getLookControl().setLookAt(p, 30.0F, 30.0F);
                    this.setBehaviourState(IndominusState.THREAT);
                    this.playAction(IndominusAction.HISS);
                }
                return;
            }
            if (this.warnTicks <= 0) {
                this.angerAt(p, 900);
                this.setTarget(p);
                this.warned = null;
                return;
            }
        }
    }

    private boolean nearNest(Player p) {
        if (!this.level().getEntitiesOfClass(Cearadactylus.class, p.getBoundingBox().inflate(6.0D), Cearadactylus::isBaby).isEmpty()) return true;
        BlockPos c = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-5, -4, -5), c.offset(5, 4, 5))) {
            if (this.level().getBlockState(q).is(ModBlocks.CEARADACTYLUS_EGG.get())) return q.distSqr(this.blockPosition()) < NEST_RANGE * NEST_RANGE * 4;
        }
        return false;
    }

    /** A big meat-eater coming close on the ground: up and away (it never stands its ground against one). */
    private void watchPredators() {
        if (this.isBaby() || this.isFlying() || this.isSleeping() || !IndominusConfig.cearaFlight() || (this.tickCount + this.getId()) % 20 != 5) return;
        if (this.stamina < 0.3F) return;
        for (IndominusRex r : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(10.0D),
                q -> q.isAlive() && !(q instanceof Cearadactylus) && !q.isBaby() && !q.isHerbivore() && q.getBbWidth() >= 1.2F)) {
            if (r.getTarget() == this || r.distanceToSqr(this) < 36.0D) {
                ModLog.info("{} launches away from {}", ModLog.who(this), ModLog.who(r));
                this.escapeFrom = r;
                this.takeOff();
                return;
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.snapTicks > 0 && --this.snapTicks == 0) this.setFlag(F_SNAP, false);
        if (this.angerTicks > 0 && --this.angerTicks == 0) {
            if (this.getTarget() != null && this.getTarget().getUUID().equals(this.angerAt) && !this.isPrey(this.getTarget())) {
                this.setTarget(null);
            }
            this.angerAt = null;
        }
        if (!this.isFlying()) this.stamina = Math.min(1.0F, this.stamina + (this.perched ? 0.004F : 0.0025F));
        // perched: it stays put, watching (until the flight goal takes it off again)
        if (this.perched) {
            this.perchTicks++;
            if (this.perchSpot != null && this.blockPosition().distSqr(this.perchSpot) > 4 || this.isInWater()) {
                this.perched = false;
                this.perchSpot = null;
            } else if (this.getTarget() == null) {
                this.getNavigation().stop();
            }
        }
        // falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && !this.isBaby() && IndominusConfig.cearaFlight()
                && this.fallDistance > 2.0F && this.getDeltaMovement().y < -0.25D && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isBaby() || !IndominusConfig.cearaFlight() || this.isInWater() && !this.isDiving() && !this.isSkimming()) {
                this.land();
            } else {
                this.steer();
            }
        } else if (this.isSkimming()) {
            this.setSkimming(false);
        }
        this.watchNest();
        this.watchPredators();
        this.snatch().serverTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.snatch().clientTick();
            this.skimO = this.skimV;
            this.skimV = Mth.approach(this.skimV, this.isSkimming() && this.isFlying() ? 1.0F : 0.0F, 0.08F);
            this.snapO = this.snapV;
            this.snapV = this.flag(F_SNAP) ? Math.min(1.0F, this.snapV + 0.34F) : Math.max(0.0F, this.snapV - 0.09F);
        }
    }

    // =========================================================================== the snatch (FlightSnatch)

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
        return IndominusConfig.cearaSnatch() && IndominusConfig.cearaFlight();
    }

    /** It never lifts a person (it weighs about as much as a child's bicycle). */
    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        return !this.isRestTime() && !this.isSkimming();
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    @Nullable
    @Override
    public LivingEntity getCarried() {
        return this.getFirstPassenger() instanceof LivingEntity le ? le : null;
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
        this.playSound(ModSounds.CEARA_ATTACK.get(), 1.3F, this.getVoicePitch());
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.snatch().positionVictim(passenger, callback);                 // in the rosette of fangs
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        this.snatch().onVictimAttached(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.snatch().dismountSpot(passenger);
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        this.snatch().onDeath();
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.cearaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.cearaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.cearaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.cearaArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Cearadactylus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Cearadactylus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Cearadactylus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CEARADACTYLUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Cearadactylus baby = ModEntities.CEARADACTYLUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Cearadactylus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkCearadactylusSpawnRules(EntityType<Cearadactylus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Cearadactylus.class, new AABB(pos).inflate(64.0D)).size() < 8;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        if (this.roost != null) tag.put("Roost", NbtUtils.writeBlockPos(this.roost));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Flying")) {
            this.setFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.stamina = Mth.clamp(tag.getFloat("FlightStamina"), 0.0F, 1.0F);
        NbtUtils.readBlockPos(tag, "Roost").ifPresent(p -> this.roost = p);
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.CEARA_CALL.get() : ModSounds.CEARA_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.CEARA_ATTACK.get();
            case POUNCE -> null;                                                  // (the quad launch: wingbeats)
            case HISS, SNARL, STARTLE -> ModSounds.CEARA_THREAT.get();
            case STOMP, STAGGER -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.CEARA_CHICK.get() : ModSounds.CEARA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.5F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        return this.isBaby() ? ModSounds.CEARA_CHICK.get() : ModSounds.CEARA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CEARA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CEARA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.35F : this.isFemale() ? 1.05F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    // ---- footsteps: light, the step sound of whatever it walks over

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
        return this.stepType().getPitch() * (1.2F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.1F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.2F * this.stepType().getVolume();
    }
}
