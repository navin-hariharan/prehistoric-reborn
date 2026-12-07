package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.QuetzalcoatlusDisplayGoal;
import com.prehistoricreborn.entity.ai.QuetzalcoatlusFlightGoal;
import com.prehistoricreborn.entity.flight.FlightSnatch;
import com.prehistoricreborn.entity.flight.FlightSnatchGoal;
import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchProfile;
import com.prehistoricreborn.entity.flight.SnatchingFlier;
import com.prehistoricreborn.entity.mount.FlyingMount;
import com.prehistoricreborn.entity.mount.FlyingMount.FlightProfile;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Phantom;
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

/**
 * Quetzalcoatlus: the giant azhdarchid pterosaur of the latest Cretaceous - the largest animal ever to fly (~10.5
 * blocks of wingspan, as tall as a giraffe on the ground). Not a dinosaur and not tameable, but it shares the mod's
 * animal base, so eggs, the lab, genes and Jade all work. Its own model on the shared rig (the Pteranodon's
 * pterosaur recipe): the enormous dagger beak, the low crest, the long stiff neck; it walks on all fours on its folded
 * wings.
 * <ul>
 *   <li><b>A terrestrial stalker</b> (Witton &amp; Naish; Prehistoric Planet): it strides across open ground on all
 *       four limbs like a giant stork, head down, and stalks small animals - chickens, rabbits, foxes, the hatchlings
 *       and smallest dinosaurs - stabbing them up with the beak and <b>swallowing them whole</b>. Bigger quarry (a
 *       player, when it is hungry) gets the dagger beak.</li>
 *   <li><b>The quad launch</b>: it vaults into the air off all four limbs - a crouch, a spring off the arms, one
 *       huge downstroke and it is up (no run-up needed).</li>
 *   <li><b>Riding the thermals</b>: by day it soars - circling up a thermal over the warm ground with its wings held
 *       still, then gliding off across country for a hundred blocks and more before it lands to hunt again.</li>
 *   <li><b>Its airspace</b> (Jurassic World Dominion, Chaos Theory): it sees aircraft as rivals. A player flying with
 *       an elytra or riding a Pteranodon is chased down, rammed and <b>knocked out of the sky</b> - the elytra stops
 *       (and is torn), a rider is thrown off the mount. It snatches phantoms out of the air.</li>
 *   <li><b>Crest displays</b>: males meeting a rival draw themselves up, beaks to the sky, wings mantled, and spar
 *       with beak jabs until one walks away; a male shows off his crest to a female the same way. It never fights its
 *       own kind to the death.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}): hungry, it stoops on a sheep, a pig, a goat or a calf out in the open
 *       - or on a player it is hunting - takes it in its enormous beak, carries it up in wide circles and drops it from
 *       a height; a player survives the fall (on half a heart at worst), an animal that dies is fed on where it fell.
 *       (The small stuff it still swallows whole on the ground.) Struggle free by hitting it or pressing sneak.</li>
 *   <li>It takes off to escape a big predator; a hatchling glides down from heights. Not tameable.</li>
 * </ul>
 * Sexes: males are bigger with a tall crest; females smaller with a low one.
 */
