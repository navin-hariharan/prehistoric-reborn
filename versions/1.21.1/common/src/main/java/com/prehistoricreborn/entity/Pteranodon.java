package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.PteranodonFlightGoal;
import com.prehistoricreborn.entity.ai.PteranodonPetGoals;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.entity.mount.FlyingMount;
import com.prehistoricreborn.entity.mount.RiddenFlight;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Pteranodon: the big crested pterosaur of the Late Cretaceous seas ("winged and toothless") - not a dinosaur, but it
 * shares the mod's animal base, so eggs, the lab, genes and Jade all work. Its own model on the shared rig: a long
 * toothless beak, the swept-back crest (big on a male, a small rounded one on a female), a short body, long membrane
 * wings carried on the hugely long fourth finger; on the ground it walks on all fours on its folded wings.
 * <ul>
 *   <li><b>Flight</b> (the Mutadon's flight, reworked for a soaring seabird): takes off with a leap and hard wingbeats,
 *       climbs, soars and glides, perches on cliffs, treetops and roofs, and comes back to its roost.</li>
 *   <li><b>Fishing dives</b> (real life - fish fossils in its throat): hungry, it flies out over water and plunges
 *       beak-first to snatch fish from the surface.</li>
 *   <li><b>The snatch</b> (Jurassic Park III, Jurassic World; {@link FlightSnatch}): a wild adult dives at players'
 *       heads and, hungry, at farm animals out in the open; it grabs them - players, pigs, sheep, goats, calves in its
 *       feet, chickens and rabbits in its beak - carries them up and drops them from a height. A player survives the
 *       fall (on half a heart at worst) and is left alone for a while; an animal that dies is fed on where it fell.
 *       Hit it, or press sneak again and again, to struggle free.</li>
 *   <li><b>Colonies</b>: wild ones never fight each other; one that is attacked screeches and the colony mobs the
 *       attacker. Chicks beg and peck at whatever is brought to the roost.</li>
 *   <li><b>A companion and the one flying mount</b>: a hatchling bonds with the player who hatches it; an adult is won
 *       over with fish, fed by hand while it trusts you (it won't go for anyone holding a fish). Tamed: it sits,
 *       follows (flying after you when you get far ahead), defends you, fishes for you near water, and a tamed adult
 *       with a saddle can be ridden and flown - see {@link RiddenFlight} for the controls and stamina. It never
 *       carries its rider into the water.</li>
 * </ul>
 * Sexes: males are bigger with the long crest; females smaller with a short crest.
 */
public class Pteranodon extends IndominusRex implements OwnableEntity, PlayerRideableJumping, FlyingMount, SnatchingFlier {

    public static final String[] VARIANT_NAMES = {"aviary", "niobrara", "tern", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pteranodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pteranodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: a male stands ~1 block at the hips, ~7 blocks of wingspan; a female ~85 % of that. */
    public static final float MALE_SCALE = 0.34F;
    public static final float FEMALE_SCALE = 0.29F;
    public static final double COLONY_RANGE = 40.0D;

    private static final EntityDataAccessor<Byte> DATA_PTERO = SynchedEntityData.defineId(Pteranodon.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Pteranodon.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Pteranodon.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Pteranodon.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_SADDLED = 8, F_SITTING = 16, F_FEMALE = 32;

    private static final FlightProfile PROFILE = new FlightProfile(0.75D, 1.1D, 2.0D, 0.11D, 0.75D, 2400.0D);
    /** The snatch: players, pigs, sheep, goats and calves in its feet; chickens, rabbits and the like in its beak (grip
     *  points measured on the model's carrying poses: PteranodonPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(1.1F, MALE_SCALE, false, 0.3F,
            3.4F, 1.3F, 44.5F, -10.0F, 1.0D, 9.0D, 1.1D, 0.55D, 26.0D, 0.35F, 1.0F, 0.5F, 3, 1.15D);

    private final RiddenFlight riddenFlight = new RiddenFlight(this);
    /** Where the flight goal steers it. */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private int flapSoundIn;
    private boolean caughtAir;
    private boolean perched;
    private int perchTicks;
    /** Its roost: the cliff / treetop it comes back to (and takes prey to, for its chicks). */
    @Nullable
    private BlockPos roost;
    // ---- taming by hand
    @Nullable
    private UUID trustOf;
    private int trust;
    private int trustNeeded;
    // ---- fighting back / defending the owner
    @Nullable
    private UUID angerAt;
    private int angerTicks;
    @Nullable
    private LivingEntity defendTarget;
    private int defendTicks;
    private int callCooldown;
    private int fishCooldown = 600;
    private int fetchCooldown = 2400;
    /** A fish caught for its owner, to be dropped at the owner's feet. */
    private boolean fishForOwner;
    private boolean dismountOk;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;
    private boolean calling;

    public Pteranodon(EntityType<? extends Pteranodon> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.trustNeeded = 3 + this.random.nextInt(4);
        // the long beak and crest up front, the neck, the body; the stubby tail tucked in (adult offsets in blocks at the
        // Indominus' scale)
        this.placePart("head", 4.6F, 4.2F);
        this.placePart("neck", 2.6F, 3.9F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createPteranodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PTERO, (byte) 0);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_STAMINA, 1.0F);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes from cover; it finds its own food (fishing dives, the snatch) - the shared eat goal would have a
        // pet eat the fish it brings
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.goalSelector.addGoal(0, new PteranodonPetGoals.Ridden(this));
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new PteranodonPetGoals.Sit(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 12.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new PteranodonFlightGoal(this));
        this.goalSelector.addGoal(4, new PteranodonPetGoals.FollowOwner(this));
        this.targetSelector.addGoal(0, new PteranodonPetGoals.DefendOwner(this));
    }

    // =========================================================================== identity & body

    /** Small: prey for the big predators on the ground, never their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A colony animal: any adult of its kind is a possible mate. */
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
        return "Pteranodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) name += " (tamed)";
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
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

    /** Its wingbeat (long, narrow sea-going wings: unhurried beats). */
    @Override
    public float wingbeatRate() {
        return 0.75F;
    }

    @Override
    public float modelScale() {
        return (this.isFemale() ? FEMALE_SCALE : MALE_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The female's crest is a small rounded one. */
    @Override
    public float crestScale() {
        return this.isFemale() ? 0.45F : 1.0F;
    }

    /** On the ground it walks on all fours, on the knuckles of its folded wings. */
    @Override
    public boolean knuckleWalks() {
        return true;
    }

    @Override
    public boolean isFemale() {
        return this.level().isClientSide() ? this.pteroFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setPteroFlag(F_FEMALE, !male);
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

    /** It sees far from on high (and from a perch). */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() || this.perched ? range * 1.3D : range;
    }

    /** Never sleeps on the wing - nor with a rider on its back. */
    @Override
    public boolean isRestTime() {
        return !this.isFlying() && !this.isVehicle() && super.isRestTime();
    }

    // =========================================================================== flags

    private boolean pteroFlag(int f) {
        return (this.entityData.get(DATA_PTERO) & f) != 0;
    }

    private void setPteroFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_PTERO);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_PTERO, n);
    }

    @Override
    public boolean isFlying() {
        return this.pteroFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.pteroFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.pteroFlag(F_DIVING);
    }

    @Override
    public void setGliding(boolean gliding) {
        this.setPteroFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving() && !this.isVehicle()) {
            this.playSound(ModSounds.TEMP_DIVE.get(), 1.6F, 1.05F + this.random.nextFloat() * 0.2F);
        }
        this.setPteroFlag(F_DIVING, diving);
    }

    public boolean isSaddled() {
        return this.pteroFlag(F_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.setPteroFlag(F_SADDLED, saddled);
    }

    public boolean isSitting() {
        return this.pteroFlag(F_SITTING);
    }

    public void setSitting(boolean sitting) {
        this.setPteroFlag(F_SITTING, sitting);
        if (sitting) {
            this.getNavigation().stop();
            this.setTarget(null);
        }
    }

    public boolean isPerched() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        this.perched = perched;
        this.perchTicks = 0;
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

    // =========================================================================== flight (its own, and the ridden one)

    @Override
    public void startFlying() {
        this.setPteroFlag(F_FLYING, true);
        this.setPteroFlag(F_GLIDING, false);
        this.setPteroFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.perched = false;
        this.getNavigation().stop();
    }

    @Override
    public void stopFlying() {
        this.setPteroFlag(F_FLYING | F_GLIDING | F_DIVING, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
    }

    /** Server: the exact stamina; the synced copy follows it in steps of 1 % (no packet every tick). */
    private float stamina = 1.0F;

    @Override
    public float getFlightStamina() {
        return this.level().isClientSide() ? this.entityData.get(DATA_STAMINA) : this.stamina;
    }

    @Override
    public void setFlightStamina(float stamina) {
        this.stamina = Mth.clamp(stamina, 0.0F, 1.0F);
        float synced = this.entityData.get(DATA_STAMINA);
        if (Math.abs(this.stamina - synced) >= 0.01F || this.stamina != synced && (this.stamina == 0.0F || this.stamina == 1.0F)) {
            this.entityData.set(DATA_STAMINA, this.stamina);
        }
    }

    @Override
    public FlightProfile flightProfile() {
        double mult = IndominusConfig.pteroStamina();
        return new FlightProfile(PROFILE.cruise(), PROFILE.maxSpeed(), PROFILE.diveSpeed(), PROFILE.climb(), PROFILE.takeOff(),
                PROFILE.staminaTicks() * mult * (this.isFemale() ? 1.15D : 1.0D));
    }

    @Override
    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.1F, (this.isFemale() ? 1.15F : 1.0F) + this.random.nextFloat() * 0.15F);
    }

    @Override
    public void allowDismount(boolean allow) {
        this.dismountOk = allow;
    }

    @Override
    public boolean dismountAllowed() {
        return this.dismountOk;
    }

    /** Leaps up with a few hard wingbeats (its own flight). */
    public void takeOff() {
        if (this.isFlying()) return;
        ModLog.debug("{} TAKES OFF", ModLog.who(this));
        this.startFlying();
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x, this.isInWater() ? 0.8D : 0.6D, v.z);         // (a seabird: it takes off from the water too)
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.flyTarget = this.position().add(this.getLookAngle().multiply(4.0D, 0.0D, 4.0D)).add(0.0D, 7.0D, 0.0D);
    }

    /** Falling: the wings open and it glides. */
    public void catchAir() {
        this.startFlying();
        this.setGliding(true);
        this.resetFallDistance();
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = new Vec3(v.x, 0.0D, v.z);
        Vec3 ahead = flat.lengthSqr() > 1.0E-3D ? flat.normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.25D, Math.max(v.y, -0.25D), v.z + ahead.z * 0.25D);
        this.flyTarget = this.position().add(ahead.scale(8.0D)).add(0.0D, 2.0D, 0.0D);
        this.flySpeed = 0.55D;
        this.caughtAir = true;
        this.playFlapSound();
    }

    public boolean consumeCaughtAir() {
        boolean c = this.caughtAir;
        this.caughtAir = false;
        return c;
    }

    public void land() {
        if (!this.isFlying()) return;
        ModLog.debug("{} LANDS", ModLog.who(this));
        this.stopFlying();
    }

    public void setFlyTarget(Vec3 target, double speed) {
        this.flyTarget = target;
        this.flySpeed = speed;
    }

    public int groundBelow(double x, double z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    /** Its own flight: steers toward the fly target - wingbeats to climb, gliding level or down; it clears the
     *  ground and climbs over what is in its way (as the Mutadon does). */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.35D * load);             // laden: slower...
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.15D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.5D * load), want.z);   // ...and it climbs slowly
        if (!this.isDiving()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 2.5D && target.y > ground + 1.5D) want = want.add(0.0D, 0.25D, 0.0D);
        }
        if (this.getFlightStamina() < 0.05F && want.y > 0.0D) want = new Vec3(want.x, -0.05D, want.z);   // worn out: down it comes
        want = com.prehistoricreborn.entity.flight.AirborneHabits.meander(this, want, dist, this.isDiving());   // (a slow weave: no ruler-straight flight)
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.24D : 0.09D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 10.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // a big soaring animal: it glides whenever it can and flaps only to climb or to get going (laden: it flaps hard)
        boolean glide = !this.isDiving() && load < 0.05F && v.y < 0.04D && want.y < 0.08D && v.length() > 0.3D
                && !com.prehistoricreborn.entity.flight.AirborneHabits.flapBout(this);                             // (now and then a few strong beats, then on it glides)
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 16 - Math.round(5.0F * load);
        }
        // stamina: soaring is cheap, flapping costs (more with a load)
        this.setFlightStamina(this.getFlightStamina() - (glide ? 0.0002F : 0.0012F * (1.0F + load)));
        this.resetFallDistance();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.getControllingPassenger() instanceof Player rider) {
            if (this.riddenFlight.flyingNow()) {
                this.riddenFlight.travel(rider);
                return;
            }
            super.travel(input);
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

    // =========================================================================== riding (saddle, controls)

    /** The saddled owner steers it; nobody else (a carried victim least of all). */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled() && this.isTame() && !this.isBaby() && this.getFirstPassenger() instanceof Player p && this.isOwnedBy(p)) return p;
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.riddenFlight.steerRotation(player);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        if (this.riddenFlight.flyingNow()) return Vec3.ZERO;
        float strafe = player.xxa * 0.5F;
        float forward = player.zza;
        if (forward <= 0.0F) forward *= 0.3F;
        // it won't walk its rider into the water
        if (forward > 0.0F && IndominusConfig.pteroRiding()) {
            BlockPos ahead = BlockPos.containing(this.position().add(this.getLookAngle().multiply(1.6D, 0.0D, 1.6D)));
            if (!this.level().getFluidState(ahead).isEmpty() || !this.level().getFluidState(ahead.below()).isEmpty()
                    && this.level().getBlockState(ahead.below()).getCollisionShape(this.level(), ahead.below()).isEmpty()) {
                forward = 0.0F;
            }
        }
        return new Vec3(strafe, 0.0D, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (player.isSprinting() ? 1.35F : 1.0F);
    }

    @Override
    public boolean canSprint() {
        return true;
    }

    /** The rider sits on its back, between the wings; a carried victim hangs in its feet under the body. */
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 attach = passenger.getVehicleAttachmentPoint(this);
        if (passenger == this.getControllingPassenger() || passenger instanceof Player && this.isTame() && this.isOwnedBy(passenger)) {
            // (the saddle's seat: 4.6 model blocks up on the ground, a little lower and further forward in level flight)
            double forward = (this.isFlying() ? 0.63D : 0.42D) * s;
            double up = (this.isFlying() ? 4.45D : 4.6D) * s;
            callback.accept(passenger, this.getX() - Mth.sin(yaw) * forward - attach.x, this.getY() + up - attach.y,
                    this.getZ() + Mth.cos(yaw) * forward - attach.z);
        } else {
            this.snatch().positionVictim(passenger, callback);              // in its feet / beak (FlightSnatch)
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!(passenger instanceof Player p && this.isTame() && this.isOwnedBy(p))) this.snatch().onVictimAttached(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (passenger == this.getCarried()) return this.snatch().dismountSpot(passenger);
        return super.getDismountLocationForPassenger(passenger);
    }

    /** Its rider sits; what it carries hangs. */
    @Override
    public boolean shouldRiderSit() {
        return this.getCarried() == null;
    }

    /** A player in its grip can hit it (to struggle free). */
    @Override
    public boolean canRiderInteract() {
        return this.getCarried() != null;
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (this.getControllingPassenger() != null) this.riddenFlight.onJumpClient(jumpPower);
    }

    @Override
    public boolean canJump() {
        return this.getControllingPassenger() != null && IndominusConfig.pteroRiding() && this.getFlightStamina() > 0.05F;
    }

    @Override
    public void handleStartJump(int jumpPower) {
        if (this.getControllingPassenger() != null && IndominusConfig.pteroRiding()) this.riddenFlight.onJumpServer(jumpPower);
    }

    @Override
    public void handleStopJump() {
    }

    // =========================================================================== the snatch (FlightSnatch)

    /** What it holds in its feet or beak (a passenger that isn't its rider). */
    @Nullable
    @Override
    public LivingEntity getCarried() {
        Entity first = this.getFirstPassenger();
        if (first instanceof LivingEntity le && first != this.getControllingPassenger()
                && !(first instanceof Player p && this.isTame() && this.isOwnedBy(p))) {
            return le;
        }
        return null;
    }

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
        return IndominusConfig.pteroSnatch();
    }

    @Override
    public boolean snatchesPlayers() {
        return IndominusConfig.pteroSnatchPlayers();
    }

    /** Only a wild adult, with nobody on its back. */
    @Override
    public boolean canSnatchNow() {
        return !this.isTame() && !this.isSitting() && !this.hasFishForOwner() && this.getControllingPassenger() == null;
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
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
        this.playSound(ModSounds.PTERO_CALL.get(), 2.4F, this.getVoicePitch());
    }

    // =========================================================================== taming

    public boolean isTame() {
        return this.entityData.get(DATA_OWNER).isPresent();
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER, Optional.ofNullable(uuid));
    }

    public boolean isOwnedBy(@Nullable Entity e) {
        UUID owner = this.getOwnerUUID();
        return e != null && owner != null && owner.equals(e.getUUID());
    }

    /** Same owner, or both wild. */
    public boolean sameSide(Pteranodon other) {
        UUID a = this.getOwnerUUID(), b = other.getOwnerUUID();
        return a == null && b == null || a != null && a.equals(b);
    }

    public void tame(Player player) {
        this.setOwnerUUID(player.getUUID());
        this.setPersistenceRequired();
        this.setTarget(null);
        this.angerAt = null;
        this.angerTicks = 0;
        this.trust = 0;
        this.trustOf = null;
        this.getNavigation().stop();
        this.endRetreat();
        if (this.getCarried() != null) this.snatch().release("tamed");
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        this.level().broadcastEntityEvent(this, (byte) 7);
        this.playSound(ModSounds.PTERO_AMBIENT.get(), 1.4F, this.getVoicePitch() * 1.1F);
        ModLog.info("{} TAMED by {}", ModLog.who(this), player.getName().getString());
    }

    /** A hatchling bonds with the player who lets it out of its egg (lab) or is close by when it hatches. */
    public void imprintOn(Player player) {
        if (!IndominusConfig.pteroTaming() || this.isTame() || player.isSpectator()) return;
        this.tame(player);
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.pteranodon.imprinted"), true);
    }

    public static boolean isFish(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH)
                || stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return isFish(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean fish = isFish(stack);
        if (this.level().isClientSide()) {
            boolean mine = this.isOwnedBy(player);
            return (fish && !this.isTame()) || mine ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!this.isTame()) {
            if (fish && IndominusConfig.pteroTaming()) return this.feedWild(player, stack);
            return super.mobInteract(player, hand);
        }
        if (!this.isOwnedBy(player)) return InteractionResult.PASS;
        if (fish) {
            if (this.getHealth() < this.getMaxHealth()) {                 // a fish heals it
                stack.consume(1, player);
                this.heal(4.0F);
                this.onAte();
                this.playAction(IndominusAction.SWALLOW);
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);                       // breeding / growing up, as for any animal
        }
        if (stack.is(Items.SADDLE) && !this.isSaddled() && !this.isBaby()) {
            stack.consume(1, player);
            this.setSaddled(true);
            this.playVanilla("entity.horse.saddle", 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.SHEARS) && this.isSaddled() && !this.isVehicle()) {
            this.setSaddled(false);
            this.spawnAtLocation(new ItemStack(Items.SADDLE));
            this.playVanilla("entity.sheep.shear", 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        // saddled: climb on (sneak to make it sit / stand instead)
        if (this.isSaddled() && !this.isBaby() && !player.isSecondaryUseActive() && IndominusConfig.pteroRiding() && !this.isVehicle()) {
            if (this.isFlying()) return InteractionResult.PASS;
            this.setSitting(false);
            this.setTarget(null);
            this.getNavigation().stop();
            player.setYRot(this.getYRot());
            player.setXRot(this.getXRot());
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        boolean sit = !this.isSitting();
        this.setSitting(sit);
        this.playAction(IndominusAction.CHIRP, true);
        player.displayClientMessage(Component.translatable(sit ? "message.prehistoricreborn.pteranodon.sit"
                : "message.prehistoricreborn.pteranodon.follow"), true);
        return InteractionResult.SUCCESS;
    }

    /** A wild one fed a fish by hand: it trusts that player a little more each time - enough fish and it is theirs. */
    private InteractionResult feedWild(Player player, ItemStack stack) {
        if (this.isAngryAt(player) || this.getTarget() == player || this.getCarried() != null) {
            this.level().broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.PASS;                                // not while it's after you
        }
        stack.consume(1, player);
        this.playAction(IndominusAction.SWALLOW);
        this.onAte();
        if (this.trustOf == null || !this.trustOf.equals(player.getUUID())) {
            this.trustOf = player.getUUID();
            this.trust = 0;
        }
        this.trust++;
        if (this.isBaby() || this.trust >= this.trustNeeded) {
            if (!com.prehistoricreborn.platform.Services.PLATFORM.onAnimalTame(this, player)) {
                this.tame(player);
                return InteractionResult.SUCCESS;
            }
        }
        this.level().broadcastEntityEvent(this, (byte) 6);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 6 || id == 7) {
            ParticleOptions p = id == 7 ? ParticleTypes.HEART : ParticleTypes.SMOKE;
            for (int i = 0; i < 7; i++) {
                this.level().addParticle(p, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D),
                        this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.isTame()) {
            if (this.isOwnedBy(entity)) return true;
            if (entity instanceof Pteranodon o && this.sameSide(o)) return true;
            if (entity instanceof OwnableEntity pet && this.getOwnerUUID() != null && this.getOwnerUUID().equals(pet.getOwnerUUID())) return true;
        }
        return super.isAlliedTo(entity);
    }

    /** Defend the owner: go for {@code target} for a while. */
    public void defend(LivingEntity target) {
        if (target == this || this.isOwnedBy(target) || !target.isAlive()) return;
        if (target instanceof Pteranodon o && this.sameSide(o)) return;
        this.defendTarget = target;
        this.defendTicks = 400;
        if (this.isSitting() || this.isVehicle()) return;
        this.setTarget(target);
    }

    public boolean isAngryAt(@Nullable Entity e) {
        return e != null && this.angerTicks > 0 && e.getUUID().equals(this.angerAt);
    }

    // =========================================================================== what it goes for

    /**
     * Wild: small prey when hungry (or hurt), players' heads (config) - but never someone holding out a fish, nor the
     * player it has come to trust; whatever attacks it or its colony. Tamed: only what it is defending its owner from
     * and what attacked it.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isVehicle() && this.getCarried() == null) return false;
        if (e.getVehicle() == this) return false;                       // (what it carries)
        if (this.isOwnedBy(e)) return false;
        if (e instanceof Pteranodon o && (this.sameSide(o) || !this.isTame() && !o.isTame())) {
            return this.isAngryAt(e);
        }
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isAngryAt(e) || this.provokedBy(e)) return true;
        if (this.isTame()) {
            if (e instanceof OwnableEntity pet && this.getOwnerUUID() != null && this.getOwnerUUID().equals(pet.getOwnerUUID())) return false;
            return !this.isSitting() && e == this.defendTarget && this.defendTicks > 0;
        }
        if (this.isBaby()) return false;
        if (e instanceof Player p) {
            if (isFish(p.getMainHandItem()) || isFish(p.getOffhandItem()) || this.trustOf != null && this.trustOf.equals(p.getUUID())) {
                return false;                                           // it is watching the fish
            }
            return this.canHuntPlayer(p) && this.getHealth() >= this.getMaxHealth() * 0.4F;
        }
        if (e instanceof AbstractVillager) return false;
        return this.isPrey(e);
    }

    /** Fish, chickens, rabbits, the young of other animals, the smallest dinosaurs. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || this.isTame()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (entity instanceof AbstractFish) return true;
        if (!HearingRules.isFoodAnimal(entity)) return false;
        if (entity instanceof IndominusRex r && !(r.isBaby() || r.isSmallDinosaur() && dwarfs(this, r))) return false;
        if (entity instanceof IndominusRex r && r.isAlly(this)) return false;
        return entity.getBbWidth() <= 0.9F && entity.getBbHeight() <= 1.3F;
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.pteroAttackPlayers() && !this.isTame();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** From the air it reaches what is high up or near the surface of the water. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof AbstractFish) return !e.isUnderWater() || e.getY() > e.level().getSeaLevel() - 3;
        if (e.isUnderWater()) return false;
        return true;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;                                                   // it never starts a fight with a dinosaur
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Pteranodon o && o != this && this.sameSide(o);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        if (target != null && this.isVehicle() && this.getControllingPassenger() != null) target = null;   // ridden: no fights
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.calling) return;
        if (!this.isTame() && !this.isBaby() && this.callCooldown <= 0 && target instanceof Player) {
            this.screech();
        }
    }

    /** The colony screech: every wild adult around that isn't busy mobs the attacker. */
    public void callColony(LivingEntity enemy) {
        if (this.isTame() || !enemy.isAlive() || enemy instanceof Pteranodon) return;
        int joined = 0;
        for (Pteranodon mate : this.level().getEntitiesOfClass(Pteranodon.class, this.getBoundingBox().inflate(COLONY_RANGE),
                t -> t != this && t.isAlive() && !t.isBaby() && !t.isTame() && t.getTarget() == null && t.getCarried() == null)) {
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.angerAt = enemy.getUUID();
            mate.angerTicks = 600;
            mate.calling = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.calling = false;
            }
            mate.callCooldown = 200;
            joined++;
        }
        this.screech();
        ModLog.info("{} SCREECHES - the colony mobs {} ({} join)", ModLog.who(this), ModLog.who(enemy), joined);
    }

    private void screech() {
        this.callCooldown = 200 + this.random.nextInt(100);
        if (this.isActionLocked() || this.isFlying()) {
            this.playSound(ModSounds.PTERO_CALL.get(), 2.6F, this.getVoicePitch());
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

    /** On the ground it stabs with the long beak (the shared BITE); the special ones happen in the air. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        return false;
    }

    /** The end of a dive: the beak into the quarry's head (the snatch is FlightSnatch's own dive). */
    public void diveStrike(LivingEntity target) {
        if (target instanceof AbstractFish) {                          // a fish: speared and swallowed
            this.hurtOne(target, 4.0F, 0.0F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.3D, target.getZ(), 20, 0.4D, 0.2D, 0.4D, 0.2D);
            }
            if (!target.isAlive()) {
                this.playAction(IndominusAction.SWALLOW);
                this.onAte();
            }
            return;
        }
        ModLog.info("{} STRIKES {} from the air", ModLog.who(this), ModLog.who(target));
        this.playSound(ModSounds.PTERO_ATTACK.get(), 1.6F, this.getVoicePitch());
        this.hurtOne(target, 1.5F, 0.6F);
        if (target instanceof AbstractFish && !target.isAlive()) this.onAte();
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && target instanceof AbstractFish) this.onAte();
    }

    // =========================================================================== fishing

    public boolean wantsToFish() {
        return !this.isBaby() && this.fishCooldown <= 0 && this.getCarried() == null && !this.isVehicle()
                && (this.isTame() ? IndominusConfig.pteroFishing() && this.fetchCooldown <= 0 && !this.isSitting() : this.wantsFood());
    }

    /** Beak into the water at the bottom of a fishing dive: a fish from the surface (a real fish entity if there is
     *  one in reach, else most of the time one it saw from above). */
    public boolean scoopFish() {
        this.fishCooldown = 600 + this.random.nextInt(600);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 30, 0.6D, 0.2D, 0.6D, 0.2D);
            sl.sendParticles(ParticleTypes.FISHING, this.getX(), this.getY() + 0.2D, this.getZ(), 10, 0.4D, 0.1D, 0.4D, 0.05D);
        }
        this.playVanilla("entity.generic.splash", 1.0F, 1.2F);
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class, this.getBoundingBox().inflate(3.0D, 3.0D, 3.0D),
                LivingEntity::isAlive);
        boolean caught;
        if (!fish.isEmpty()) {
            AbstractFish f = fish.get(0);
            f.hurt(this.damageSources().mobAttack(this), 100.0F);
            caught = true;
        } else {
            caught = this.random.nextInt(5) < 3;
        }
        if (!caught) {
            ModLog.debug("{} misses its fish", ModLog.who(this));
            return false;
        }
        this.playAction(IndominusAction.SWALLOW);
        if (this.isTame() && this.fetchCooldown <= 0) {
            this.fishForOwner = true;                                    // it brings this one back
            this.fetchCooldown = 2400 + this.random.nextInt(2400);
            ModLog.info("{} catches a fish for its owner", ModLog.who(this));
        } else {
            this.onAte();
            ModLog.info("{} catches a fish", ModLog.who(this));
        }
        return true;
    }

    public boolean hasFishForOwner() {
        return this.fishForOwner;
    }

    /** Drops the fish it caught at its owner's feet. */
    public void deliverFish() {
        if (!this.fishForOwner) return;
        this.fishForOwner = false;
        this.spawnAtLocation(new ItemStack(this.random.nextInt(3) == 0 ? Items.SALMON : Items.COD));
        this.playAction(IndominusAction.CHIRP, true);
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity src = source.getEntity();
        if (!this.level().isClientSide() && this.isTame() && this.isOwnedBy(src)) return false;   // its owner's blows
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        if (this.perched) this.perched = false;
        // what it carries struggles: blows from it loosen the grip
        this.snatch().onHurt(source, amount);
        if (src instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Pteranodon p && this.sameSide(p))) {
            if (!(attacker instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
                this.angerAt = attacker.getUUID();
                this.angerTicks = 600;
                if (attacker instanceof Player pl2 && this.trustOf != null && this.trustOf.equals(pl2.getUUID())) {
                    this.trust = 0;                                       // so much for trust
                    this.trustOf = null;
                }
                if (this.isSitting()) this.setSitting(false);
                boolean call = this.callCooldown <= 0;                       // (setTarget's screech sets the cooldown)
                if (!this.isVehicle() && attacker != this.getCarried()) this.setTarget(attacker);
                if (call) this.callColony(attacker);
            }
        }
        return true;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.riddenFlight.tickClientTimers();
        if (this.level().isClientSide()) this.snatch().clientTick();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.fetchCooldown > 0) this.fetchCooldown--;
        if (this.perched) this.perchTicks++;
        if (this.angerTicks > 0 && --this.angerTicks == 0) {
            if (this.getTarget() != null && this.getTarget().getUUID().equals(this.angerAt) && this.getTarget() != this.defendTarget) {
                this.setTarget(null);
            }
            this.angerAt = null;
        }
        if (this.defendTicks > 0 && --this.defendTicks == 0) {
            if (this.getTarget() == this.defendTarget && !this.isAngryAt(this.defendTarget)) this.setTarget(null);
            this.defendTarget = null;
        }
        LivingEntity t = this.getTarget();
        if (t != null && (this.isOwnedBy(t) || t.getVehicle() == this || this.isTame() && !this.isHuntable(t))) this.setTarget(null);

        Player rider = this.getControllingPassenger() instanceof Player p ? p : null;
        this.riddenFlight.serverTick(rider);
        if (rider != null) {
            if (this.isSleeping()) this.wakeUp();
            if (this.isFlying() && !IndominusConfig.pteroRiding()) this.land();
            return;                                                       // the rider flies it
        }
        // ---- what it carries (FlightSnatch: a prey riding it outside a snatch, e.g. loaded with it)
        this.snatch().serverTick();
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && !this.isBaby() && this.fallDistance > 3.0F
                && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isBaby()) {
                this.land();
            } else if (this.isInWater() && !this.isDiving()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.3D, 0.0D));   // it beats up off the water
                this.steer();
            } else {
                this.steer();
            }
        }
        // (on the ground it gets its breath back: RiddenFlight#serverTick)
        // ---- a tamed one back from fishing gives its catch to its owner
        if (this.fishForOwner && this.getOwner() != null && !this.isFlying() && this.distanceToSqr(this.getOwner()) < 6.0D * 6.0D) {
            this.deliverFish();
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.pteroNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.pteroMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.pteroAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.pteroArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Pteranodon o && this.oppositeSex(o) && this.sameSide(o);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Pteranodon;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Pteranodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PTERANODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Pteranodon baby = ModEntities.PTERANODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Pteranodon p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            baby.roost = this.roost;
            if (this.isTame()) baby.setOwnerUUID(this.getOwnerUUID());
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkPteranodonSpawnRules(EntityType<Pteranodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Pteranodon.class, new AABB(pos).inflate(96.0D)).size() < 8;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = this.getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Flying", this.isFlying());
        tag.putBoolean("Saddled", this.isSaddled());
        tag.putBoolean("Sitting", this.isSitting());
        tag.putFloat("FlightStamina", this.getFlightStamina());
        tag.putBoolean("FishForOwner", this.fishForOwner);
        if (this.roost != null) {
            tag.putInt("RoostX", this.roost.getX());
            tag.putInt("RoostY", this.roost.getY());
            tag.putInt("RoostZ", this.roost.getZ());
        }
        if (this.trustOf != null) {
            tag.putUUID("TrustOf", this.trustOf);
            tag.putInt("Trust", this.trust);
        }
        tag.putInt("TrustNeeded", this.trustNeeded);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.setPteroFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setPteroFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        this.setSaddled(tag.getBoolean("Saddled"));
        this.setPteroFlag(F_SITTING, tag.getBoolean("Sitting"));
        if (tag.contains("FlightStamina")) this.setFlightStamina(tag.getFloat("FlightStamina"));
        this.fishForOwner = tag.getBoolean("FishForOwner");
        this.roost = tag.contains("RoostX") ? new BlockPos(tag.getInt("RoostX"), tag.getInt("RoostY"), tag.getInt("RoostZ")) : null;
        this.trustOf = tag.hasUUID("TrustOf") ? tag.getUUID("TrustOf") : null;
        this.trust = tag.getInt("Trust");
        if (tag.contains("TrustNeeded")) this.trustNeeded = Math.max(1, tag.getInt("TrustNeeded"));
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            this.snatch().onDeath();                                      // (what it carries falls - a player survives it)
            if (this.isSaddled()) this.spawnAtLocation(new ItemStack(Items.SADDLE));
            this.dismountOk = true;
            this.ejectPassengers();
            this.dismountOk = false;
            if (this.getOwner() instanceof ServerPlayer owner
                    && this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SHOWDEATHMESSAGES)) {
                owner.sendSystemMessage(this.getCombatTracker().getDeathMessage());
            }
        }
        super.die(source);
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.PTERO_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.PTERO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.PTERO_ATTACK.get();
            case STOMP, STAGGER -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PTERO_CHICK.get() : ModSounds.PTERO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.6F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        return this.isBaby() ? ModSounds.PTERO_CHICK.get() : ModSounds.PTERO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PTERO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PTERO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.3F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : this.isFemale() ? 1.08F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    private void playVanilla(String id, float volume, float pitch) {
        SoundEvent sound = com.prehistoricreborn.registry.VanillaSounds.get(id);
        if (sound != null) this.playSound(sound, volume, pitch);
    }

    // ---- footsteps: light, the step sound of whatever it walks on (like the Oviraptor's)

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
        return this.stepType().getPitch() * (1.05F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.08F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.3F * this.stepType().getVolume();
    }
}
