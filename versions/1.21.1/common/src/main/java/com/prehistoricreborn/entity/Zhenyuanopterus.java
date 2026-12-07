package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.ZhenyuanopterusFishGoal;
import com.prehistoricreborn.entity.ai.ZhenyuanopterusFlightGoal;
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
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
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

/**
 * Zhenyuanopterus: the boreopterid pterosaur of the Early Cretaceous Yixian lakes (Liaoning, China; Lü 2010) - not a
 * dinosaur, a flying reptile, but it shares the mod's animal base, so eggs, the lab, genes and Jade all work. Its own
 * model on the shared pterosaur rig (the Pteranodon's recipe): a long, very low snout lined with close-set needle teeth
 * that splay out past the jaws and interlock when they shut - a fish trap, like a gharial's or a river dolphin's -, a low
 * rectangular crest halfway along the snout, a small crest at the back of the skull; strong wings, weak legs and tiny
 * feet. ~4 blocks of wingspan.
 * <ul>
 *   <li><b>The lake fisher</b> (Lü 2010; the river-dolphin comparison: it trapped prey in its teeth while it swam): hungry,
 *       it goes to the nearest lake or river, wades into the shallows or settles on the water, lowers its head and waits;
 *       then it <b>sweeps its open jaws sideways</b> through the water and snaps them shut - a fish or a tadpole caught
 *       in the basket of teeth, more often than not ({@link ZhenyuanopterusFishGoal}). Real fish in reach are caught first.</li>
 *   <li><b>At home on the water</b>: it sits on the surface like a duck, paddles about and fishes from there; it takes
 *       off from the water with the pterosaur's <b>quad launch</b> (a spring off its folded wings), in a burst of spray.</li>
 *   <li><b>Strong wings, weak legs</b> (Teng et al. 2014): it flies from lake to lake, perches on cliffs and treetops to
 *       roost and to watch the water, and is clumsy on the ground. It launches from a perch by just dropping off.</li>
 *   <li><b>The snatch</b> ({@link FlightSnatch}), for what it eats: a fish flapping on the bank, a frog or a tadpole out of
 *       the water - nothing bigger, never anyone's pet, never players.</li>
 *   <li><b>Not a hunter of people</b>: it keeps clear of players; hit it and it bites back with its needle teeth (little
 *       more than a nip) or takes to the air - a big predator always sends it flying. Near its eggs it gapes and hisses.</li>
 * </ul>
 * Not tameable, not a mount; lab-made only.
 */
public class Zhenyuanopterus extends IndominusRex implements SnatchingFlier {

