package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.LudodactylusDisplayGoal;
import com.prehistoricreborn.entity.ai.LudodactylusFlightGoal;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Ludodactylus sibbicki: the "toy finger" of the Early Cretaceous Crato Formation of Brazil - an anhanguerian pterosaur
 * of ~4 m wingspan, named because its skull looked just like the old toy Pteranodons that were given teeth (Frey,
 * Martill &amp; Buchy 2003). Not a dinosaur, a flying reptile, but it shares the mod's animal base, so eggs, the lab,
 * genes and Jade all work. Its own model on the shared pterosaur rig (the Pteranodon's recipe): a long, low toothed
 * snout with a slight spoon at the tip, a Pteranodon-like crest swept back from the skull, a low keel under the chin,
 * long membrane wings; on the ground it walks on all fours on its folded wings.
 * <ul>
 *   <li><b>A fisher</b> (real life: a piscivore with a fish-trap of interlocking teeth): hungry, it flies out over water
 *       and plunges at the surface to seize a fish in its jaws - and goes for fish it sees near the surface from the air.</li>
 *   <li><b>The quad launch</b>: it vaults into the air off all four limbs - a crouch, a spring off the folded wings, a
 *       hard downstroke (how pterosaurs really got airborne).</li>
 *   <li><b>Cliffs and coasts</b>: it soars over its range, and comes down to perch on high, open places - preferring a
 *       cliff top or a crag by the water - and to its colony's roost.</li>
 *   <li><b>The crest display</b> (the "toy" show): males show off at the colony - drawn up tall, the head tipped back to
 *       show the crest, toothy jaws agape, a jerky clockwork head-bob - to females and to rival males, who answer in kind
 *       (LudodactylusDisplayGoal). Never a fight: one gives way.</li>
 *   <li><b>The leaf</b> (the holotype has a leaf stuck in its lower jaw - it may have choked on it): now and then one
 *       snaps up a leaf by mistake, then has a fit of hacking coughs and head-shaking until the leaf flies out.</li>
 *   <li><b>The colony</b>: wild ones never fight each other; one that is attacked screeches and the colony mobs the
 *       attacker from the air. Come near its eggs or chicks and it puts on the crest display and screeches - keep coming
 *       and it (and the colony) goes for you.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}), mid-sized: hungry, it swoops on a chicken, a rabbit, a frog, a cat, a
 *       fox or a hatchling out in the open - only what is smaller than itself - carries it off in its toothed jaws and
 *       drops it from a height, then lands to feed. Never players, never anyone's pet.</li>
 * </ul>
 * A mid-sized carnivore: it doesn't hunt players or big animals; it fights back, defends its nest, and is prey for the
 * big predators on the ground. Not tameable, not rideable; lab-made only. Sexes: males are a little bigger with the big
 * crest; females have a small one.
 */
public class Ludodactylus extends IndominusRex implements SnatchingFlier {