public class Quetzalcoatlus extends IndominusRex implements SnatchingFlier, com.prehistoricreborn.entity.mount.TamedFlier,
        net.minecraft.world.entity.OwnableEntity, net.minecraft.world.entity.PlayerRideableJumping {

    public static final String[] VARIANT_NAMES = {"dominion", "northropi", "javelina", "lawsoni"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/quetzalcoatlus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/quetzalcoatlus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: a male stands ~5.2 blocks to the top of the crest, ~1.7 at the hips, ~10.5 blocks of wingspan;
     *  a female ~90 % of that. */
    public static final float MALE_SCALE = 0.6F;
    public static final float FEMALE_SCALE = 0.54F;

    private static final EntityDataAccessor<Byte> DATA_QUETZ = SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_FEMALE = 8, F_DISPLAY = 16, F_THERMAL = 32, F_SWALLOW = 64;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.BYTE);
    /** Tamed (FlierTaming): its owner, and the saddle / sit flags. */
    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_TAME_OWNER =
            SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_TAME_FLAGS = SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.BYTE);
    private static final FlightProfile RIDDEN = new FlightProfile(0.7D, 1.05D, 2.1D, 0.08D, 0.7D, 3600.0D);
    /** The snatch: everything in the dagger beak - a player, a sheep, a goat, a pig, a calf or even a cow (grip point
     *  measured on the model's carrying pose: QuetzalcoatlusPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(1.6F, MALE_SCALE, false, 1.0F,
            2.0F, 2.0F, 130.0F, -18.0F, 1.4D, 14.0D, 1.5D, 0.65D, 34.0D, 0.3F, 1.4F, 0.45F, 4, 3.8D);

    /** Where the flight goal steers it. */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Its home ground: where it hatched (or first stood); its soaring flights range out from here. */
    @Nullable
    private BlockPos home;
    /** Server: flight stamina (soaring and thermals are cheap, flapping costs; it recovers on the ground). */
    private float stamina = 1.0F;
    private int strikeCooldown;
    /** A big predator went for it: take to the air and get away. */
    private int escapeTicks;
    @Nullable
    private LivingEntity escapeFrom;
    /** Ticks its target has been out of its reach / no longer flying (it gives up the airspace chase). */
    private int lostTicks;
    private int swallowIn;
    private int swallowTicks;
    // ---- the crest display
    private int displayTicks;
    private int displayCooldown = 600;
    /** (set in registerGoals, which runs inside the Mob constructor: no initializer here, or it would be wiped) */
    @Nullable
    private QuetzalcoatlusDisplayGoal displayGoal;
    // ---- client: the display pose, smoothed
    public float displayAnim;
    public float displayAnimO;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Quetzalcoatlus(EntityType<? extends Quetzalcoatlus> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        // the huge head high up on the long neck, the neck, the stub of a tail (adult offsets in blocks at the
        // Indominus' scale; QuetzalcoatlusModel: head centre ~79 units ahead and ~119 up)
        this.placePart("head", 5.9F, 7.9F);
        this.placePart("neck", 2.85F, 6.1F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createQuetzalcoatlusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        com.prehistoricreborn.entity.mount.FlierTaming.define(builder, DATA_TAME_OWNER, DATA_TAME_FLAGS);
        builder.define(DATA_STAMINA, 1.0F);
        builder.define(DATA_QUETZ, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        com.prehistoricreborn.entity.mount.FlierPetGoals.addTo(this, this.goalSelector, this.targetSelector);   // (tamed: ridden, sit, follow, defend)
        // no ambushes from cover: it stalks in the open (the shared hunt goal's stalk), or comes down from the sky
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 14.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new QuetzalcoatlusFlightGoal(this));
        this.displayGoal = new QuetzalcoatlusDisplayGoal(this);
        this.goalSelector.addGoal(5, this.displayGoal);
    }

    /** Its crest-display goal (a male starting a meeting invites the other animal through it). */
    @Nullable
    public QuetzalcoatlusDisplayGoal getDisplayGoal() {
        return this.displayGoal;
    }

    // =========================================================================== identity & body

    /** Giraffe-sized: no small dinosaur (a big predator's rival or quarry only when they fight). */
    @Override
    public boolean isSmallDinosaur() {
        return false;
    }

    /** It mates with any adult of its kind (the males display for her). */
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
        return "Quetzalcoatlus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.isSwallowing()) return name + " (swallowing)";
        if (this.isDisplaying()) return name + " (crest display)";
        if (this.isDiving()) return name + " (diving)";
        if (this.isRidingThermal()) return name + " (riding a thermal)";
        if (this.isFlying()) return name + (this.isGliding() ? " (soaring)" : " (flying)");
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

    /** Its wingbeat (the longest wings that ever flew: slow, deep strokes). */
    @Override
    public float wingbeatRate() {
        return 0.55F;
    }

    @Override
    public float modelScale() {
        return (this.isFemale() ? FEMALE_SCALE : MALE_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The male's crest is tall and bright, the female's a low ridge. */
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
        return this.level().isClientSide() ? this.qFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setQFlag(F_FEMALE, !male);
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

    /** Its eyes are 5 blocks up - and it scans the ground from far higher still on the wing. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() ? range * 1.4D : range * 1.1D;
    }

    /** Never sleeps on the wing. */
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

    private boolean qFlag(int f) {
        return (this.entityData.get(DATA_QUETZ) & f) != 0;
    }

    private void setQFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_QUETZ);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_QUETZ, n);
    }

    @Override
    public boolean isFlying() {
        return this.qFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.qFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.qFlag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setQFlag(F_GLIDING, gliding);
    }

    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) {
            this.playSound(ModSounds.TEMP_DIVE.get(), 2.0F, 0.75F + this.random.nextFloat() * 0.1F);
        }
        this.setQFlag(F_DIVING, diving);
    }

    /** Circling up a thermal, wings held still. */
    public boolean isRidingThermal() {
        return this.qFlag(F_THERMAL);
    }

    public void setRidingThermal(boolean thermal) {
        this.setQFlag(F_THERMAL, thermal);
    }

    /** Putting on the crest display (synced: the model's display pose). */
    public boolean isDisplaying() {
        return this.qFlag(F_DISPLAY);
    }

    public void startDisplay(int ticks) {
        this.displayTicks = ticks;
        this.setQFlag(F_DISPLAY, true);
        this.getNavigation().stop();
    }

    public void stopDisplay() {
        this.displayTicks = 0;
        this.setQFlag(F_DISPLAY, false);
    }

    public boolean canDisplay() {
        return IndominusConfig.quetzDisplays() && !this.isBaby() && !this.isFlying() && this.getTarget() == null && !this.isSleeping()
                && !this.isActionLocked() && this.displayCooldown <= 0 && this.escapeTicks <= 0;
    }

    public void setDisplayCooldown(int ticks) {
        this.displayCooldown = ticks;
    }

    public boolean isSwallowing() {
        return this.qFlag(F_SWALLOW);
    }

    // =========================================================================== flight

    public void startFlying() {
        this.setQFlag(F_FLYING, true);
        this.setQFlag(F_GLIDING | F_DIVING | F_THERMAL, false);
        this.setNoGravity(true);
        this.getNavigation().stop();
        if (this.isDisplaying()) this.stopDisplay();
    }

    public void stopFlying() {
        this.setQFlag(F_FLYING | F_GLIDING | F_DIVING | F_THERMAL, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
    }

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
        this.playSound(ModSounds.TEMP_FLAP.get(), 1.6F, (this.isFemale() ? 0.8F : 0.72F) + this.random.nextFloat() * 0.1F);
    }

    /**
     * The quad launch: a crouch on all fours, then it vaults off its arms - one huge downstroke and it is up, no
     * run-up (the way the real giants got airborne). Dust flies; the ground shakes a little under the wingbeat.
     */
    public void takeOff() {
        if (this.isFlying()) return;
        ModLog.debug("{} QUAD LAUNCH", ModLog.who(this));
        this.playAction(IndominusAction.POUNCE);                          // (the crouch and spring, arms thrown forward)
        this.startFlying();
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        Vec3 v = this.getDeltaMovement();
        double up = this.isBaby() ? 0.5D : this.isInWater() ? 1.0D : 1.15D;
        this.setDeltaMovement(v.x + look.x * 0.35D, up, v.z + look.z * 0.35D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.flyTarget = this.position().add(look.scale(6.0D)).add(0.0D, 10.0D, 0.0D);
        this.playFlapSound();
        this.playVanilla("entity.ender_dragon.flap", 1.4F, 0.6F + this.random.nextFloat() * 0.1F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2D, this.getZ(), 24, 1.4D, 0.1D, 1.4D, 0.04D);
            sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1D, this.getZ(), 10, 1.8D, 0.05D, 1.8D, 0.02D);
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

    /** Daylight over dry land: the ground warms and the air rises (no thermals at night, in the rain or over water). */
    public boolean thermalsHere() {
        if (!this.level().isDay() || this.level().isRaining()) return false;
        BlockPos top = BlockPos.containing(this.getX(), this.groundBelow(this.getX(), this.getZ()) - 1, this.getZ());
        return this.level().getFluidState(top).isEmpty();
    }

    /** How strongly a thermal lifts it here: hot, open ground (desert, badlands, savanna) more than cool forest. */
    public double thermalLift() {
        float temp = this.level().getBiome(this.blockPosition()).value().getBaseTemperature();
        return 0.09D + 0.05D * Mth.clamp((temp - 0.5F) / 1.5F, 0.0F, 1.0F);
    }

    /** Its own flight: steers toward the fly target - a big soaring animal glides whenever it can, flaps only to
     *  climb or get going; in a thermal it circles up with the wings held still. Clears the ground. */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.3D * load);              // laden: slower...
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.15D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.45D * load), want.z);   // ...and it climbs slowly
        if (!this.isDiving()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 3.5D && target.y > ground + 2.0D) want = want.add(0.0D, 0.3D, 0.0D);
        }
        boolean thermal = this.isRidingThermal();
        if (this.stamina < 0.05F && want.y > 0.0D && !thermal) want = new Vec3(want.x, -0.05D, want.z);   // worn out: down it comes
        want = com.prehistoricreborn.entity.flight.AirborneHabits.meander(this, want, dist, this.isDiving());   // (a slow weave: no ruler-straight flight)
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.22D : 0.07D;                  // (a huge animal: it turns wide)
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 7.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        boolean glide = !this.isDiving() && load < 0.05F && (thermal || v.y < 0.05D && want.y < 0.1D && v.length() > 0.3D)
                && (thermal || !com.prehistoricreborn.entity.flight.AirborneHabits.flapBout(this));                             // (now and then a few strong beats, then on it glides)
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 22 - Math.round(6.0F * load);
        }
        // stamina: a thermal gives it back, soaring costs next to nothing, flapping costs (more with a load)
        this.setFlightStamina(this.stamina + (thermal ? 0.0006F : glide ? -0.00015F : -0.001F * (1.0F + load)));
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

    // =========================================================================== its airspace (Dominion)

    /** Something flying through its sky: a player gliding on an elytra, or riding a flying mount (the Pteranodon). */
    public static boolean isAircraft(@Nullable Entity e) {
        if (!(e instanceof Player p) || !e.isAlive()) return false;
        if (p.isFallFlying()) return true;
        return p.getVehicle() instanceof FlyingMount mount && mount.isFlying();
    }

    /**
     * The ram: it hits the flier at full tilt with the beak and the leading edge of a wing. An elytra glide is broken
     * off (the elytra torn), a rider is thrown off the flying mount; down they go.
     */
    public void airStrike(LivingEntity target) {
        if (this.strikeCooldown > 0) return;
        this.strikeCooldown = 20;
        if (this.canSwallow(target)) {                                  // a phantom: snatched out of the sky and swallowed
            this.swallow(target);
            return;
        }
        ModLog.info("{} RAMS {} out of the sky", ModLog.who(this), ModLog.who(target));
        this.playSound(ModSounds.QUETZ_ATTACK.get(), 2.6F, this.getVoicePitch());
        this.playVanilla("entity.player.attack.knockback", 1.6F, 0.6F);
        this.hurtOne(target, 1.5F, 1.4F);
        if (target instanceof Player p) {
            boolean knocked = false;
            if (p.isFallFlying()) {
                p.stopFallFlying();
                knocked = true;
                ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
                if (IndominusConfig.quetzBreakElytra() && chest.is(Items.ELYTRA)) chest.hurtAndBreak(40, p, EquipmentSlot.CHEST);
            }
            Entity vehicle = p.getVehicle();
            if (vehicle instanceof FlyingMount mount && mount.isFlying()) {
                mount.allowDismount(true);
                try {
                    p.stopRiding();
                } finally {
                    mount.allowDismount(false);
                }
                if (vehicle instanceof LivingEntity lv) this.hurtOne(lv, 0.8F, 0.8F);
                knocked = true;
            }
            if (knocked) {
                Vec3 away = p.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                away = away.lengthSqr() > 1.0E-4D ? away.normalize() : this.getLookAngle();
                p.setDeltaMovement(away.x * 0.8D, -0.5D, away.z * 0.8D);
                p.hurtMarked = true;
                if (p instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.translatable("message.prehistoricreborn.quetzalcoatlus.knocked_down")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 12, 0.5D, 0.5D, 0.5D, 0.05D);
        }
    }

    // =========================================================================== what it goes for

    /**
     * What flies through its airspace (players with an elytra or on a flying mount) - any time, hungry or not; small
     * animals and the smallest dinosaurs when it is hungry (or hurt); phantoms out of the sky; players on foot only when
     * it is hungry (config); whatever attacks it. Never its own kind (they display instead).
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.taming().spares(e)) return false;                        // its owner, their animals
        if (this.taming().isTame() && e instanceof Player && e != this.getTarget()) return false;   // (only one it defends against)
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (e instanceof Quetzalcoatlus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (isAircraft(e)) {
            return IndominusConfig.quetzAttackAircraft() && !this.isBaby() && !this.isSleeping() && !this.isRetreating()
                    && this.getHealth() >= this.getMaxHealth() * 0.3F;
        }
        if (e instanceof Phantom) return !this.isBaby() && !this.isSleeping() && (this.wantsFood() || this.needsHealing() || this.provokedBy(e));
        if (e.getVehicle() instanceof FlyingMount mount && mount.isFlying()) return false;     // (only the rider is its business)
        return super.isHuntable(e);
    }

    /**
     * A player on foot: on sight ([aggression] carnivoresAttackPlayers, the default); with it off, only when it is hungry
     * (or hurt and needs to eat).
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        return super.canHuntPlayer(entity) && (IndominusConfig.carnivoresAttackPlayers() || this.wantsFood() || this.needsHealing());
    }

    /** Fliers are within its reach: it flies after them. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (isAircraft(e) || e instanceof Phantom) return true;
        return super.canReach(e);
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.quetzAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** It picks no territorial fights with other animals (the big predators leave it alone too, unless it is hurt
     *  by one). */
    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Quetzalcoatlus && other != this;
    }

    // =========================================================================== swallowing prey whole

    /** Small enough to go down whole: never a player, nor another player's pet. */
    public boolean canSwallow(LivingEntity e) {
        if (!IndominusConfig.quetzSwallowWhole() || this.isBaby() || e instanceof Player || !e.isAlive() || !(e instanceof Mob)) return false;
        if (e instanceof OwnableEntity pet && pet.getOwnerUUID() != null) return false;
        if (e instanceof Phantom) return true;
        if (e instanceof IndominusRex r) {
            if (r instanceof Quetzalcoatlus) return false;
            return (r.isBaby() || r.isSmallDinosaur()) && r.getBbWidth() <= 1.0F && r.getBbHeight() <= 1.3F;
        }
        return e.getBbWidth() <= 0.8F && e.getBbHeight() <= 1.0F;
    }

    /** The stab, a toss of the head - and it is gone, whole, down the long throat. */
    private void swallow(LivingEntity prey) {
        ModLog.info("{} SWALLOWS {} whole", ModLog.who(this), ModLog.who(prey));
        this.playSound(ModSounds.QUETZ_ATTACK.get(), 1.4F, this.getVoicePitch());
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.POOF, prey.getX(), prey.getY() + prey.getBbHeight() * 0.5D, prey.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.01D);
        }
        prey.remove(Entity.RemovalReason.KILLED);
        this.onAte();
        this.heal(6.0F);
        this.swallowIn = 6;                                              // (the gulp right after the stab)
        this.swallowTicks = 50;
        this.setQFlag(F_SWALLOW, true);
        if (this.getTarget() == prey) this.setTarget(null);
    }

    /** The beak stab: small prey is swallowed whole; anything bigger gets the dagger. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.BITE && target != null && this.canSwallow(target) && this.canBite(target)) {
            this.swallow(target);
            return;
        }
        super.resolveAttack(action, target);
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
        return IndominusConfig.quetzSnatch();
    }

    @Override
    public boolean snatchesPlayers() {
        return IndominusConfig.quetzSnatchPlayers();
    }

    @Override
    public boolean canSnatchNow() {
        if (this.taming().isTame()) return false;                       // (a tamed one leaves people and pets be)
        return !this.isDisplaying() && this.escapeTicks <= 0 && !this.isSwallowing();
    }

    /** The small stuff (chickens, rabbits...) it still stalks on foot and swallows whole. */
    @Override
    public boolean prefersToSnatch(LivingEntity e) {
        return e instanceof Player || !this.canSwallow(e);
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    /** What it holds in its beak. */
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
        this.playSound(ModSounds.QUETZ_ATTACK.get(), 2.6F, this.getVoicePitch());
    }

    /** Nobody steers it - what it carries least of all. */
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
        this.snatch().positionVictim(passenger, callback);                 // hanging from its beak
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

    /** What it carries hangs from its beak (it doesn't sit). */
    /** Its rider sits; what it carries hangs. */
    @Override
    public boolean shouldRiderSit() {
        return this.getCarried() == null;
    }

    /** A player in its beak can hit it (to struggle free). */
    @Override
    public boolean canRiderInteract() {
        return this.getCarried() != null;
    }

    @Override
    public void die(DamageSource source) {
        this.snatch().onDeath();                                          // (what it carries falls - a player survives it)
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
                    new com.prehistoricreborn.entity.mount.FlierTaming.Settings(this::isFood, IndominusConfig::flymountQuetzTaming,
                            IndominusConfig::flymountQuetzRiding, 6, 9, 4.6D, 4.45D, 0.42D));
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
        this.snatch().onHurt(source, amount);                           // (blows from what it carries loosen its grip)
        if (this.isDisplaying()) this.stopDisplay();
        // a big predator on the ground: it takes to the air and gets away (it would rather fly than fight)
        if (source.getEntity() instanceof IndominusRex predator && !(predator instanceof Quetzalcoatlus) && !this.isFlying()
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
            this.displayAnim = Mth.approach(this.displayAnim, this.isDisplaying() ? 1.0F : 0.0F, 0.08F);
            this.snatch().clientTick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.taming().serverTick()) return;                         // a rider flies it
        if (this.home == null) this.home = this.blockPosition();
        if (this.strikeCooldown > 0) this.strikeCooldown--;
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.escapeTicks > 0 && --this.escapeTicks == 0) this.escapeFrom = null;
        if (this.swallowIn > 0 && --this.swallowIn == 0) {
            this.playAction(IndominusAction.SWALLOW);
            this.playVanilla("entity.generic.eat", 1.2F, 0.5F);
        }
        if (this.swallowTicks > 0 && --this.swallowTicks == 0) this.setQFlag(F_SWALLOW, false);
        this.snatch().serverTick();
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setQFlag(F_DISPLAY, false);
        // the airspace chase is over once its quarry is down (unless it is food too, or it fought back)
        LivingEntity t = this.getTarget();
        if (t != null && !this.isHuntable(t)) {
            if (++this.lostTicks > 60) {
                ModLog.debug("{} lets {} go", ModLog.who(this), ModLog.who(t));
                this.setTarget(null);
                this.lostTicks = 0;
            }
        } else {
            this.lostTicks = 0;
        }
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && this.fallDistance > 3.0F
                && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isInWater() && !this.isDiving()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.3D, 0.0D));   // it beats up off the water
            }
            this.steer();
        } else if (this.stamina < 1.0F) {
            this.setFlightStamina(this.stamina + (this.isSleeping() ? 0.003F : 0.0012F));   // (its breath back on the ground)
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.quetzNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.quetzMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.quetzAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.quetzArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Quetzalcoatlus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Quetzalcoatlus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Quetzalcoatlus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.QUETZALCOATLUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Quetzalcoatlus baby = ModEntities.QUETZALCOATLUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Quetzalcoatlus q && this.random.nextBoolean() ? q.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            baby.home = this.home;
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkQuetzalcoatlusSpawnRules(EntityType<Quetzalcoatlus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                        BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Quetzalcoatlus.class, new AABB(pos).inflate(128.0D)).size() < 3;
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
        this.setQFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setQFlag(F_FLYING, true);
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
            case ROAR -> this.isFlying() ? ModSounds.QUETZ_CALL.get() : ModSounds.QUETZ_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.QUETZ_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.QUETZ_THREAT.get();
            case POUNCE, STOMP, STAGGER, SWALLOW -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.QUETZ_CHICK.get() : ModSounds.QUETZ_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        if (this.isBaby()) return ModSounds.QUETZ_CHICK.get();
        if (this.isDisplaying()) return ModSounds.QUETZ_THREAT.get();
        return this.isFlying() && this.random.nextInt(3) == 0 ? ModSounds.QUETZ_CALL.get() : ModSounds.QUETZ_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.QUETZ_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.QUETZ_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.6F;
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
        return this.stepType().getPitch() * (0.8F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.22F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.2F * this.stepType().getVolume();
    }
}
