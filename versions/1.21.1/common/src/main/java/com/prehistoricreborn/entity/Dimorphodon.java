package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.DimorphodonClimbGoal;
import com.prehistoricreborn.entity.ai.DimorphodonFlightGoal;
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
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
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
 * Dimorphodon: the little pterosaur of the Early Jurassic Dorset coast (Mary Anning found the first at Lyme Regis in
 * 1828) - not a dinosaur, a flying reptile, but it shares the mod's animal base, so eggs, the lab, genes and Jade all
 * work. Its own model on the Pteranodon's pterosaur rig: a huge, deep, narrow "puffin" head opened up by great windows
 * in the skull, two kinds of teeth (long fangs at the front, small lancets behind: "two-form tooth"), a ruff of
 * pycnofibres, a long stiff tail ending in a diamond vane, three big hooked claws on each hand. ~1.5 blocks of
 * wingspan; on the ground it scrambles on all fours on its folded wings.
 * <ul>
 *   <li><b>A climber</b> (real life: its big hooked hand and foot claws): it goes up tree trunks, cliffs and walls, and
 *       clings to them - on the side of a trunk or a cliff face, watching the ground - and roosts there, hanging on, through
 *       the hours it rests (DimorphodonClimbGoal).</li>
 *   <li><b>Short, frantic flights</b> (real life; Jurassic World's lore: weak wings, made for bursts): it flies from perch
 *       to perch, launching best from height. Flapping wears it out fast (flight stamina); it must land or cling to get
 *       its breath back. Out of breath it glides down. It rides in the wake of a flying Pteranodon, which costs it
 *       far less (DimorphodonFlightGoal).</li>
 *   <li><b>A snap-feeder</b> (real life: a fast-closing jaw for insects and small animals): bees, silverfish,
 *       endermites, frogs, rabbits, chickens, the young of other animals, and fish - it drops from a perch over water
 *       to snatch one at the surface.</li>
 *   <li><b>The flock</b> (Jurassic World: the Main Street attack): gregarious and loud; its shrill warning cry rallies
 *       every Dimorphodon around, and the swarm mobs the threat - diving again and again, pecking and raking with its
 *       claws, knocking people down with feet-first tackles, now and then lifting one off its feet before dropping it.
 *       It joins a Pteranodon colony's attack when one is going on (the feeding frenzy).</li>
 *   <li><b>Nesting colonies</b> (Camp Cretaceous): come near its eggs or chicks and it rears up and screeches; keep
 *       coming and the whole flock is on you. A parent backs off when a big animal steps in between.</li>
 *   <li><b>Fragile</b>: a hit while it is in the air - an arrow, a snowball - knocks it out of the sky, stunned for a
 *       moment.</li>
 *   <li><b>Crepuscular</b>: most active at dawn and dusk; it rests through the middle of the day and the dead of night.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}), scaled down: hungry, it swoops on a chick, a rabbit, a frog, a kitten,
 *       a cat or a fox out in the open, carries it off in its jaws (the heavier ones in its feet, flapping hard) and drops
 *       it from a height, then lands on the kill and feeds. Never players, never someone's pet.</li>
 * </ul>
 * Not tameable (only the small pets and the Pteranodon are); lab-made only.
 */
public class Dimorphodon extends IndominusRex implements SnatchingFlier {