    public static final String[] VARIANT_NAMES = {"jehol", "kingfisher", "heron", "ashfall"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/zhenyuanopterus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/zhenyuanopterus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Renderer scale: ~4 blocks of wingspan, ~1.2 blocks to the top of the head on all fours, the skull ~0.55 long. */
    public static final float ZHEN_MODEL_SCALE = 0.225F;
    /** The sweep: ticks from the start of the swing to the snap of the jaws, and to the end. */
    public static final int SWEEP_TICKS = 26;
    public static final int SWEEP_SNAP = 18;
    /** How close you may come to its eggs before it gapes and hisses at you. */
    public static final double NEST_RANGE = 6.0D;

    private static final EntityDataAccessor<Byte> DATA_ZHEN = SynchedEntityData.defineId(Zhenyuanopterus.class, EntityDataSerializers.BYTE);
    private static final int F_FLYING = 1, F_GLIDING = 2, F_DIVING = 4, F_FEMALE = 8, F_SWEEP = 16, F_WADE = 32, F_SWEEP_LEFT = 64;
    private static final EntityDataAccessor<Byte> DATA_SNATCH = SynchedEntityData.defineId(Zhenyuanopterus.class, EntityDataSerializers.BYTE);
    /** The snatch: only what it eats - a fish stranded on the bank, a frog, a tadpole - in its needle-toothed jaws (grip
     *  point measured on the model's carrying pose: ZhenyuanopterusPoser / the anim harness). */
    private static final SnatchProfile SNATCH = new SnatchProfile(0.25F, ZHEN_MODEL_SCALE, false, 1.0F,
            -33.0F, 14.0F, 48.0F, 10.0F, 0.7D, 7.0D, 1.0D, 0.55D, 6.0D, 0.6F, 0.8F, 0.0F, 2, 1.1D);

    /** Where the flight goal steers it. */
    @Nullable
    private Vec3 flyTarget;
    private double flySpeed = 0.55D;
    private int flapSoundIn;
    private boolean caughtAir;
    /** Server: flight stamina (gliding is cheap, flapping costs; it recovers on the ground, on the water, on a perch). */
    private float stamina = 1.0F;
    private int launchTicks;
    /** A big predator (or someone hitting it) went for it: up and away. */
    private int escapeTicks;
    @Nullable
    private LivingEntity escapeFrom;
    // ---- fishing
    private int fishCooldown = 200;
    private int sweepTicks;
    private int fishCaught;
    // ---- the nest
    private int hissCooldown;
    /** Server: its perch (a cliff top, a treetop) when it flew up to roost there. */
    @Nullable
    private BlockPos perch;
    // ---- client: the sweep and the fishing stance, smoothed
    public float sweepAnim;
    public float sweepAnimO;
    public float wadeAnim;
    public float wadeAnimO;
    private int sweepClientT;
    /** The snatch (no initializer: registerGoals, inside the Mob constructor, already needs it - see snatch()). */
    private FlightSnatch snatch;
    private float flightLoad;

    public Zhenyuanopterus(EntityType<? extends Zhenyuanopterus> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        // the long head held level on the stout neck, the short tail (adult offsets in blocks at the Indominus' scale;
        // ZhenyuanopterusModel: head centre ~52 units ahead and ~78 up)
        this.placePart("head", 3.9F, 5.85F);
        this.placePart("neck", 2.25F, 5.2F);
        this.placePart("tail_base", -1.1F, 3.4F);
        this.placePart("tail_mid", -1.4F, 3.3F);
        this.placePart("tail_tip", -1.8F, 3.2F);
    }

    public static AttributeSupplier.Builder createZhenyuanopterusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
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
        builder.define(DATA_ZHEN, (byte) 0);
        builder.define(DATA_SNATCH, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes from cover: it is no hunter of big game
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.goalSelector.addGoal(0, new FlightSnatchGoal(this));
        this.goalSelector.addGoal(1, new com.prehistoricreborn.entity.flight.FlierWaryGoal<>(this, 9.0D));   // someone walks up: it takes off
        this.goalSelector.addGoal(1, new ZhenyuanopterusFlightGoal(this));
        this.goalSelector.addGoal(2, new ZhenyuanopterusFishGoal(this));
    }

    // =========================================================================== identity & body

    /** Swan-sized on the ground: no small dinosaur, but nobody's rival either. */
    @Override
    public boolean isSmallDinosaur() {
        return false;
    }

    /** A fish-eater: it hunts nothing bigger than a frog, and fights only what goes for it. */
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
        return "Zhenyuanopterus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getCarried() != null) return name + " (carrying " + ModLog.who(this.getCarried()) + ")";
        if (this.getSnatchPhase() == SnatchPhase.FEED) return name + " (feeding on its catch)";
        if (this.isSweeping()) return name + " (sweeping for fish)";
        if (this.isWading()) return name + (this.isInWater() && !this.onGround() ? " (fishing on the water)" : " (wading, fishing)");
        if (this.isDiving()) return name + " (diving)";
        if (this.isFlying()) return name + (this.isGliding() ? " (gliding)" : " (flying)");
        if (this.isInWater()) return name + " (on the water)";
        return this.perch != null ? name + " (perched)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    /** Its wingbeat (a smallish pterosaur: quicker beats). */
    @Override
    public float wingbeatRate() {
        return 1.1F;
    }

    @Override
    public float modelScale() {
        return ZHEN_MODEL_SCALE * (this.isFemale() ? 0.95F : 1.0F) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The male's snout crest is taller; the female's a low ridge (sexual dimorphism in crests is common in pterosaurs). */
    @Override
    public float crestScale() {
        return this.isFemale() ? 0.6F : 1.0F;
    }

    /** On the ground it walks on all fours, on the knuckles of its folded wings. */
    @Override
    public boolean knuckleWalks() {
        return true;
    }

    @Override
    public boolean isFemale() {
        return this.level().isClientSide() ? this.zFlag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setZFlag(F_FEMALE, !male);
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

    /** It watches the water from a perch or on the wing. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        return this.isFlying() || this.perch != null ? range * 1.25D : range;
    }

    /** Never sleeps on the wing. */
    @Override
    public boolean isRestTime() {
        return !this.isFlying() && super.isRestTime();
    }

    @Nullable
    public BlockPos getPerch() {
        return this.perch;
    }

    public void setPerch(@Nullable BlockPos perch) {
        this.perch = perch;
    }

    // =========================================================================== flags

    private boolean zFlag(int f) {
        return (this.entityData.get(DATA_ZHEN) & f) != 0;
    }

    private void setZFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_ZHEN);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_ZHEN, n);
    }