    public static final String[] VARIANT_NAMES = {"crato", "sibbick", "toy", "araripe"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ludodactylus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ludodactylus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: a male stands ~0.6 blocks at the hips, ~4 blocks of wingspan (the Pteranodon's ~7 at 0.34); a
     *  female ~90 % of that. */
    public static final float MALE_SCALE = 0.2F;
    public static final float FEMALE_SCALE = 0.18F;
    public static final double COLONY_RANGE = 32.0D;
    /** How close you may come to its eggs or chicks before it warns you off. */
    public static final double NEST_RANGE = 8.0D;
    /** The leaf cough's length (ticks). */
    public static final int COUGH_TICKS = 60;

    private static final EntityDataAccessor<Byte> DATA_LUDO = SynchedEntityData.defineId(Ludodactylus.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_FEMALE = 8, F_DISPLAY = 16, F_COUGH = 32;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Ludodactylus.class, EntityDataSerializers.BYTE);
    /** The snatch, mid-sized: small animals only, always in the toothed jaws (grip point measured on the model's
     *  carrying pose: LudodactylusPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.27F, MALE_SCALE, true, 1.0F,
            -4.0F, 4.5F, 62.5F, 1.5F, 0.6D, 7.0D, 1.0D, 0.5D, 22.0D, 0.4F, 0.9F, 0.0F, 3, 0.8D);

    /** Where the flight goal steers it. */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.6D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Server: flight stamina (soaring is cheap, flapping costs; it recovers on the ground). */
    private float stamina = 1.0F;
    private boolean perched;
    private int perchTicks;
    /** Its roost: the cliff / crag it comes back to (its colony's ground). */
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
    private int fishCooldown = 600;
    // ---- the crest display
    private int displayTicks;
    private int displayCooldown = 600;
    @Nullable
    private LudodactylusDisplayGoal displayGoal;
    public float displayAnim;
    public float displayAnimO;
    // ---- the leaf cough
    private int coughTicks;
    private int coughCooldown = 2400;
    private int coughClient;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Ludodactylus(EntityType<? extends Ludodactylus> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        // the long toothed snout and crest up front, the neck, the body; the stubby tail tucked in (adult offsets in
        // blocks at the Indominus' scale)
        this.placePart("head", 4.4F, 4.2F);
        this.placePart("neck", 2.6F, 3.9F);
        this.placePart("tail_base", -1.2F, 2.9F);
        this.placePart("tail_mid", -1.3F, 2.9F);
        this.placePart("tail_tip", -1.4F, 2.9F);
    }

    public static AttributeSupplier.Builder createLudodactylusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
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
        builder.define(DATA_LUDO, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes from cover: it finds its own food from the air (fishing dives, the snatch)
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 10.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new LudodactylusFlightGoal(this));
        this.displayGoal = new LudodactylusDisplayGoal(this);
        this.goalSelector.addGoal(3, this.displayGoal);
    }

    @Nullable
    public LudodactylusDisplayGoal getDisplayGoal() {
        return this.displayGoal;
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

    /** A natural predator: fish and small animals when hungry; it only fights what threatens it, its colony or its nest. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Ludodactylus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its kill)";
        if (this.isCoughing()) return name + " (coughing up a leaf)";
        if (this.isDisplaying()) return name + " (crest display)";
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
        return (this.isFemale() ? FEMALE_SCALE : MALE_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The female's crest is a small one. */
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
        return this.level().isClientSide() ? this.ludoFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setLudoFlag(F_FEMALE, !male);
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

    /** Never sleeps on the wing. */
    @Override
    public boolean isRestTime() {
        return !this.isFlying() && super.isRestTime();
    }

    // =========================================================================== flags

    private boolean ludoFlag(int f) {
        return (this.entityData.get(DATA_LUDO) & f) != 0;
    }

    private void setLudoFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_LUDO);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_LUDO, n);
    }

    @Override
    public boolean isFlying() {
        return this.ludoFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.ludoFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.ludoFlag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setLudoFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 1.1F, 1.2F + this.random.nextFloat() * 0.2F);
        this.setLudoFlag(F_DIVING, diving);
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

    // ---- the crest display (synced: the model's display pose)

    public boolean isDisplaying() {
        return this.ludoFlag(F_DISPLAY);
    }

    public void startDisplay(int ticks) {
        if (!IndominusConfig.ludoCrestDisplay()) return;
        this.displayTicks = ticks;
        this.setLudoFlag(F_DISPLAY, true);
        this.getNavigation().stop();
    }

    public void stopDisplay() {
        this.displayTicks = 0;
        this.setLudoFlag(F_DISPLAY, false);
    }

    public boolean canDisplay() {
        return IndominusConfig.ludoCrestDisplay() && !this.isBaby() && !this.isFlying() && this.getTarget() == null && !this.isSleeping()
                && !this.isActionLocked() && this.displayCooldown <= 0 && !this.isCoughing() && this.getCarried() == null;
    }

    public void setDisplayCooldown(int ticks) {
        this.displayCooldown = ticks;
    }

    // ---- the leaf cough (synced: the model's cough and the leaf in its jaws)

    public boolean isCoughing() {
        return this.ludoFlag(F_COUGH);
    }

    /** 0..1 through the cough (client: for the model), 0 when not coughing. */
    public float coughProgress(float partialTick) {
        if (!this.isCoughing()) return 0.0F;
        return Mth.clamp((this.coughClient + partialTick) / COUGH_TICKS, 0.001F, 1.0F);
    }

    /** It snaps up a leaf by mistake - and has to cough it up again. */
    public boolean startCough() {
        if (this.isCoughing() || this.isFlying() || this.isBaby() || !IndominusConfig.ludoLeafCough()) return false;
        this.coughTicks = COUGH_TICKS;
        this.coughCooldown = 4800 + this.random.nextInt(6000);
        this.stopDisplay();
        this.getNavigation().stop();
        this.setLudoFlag(F_COUGH, true);
        this.playVanilla("block.azalea_leaves.break", 0.7F, 1.3F);
        ModLog.info("{} gobbles a leaf by mistake - and starts coughing", ModLog.who(this));
        return true;
    }

    /** Where its jaws are (roughly): ahead of it at head height. */
    private Vec3 mouthPos() {
        float s = this.modelScale() / MALE_SCALE;
        Vec3 look = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        return this.position().add(look.scale(0.95D * s)).add(0.0D, 0.75D * s, 0.0D);
    }

    private void tickCough() {
        if (this.coughCooldown > 0) this.coughCooldown--;
        if (this.coughTicks <= 0) {
            // now and then, foraging about on the ground near leaves, it snaps one up by mistake
            if (this.coughCooldown <= 0 && !this.isFlying() && this.onGround() && this.getTarget() == null && !this.isActionLocked()
                    && !this.isSleeping() && this.getCarried() == null && !this.isDisplaying() && (this.tickCount + this.getId()) % 40 == 0
                    && this.random.nextInt(this.leavesNear() ? 6 : 40) == 0) {
                this.startCough();
            }
            return;
        }
        this.coughTicks--;
        int t = COUGH_TICKS - this.coughTicks;
        this.getNavigation().stop();
        if (t == 4 || t == 16 || t == 29) {                                // the three hacking coughs
            this.playSound(ModSounds.LUDO_COUGH.get(), 0.9F, this.getVoicePitch());
        }
        if (t == 46 && this.level() instanceof ServerLevel sl) {           // the head-shake throws the leaf out
            Vec3 m = this.mouthPos();
            BlockState leaf = this.leafState();
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, leaf), m.x, m.y, m.z, 12, 0.15D, 0.1D, 0.15D, 0.15D);
            sl.sendParticles(ParticleTypes.SPIT, m.x, m.y, m.z, 3, 0.05D, 0.05D, 0.05D, 0.05D);
            this.playVanilla("entity.llama.spit", 0.7F, 1.3F);
            ModLog.info("{} coughs the leaf back up", ModLog.who(this));
        }
        if (this.coughTicks == 0) {
            this.setLudoFlag(F_COUGH, false);
            this.playAction(IndominusAction.SHAKE);                       // (a shake-out: done with that)
        }
    }

    /** Leaves (a tree, a bush) close by its head. */
    private boolean leavesNear() {
        BlockPos c = BlockPos.containing(this.mouthPos());
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 2, 2))) {
            if (this.level().getBlockState(q).is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    /** The leaf it coughs up: from the nearest leaves, or an oak's. */
    private BlockState leafState() {
        BlockPos c = BlockPos.containing(this.mouthPos());
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 2, 2))) {
            BlockState s = this.level().getBlockState(q);
            if (s.is(BlockTags.LEAVES)) return s;
        }
        return Blocks.OAK_LEAVES.defaultBlockState();
    }

    // =========================================================================== flight

    public void startFlying() {
        this.setLudoFlag(F_FLYING, true);
        this.setLudoFlag(F_GLIDING, false);
        this.setLudoFlag(F_DIVING, false);
        this.setNoGravity(true);
        this.perched = false;
        this.getNavigation().stop();
    }

    public void stopFlying() {
        this.setLudoFlag(F_FLYING | F_GLIDING | F_DIVING, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
    }

    @Override
    public float getFlightStamina() {
        return this.stamina;
    }

    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.8F, (this.isFemale() ? 1.3F : 1.2F) + this.random.nextFloat() * 0.15F);
    }

    /**
     * The quad launch: a crouch on all fours, then it vaults off its folded wings - a hard downstroke and it is up (the
     * way pterosaurs really took off, no run-up needed). From the water it beats up off the surface the same way.
     */
    @Override
    public void takeOff() {
        if (this.isFlying()) return;
        ModLog.debug("{} QUAD LAUNCH", ModLog.who(this));
        this.stopDisplay();
        this.playAction(IndominusAction.POUNCE);                          // (the crouch and spring, arms thrown forward)
        this.startFlying();
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x + look.x * 0.3D, this.isInWater() ? 0.8D : 0.75D, v.z + look.z * 0.3D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.stamina = Math.max(0.0F, this.stamina - 0.05F);
        this.flyTarget = this.position().add(look.scale(4.0D)).add(0.0D, 7.0D, 0.0D);
        this.playFlapSound();
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(this.isInWater() ? ParticleTypes.SPLASH : ParticleTypes.POOF, this.getX(), this.getY() + 0.1D, this.getZ(),
                    10, 0.5D, 0.05D, 0.5D, 0.03D);
        }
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

    /** Its own flight: steers toward the fly target - wingbeats to climb, gliding level or down; it clears the ground
     *  and climbs over what is in its way (the Pteranodon's flight). */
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
            if (this.getY() - ground < 2.0D && target.y > ground + 1.5D) want = want.add(0.0D, 0.25D, 0.0D);
        }
        if (this.stamina < 0.05F && want.y > 0.0D) want = new Vec3(want.x, -0.05D, want.z);   // worn out: down it comes
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.26D : 0.11D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.3D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // a long-winged ocean soarer: it glides whenever it can and flaps to climb or to get going
        boolean glide = !this.isDiving() && load < 0.05F && v.y < 0.04D && want.y < 0.08D && v.length() > 0.28D;
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 13 - Math.round(4.0F * load);
        }
        this.stamina = Math.max(0.0F, this.stamina - (glide ? 0.0002F : 0.0013F * (1.0F + load)));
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
        return false;                                       // it has wings
    }

    // =========================================================================== what it goes for

    /**
     * Fish and small prey when hungry (or hurt); whatever angered it or its colony, or comes too near its nest. Never
     * villagers, never its own kind; players only when they threaten it, its colony or its nest.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (e.getVehicle() == this) return false;                       // (what it carries)
        if (e instanceof Ludodactylus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isAngryAt(e) || this.provokedBy(e)) return !this.isBaby();
        if (this.isBaby()) return false;
        if (e instanceof Player || e instanceof AbstractVillager) return false;
        if (e instanceof IndominusRex r && this.isRival(r)) return false;
        return this.isPrey(e);
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Fish at the surface; frogs, rabbits, chickens, the young of other animals and the smallest dinosaurs' young. */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof AbstractFish) return IndominusConfig.ludoFishing() && this.canReach(e);
        if (e instanceof Tadpole || e instanceof Frog) return true;
        if (e instanceof IndominusRex r) return r.isBaby() && !r.isAlly(this) && r.getBbWidth() <= 0.6F;
        if (!(e instanceof Animal a)) return false;
        if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) return false;
        if (e instanceof Rabbit || e instanceof Chicken) return true;
        return a.isBaby() && e.getBbWidth() <= 0.7F && e.getBbHeight() <= 0.8F;
    }

    /** From the air it reaches what is up high or at the surface of the water. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e instanceof AbstractFish) return !e.isUnderWater() || e.getY() > e.level().getSeaLevel() - 3;
        return !e.isUnderWater();
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;                                                   // it never starts a fight with a dinosaur
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Ludodactylus && other != this;
    }

    public boolean isAngryAt(@Nullable Entity e) {
        return e != null && this.angerTicks > 0 && e.getUUID().equals(this.angerAt);
    }

    /** Angry at it for a while (it was attacked, its nest was threatened, the colony's screech). */
    public void angerAt(LivingEntity e, int ticks) {
        this.angerAt = e.getUUID();
        this.angerTicks = Math.max(this.angerTicks, ticks);
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.ludoNestDefence();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != null) this.stopDisplay();
        if (this.level().isClientSide() || target == null || target == old || this.calling) return;
        if (!this.isBaby() && this.callCooldown <= 0 && this.isAngryAt(target)) this.callColony(target);
    }

    /** The colony screech: every adult around that isn't busy mobs the enemy. */
    public void callColony(LivingEntity enemy) {
        if (!enemy.isAlive() || enemy instanceof Ludodactylus) return;
        int joined = 0;
        if (IndominusConfig.ludoColonyMobbing()) {
            for (Ludodactylus mate : this.level().getEntitiesOfClass(Ludodactylus.class, this.getBoundingBox().inflate(COLONY_RANGE),
                    t -> t != this && t.isAlive() && !t.isBaby() && t.getTarget() == null && t.getCarried() == null)) {
                if (enemy instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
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
        ModLog.info("{} SCREECHES - the colony mobs {} ({} join)", ModLog.who(this), ModLog.who(enemy), joined);
    }

    private void screech() {
        this.callCooldown = 200 + this.random.nextInt(100);
        if (this.isActionLocked() || this.isFlying()) {
            this.playSound(ModSounds.LUDO_CALL.get(), 2.2F, this.getVoicePitch());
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

    /** On the ground it snaps with the toothed jaws (the shared BITE); the special ones happen in the air. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        return false;
    }

    /** The end of a dive: a fish or a small animal is seized in the teeth; anything bigger takes a raking bite. */
    public void diveStrike(LivingEntity target) {
        ModLog.info("{} STRIKES {} from the air", ModLog.who(this), ModLog.who(target));
        boolean small = target instanceof AbstractFish || target.getBbWidth() <= 0.7F && target.getBbHeight() <= 0.9F && !(target instanceof Player);
        if (small) {
            this.hurtOne(target, 2.5F, 0.0F);
            if (target instanceof AbstractFish && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.3D, target.getZ(), 16, 0.3D, 0.1D, 0.3D, 0.2D);
            }
            if (!target.isAlive()) {
                this.playAction(IndominusAction.SWALLOW);
                this.onAte();
            }
            return;
        }
        this.playSound(ModSounds.LUDO_ATTACK.get(), 1.4F, this.getVoicePitch());
        this.hurtOne(target, 1.3F, 0.4F);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) return;                     // (the quad launch: no strike)
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && (target instanceof AbstractFish || this.isPrey(target))) this.onAte();
    }

    // =========================================================================== fishing

    public boolean wantsToFish() {
        return !this.isBaby() && IndominusConfig.ludoFishing() && this.fishCooldown <= 0 && this.getCarried() == null && this.wantsFood();
    }

    /** Jaws into the water at the bottom of a fishing dive: a fish from the surface (a real fish entity if there is
     *  one in reach, else, often, one it saw from above). */
    public boolean scoopFish() {
        this.fishCooldown = 600 + this.random.nextInt(600);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 24, 0.5D, 0.2D, 0.5D, 0.2D);
            sl.sendParticles(ParticleTypes.FISHING, this.getX(), this.getY() + 0.2D, this.getZ(), 8, 0.3D, 0.1D, 0.3D, 0.05D);
        }
        this.playVanilla("entity.generic.splash", 0.8F, 1.3F);
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class, this.getBoundingBox().inflate(2.5D, 2.5D, 2.5D),
                LivingEntity::isAlive);
        boolean caught;
        if (!fish.isEmpty()) {
            fish.get(0).hurt(this.damageSources().mobAttack(this), 100.0F);
            caught = true;
        } else {
            caught = this.random.nextInt(5) < 3;                         // (the fish-trap teeth rarely miss)
        }
        if (!caught) {
            ModLog.debug("{} misses its fish", ModLog.who(this));
            return false;
        }
        this.playAction(IndominusAction.SWALLOW);
        this.onAte();
        ModLog.info("{} seizes a fish", ModLog.who(this));
        return true;
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        if (this.perched) this.perched = false;
        this.stopDisplay();
        this.snatch().onHurt(source, amount);                           // (blows from what it carries)
        Entity src = source.getEntity();
        if (src instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Ludodactylus)
                && !(attacker instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
            this.angerAt(attacker, 600);
            if (attacker != this.getCarried()) this.setTarget(attacker);
            if (this.callCooldown <= 0) this.callColony(attacker);
        }
        return true;
    }

    // =========================================================================== the nest

    /**
     * Someone near its eggs or chicks: it puts on the crest display at them and screeches (the warning); if they are
     * still there a few seconds later it - and the colony - goes for them.
     */
    private void watchNest() {
        if (this.isBaby() || this.getTarget() != null || !IndominusConfig.ludoNestDefence() || (this.tickCount + this.getId()) % 20 != 0) return;
        if (this.warnTicks > 0) this.warnTicks -= 20;
        boolean warnedStillHere = false;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0D),
                pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator())) {
            if (!this.nearNest(p)) continue;
            if (p.getUUID().equals(this.warned)) warnedStillHere = true;
            if (this.warned == null || !this.warned.equals(p.getUUID())) {
                this.warned = p.getUUID();
                this.warnTicks = 100;
                ModLog.info("{} warns {} off its nest", ModLog.who(this), ModLog.who(p));
                this.getLookControl().setLookAt(p, 30.0F, 30.0F);
                this.playSound(ModSounds.LUDO_THREAT.get(), 1.8F, this.getVoicePitch());
                if (!this.isFlying()) {
                    this.setBehaviourState(IndominusState.THREAT);
                    this.startDisplay(60);
                }
                return;
            }
            if (this.warnTicks <= 0) {
                this.stopDisplay();
                this.angerAt(p, 900);
                this.setTarget(p);
                this.warned = null;
                return;
            }
        }
        if (!warnedStillHere) this.warned = null;                       // (they went away: next time, a fresh warning)
    }

    /** Within reach of a Ludodactylus clutch or one of its chicks. */
    private boolean nearNest(Player p) {
        if (!this.level().getEntitiesOfClass(Ludodactylus.class, p.getBoundingBox().inflate(6.0D), Ludodactylus::isBaby).isEmpty()) return true;
        BlockPos c = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-5, -3, -5), c.offset(5, 3, 5))) {
            if (this.level().getBlockState(q).is(ModBlocks.LUDODACTYLUS_EGG.get())) return q.distSqr(this.blockPosition()) < NEST_RANGE * NEST_RANGE * 4;
        }
        return false;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.displayAnimO = this.displayAnim;
            this.displayAnim = Mth.approach(this.displayAnim, this.isDisplaying() ? 1.0F : 0.0F, 0.1F);
            this.coughClient = this.isCoughing() ? Math.min(this.coughClient + 1, COUGH_TICKS) : 0;
            this.snatch().clientTick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.perched) this.perchTicks++;
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setLudoFlag(F_DISPLAY, false);
        if (this.angerTicks > 0 && --this.angerTicks == 0) {
            if (this.getTarget() != null && this.getTarget().getUUID().equals(this.angerAt) && !this.isPrey(this.getTarget())) {
                this.setTarget(null);
            }
            this.angerAt = null;
        }
        LivingEntity t = this.getTarget();
        if (t != null && t.getVehicle() == this) this.setTarget(null);
        // ---- what it carries (FlightSnatch)
        this.snatch().serverTick();
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.onGround() && !this.isInWater() && !this.isBaby() && IndominusConfig.ludoFlight() && this.fallDistance > 3.0F
                && this.getDeltaMovement().y < -0.3D && !this.isActionLocked() && !this.isPassenger()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isBaby() || !IndominusConfig.ludoFlight()) {
                this.land();
            } else if (this.isInWater() && !this.isDiving()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.3D, 0.0D));   // it beats up off the water
                this.steer();
            } else {
                this.steer();
            }
        } else if (this.stamina < 1.0F) {
            this.stamina = Math.min(1.0F, this.stamina + (this.isSleeping() ? 0.003F : 0.0015F));   // (its breath back)
        }
        this.watchNest();
        this.tickCough();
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
        return IndominusConfig.ludoSnatch() && IndominusConfig.ludoFlight();
    }

    /** Far too small to lift a person. */
    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        return !this.isCoughing() && !this.isDisplaying() && !this.isRestTime();
    }

    @Override
    public void setFlightLoad(float load) {
        this.flightLoad = Mth.clamp(load, 0.0F, 1.0F);
    }

    /** What it holds in its jaws. */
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
        this.playSound(ModSounds.LUDO_ATTACK.get(), 1.6F, this.getVoicePitch());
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
        this.snatch().positionVictim(passenger, callback);                 // in its jaws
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
    public boolean canRiderInteract() {
        return this.getCarried() != null;
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) this.snatch().onDeath();
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.ludoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.ludoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.ludoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.ludoArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Ludodactylus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ludodactylus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ludodactylus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LUDODACTYLUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ludodactylus baby = ModEntities.LUDODACTYLUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ludodactylus l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            baby.roost = this.roost;
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkLudodactylusSpawnRules(EntityType<Ludodactylus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Ludodactylus.class, new AABB(pos).inflate(96.0D)).size() < 8;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        tag.putInt("CoughCooldown", this.coughCooldown);
        if (this.roost != null) {
            tag.putInt("RoostX", this.roost.getX());
            tag.putInt("RoostY", this.roost.getY());
            tag.putInt("RoostZ", this.roost.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setLudoFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setLudoFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.stamina = Mth.clamp(tag.getFloat("FlightStamina"), 0.0F, 1.0F);
        if (tag.contains("CoughCooldown")) this.coughCooldown = tag.getInt("CoughCooldown");
        this.roost = tag.contains("RoostX") ? new BlockPos(tag.getInt("RoostX"), tag.getInt("RoostY"), tag.getInt("RoostZ")) : null;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.LUDO_CALL.get() : ModSounds.LUDO_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.LUDO_ATTACK.get();
            case POUNCE, STOMP, STAGGER -> null;
            case HISS, SNARL, STARTLE -> ModSounds.LUDO_THREAT.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.LUDO_CHICK.get() : ModSounds.LUDO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.2F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null || this.isCoughing()) return null;
        if (this.isDisplaying()) return ModSounds.LUDO_DISPLAY.get();
        return this.isBaby() ? ModSounds.LUDO_CHICK.get() : ModSounds.LUDO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LUDO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LUDO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : this.isFemale() ? 1.07F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    public void playVanilla(String id, float volume, float pitch) {
        SoundEvent sound = com.prehistoricreborn.registry.VanillaSounds.get(id);
        if (sound != null) this.playSound(sound, volume, pitch);
    }

    // ---- footsteps: light, the step sound of whatever it walks on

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
        return this.stepType().getPitch() * (1.15F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.06F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.2F * this.stepType().getVolume();
    }
}