    public static final String[] VARIANT_NAMES = {"aviary", "puffin", "lias", "canopy"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dimorphodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dimorphodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: ~0.2 blocks at the hips on all fours, ~1.5 blocks of wingspan, ~1.1 from snout to vane. */
    public static final float DIMORPH_MODEL_SCALE = 0.075F;
    public static final double FLOCK_RANGE = 32.0D;
    /** How close you may come to its eggs or chicks before it warns you off (and then the flock comes). */
    public static final double NEST_RANGE = 8.0D;

    private static final EntityDataAccessor<Byte> DATA_DIMO = SynchedEntityData.defineId(Dimorphodon.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_CLINGING = 8;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Dimorphodon.class, EntityDataSerializers.BYTE);
    /** The snatch, scaled down: small animals only - chicks, rabbits and frogs in its jaws, a cat or a fox in its feet
     *  (grip points measured on the model's carrying poses: DimorphodonPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.27F, DIMORPH_MODEL_SCALE, true, 0.45F,
            5.3F, 1.8F, 38.0F, 11.0F, 0.35D, 5.0D, 0.8D, 0.4D, 20.0D, 0.5F, 0.8F, 0.0F, 2, 0.15D);

    /** Where the flight goal steers it. */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.5D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Flight stamina 0..1 (server): flapping burns it fast, gliding slowly, riding a Pteranodon's wake hardly at all. */
    private float stamina = 1.0F;
    private boolean inWake;
    // ---- clinging to a trunk / a cliff face
    @Nullable
    private Vec3 clingPos;
    private Direction clingFace = Direction.NORTH;
    private int clingTicks;
    // ---- the flock's anger
    @Nullable
    private UUID angerAt;
    private int angerTicks;
    private int callCooldown;
    private boolean calling;
    // ---- knocked out of the sky
    private int stunTicks;
    // ---- nest watch
    @Nullable
    private UUID warned;
    private int warnTicks;
    private int fishCooldown = 400;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Dimorphodon(EntityType<? extends Dimorphodon> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        // the big head on the short neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.9F, 5.6F);
        this.placePart("neck", 2.25F, 5.2F);
        this.placePart("tail_base", -1.1F, 3.6F);
        this.placePart("tail_mid", -4.1F, 4.0F);
        this.placePart("tail_tip", -7.1F, 4.35F);
    }

    public static AttributeSupplier.Builder createDimorphodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DIMO, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes from cover: it watches from a perch and drops on its quarry from there (the flight goal)
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 7.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new DimorphodonFlightGoal(this));
        this.goalSelector.addGoal(2, new DimorphodonClimbGoal(this));
    }

    /** A climber: its paths may go straight up trunks and walls (like a spider's). */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    // =========================================================================== identity & body

    /** Small: prey for the big predators, never their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts small things when hungry and only mobs what threatens it, its flock or its nest. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** A colony animal: any adult of its kind is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Dimorphodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.stunTicks > 0) return name + " (stunned)";
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.isDiving()) return name + " (diving)";
        if (this.isFlying()) return name + (this.isGliding() ? " (gliding)" : " (flying)");
        return this.isClinging() ? name + " (clinging)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    /** Its wingbeat (short wings: quick, flickering beats). */
    @Override
    public float wingbeatRate() {
        return 1.5F;
    }

    @Override
    public float modelScale() {
        return DIMORPH_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** On the ground it scrambles on all fours, on the knuckles of its folded wings. */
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

    /** It sees far from a perch or on the wing. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() || this.isClinging() ? range * 1.25D : range;
    }

    /**
     * Crepuscular: busiest at dawn and dusk; it rests through the middle of the day and the dead of the night (never on
     * the wing). (0 = sunrise, 6000 = noon, 12000 = sunset, 18000 = midnight)
     */
    @Override
    public boolean isRestTime() {
        if (this.isFlying()) return false;
        long t = this.level().getDayTime() % 24000L;
        return t > 3500L && t < 9000L || t > 15500L && t < 20500L;
    }

    // =========================================================================== flags

    private boolean dimoFlag(int f) {
        return (this.entityData.get(DATA_DIMO) & f) != 0;
    }

    private void setDimoFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_DIMO);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_DIMO, n);
    }

    @Override
    public boolean isFlying() {
        return this.dimoFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.dimoFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.dimoFlag(F_DIVING);
    }

    public boolean isClinging() {
        return this.dimoFlag(F_CLINGING);
    }

    public void setGliding(boolean gliding) {
        this.setDimoFlag(F_GLIDING, gliding);
    }

    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 0.6F, 1.6F + this.random.nextFloat() * 0.2F);
        this.setDimoFlag(F_DIVING, diving);
    }

    public boolean isStunned() {
        return this.stunTicks > 0;
    }

    // =========================================================================== flight

    public float getFlightStamina() {
        return this.stamina;
    }

    /** It rides in a flying Pteranodon's wake: hardly any effort (set every tick by the flight goal). */
    public void setInWake(boolean wake) {
        this.inWake = wake;
    }

    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.35F, 1.7F + this.random.nextFloat() * 0.25F);
    }

    /**
     * A hunter (it still goes to see what made a noise), but a blast or a lit fuse close by flushes it into the air first
     * (it lands again - DimorphodonFlightGoal), as a startled flock of birds does.
     */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, com.prehistoricreborn.entity.sound.SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || this.isBaby() || this.isFlying() || this.isSleeping() || this.getTarget() != null
                || this.isStunned() || this.isNoAi() || !this.isAlive() || !IndominusConfig.dimorphFlight()) return;
        double d2 = this.distanceToSqr(pos);
        if (kind == com.prehistoricreborn.entity.sound.SoundKind.EXPLOSION && d2 < 48.0D * 48.0D
                || kind == com.prehistoricreborn.entity.sound.SoundKind.FUSE && d2 < 8.0D * 8.0D) {
            this.takeOff();
        }
    }

    /** Up it goes: a leap and a flurry of wingbeats from the ground - or, from a trunk or a cliff, it just lets go and
     *  opens its wings (much cheaper). */
    public void takeOff() {
        if (this.isFlying()) return;
        boolean fromHeight = this.isClinging() || this.getY() - this.groundBelow(this.getX(), this.getZ()) > 2.5D;
        ModLog.debug("{} TAKES OFF{}", ModLog.who(this), fromHeight ? " from its perch" : "");
        Vec3 out = this.isClinging() ? Vec3.atLowerCornerOf(this.clingFace.getOpposite().getNormal()) : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.stopCling();
        this.getNavigation().stop();
        this.setDimoFlag(F_FLYING, true);
        this.setDimoFlag(F_GLIDING, fromHeight);
        this.setDimoFlag(F_DIVING, false);
        this.setNoGravity(true);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x + out.x * 0.2D, fromHeight ? 0.05D : 0.5D, v.z + out.z * 0.2D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.stamina -= fromHeight ? 0.02F : 0.12F;
        this.flyTarget = this.position().add(out.scale(4.0D)).add(0.0D, fromHeight ? 0.0D : 3.0D, 0.0D);
    }

    /** Falling (knocked off a ledge, let go of a trunk): the wings open and it glides. */
    public void catchAir() {
        this.stopCling();
        this.setDimoFlag(F_FLYING, true);
        this.setDimoFlag(F_GLIDING, true);
        this.setDimoFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.resetFallDistance();
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = new Vec3(v.x, 0.0D, v.z);
        Vec3 ahead = flat.lengthSqr() > 1.0E-3D ? flat.normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.2D, Math.max(v.y, -0.2D), v.z + ahead.z * 0.2D);
        this.flyTarget = this.position().add(ahead.scale(6.0D)).add(0.0D, -1.0D, 0.0D);
        this.flySpeed = 0.45D;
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
        this.setDimoFlag(F_FLYING | F_GLIDING | F_DIVING, false);
        this.setNoGravity(this.isClinging());
        this.flyTarget = null;
        this.inWake = false;
        this.resetFallDistance();
    }

    public void setFlyTarget(Vec3 target, double speed) {
        this.flyTarget = target;
        this.flySpeed = speed;
    }

    /** How hard flying is for it (1: the Dimorphodon's short, frantic flights; a better flier built on it: less). */
    protected float flightCostScale() {
        return 1.0F;
    }

    public int groundBelow(double x, double z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    /** Its own flight: steers toward the fly target - a flurry of wingbeats to climb or speed up, gliding level or down;
     *  it clears the ground and climbs over what is in its way (the Mutadon's and the Pteranodon's flight). */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(3.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.35D * load);             // laden: slower...
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.1D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.5D * load), want.z);   // ...and it climbs slowly
        if (!this.isDiving()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 1.5D && target.y > ground + 1.0D) want = want.add(0.0D, 0.2D, 0.0D);
        }
        if (this.stamina < 0.05F && want.y > -0.08D) want = new Vec3(want.x, -0.1D, want.z);    // worn out: down it comes
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.3D : 0.14D;                     // small and agile: it turns on a wingtip
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.25D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 18.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // short wings, hard work: it flaps much of the time and glides only going down
        boolean glide = !this.isDiving() && load < 0.05F && (this.inWake || v.y < -0.02D && want.y < 0.02D && v.length() > 0.2D);
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 7 - Math.round(2.0F * load);                 // laden: a frantic flurry
        }
        float cost = (this.inWake ? 0.0003F : glide ? 0.0008F : this.isDiving() ? 0.0008F : 0.0025F) * (1.0F + 0.8F * load);
        this.stamina = Math.max(0.0F, this.stamina - cost * (float) IndominusConfig.dimorphStaminaCost() * this.flightCostScale());
        this.resetFallDistance();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isFlying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.96D));
            return;
        }
        if (this.isClinging()) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;                                       // wings, and a few kilograms
    }

    // =========================================================================== climbing & clinging

    @Override
    public boolean onClimbable() {
        return this.isWallClimbing() || super.onClimbable();
    }

    /** Grabs hold of the trunk / cliff face {@code face} points into, here, and hangs on (no gravity, holding still). */
    public void startCling(Vec3 where, Direction face) {
        if (this.isFlying()) this.land();
        this.clingPos = where;
        this.clingFace = face;
        this.clingTicks = 0;
        this.setDimoFlag(F_CLINGING, true);
        this.setWallClimbing(true);
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.setPos(where.x, where.y, where.z);
        float yaw = face.toYRot();
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.resetFallDistance();
        BlockPos held = BlockPos.containing(where).relative(face);
        BlockState wall = this.level().getBlockState(held);
        this.playSound(com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(wall, this.level(), held, this).getStepSound(), 0.3F, 1.5F);
        ModLog.debug("{} clings to {} at {}", ModLog.who(this), wall.getBlock().getName().getString(), held.toShortString());
    }

    /** Lets go (it drops: a fall opens its wings, see customServerAiStep). */
    public void stopCling() {
        if (!this.isClinging()) return;
        this.setDimoFlag(F_CLINGING, false);
        this.setWallClimbing(false);
        this.setNoGravity(this.isFlying());
        this.clingPos = null;
    }

    public int getClingTicks() {
        return this.clingTicks;
    }

    /** Can it hang on to this block? A tree trunk, or a solid face of rock, earth, a wall (not leaves, not glass). */
    public boolean grippable(BlockPos pos) {
        BlockState s = this.level().getBlockState(pos);
        if (s.is(BlockTags.LOGS)) return true;
        if (s.is(BlockTags.LEAVES) || s.isAir() || !s.getFluidState().isEmpty()) return false;
        return s.isCollisionShapeFullBlock(this.level(), pos) && s.getDestroySpeed(this.level(), pos) >= 0.5F
                && !com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(s, this.level(), pos, this).equals(net.minecraft.world.level.block.SoundType.GLASS);
    }

    /**
     * A spot to cling to near {@code around}: open air right beside a trunk or a cliff / wall face, 2-10 blocks above the
     * ground below it, with the face at least three blocks tall (a real trunk or wall, not a single block). Returns the
     * spot (where it hangs) and the direction from it into the face, or null.
     */
    @Nullable
    public ClingSpot findClingSpot(BlockPos around, int range) {
        ClingSpot best = null;
        double bestScore = -1.0E9D;
        for (int i = 0; i < 40; i++) {
            int x = around.getX() + this.random.nextInt(range * 2 + 1) - range;
            int z = around.getZ() + this.random.nextInt(range * 2 + 1) - range;
            int ground = this.groundBelow(x, z);
            int y = ground + 2 + this.random.nextInt(8);
            BlockPos air = new BlockPos(x, y, z);
            if (!this.level().getBlockState(air).getCollisionShape(this.level(), air).isEmpty()) continue;
            if (!this.level().getFluidState(air).isEmpty()) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos face = air.relative(d);
                if (!this.grippable(face) || !this.grippable(face.below()) || !this.grippable(face.below(2)) && !this.grippable(face.above())) continue;
                // open below it (it watches the ground and can drop off), the ground some way down
                int below = 0;
                while (below < 12 && this.level().getBlockState(air.below(below + 1)).getCollisionShape(this.level(), air.below(below + 1)).isEmpty()) below++;
                if (below < 2) continue;
                double score = Math.min(below, 8) + (this.level().getBlockState(face).is(BlockTags.LOGS) ? 1.5D : 0.0D)
                        - 0.08D * Math.sqrt(air.distSqr(this.blockPosition())) + this.random.nextDouble();
                if (score > bestScore) {
                    bestScore = score;
                    Vec3 hang = new Vec3(air.getX() + 0.5D - d.getStepX() * (0.5D - this.getBbWidth() * 0.5D - 0.02D), air.getY(),
                            air.getZ() + 0.5D - d.getStepZ() * (0.5D - this.getBbWidth() * 0.5D - 0.02D));
                    best = new ClingSpot(hang, d, air);
                }
            }
        }
        return best;
    }

    /** Where it hangs, which way the face is from it, and the open block it hangs in. */
    public record ClingSpot(Vec3 pos, Direction face, BlockPos block) {
    }

    /** Climbs what it runs into on foot (like the Scorpios and the Microraptor). */
    private void tickClimb() {
        if (this.isClinging() || this.isFlying()) return;
        boolean climb = IndominusConfig.dimorphClimbing() && this.isAlive() && this.horizontalCollision && !this.isInWater()
                && this.getBehaviourState() != IndominusState.SLEEP && this.stunTicks <= 0;
        if (climb != this.isWallClimbing()) this.setWallClimbing(climb);
    }

    /** Holding on: no slipping, facing the face; it lets go if the trunk is gone. */
    private void tickCling() {
        if (!this.isClinging()) return;
        this.clingTicks++;
        if (this.clingPos == null || !this.grippable(BlockPos.containing(this.clingPos).relative(this.clingFace)) || this.isInWater()) {
            ModLog.debug("{} loses its grip", ModLog.who(this));
            this.stopCling();
            return;
        }
        if (this.position().distanceToSqr(this.clingPos) > 0.01D) this.setPos(this.clingPos.x, this.clingPos.y, this.clingPos.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.setWallClimbing(true);
        this.resetFallDistance();
        float yaw = this.clingFace.toYRot();
        this.setYRot(yaw);
        this.yBodyRot = yaw;
    }

    // =========================================================================== what it goes for

    /**
     * Small prey when hungry (or hurt); whatever angered it or its flock, or comes too near its nest (players: config);
     * whatever a Pteranodon colony nearby is mobbing. Never villagers, never its own kind.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof Dimorphodon) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isAngryAt(e) || this.provokedBy(e)) return !this.isBaby();
        if (this.isBaby()) return false;
        if (e instanceof Player p) return this.goesForPlayer(p);       // (else only when angered: the nest, the flock)
        if (e instanceof AbstractVillager) return false;
        if (e instanceof IndominusRex r && this.isRival(r)) return false;
        return this.isPrey(e);
    }

    private int flockNear = 1;
    private int flockCountedAt = -100;

    /**
     * A player ([aggression] carnivoresAttackPlayers; config attackPlayers): only a flock of them (smallCarnivorePackSize)
     * goes for a healthy one - or any of them once the player is hurt or asleep. Otherwise it keeps its distance.
     */
    private boolean goesForPlayer(Player p) {
        if (!this.attackPlayersConfig()) return false;
        if (this.tickCount - this.flockCountedAt >= 20) {
            this.flockCountedAt = this.tickCount;
            this.flockNear = 1 + this.level().getEntitiesOfClass(Dimorphodon.class, this.getBoundingBox().inflate(16.0D, 8.0D, 16.0D),
                    d -> d != this && this.isSameSpecies(d) && d.isAlive() && !d.isBaby()).size();
        }
        return IndominusRex.smallHunterMayAttack(p, this.flockNear);
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Insects, frogs, rabbits, chickens, the young of other animals, the smallest dinosaurs' young, fish at the surface. */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof AbstractFish) return IndominusConfig.dimorphFishing() && this.canReach(e);
        if (e instanceof Bee || e instanceof Silverfish || e instanceof Endermite || e instanceof Tadpole) return true;
        if (e instanceof IndominusRex r) return r.isBaby() && !r.isAlly(this) && r.getBbWidth() <= 0.45F;
        if (!(e instanceof Animal a)) return false;
        if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) return false;
        if (e instanceof Frog || e instanceof Rabbit || e instanceof Chicken && (a.isBaby() || this.getBbWidth() * 1.2F > e.getBbWidth())) return true;
        return a.isBaby() && e.getBbWidth() <= 0.6F && e.getBbHeight() <= 0.7F;
    }

    /** From the air it reaches what is up high, flying, or at the surface of the water. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof AbstractFish) return !e.isUnderWater() || e.getY() > e.level().getSeaLevel() - 2;
        return !e.isUnderWater();
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;                                                   // it never starts a fight with a dinosaur
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Dimorphodon && other != this;
    }

    public boolean isAngryAt(@Nullable Entity e) {
        return e != null && this.angerTicks > 0 && e.getUUID().equals(this.angerAt);
    }

    /** Angry at it for a while (it was attacked, its nest was threatened, the flock's cry). */
    public void angerAt(LivingEntity e, int ticks) {
        this.angerAt = e.getUUID();
        this.angerTicks = Math.max(this.angerTicks, ticks);
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.dimorphAttackPlayers();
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
        if (!this.isBaby() && this.callCooldown <= 0 && this.isAngryAt(target)) this.callFlock(target);
    }

    /** The shrill warning cry: every adult of the flock around that isn't busy mobs the enemy. */
    public void callFlock(LivingEntity enemy) {
        if (!enemy.isAlive() || enemy instanceof Dimorphodon) return;
        int joined = 0;
        if (IndominusConfig.dimorphFlockMobbing()) {
            for (Dimorphodon mate : this.level().getEntitiesOfClass(Dimorphodon.class, this.getBoundingBox().inflate(FLOCK_RANGE),
                    t -> t != this && this.isSameSpecies(t) && t.isAlive() && !t.isBaby() && t.getTarget() == null && !t.isStunned())) {
                if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !IndominusConfig.dimorphAttackPlayers())) continue;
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
        ModLog.info("{} SHRIEKS - the flock mobs {} ({} join)", ModLog.who(this), ModLog.who(enemy), joined);
    }

    private void screech() {
        this.callCooldown = 200 + this.random.nextInt(100);
        if (this.isActionLocked() || this.isFlying()) {
            this.playSound(ModSounds.DIMORPH_CALL.get(), 2.0F, this.getVoicePitch());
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

    /** On the ground: a short wing-assisted hop and snap at the quarry (the fast-closing jaws of a snap-feeder). */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isFlying() || this.isClinging() || !this.onGround()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        if (h > 1.2D && h < 3.5D && target.getY() - this.getY() < 1.5D && this.random.nextInt(4) == 0) {
            this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
            this.setYRot(this.yBodyRot);
            this.setDeltaMovement(dx / h * 0.35D, 0.3D, dz / h * 0.35D);
            this.hasImpulse = true;
            this.playFlapSound();
            this.startAttack(IndominusAction.POUNCE, target);
            return true;
        }
        return false;
    }

    /**
     * The end of a dive. A small animal (a frog, a bee, a fish, a chick) is snapped up; anything bigger takes a peck and
     * a rake of the claws - and a player or a villager a feet-first tackle that knocks them off balance (slowed for a
     * moment), now and then lifting them clean off their feet before dropping them (Jurassic World's Main Street).
     */
    public void diveStrike(LivingEntity target) {
        ModLog.info("{} STRIKES {} from the air", ModLog.who(this), ModLog.who(target));
        this.playSound(ModSounds.DIMORPH_ATTACK.get(), 1.0F, this.getVoicePitch());
        boolean small = target.getBbWidth() <= 0.7F && target.getBbHeight() <= 0.9F && !(target instanceof Player);
        if (small) {
            this.hurtOne(target, 2.5F, 0.0F);
            if (target instanceof AbstractFish && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.3D, target.getZ(), 12, 0.3D, 0.1D, 0.3D, 0.2D);
            }
            if (!target.isAlive()) {
                this.playAction(IndominusAction.SWALLOW);
                this.onAte();
            }
            return;
        }
        this.hurtOne(target, 1.2F, 0.3F);
        if (IndominusConfig.dimorphTackle() && (target instanceof Player || target instanceof AbstractVillager || target.getBbHeight() <= 2.0F)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
            if (target instanceof Player && this.random.nextInt(4) == 0 && target.onGround()) {
                Vec3 v = target.getDeltaMovement();
                target.setDeltaMovement(v.x * 0.5D, 0.55D, v.z * 0.5D);        // up off its feet - and dropped
                target.hurtMarked = true;
                ModLog.info("{} lifts {} off its feet", ModLog.who(this), ModLog.who(target));
            }
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 1.4D + target.getBbWidth()) {
                this.hurtOne(target, 1.3F, 0.1F);
            }
            if (target != null && !target.isAlive() && this.isPrey(target)) this.onAte();
            return;
        }
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && (target instanceof AbstractFish || target instanceof Bee || target instanceof Silverfish)) this.onAte();
    }

    // =========================================================================== fishing

    public boolean wantsToFish() {
        return !this.isBaby() && IndominusConfig.dimorphFishing() && this.fishCooldown <= 0 && this.wantsFood();
    }

    /** Jaws into the water at the bottom of a short fishing dive: a fish from the surface (a real one if in reach, else
     *  now and then one it saw from above). */
    public boolean scoopFish() {
        this.fishCooldown = 600 + this.random.nextInt(600);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2D, this.getZ(), 14, 0.3D, 0.1D, 0.3D, 0.15D);
        }
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class, this.getBoundingBox().inflate(2.0D, 2.0D, 2.0D),
                LivingEntity::isAlive);
        boolean caught;
        if (!fish.isEmpty()) {
            fish.get(0).hurt(this.damageSources().mobAttack(this), 100.0F);
            caught = true;
        } else {
            caught = this.random.nextInt(5) < 2;
        }
        if (!caught) {
            ModLog.debug("{} misses its fish", ModLog.who(this));
            return false;
        }
        this.playAction(IndominusAction.SWALLOW);
        this.onAte();
        ModLog.info("{} snaps up a fish", ModLog.who(this));
        return true;
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasFlying = this.isFlying();
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        this.snatch().onHurt(source, amount);                           // (blows from what it carries)
        Entity src = source.getEntity();
        // fragile: hit in the air - an arrow, a snowball, a thrown trident - and it tumbles out of the sky, stunned
        if (wasFlying && source.getDirectEntity() instanceof Projectile) {
            ModLog.info("{} is knocked out of the sky", ModLog.who(this));
            this.land();
            this.setNoGravity(false);
            this.stunTicks = 60 + this.random.nextInt(40);
            this.playAction(IndominusAction.STAGGER);
        }
        if (this.isClinging()) this.stopCling();                       // it lets go (and catches the air as it falls)
        if (src instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Dimorphodon)
                && !(attacker instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
            this.angerAt(attacker, 600);
            if (this.stunTicks <= 0) this.setTarget(attacker);
            if (this.callCooldown <= 0) this.callFlock(attacker);
        }
        return true;
    }

    // =========================================================================== the colony: the nest, the big animal, the Pteranodons

    /**
     * Someone near its eggs or chicks: it rears up and screeches at them first (THREAT); if they are still there
     * a few seconds later the whole flock is on them (Camp Cretaceous' nesting grounds).
     */
    private void watchNest() {
        if (this.isBaby() || this.getTarget() != null || !IndominusConfig.dimorphAttackPlayers() || (this.tickCount + this.getId()) % 20 != 0) return;
        if (this.warnTicks > 0) this.warnTicks -= 20;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0D),
                pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator())) {
            if (!this.nearNest(p)) continue;
            if (this.warned == null || !this.warned.equals(p.getUUID())) {
                this.warned = p.getUUID();
                this.warnTicks = 80;
                ModLog.info("{} warns {} off its nest", ModLog.who(this), ModLog.who(p));
                if (this.isClinging() || this.isFlying()) {
                    this.playSound(ModSounds.DIMORPH_THREAT.get(), 1.6F, this.getVoicePitch());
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

    /** Within reach of a Dimorphodon clutch or one of its chicks. */
    private boolean nearNest(Player p) {
        if (!this.level().getEntitiesOfClass(Dimorphodon.class, p.getBoundingBox().inflate(6.0D), Dimorphodon::isBaby).isEmpty()) return true;
        BlockPos c = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-5, -3, -5), c.offset(5, 3, 5))) {
            if (this.level().getBlockState(q).is(ModBlocks.DIMORPHODON_EGG.get())) return q.distSqr(this.blockPosition()) < NEST_RANGE * NEST_RANGE * 4;
        }
        return false;
    }

    /** A big animal steps in between: a parent mobbing someone backs off (Camp Cretaceous: Bumpy). */
    private void checkBigAnimal() {
        LivingEntity t = this.getTarget();
        if (t == null || (this.tickCount + this.getId()) % 10 != 0) return;
        for (IndominusRex big : this.level().getEntitiesOfClass(IndominusRex.class, t.getBoundingBox().inflate(3.0D),
                r -> r.isAlive() && !(r instanceof Dimorphodon) && !r.isBaby() && r.getBbWidth() >= 1.4F && r.getTarget() != t
                        && r.getTarget() != this)) {
            double between = big.distanceToSqr(t);
            if (between < 9.0D && big.distanceToSqr(this) < this.distanceToSqr(t) + 9.0D) {
                ModLog.info("{} backs off from {}: {} stepped in", ModLog.who(this), ModLog.who(t), ModLog.who(big));
                this.angerTicks = 0;
                this.ignoreTarget(t, 400);
                this.setTarget(null);
                this.playAction(IndominusAction.STARTLE);
                return;
            }
        }
    }

    /** A Pteranodon colony mobbing something close by: it joins in (the feeding frenzy). */
    private void joinPteranodons() {
        if (this.isBaby() || this.getTarget() != null || (this.tickCount + this.getId()) % 40 != 0 || this.stunTicks > 0) return;
        for (Pteranodon p : this.level().getEntitiesOfClass(Pteranodon.class, this.getBoundingBox().inflate(24.0D),
                q -> q.isAlive() && !q.isTame() && q.getTarget() != null && q.getTarget().isAlive())) {
            LivingEntity t = p.getTarget();
            if (t instanceof Dimorphodon || t instanceof Pteranodon) continue;
            if (t instanceof Player pl && (pl.isCreative() || pl.isSpectator() || !IndominusConfig.dimorphAttackPlayers())) continue;
            if (t instanceof AbstractVillager || this.random.nextInt(2) != 0) continue;
            ModLog.info("{} joins {}'s attack on {}", ModLog.who(this), ModLog.who(p), ModLog.who(t));
            this.angerAt(t, 400);
            this.setTarget(t);
            return;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.angerTicks > 0 && --this.angerTicks == 0) {
            if (this.getTarget() != null && this.getTarget().getUUID().equals(this.angerAt) && !this.isPrey(this.getTarget())) {
                this.setTarget(null);
            }
            this.angerAt = null;
        }
        if (this.stunTicks > 0) {
            this.stunTicks--;
            this.getNavigation().stop();
            if (this.stunTicks % 20 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.4D, this.getZ(), 3, 0.15D, 0.1D, 0.15D, 0.0D);
            }
        }
        // ---- its breath: back on the ground (or hanging on) it recovers; in the air the flight costs it (steer)
        if (!this.isFlying()) {
            this.stamina = Math.min(1.0F, this.stamina + (this.isClinging() ? 0.004F : 0.003F));
        }
        this.tickClimb();
        this.tickCling();
        // ---- falling (off a ledge, let go of a trunk): it spreads its wings and catches the air
        if (!this.isFlying() && !this.isClinging() && !this.onGround() && !this.isInWater() && !this.isBaby() && this.stunTicks <= 0
                && IndominusConfig.dimorphFlight() && this.fallDistance > 2.0F && this.getDeltaMovement().y < -0.25D
                && !this.isWallClimbing() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isBaby() || !IndominusConfig.dimorphFlight() || this.isInWater() && !this.isDiving()) {
                this.land();
            } else {
                this.steer();
            }
        }
        this.watchNest();
        this.checkBigAnimal();
        this.joinPteranodons();
        this.snatch().serverTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) this.snatch().clientTick();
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
        return IndominusConfig.dimorphSnatch() && IndominusConfig.dimorphFlight();
    }

    /** Far too small to lift a person. */
    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        return this.stunTicks <= 0 && !this.isRestTime();
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    /** What it holds in its jaws or feet. */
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
        this.playSound(ModSounds.DIMORPH_ATTACK.get(), 1.2F, this.getVoicePitch());
    }

    /** Nobody steers it - what it carries least of all. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.snatch().positionVictim(passenger, callback);                 // in its jaws / feet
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
        return IndominusConfig.dimorphNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dimorphMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dimorphAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dimorphArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Dimorphodon && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Dimorphodon;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Dimorphodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DIMORPHODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dimorphodon baby = ModEntities.DIMORPHODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Dimorphodon d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkDimorphodonSpawnRules(EntityType<Dimorphodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Dimorphodon.class, new AABB(pos).inflate(64.0D)).size() < 12;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        if (this.isClinging() && this.clingPos != null) {
            tag.putDouble("ClingX", this.clingPos.x);
            tag.putDouble("ClingY", this.clingPos.y);
            tag.putDouble("ClingZ", this.clingPos.z);
            tag.putInt("ClingFace", this.clingFace.get3DDataValue());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Flying")) {
            this.setDimoFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.stamina = Mth.clamp(tag.getFloat("FlightStamina"), 0.0F, 1.0F);
        if (tag.contains("ClingX")) {
            this.clingPos = new Vec3(tag.getDouble("ClingX"), tag.getDouble("ClingY"), tag.getDouble("ClingZ"));
            Direction d = Direction.from3DDataValue(tag.getInt("ClingFace"));
            this.clingFace = d.getAxis().isHorizontal() ? d : Direction.NORTH;
            this.setDimoFlag(F_CLINGING, true);
            this.setWallClimbing(true);
            this.setNoGravity(true);
        }
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.DIMORPH_CALL.get() : ModSounds.DIMORPH_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.DIMORPH_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.DIMORPH_THREAT.get();
            case STOMP, STAGGER -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.DIMORPH_CHICK.get() : ModSounds.DIMORPH_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.0F;
            default -> super.volumeFor(action) * 0.4F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        return this.isBaby() ? ModSounds.DIMORPH_CHICK.get() : ModSounds.DIMORPH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DIMORPH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DIMORPH_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.9F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : this.isFemale() ? 1.06F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: tiny, the step sound of whatever it scrambles over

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
        return this.stepType().getPitch() * (1.4F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.04F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }

    /** (Scrambling up a trunk: bark crumbs.) */
    public void climbParticles() {
        if (!(this.level() instanceof ServerLevel sl) || this.clingPos == null) return;
        BlockPos held = BlockPos.containing(this.clingPos).relative(this.clingFace);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.level().getBlockState(held)), this.getX(), this.getY() + 0.2D,
                this.getZ(), 4, 0.1D, 0.2D, 0.1D, 0.02D);
    }
}