    @Override
    public boolean isFlying() {
        return this.zFlag(F_FLYING);
    }

    @Override
    public boolean isGliding() {
        return this.zFlag(F_GLIDING);
    }

    @Override
    public boolean isDiving() {
        return this.zFlag(F_DIVING);
    }

    public void setGliding(boolean gliding) {
        this.setZFlag(F_GLIDING, gliding);
    }

    @Override
    public void setDiving(boolean diving) {
        if (diving && !this.isDiving()) this.playSound(ModSounds.TEMP_DIVE.get(), 1.0F, 1.2F + this.random.nextFloat() * 0.1F);
        this.setZFlag(F_DIVING, diving);
    }

    /** Head down in the shallows (or on the water), jaws just under the surface, waiting for fish (synced: the pose). */
    public boolean isWading() {
        return this.zFlag(F_WADE);
    }

    public void setWading(boolean wading) {
        this.setZFlag(F_WADE, wading);
        if (!wading) this.stopSweep();
    }

    /** The sideways sweep of the open jaws through the water (synced: the model swings the head across). */
    public boolean isSweeping() {
        return this.zFlag(F_SWEEP);
    }

    /** Which way this sweep goes (it alternates: right to left, then left to right). */
    public boolean sweepsLeft() {
        return this.zFlag(F_SWEEP_LEFT);
    }

    // =========================================================================== flight

    public void startFlying() {
        this.setZFlag(F_FLYING, true);
        this.setZFlag(F_GLIDING | F_DIVING, false);
        this.setWading(false);
        this.setNoGravity(true);
        this.getNavigation().stop();
        this.perch = null;
    }

    public void stopFlying() {
        this.setZFlag(F_FLYING | F_GLIDING | F_DIVING, false);
        this.setNoGravity(false);
        this.flyTarget = null;
        this.resetFallDistance();
    }

    @Override
    public float getFlightStamina() {
        return this.stamina;
    }

    public void setFlightStamina(float stamina) {
        this.stamina = Mth.clamp(stamina, 0.0F, 1.0F);
    }

    public void playFlapSound() {
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.9F, 1.05F + this.random.nextFloat() * 0.15F);
    }

    /**
     * Up it goes. From the ground or the water, the quad launch: a crouch on its folded wings, a spring off the arms and
     * a big downstroke (from the water in a burst of spray). From a perch it simply drops off and opens its wings.
     */
    @Override
    public void takeOff() {
        if (this.isFlying()) return;
        boolean water = this.isInWater();
        boolean fromHeight = !water && this.getY() - this.groundBelow(this.getX(), this.getZ()) > 3.0D || this.perch != null && !water;
        ModLog.debug("{} takes off{}", ModLog.who(this), water ? " from the water" : fromHeight ? " from its perch" : " (quad launch)");
        if (!fromHeight) this.playAction(IndominusAction.POUNCE);          // (the crouch and spring, arms thrown forward)
        this.startFlying();
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        Vec3 v = this.getDeltaMovement();
        double up = fromHeight ? 0.05D : this.isBaby() ? 0.45D : water ? 0.85D : 0.75D;
        this.setDeltaMovement(v.x + look.x * 0.3D, up, v.z + look.z * 0.3D);
        this.hasImpulse = true;
        this.flapSoundIn = 0;
        this.launchTicks = 20;
        this.flyTarget = this.position().add(look.scale(6.0D)).add(0.0D, fromHeight ? 0.0D : 5.0D, 0.0D);
        this.stamina -= fromHeight ? 0.01F : 0.06F;
        this.playFlapSound();
        if (this.level() instanceof ServerLevel sl) {
            if (water) {
                sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 40, 0.8D, 0.2D, 0.8D, 0.3D);
                sl.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.2D, this.getZ(), 12, 0.6D, 0.1D, 0.6D, 0.05D);
                this.playVanilla("entity.generic.splash", 0.8F, 1.3F);
            } else if (!fromHeight) {
                sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1D, this.getZ(), 8, 0.6D, 0.05D, 0.6D, 0.02D);
            }
        }
    }

    /** Falling (off a ledge, a perch): the wings open and it glides. */
    public void catchAir() {
        this.startFlying();
        this.setGliding(true);
        this.resetFallDistance();
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = new Vec3(v.x, 0.0D, v.z);
        Vec3 ahead = flat.lengthSqr() > 1.0E-3D ? flat.normalize() : this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.setDeltaMovement(v.x + ahead.x * 0.25D, Math.max(v.y, -0.2D), v.z + ahead.z * 0.25D);
        this.flyTarget = this.position().add(ahead.scale(8.0D)).add(0.0D, this.isBaby() ? -3.0D : 1.0D, 0.0D);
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
        ModLog.debug("{} LANDS{}", ModLog.who(this), this.isInWater() ? " on the water" : "");
        if (this.isInWater() && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2D, this.getZ(), 20, 0.6D, 0.1D, 0.6D, 0.2D);
            this.playVanilla("entity.generic.splash", 0.5F, 1.5F);
        }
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

    /** Is there open water (a lake, a river) under this column? */
    public boolean waterAt(double x, double z) {
        return this.level().getFluidState(BlockPos.containing(x, this.groundBelow(x, z) - 1, z)).is(FluidTags.WATER);
    }

    /** Its own flight: steers toward the fly target - flapping to climb or to get going, gliding level or down (long,
     *  strong wings: it glides much of the time); it clears the ground and climbs over what is in its way. */
    private void steer() {
        Vec3 target = this.flyTarget != null ? this.flyTarget : this.position().add(this.getLookAngle().scale(4.0D));
        Vec3 to = target.subtract(this.position());
        double dist = to.length();
        float load = this.flightLoad;
        double speed = this.flySpeed * (1.0D - 0.3D * load);
        Vec3 want = dist < 1.0E-4D ? Vec3.ZERO : to.scale(Math.min(speed, 0.12D + dist * 0.2D) / dist);
        if (want.y > 0.0D) want = new Vec3(want.x, want.y * (1.0D - 0.4D * load), want.z);
        if (!this.isDiving()) {
            int ground = this.groundBelow(this.getX(), this.getZ());
            if (this.getY() - ground < 1.5D && target.y > ground + 1.0D) want = want.add(0.0D, 0.25D, 0.0D);
        }
        if (this.stamina < 0.05F && want.y > -0.05D) want = new Vec3(want.x, -0.08D, want.z);    // worn out: down it comes
        Vec3 v = this.getDeltaMovement();
        double steer = this.isDiving() ? 0.25D : 0.1D;
        v = v.add(want.subtract(v).scale(steer));
        if (this.horizontalCollision) v = new Vec3(v.x * 0.5D, Math.max(v.y, 0.25D), v.z * 0.5D);
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        boolean glide = !this.isDiving() && load < 0.05F && v.y < 0.03D && want.y < 0.08D && v.length() > 0.25D;
        this.setGliding(glide);
        if (!glide && !this.isDiving() && --this.flapSoundIn <= 0) {
            this.playFlapSound();
            this.flapSoundIn = 12 - Math.round(3.0F * load);
        }
        this.setFlightStamina(this.stamina - (glide ? 0.0002F : this.isDiving() ? 0.0003F : 0.0012F * (1.0F + load))
                * (float) IndominusConfig.zhenStaminaCost());
        this.resetFallDistance();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isFlying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.965D));
            return;
        }
        if (this.isSweeping() || this.isWading() && this.getNavigation().isDone()) {
            input = Vec3.ZERO;                                          // (it stands still while it fishes)
        }
        super.travel(input);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;                                       // it has wings
    }

    // =========================================================================== fishing: the sideways sweep

    public boolean wantsToFish() {
        return !this.isBaby() && IndominusConfig.zhenFishing() && this.fishCooldown <= 0 && (this.wantsFood() || this.needsHealing())
                && this.getTarget() == null && !this.isSleeping() && this.escapeTicks <= 0;
    }

    public void setFishCooldown(int ticks) {
        this.fishCooldown = ticks;
    }

    /** Wading in the shallows (feet on the bottom) or floating on the water: either way it can fish here. */
    public boolean canFishHere() {
        if (!this.isInWater() && !this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER)) return false;
        Vec3 ahead = this.position().add(this.getLookAngle().multiply(1.5D, 0.0D, 1.5D));
        return this.level().getFluidState(BlockPos.containing(ahead.x, this.getY() + 0.1D, ahead.z)).is(FluidTags.WATER)
                || this.level().getFluidState(BlockPos.containing(ahead.x, this.getY() - 0.4D, ahead.z)).is(FluidTags.WATER);
    }

    /** Starts one sweep: the head goes across, jaws open, and snaps shut at {@link #SWEEP_SNAP}. */
    public void startSweep() {
        if (this.isSweeping() || this.isActionLocked()) return;
        this.sweepTicks = SWEEP_TICKS;
        this.setZFlag(F_SWEEP_LEFT, !this.sweepsLeft());
        this.setZFlag(F_SWEEP, true);
        this.getNavigation().stop();
        this.playVanilla("entity.generic.splash", 0.35F, 1.7F + this.random.nextFloat() * 0.2F);
    }

    private void stopSweep() {
        this.sweepTicks = 0;
        this.setZFlag(F_SWEEP, false);
    }

    /** How many fish it has caught on this fishing trip (the goal stops when it has eaten its fill). */
    public int fishCaught() {
        return this.fishCaught;
    }

    public void resetFishCaught() {
        this.fishCaught = 0;
    }

    /**
     * The jaws snap shut at the end of the sweep: a real fish or tadpole in the arc it swept (in front, out to ~2.5 blocks
     * at its size) is caught first; otherwise there is a fair chance of one it saw under the surface.
     */
    private void snapJaws() {
        Vec3 look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        look = look.lengthSqr() > 1.0E-4D ? look.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        double reach = 2.6D * this.sizeScale() / ZHEN_MODEL_SCALE;
        Vec3 c = this.position().add(look.scale(reach * 0.55D));
        List<LivingEntity> fish = this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(reach * 0.75D, 1.4D, reach * 0.75D),
                e -> e.isAlive() && (e instanceof AbstractFish || e instanceof Tadpole) && e.isInWater()
                        && !(e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null));
        if (this.level() instanceof ServerLevel sl) {
            Vec3 m = this.position().add(look.scale(reach * 0.7D));
            sl.sendParticles(ParticleTypes.SPLASH, m.x, this.getY() + 0.35D, m.z, 18, 0.6D, 0.1D, 0.6D, 0.2D);
            sl.sendParticles(ParticleTypes.BUBBLE, m.x, this.getY() + 0.1D, m.z, 6, 0.4D, 0.1D, 0.4D, 0.05D);
        }
        this.playSound(ModSounds.ZHEN_ATTACK.get(), 0.6F, this.getVoicePitch() * 1.1F);
        boolean caught;
        if (!fish.isEmpty()) {
            LivingEntity f = fish.get(0);
            f.hurt(this.damageSources().mobAttack(this), 100.0F);
            caught = true;
            ModLog.info("{} sweeps up {}", ModLog.who(this), ModLog.who(f));
        } else {
            caught = this.random.nextFloat() < IndominusConfig.zhenSweepChance();
        }
        if (!caught) {
            ModLog.debug("{} sweeps - and misses", ModLog.who(this));
            return;
        }
        this.fishCaught++;
        this.playAction(IndominusAction.SWALLOW);
        this.playVanilla("entity.generic.eat", 0.6F, 1.3F);
        this.onAte();
        ModLog.info("{} traps a fish in its teeth and swallows it", ModLog.who(this));
    }

    // =========================================================================== what it goes for

    /**
     * Frogs (and the stray fish it can reach) when it is hungry; whatever attacked it (it bites back - unless it would
     * rather fly off). Never players unprovoked, never villagers, never its own kind.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof Zhenyuanopterus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.provokedBy(e) && e == this.getLastHurtByMob()) return !this.isBaby() && this.escapeTicks <= 0 && IndominusConfig.zhenFightsBack();
        if (this.isBaby() || e instanceof Player || e instanceof AbstractVillager) return false;
        if (e instanceof IndominusRex) return false;                    // no dinosaur is its food
        return this.isPrey(e);
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** A frog on the bank; tadpoles and fish are caught by sweeping the water (ZhenyuanopterusFishGoal). */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || !this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null) return false;
        return e instanceof Frog && !e.isInWater();
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Zhenyuanopterus && other != this;
    }

    @Override
    protected boolean attackPlayersConfig() {
        return false;                                                   // (only ever in self-defence: isHuntable)
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** On the ground: the needle-toothed snap - a nip, and the gape and hiss before it. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (target != null && !target.isAlive() && target instanceof Frog) this.onAte();
    }

    // =========================================================================== being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide() || !result || !this.isAlive()) return result;
        this.snatch().onHurt(source, amount);
        this.setWading(false);
        Entity src = source.getEntity();
        // it would rather fly than fight: a big predator, a player, or anything once it is hurt - up and away
        if (src instanceof LivingEntity attacker && attacker != this && !this.isFlying() && IndominusConfig.zhenFlight()
                && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            boolean big = attacker.getBbWidth() * attacker.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.2F;
            if (big || attacker instanceof Player || this.getHealth() < this.getMaxHealth() * 0.6F || !IndominusConfig.zhenFightsBack()
                    || this.random.nextInt(3) == 0) {
                this.escapeFrom = attacker;
                this.escapeTicks = 300;
                if (this.getTarget() == attacker) this.setTarget(null);
                ModLog.info("{} takes to the air to escape {}", ModLog.who(this), ModLog.who(attacker));
            }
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

    /** A blast, a lit fuse, a big predator's roar close by: it flushes into the air (as a startled heron does). */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, com.prehistoricreborn.entity.sound.SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || this.isBaby() || this.isFlying() || this.isSleeping() || this.isNoAi() || !this.isAlive()
                || !IndominusConfig.zhenFlight()) return;
        double d2 = this.distanceToSqr(pos);
        if (kind == com.prehistoricreborn.entity.sound.SoundKind.EXPLOSION && d2 < 48.0D * 48.0D
                || kind == com.prehistoricreborn.entity.sound.SoundKind.FUSE && d2 < 8.0D * 8.0D
                || kind == com.prehistoricreborn.entity.sound.SoundKind.THREAT && d2 < 20.0D * 20.0D && !(source instanceof Zhenyuanopterus)) {
            this.escapeFrom = source instanceof LivingEntity le ? le : null;
            this.escapeTicks = 200;
            this.setWading(false);
            ModLog.info("{} is flushed into the air by a {}", ModLog.who(this), kind);
        }
    }

    // =========================================================================== the nest

    /** Someone near its eggs: it gapes its fish trap of a mouth at them and hisses (no more than that). */
    private void watchNest() {
        if (this.isBaby() || this.isFlying() || this.isSleeping() || this.hissCooldown > 0 || (this.tickCount + this.getId()) % 20 != 0) return;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0D),
                pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator())) {
            BlockPos c = p.blockPosition();
            boolean near = false;
            for (BlockPos q : BlockPos.betweenClosed(c.offset(-4, -2, -4), c.offset(4, 2, 4))) {
                if (this.level().getBlockState(q).is(ModBlocks.ZHENYUANOPTERUS_EGG.get()) && q.distSqr(this.blockPosition()) < NEST_RANGE * NEST_RANGE * 4) {
                    near = true;
                    break;
                }
            }
            if (!near && this.level().getEntitiesOfClass(Zhenyuanopterus.class, p.getBoundingBox().inflate(4.0D), Zhenyuanopterus::isBaby).isEmpty()) continue;
            ModLog.info("{} gapes and hisses at {} by its nest", ModLog.who(this), ModLog.who(p));
            this.setWading(false);
            this.getLookControl().setLookAt(p, 30.0F, 30.0F);
            this.turnBodyToward(p.getX(), p.getZ(), 60.0F);
            this.playAction(IndominusAction.HISS);
            this.hissCooldown = 120;
            return;
        }
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.sweepAnimO = this.sweepAnim;
            this.wadeAnimO = this.wadeAnim;
            this.wadeAnim = Mth.approach(this.wadeAnim, this.isWading() || this.isSweeping() ? 1.0F : 0.0F, 0.08F);
            if (this.isSweeping()) {
                this.sweepClientT = Math.min(SWEEP_TICKS, this.sweepClientT + 1);
            } else {
                this.sweepClientT = 0;
            }
            this.sweepAnim = this.sweepClientT / (float) SWEEP_TICKS;
            this.snatch().clientTick();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.hissCooldown > 0) this.hissCooldown--;
        if (this.launchTicks > 0) this.launchTicks--;
        if (this.escapeTicks > 0 && --this.escapeTicks == 0) this.escapeFrom = null;
        // ---- the sweep
        if (this.sweepTicks > 0) {
            this.sweepTicks--;
            if (this.sweepTicks == SWEEP_TICKS - SWEEP_SNAP) this.snapJaws();
            if (this.sweepTicks == 0) this.setZFlag(F_SWEEP, false);
        }
        if (this.isWading() && (this.isFlying() || this.getTarget() != null || this.isSleeping())) this.setWading(false);
        // ---- the perch: gone when it leaves it
        if (this.perch != null && !this.isFlying() && this.blockPosition().distSqr(this.perch) > 6.0D) this.perch = null;
        // ---- falling: it spreads its wings and catches the air
        if (!this.isFlying() && !this.isBaby() && !this.onGround() && !this.isInWater() && this.fallDistance > 2.5F && this.getDeltaMovement().y < -0.25D
                && !this.isActionLocked() && !this.isPassenger() && IndominusConfig.zhenFlight()) {
            this.catchAir();
        }
        if (this.isFlying()) {
            if (this.isBaby() || !IndominusConfig.zhenFlight()) {
                this.land();
            } else {
                if (this.isInWater() && !this.isDiving() && this.launchTicks > 0) {
                    this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.25D, 0.0D));   // it beats up off the water
                }
                this.steer();
            }
        } else {
            // its breath back on the ground, on the water, on a perch
            this.setFlightStamina(this.stamina + (this.isSleeping() ? 0.004F : 0.0015F));
        }
        this.watchNest();
        this.snatch().serverTick();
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
        return IndominusConfig.zhenSnatch() && IndominusConfig.zhenFlight();
    }

    @Override
    public boolean snatchesPlayers() {
        return false;
    }

    @Override
    public boolean canSnatchNow() {
        return this.escapeTicks <= 0 && !this.isWading() && !this.isRestTime();
    }

    /** Only what it eats: a fish flapping on the bank, a frog, a tadpole out of the water. */
    @Override
    public boolean prefersToSnatch(LivingEntity e) {
        return e instanceof AbstractFish || e instanceof Tadpole || e instanceof Frog;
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
        this.playSound(ModSounds.ZHEN_ATTACK.get(), 1.0F, this.getVoicePitch());
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.snatch().positionVictim(passenger, callback);                 // in its needle teeth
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
        return IndominusConfig.zhenNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.zhenMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.zhenAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.zhenArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Zhenyuanopterus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Zhenyuanopterus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Zhenyuanopterus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ZHENYUANOPTERUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Zhenyuanopterus baby = ModEntities.ZHENYUANOPTERUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Zhenyuanopterus z && this.random.nextBoolean() ? z.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Lab only: no natural spawns (this is only for the spawn egg / commands). */
    public static boolean checkZhenyuanopterusSpawnRules(EntityType<Zhenyuanopterus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                        BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Zhenyuanopterus.class, new AABB(pos).inflate(64.0D)).size() < 8;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", this.isFlying());
        tag.putFloat("FlightStamina", this.stamina);
        if (this.perch != null) {
            tag.putInt("PerchX", this.perch.getX());
            tag.putInt("PerchY", this.perch.getY());
            tag.putInt("PerchZ", this.perch.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setZFlag(F_FEMALE, super.isFemale());
        if (tag.getBoolean("Flying")) {
            this.setZFlag(F_FLYING, true);
            this.setNoGravity(true);
        }
        if (tag.contains("FlightStamina")) this.setFlightStamina(tag.getFloat("FlightStamina"));
        this.perch = tag.contains("PerchX") ? new BlockPos(tag.getInt("PerchX"), tag.getInt("PerchY"), tag.getInt("PerchZ")) : null;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isFlying() ? ModSounds.ZHEN_CALL.get() : ModSounds.ZHEN_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.ZHEN_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.ZHEN_THREAT.get();
            case POUNCE, STOMP, STAGGER, SWALLOW -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.ZHEN_CHICK.get() : ModSounds.ZHEN_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.2F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isSweeping()) return null;
        if (this.isBaby()) return ModSounds.ZHEN_CHICK.get();
        return this.isFlying() && this.random.nextInt(3) == 0 ? ModSounds.ZHEN_CALL.get() : ModSounds.ZHEN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ZHEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ZHEN_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : this.isFemale() ? 1.06F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    public void playVanilla(String id, float volume, float pitch) {
        SoundEvent sound = com.prehistoricreborn.registry.VanillaSounds.get(id);
        if (sound != null) this.playSound(sound, volume, pitch);
    }

    // ---- footsteps: the step sound of whatever it walks on (light, a little clumsy on its weak legs)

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
        return this.stepType().getPitch() * (1.1F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.1F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }

    /** Does a perch at {@code top} (the block it stands on) count: solid or leaves, open sky above it, high enough? */
    public boolean goodPerch(BlockPos top) {
        BlockState s = this.level().getBlockState(top);
        if (s.isAir() || !s.getFluidState().isEmpty()) return false;
        if (!s.is(BlockTags.LEAVES) && !s.isFaceSturdy(this.level(), top, net.minecraft.core.Direction.UP)) return false;
        for (int i = 1; i <= 2; i++) {
            BlockPos a = top.above(i);
            if (!this.level().getBlockState(a).getCollisionShape(this.level(), a).isEmpty()) return false;
        }
        return true;
    }
}
