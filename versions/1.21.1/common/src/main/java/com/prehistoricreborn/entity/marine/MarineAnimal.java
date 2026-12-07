package com.prehistoricreborn.entity.marine;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusPart;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.ai.IndominusActionLockGoal;
import com.prehistoricreborn.entity.ai.IndominusAlertGoal;
import com.prehistoricreborn.entity.ai.IndominusRetreatGoal;
import com.prehistoricreborn.entity.ai.IndominusSocialGoal;
import com.prehistoricreborn.entity.ai.IndominusSpotGoal;
import com.prehistoricreborn.entity.ai.IndominusSubmitGoal;
import com.prehistoricreborn.entity.marine.ai.MarineBreatheGoal;
import com.prehistoricreborn.entity.marine.ai.MarineFeedGoal;
import com.prehistoricreborn.entity.marine.ai.MarineHuntGoal;
import com.prehistoricreborn.entity.marine.ai.MarineRestGoal;
import com.prehistoricreborn.entity.marine.ai.MarineStrandedGoal;
import com.prehistoricreborn.entity.marine.ai.MarineSwimGoal;
import com.prehistoricreborn.genetics.DinosaurGenes;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * THE SWIMMER FRAMEWORK: an animal that lives in the water and never leaves it (Mosasaurus; the Dunkleosteus reuses
 * it). It is still one of the mod's animals (extends {@link IndominusRex}: eyesight, hearing, hunger, genes, eggs, the
 * lab, Jade), with the land parts swapped for:
 * <ul>
 *   <li><b>Swimming</b>: {@link MarineMoveControl} (smooth 3-D steering with a body-size turn rate, the body pitching
 *       up and down as it climbs and dives - the renderer pitches the model by the entity's x rotation), a
 *       water-bound path finder, and its own {@link #travel} in the water (no gravity: neutral buoyancy; drag).</li>
 *   <li><b>It never leaves the water</b> ({@link #keepInWater}): no move takes it into water shallower than
 *       {@link #minDepth()} or up out of the surface; it won't follow prey onto land. Only a breach (below) lifts it
 *       out, and it falls back in.</li>
 *   <li><b>Deep water</b>: {@link MarineSwimGoal} roams the water at a depth that suits it (hatchlings near the
 *       surface), {@link #findSwimTarget}.</li>
 *   <li><b>Breathing</b>: {@link #breathesAir()} - an air-breather (marine reptile) holds its breath for
 *       {@link #airSeconds()} and comes up to breathe ({@link MarineBreatheGoal}: the blow at the surface), refilling
 *       its lungs in a couple of seconds; a water-breather (fish) breathes in the water and suffocates out of it.</li>
 *   <li><b>Stranding</b>: out of the water it lies helpless, thrashing ({@link MarineStrandedGoal} flops it toward the
 *       nearest water), and after {@link #strandTolerance()} ticks it starts to dry out / suffocate (rain keeps it
 *       wet).</li>
 *   <li><b>Hunting in the water</b>: {@link MarineHuntGoal} (approach in 3-D, from below if {@link #ambushesFromBelow()},
 *       give up on prey that gets out onto land), a 3-D bite from the real mouth position ({@link #mouthPoint()},
 *       pitch included), seizing prey and dragging it under ({@link #seize}), and the breach ({@link #breachAt}:
 *       leaping out of the water at prey or food above the surface, if {@link #canBreach()}).</li>
 *   <li><b>Smell</b>: {@link #bloodScentRange()} - blood in the water draws it from afar.</li>
 *   <li><b>Young</b>: {@link #givesLiveBirth()} (born in the water) or eggs laid on the bottom (a waterloggable egg:
 *       {@link com.prehistoricreborn.block.AquaticEggBlock}); hatchlings stay near the surface and follow a parent.</li>
 *   <li>Food items (fish, meat) thrown into or over the water are eaten ({@link MarineFeedGoal}).</li>
 * </ul>
 * <b>How a species plugs in</b>: extend this class; register the entity type with a hitbox no wider than ~4.5 (the
 * multipart head / neck / tail boxes are placed with {@link #placePart}); register spawn placement IN_WATER; build the
 * model on the swimmer rig (tools/model_generator/MarineModel.java.tpl, geometry like geometry_mosasaurus.py) and pitch
 * it in the renderer (see MosasaurusRenderer#scale); give its egg block {@code extends AquaticEggBlock}. Then tune the
 * hooks below ({@link #breathesAir}, {@link #airSeconds}, {@link #minDepth}, {@link #swimSpeedFactor},
 * {@link #turnRateDegrees}, {@link #mouthAhead}, {@link #biteReach}, {@link #canBreach}, {@link #breachHeight},
 * {@link #ambushesFromBelow}, {@link #bloodScentRange}, {@link #givesLiveBirth}, {@link #canSeize}) and override
 * {@link #isPrey} / {@link #isHuntable} / {@link #specialAttack} for its own behaviour.
 */
public abstract class MarineAnimal extends IndominusRex implements SwimAnim.Holder {

    /** Drag in the water per tick (terminal speed = acceleration / (1 - drag)). */
    public static final double WATER_DRAG = 0.9D;
    /** What it is doing in a hunt / at the surface (MarinePhase), for the client's animation. */
    private static final EntityDataAccessor<Byte> DATA_MARINE_PHASE = SynchedEntityData.defineId(MarineAnimal.class, EntityDataSerializers.BYTE);

    @Nullable
    private IndominusPart headPart;
    // the breach
    private boolean breaching;
    private int breachTicks;
    private boolean breachLeftWater;
    @Nullable
    private Vec3 breachOrigin;
    // out of the water
    private int strandTicks;
    @Nullable
    private Vec3 lastWater;
    // prey in its jaws
    @Nullable
    private LivingEntity heldPrey;
    private int holdTicks;
    private float escapeDamage;
    // the water column it is in (cached per block column)
    private long depthKey = Long.MIN_VALUE;
    private int depthCached;
    private int bloodCheck = 30;
    // the lunge onto the bank (and the slide back)
    private boolean lunging;
    private int lungeTicks;
    private boolean lungeSliding;
    private Vec3 lungeOrigin = Vec3.ZERO;
    // the hunting phase (server: refreshed by the goals every tick, else it lapses back to NONE)
    private int phaseRefreshed;
    // the last move ran into water too shallow to swim in (MarineMoveControl: blocked)
    private boolean shallowBlocked;
    // client: the swimming animation state
    @Nullable
    private SwimAnim swimAnim;

    protected MarineAnimal(EntityType<? extends MarineAnimal> type, Level level) {
        super(type, level);
        this.moveControl = new MarineMoveControl(this);
        this.lookControl = new MarineLookControl(this);
        for (var p : this.partEntities()) {
            if (p instanceof IndominusPart part && part.name.equals("head")) this.headPart = part;
        }
    }

    // =========================================================================== hooks (per species)

    /** Breathes air (marine reptiles: surfaces to breathe) or water (fish: suffocates out of it). */
    public boolean breathesAir() {
        return true;
    }

    /** How long it can stay under (air-breathers), in seconds. */
    public int airSeconds() {
        return 180;
    }

    /** Ticks out of the water before it starts to dry out (air-breather) or suffocate (fish). */
    public int strandTolerance() {
        return this.breathesAir() ? 1200 : 300;
    }

    /** The least depth of water (blocks) it will swim into: about its body height (hatchlings: 1). */
    public int minDepth() {
        return this.isBaby() ? 1 : Math.max(1, Mth.ceil(this.getBbHeight() * 0.8F));
    }

    /** Swimming acceleration per (speed modifier x MOVEMENT_SPEED); top speed = that / (1 - WATER_DRAG). */
    public double swimSpeedFactor() {
        return 0.12D;
    }

    /** Degrees per tick it can turn while swimming (big animals turn in wide arcs). */
    public float turnRateDegrees() {
        return this.isBaby() ? 20.0F : 8.0F;
    }

    /** How far ahead of the head hitbox's centre its jaws are (adult blocks, at the Indominus' scale). */
    public float mouthAhead() {
        return 1.0F;
    }

    /** How far from its jaws a bite reaches (adult blocks, at the Indominus' scale). */
    public float biteReach() {
        return 2.2F;
    }

    /** Can it leap out of the water at prey / food above the surface (the breach)? */
    public boolean canBreach() {
        return false;
    }

    /** How high above the surface a breach reaches (blocks, this animal's size). */
    public double breachHeight() {
        return 0.0D;
    }

    /** Does it come at surface prey from below (dive under it, then strike upward)? */
    public boolean ambushesFromBelow() {
        return false;
    }

    /** Can it surge out of the water onto a low bank at prey at the water's edge ({@link #lungeAt})? */
    public boolean canLunge() {
        return false;
    }

    /** How far it smells blood in the water (0 = not at all). */
    public double bloodScentRange() {
        return 0.0D;
    }

    /** Live young (born in the water) instead of eggs. */
    public boolean givesLiveBirth() {
        return false;
    }

    /** Can it seize this creature in its jaws and drag it under? */
    public boolean canSeize(LivingEntity e) {
        return false;
    }

    /** Ticks it holds seized prey before it lets go (or swallows it). */
    protected int holdDuration() {
        return 100;
    }

    /** Every 20 ticks while it holds prey: the bite tightens (damage multiplier). */
    protected float holdDamage() {
        return 0.3F;
    }

    /** The grip on this particular prey, every 20 ticks (damage multiplier). */
    protected float holdDamage(LivingEntity prey) {
        return this.holdDamage();
    }

    /** The prey it held was killed / let go. */
    protected void onReleased(LivingEntity prey, boolean killed) {
    }

    /** Something it seized and that died in its jaws (or a fish it swallowed): eaten. */
    protected void onSwallowed(LivingEntity prey) {
        this.onAte();
        if (!this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
    }

    /** It blew at the surface (MarineBreatheGoal): the species' exhale. */
    public void onBlow() {
    }

    /** A breach came down: the splash (species: waves that capsize boats). */
    protected void onSplashdown(double strength) {
    }

    /** Ticks it holds this particular prey (players: the species may make it shorter - fair, not a death sentence). */
    protected int holdDuration(LivingEntity prey) {
        return this.holdDuration();
    }

    /** The last crunch when it lets go of prey it held to the end (damage multiplier). */
    protected float releaseBite(LivingEntity prey) {
        return 1.2F;
    }

    /** How much damage the held prey must deal to break free. */
    protected float escapeThreshold(LivingEntity prey) {
        return 10.0F * this.sizeFactor();
    }

    /** Degrees per tick its body can pitch (climbing / diving): big animals pitch slowly, more in the dive and charge. */
    public float pitchRateDegrees() {
        float base = this.isBaby() ? 8.0F : 4.5F;
        MarinePhase p = this.getMarinePhase();
        return p == MarinePhase.CHARGE || p == MarinePhase.DIVE ? base * 1.6F : base;
    }

    /** The steepest it pitches its body: steep in the dive and the charge (straight up from below), else 60 degrees. */
    public float pitchLimit() {
        MarinePhase p = this.getMarinePhase();
        return p == MarinePhase.CHARGE || p == MarinePhase.DIVE ? 80.0F : 60.0F;
    }

    /** May its head and back break the surface (a strike at something on top of the water)? */
    public boolean mayBreakSurface() {
        MarinePhase p = this.getMarinePhase();
        return p == MarinePhase.CHARGE || p == MarinePhase.RAM;
    }

    /** The hunting goal (species with their own hunt replace it). */
    protected Goal createHuntGoal() {
        return new MarineHuntGoal(this);
    }

    // =========================================================================== the hunting phase (synced)

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MARINE_PHASE, (byte) 0);
    }

    public MarinePhase getMarinePhase() {
        return MarinePhase.byId(this.entityData.get(DATA_MARINE_PHASE));
    }

    /** Server: what it is doing now (the goals set it every tick while it lasts; unrefreshed, it lapses to NONE). */
    public void setMarinePhase(MarinePhase phase) {
        this.phaseRefreshed = this.tickCount;
        if (this.getMarinePhase() != phase) this.entityData.set(DATA_MARINE_PHASE, (byte) phase.ordinal());
    }

    /** Client: the swimming animation state. */
    @Override
    public SwimAnim swimAnim() {
        if (this.swimAnim == null) this.swimAnim = new SwimAnim();
        return this.swimAnim;
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        // no FloatGoal (it would bob to the surface), no land goals: the swimmer's own set, and the shared senses
        this.goalSelector.addGoal(0, new MarineStrandedGoal(this));
        this.goalSelector.addGoal(0, new IndominusRetreatGoal(this));      // (shelter / flee points are in the water)
        this.goalSelector.addGoal(1, new IndominusActionLockGoal(this));
        this.goalSelector.addGoal(1, new MarineBreatheGoal(this));
        this.goalSelector.addGoal(2, new MarineRestGoal(this));
        this.goalSelector.addGoal(3, this.createHuntGoal());
        this.goalSelector.addGoal(4, new IndominusSubmitGoal(this));
        this.goalSelector.addGoal(5, new IndominusAlertGoal(this));
        this.goalSelector.addGoal(6, new BreedGoal(this, SPEED_WALK));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, SPEED_TROT));
        this.goalSelector.addGoal(7, new MarineFeedGoal(this));
        this.goalSelector.addGoal(8, new IndominusSocialGoal(this));
        this.goalSelector.addGoal(9, new MarineSwimGoal(this));
        this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new IndominusSpotGoal(this));      // eyesight, as for every animal in the mod
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    // =========================================================================== body

    /** In the water = swimming (drives the swimming animation; the land animals' "deep water" test). */
    @Override
    public boolean isSwimmingDeep() {
        return this.isInWater();
    }

    /** "Flying" for the animation: in the air out of the water (the breach), as opposed to lying stranded. */
    @Override
    public boolean isFlying() {
        return this.isAlive() && !this.isInWater() && !this.onGround();
    }

    /** No head-against-the-wall blocking (the seabed and reefs would wedge it); it pushes through nothing. */
    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** It lives in the water: never thirsty. */
    @Override
    public boolean isThirsty() {
        return false;
    }

    /**
     * A swimmer's body IS its heading: the body yaw follows the yaw (set by MarineMoveControl, synced and smoothed on
     * the client) every tick, moving or not. (Vanilla's body control only turns the body with the yaw while the mob
     * moves; standing still it lets the body trail the head - and the client never receives the body yaw, only the
     * yaw - so an animal turning on the spot, or swinging round at the water's edge to face its prey, was drawn facing
     * the old way.) The head stays within its reach of the body.
     */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                MarineAnimal a = MarineAnimal.this;
                a.yBodyRot = a.getYRot();
                float max = a.getMaxHeadYRot();
                a.yHeadRot = a.yBodyRot + Mth.clamp(Mth.wrapDegrees(a.yHeadRot - a.yBodyRot), -max, max);
            }
        };
    }

    /** A short neck: it looks about mostly by turning its body. */
    @Override
    public int getMaxHeadYRot() {
        return 40;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /** Spawn eggs / the lab may place it in water (the land animals' "no liquid" rule doesn't apply). */
    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    /** It hides in deep water, not at a player's hiding place. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    public float sizeFactor() {
        return this.sizeScale() / MODEL_SCALE;
    }

    /**
     * A point on the body (adult offsets in blocks at the Indominus' scale: forward along the body, up from the
     * feet), following the body's yaw AND its pitch (the model is pitched about the middle of its hitbox).
     */
    public Vec3 bodyPoint(float forward, float up) {
        float s = this.sizeFactor();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float pitch = this.getXRot() * Mth.DEG_TO_RAD;                  // positive: nose down
        double c = this.getBbHeight() * 0.5D;
        double f = forward * s;
        double dy = up * s - c;
        double fwd = f * Mth.cos(pitch) + dy * Mth.sin(pitch);
        double vert = -f * Mth.sin(pitch) + dy * Mth.cos(pitch);
        return new Vec3(this.getX() - Mth.sin(yaw) * fwd, this.getY() + c + vert, this.getZ() + Mth.cos(yaw) * fwd);
    }

    /** The head's centre, following the body's pitch (bites, eyesight and touch use it). */
    @Override
    public Vec3 headCenter() {
        if (this.headPart == null) return super.headCenter();
        return this.bodyPoint(this.headPart.forward, this.headPart.up + 0.6F);
    }

    /** Where its jaws are: in front of the head, at the body's pitch. */
    public Vec3 mouthPoint() {
        if (this.headPart == null) return this.headCenter();
        return this.bodyPoint(this.headPart.forward + this.mouthAhead(), this.headPart.up + 0.45F);
    }

    @Override
    public void tick() {
        super.tick();
        this.pitchParts();
        if (!this.level().isClientSide()) {
            this.tickBreach();
            this.tickLunge();
            if (this.getMarinePhase() != MarinePhase.NONE && (this.tickCount - this.phaseRefreshed > 4 || this.isDeadOrDying())) {
                this.entityData.set(DATA_MARINE_PHASE, (byte) 0);
            }
        } else {
            boolean surface = this.isInWater() && !this.isEyeInFluid(FluidTags.WATER);
            this.swimAnim().tick(this.getX() - this.xo, this.getY() - this.yo, this.getZ() - this.zo, this.yBodyRot, this.getXRot(),
                    this.sizeScale(), this.isInWater(), surface, this.isAlive() && this.deathTime <= 0, this.getMarinePhase());
        }
    }

    /** The multipart hitboxes (head, neck, tail) follow the body's pitch too: a diving animal's head is below it. */
    private void pitchParts() {
        if (Math.abs(this.getXRot()) < 1.0F) return;
        float s = this.sizeFactor();
        for (var p : this.partEntities()) {
            if (!(p instanceof IndominusPart part)) continue;
            double h = part.getBbHeight();
            Vec3 c = this.bodyPoint(part.forward, part.up + (float) (h * 0.5D / Math.max(0.01F, s)));
            part.setPos(c.x, c.y - h * 0.5D, c.z);
        }
    }

    // =========================================================================== moving in the water

    @Override
    public void travel(Vec3 input) {
        this.shallowBlocked = false;
        if (this.isControlledByLocalInstance() && this.isLunging()) {
            // the surge onto the bank / the slide back: momentum and gravity, nothing holds it in the water
            Vec3 d = this.getDeltaMovement();
            this.move(MoverType.SELF, d);
            double fr = this.onGround() ? 0.7D : this.isInWater() ? 0.85D : 0.95D;
            double vy = this.isInWater() ? d.y * 0.8D - 0.02D : d.y - 0.08D;
            this.setDeltaMovement(d.x * fr, vy, d.z * fr);
            return;
        }
        if (this.isControlledByLocalInstance() && this.isInWater() && this.breaching) {
            // bursting up through the water: no drag on the way out, only gravity (the leap carries it clear)
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.08D, 0.0D));
            return;
        }
        if (this.isControlledByLocalInstance() && this.isInWater() && !this.breaching) {
            Vec3 in = new Vec3(this.xxa, this.yya, this.zza);
            if (in.lengthSqr() > 1.0E-6D && this.getSpeed() > 0.0F) this.moveRelative(this.getSpeed(), in.normalize());
            this.move(MoverType.SELF, this.keepInWater(this.getDeltaMovement()));
            this.setDeltaMovement(this.getDeltaMovement().scale(WATER_DRAG));
        } else {
            super.travel(input);
        }
    }

    /**
     * The move it may make in the water: never into water shallower than {@link #minDepth()} (unless that is deeper
     * than where it is - back out of the shallows), never up out of the surface (unless it is surfacing to breathe /
     * sleeping at the surface: {@link #maxFeetY()} lets its back and eyes out, never its whole body).
     */
    public Vec3 keepInWater(Vec3 motion) {
        double nx = this.getX() + motion.x;
        double nz = this.getZ() + motion.z;
        if (Mth.floor(nx) != this.getBlockX() || Mth.floor(nz) != this.getBlockZ()) {
            int here = this.waterDepthAt(this.getX(), this.getZ(), this.getY());
            int there = this.waterDepthAt(nx, nz, this.getY());
            if (there < this.minDepth() && there < here) {
                motion = new Vec3(0.0D, motion.y, 0.0D);
                this.shallowBlocked = true;
            } else {
                // the far edge of the body too: its front shouldn't run aground (look ahead half a body)
                double hw = this.getBbWidth() * 0.5D + 0.3D;
                double len = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
                if (len > 1.0E-4D) {
                    double ax = nx + motion.x / len * hw;
                    double az = nz + motion.z / len * hw;
                    int ahead = this.waterDepthAt(ax, az, this.getY());
                    if (ahead < this.minDepth() && ahead < here) {
                        motion = new Vec3(0.0D, motion.y, 0.0D);
                        this.shallowBlocked = true;
                    }
                }
            }
        }
        double top = this.maxFeetY();
        if (motion.y > 0.0D && this.getY() + motion.y > top) motion = new Vec3(motion.x, Math.max(0.0D, top - this.getY()), motion.z);
        return motion;
    }

    /** The last move was stopped by water too shallow to swim in. */
    public boolean wasShallowBlocked() {
        return this.shallowBlocked;
    }

    /** The highest its feet may come: its back (and its eyes) out of the water, most of the body under. */
    public double maxFeetY() {
        return this.surfaceY(this.getX(), this.getZ(), this.getY()) - this.getBbHeight() * 0.55D;
    }

    private static boolean water(Level level, BlockPos.MutableBlockPos p) {
        return level.getFluidState(p).is(FluidTags.WATER);
    }

    /** y of the top of the water above (x, y, z), or y if it isn't in water there. */
    public double surfaceY(double x, double z, double y) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + 0.1D), Mth.floor(z));
        if (!water(this.level(), p)) {
            p.move(0, 1, 0);
            if (!water(this.level(), p)) return y + 1.0D;
        }
        int n = 0;
        while (n++ < 96 && water(this.level(), p.move(0, 1, 0))) { }
        return p.getY();
    }

    /** Depth (blocks) of the water column at x/z around height y: from its surface down to the floor; 0 = no water. */
    public int waterDepthAt(double x, double z, double y) {
        int bx = Mth.floor(x), bz = Mth.floor(z), by = Mth.floor(y + 0.5D);
        long key = BlockPos.asLong(bx, by, bz);
        if (key == this.depthKey) return this.depthCached;
        Level level = this.level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(bx, by, bz);
        int found = Integer.MIN_VALUE;
        for (int dy = 0; dy <= 3 && found == Integer.MIN_VALUE; dy++) {
            if (water(level, p.set(bx, by + dy, bz))) found = by + dy;
            else if (water(level, p.set(bx, by - dy, bz))) found = by - dy;
        }
        int depth = 0;
        if (found != Integer.MIN_VALUE) {
            int top = found;
            while (top < found + 64 && water(level, p.set(bx, top + 1, bz))) top++;
            int bottom = found;
            while (bottom > found - 64 && water(level, p.set(bx, bottom - 1, bz))) bottom--;
            depth = top - bottom + 1;
        }
        this.depthKey = key;
        this.depthCached = depth;
        return depth;
    }

    /** Deep enough here to swim (its {@link #minDepth()}). */
    public boolean swimmableAt(double x, double z, double y) {
        return this.waterDepthAt(x, z, y) >= this.minDepth();
    }

    /**
     * Somewhere to swim to within the radius: in water deep enough, at a depth that suits it (hatchlings and air
     * breathers short of breath near the surface, the others anywhere from mid-water to just above the bottom).
     */
    @Nullable
    public Vec3 findSwimTarget(int radius, @Nullable Vec3 awayFrom) {
        Level level = this.level();
        RandomSource r = this.getRandom();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 20; i++) {
            double angle = r.nextDouble() * Math.PI * 2.0D;
            double dist = radius * (0.35D + 0.65D * r.nextDouble());
            double x = this.getX() + Math.cos(angle) * dist;
            double z = this.getZ() + Math.sin(angle) * dist;
            if (awayFrom != null && new Vec3(x - this.getX(), 0, z - this.getZ()).dot(new Vec3(awayFrom.x - this.getX(), 0, awayFrom.z - this.getZ())) > 0.0D) {
                continue;                                     // (fleeing: only points on the far side)
            }
            int bx = Mth.floor(x), bz = Mth.floor(z);
            int by = Mth.floor(this.getY());
            int found = Integer.MIN_VALUE;
            for (int dy = 0; dy <= 8 && found == Integer.MIN_VALUE; dy++) {
                if (water(level, p.set(bx, by + dy, bz))) found = by + dy;
                else if (water(level, p.set(bx, by - dy, bz))) found = by - dy;
            }
            if (found == Integer.MIN_VALUE) continue;
            int top = found;
            while (top < found + 64 && water(level, p.set(bx, top + 1, bz))) top++;
            int bottom = found;
            while (bottom > found - 64 && water(level, p.set(bx, bottom - 1, bz))) bottom--;
            int depth = top - bottom + 1;
            if (depth < this.minDepth()) continue;
            double hi = top + 1 - this.getBbHeight() * 0.9D;               // just under the surface
            double lo = bottom + 0.3D;                                     // just above the floor
            if (hi < lo) hi = lo;
            boolean shallow = this.isBaby() || this.breathesAir() && this.getAirSupply() < this.getMaxAirSupply() / 2;
            double y = shallow ? Math.max(lo, hi - r.nextDouble() * 4.0D) : lo + (hi - lo) * (0.15D + 0.8D * r.nextDouble());
            return new Vec3(x, y, z);
        }
        return null;
    }

    /** Away from a threat, through the water (the retreat goal runs there). */
    @Nullable
    @Override
    public Vec3 fleePoint(Vec3 from, int radius) {
        Vec3 p = this.findSwimTarget(radius, from);
        return p != null ? p : this.findSwimTarget(radius / 2, null);
    }

    /** Somewhere to lick its wounds: deep water away from the threat (there is no foliage to hide in). */
    @Nullable
    @Override
    public Vec3 findShelter(Vec3 awayFrom) {
        Vec3 best = null;
        double bestScore = -1.0E9D;
        for (int i = 0; i < 6; i++) {
            Vec3 p = this.findSwimTarget(28, awayFrom);
            if (p == null) continue;
            double score = this.waterDepthAt(p.x, p.z, p.y) + p.subtract(awayFrom).horizontalDistance() * 0.3D;
            if (score > bestScore) {
                bestScore = score;
                best = p;
            }
        }
        return best;
    }

    // =========================================================================== breathing & stranding

    // (LivingEntity.canBreatheUnderwater() is final in 1.21.1: a fish's air is topped up in baseTick() instead)

    @Override
    public int getMaxAirSupply() {
        return this.breathesAir() ? this.airSeconds() * 20 : 300;
    }

    /** Air-breathers fill their lungs in a couple of seconds at the surface. */
    @Override
    protected int increaseAirSupply(int air) {
        return Math.min(this.getMaxAirSupply(), air + Math.max(4, this.getMaxAirSupply() / 40));
    }

    @Override
    public void baseTick() {
        int air = this.getAirSupply();
        super.baseTick();
        if (this.level().isClientSide() || !this.isAlive()) return;
        if (!this.breathesAir()) {
            // a fish: breathes in the water, suffocates out of it
            if (this.isInWaterOrBubble()) {
                this.setAirSupply(this.getMaxAirSupply());
            } else {
                this.setAirSupply(air - 1);
                if (this.getAirSupply() <= -20) {
                    this.setAirSupply(0);
                    this.hurt(this.damageSources().drown(), 2.0F);
                }
            }
        }
        // stranded: out of the water (rain keeps it wet), it dries out / suffocates after a while
        if (this.isInWaterRainOrBubble()) {
            this.strandTicks = 0;
            if (this.isInWater()) {
                this.lastWater = this.position();
                if (!this.breaching) this.breachOrigin = null;
            }
        } else if (!this.breaching && !this.isLunging()) {
            this.strandTicks++;
            if (this.strandTicks > this.strandTolerance() && this.strandTicks % 40 == 0) {
                ModLog.debugThrottled(this, "dry", 200, "{} is drying out on land", ModLog.who(this));
                this.hurt(this.damageSources().dryOut(), this.isBaby() ? 1.0F : 2.0F);
            }
        }
    }

    /** Lying out of the water (stranded), not in the middle of a breach. */
    public boolean isStranded() {
        return !this.isInWater() && !this.breaching && !this.isLunging() && this.isAlive();
    }

    /** Where it last was in the water (the stranded goal heads back there). */
    @Nullable
    public Vec3 lastWater() {
        return this.breachOrigin != null ? this.breachOrigin : this.lastWater;
    }

    /** Short of breath: time to surface (air-breathers). */
    public boolean needsAir() {
        return this.breathesAir() && this.isInWater() && this.getAirSupply() < this.getMaxAirSupply() * 0.25F;
    }

    // =========================================================================== hunting in the water

    /**
     * Could it ever get its jaws on this creature? Anything in the water; a boat on the water and whoever is in it;
     * and - if it breaches - whatever is right at the water's edge or above the surface within its leap. Never
     * anything inland.
     */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e.isInWater()) return true;
        Entity v = e.getVehicle();
        if (v instanceof Boat boat && (boat.isInWater() || this.overWater(boat.getX(), boat.getY(), boat.getZ(), 2))) return true;
        if (!this.canBreach() && !this.canLunge() || this.isBaby()) return false;
        // at the edge / above the surface: within a leap (or, on a low bank, within its lunge)
        int height = this.canBreach() ? (int) Math.ceil(this.breachHeight()) : 2;
        return this.overWater(e.getX(), e.getY(), e.getZ(), height);
    }

    /**
     * Is (x, y, z) over deep-enough water, or at the edge of it (a step from the bank), no higher above the surface
     * than {@code height}?
     */
    public boolean overWater(double x, double y, double z, int height) {
        Level level = this.level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int bx = Mth.floor(x), by = Mth.floor(y), bz = Mth.floor(z);
        int[][] offs = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}};
        for (int[] o : offs) {
            for (int dy = 0; dy <= height + 1; dy++) {
                if (water(level, p.set(bx + o[0], by - dy, bz + o[1]))) {
                    if (this.waterDepthAt(bx + o[0] + 0.5D, bz + o[1] + 0.5D, by - dy) >= this.minDepth()) return true;
                    break;
                }
                if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() && dy > 1) break;
            }
        }
        return false;
    }

    /** A 3-D bite from the real mouth: the target within reach of the jaws, in front of the head, nothing solid between. */
    public boolean canBiteMarine(LivingEntity target) {
        Vec3 mouth = this.mouthPoint();
        double reach = this.biteReach() * this.sizeFactor() + 0.5D;
        AABB box = target.getBoundingBox();
        double dx = Math.max(0.0D, Math.max(box.minX - mouth.x, mouth.x - box.maxX));
        double dy = Math.max(0.0D, Math.max(box.minY - mouth.y, mouth.y - box.maxY));
        double dz = Math.max(0.0D, Math.max(box.minZ - mouth.z, mouth.z - box.maxZ));
        if (dx * dx + dy * dy + dz * dz > reach * reach) return false;
        Vec3 c = box.getCenter();
        boolean ahead = this.isFacing(c.x, c.z, 70.0F) || mouth.distanceToSqr(c) < reach * reach * 0.5D;
        return ahead && this.strikeClear(this.headCenter(), target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE) {
            if (target != null && target.isAlive() && this.canBiteMarine(target)) this.marineBite(target);
            else ModLog.debug("{} bite missed {}", ModLog.who(this), ModLog.who(target));
            return;
        }
        if (action == IndominusAction.GRAB) {
            if (target != null && target.isAlive() && this.canBiteMarine(target) && this.canSeize(target)) this.seize(target);
            else if (target != null && target.isAlive() && this.canBiteMarine(target)) this.marineBite(target);
            return;
        }
        if (action == IndominusAction.TAIL_WHIP) {
            // the tail slap: everything near the tail
            Vec3 tail = this.bodyPoint(-7.0F, 1.0F);
            float s = this.sizeFactor();
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(tail, tail).inflate(4.0D * s),
                    e -> e != this && e.isAlive() && !(e instanceof MarineAnimal m && m.isSameSpecies(this))
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                this.hurtOne(e, 0.8F, 2.0F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** The bite landed: damage, and anything small enough that dies of it is swallowed. */
    protected void marineBite(LivingEntity target) {
        this.hurtOne(target, 1.0F, 0.6F);
        if (!target.isAlive() && target.getBbWidth() < 1.5F) this.onSwallowed(target);
    }

    // ---------------------------------------------------------------- seizing prey and dragging it under

    @Nullable
    public LivingEntity getHeldPrey() {
        return this.heldPrey;
    }

    /** Clamps its jaws on the prey: it is carried in the mouth (and down into the water) until it dies or breaks free. */
    public void seize(LivingEntity prey) {
        if (this.heldPrey != null || prey.isRemoved()) return;
        if (prey.isPassenger()) prey.stopRiding();                           // dragged off its boat / horse
        this.heldPrey = prey;
        this.holdTicks = this.holdDuration(prey);
        this.escapeDamage = 0.0F;
        this.setHoldingPrey(true);
        this.hurtOne(prey, 0.6F, 0.0F);
        ModLog.info("{} SEIZES {} and drags it under", ModLog.who(this), ModLog.who(prey));
    }

    private void tickHold() {
        LivingEntity prey = this.heldPrey;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.release(prey.isDeadOrDying());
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
        this.holdTicks--;
        if (this.holdTicks % 20 == 0 && this.holdTicks > 0) {
            this.hurtOne(prey, this.holdDamage(prey), 0.0F);
            if (this.holdTicks % 40 == 0 && !this.isActionLocked()) this.playAction(IndominusAction.SHAKE);
        }
        if (this.holdTicks <= 0 || this.breathesAir() && this.getAirSupply() < this.getMaxAirSupply() * 0.12F) {
            float last = this.releaseBite(prey);
            if (last > 0.0F) this.hurtOne(prey, last, 0.0F);
            this.release(!prey.isAlive());
        }
    }

    /** Lets go (killed: it swallows / eats it). */
    public void release(boolean killed) {
        LivingEntity prey = this.heldPrey;
        this.heldPrey = null;
        this.setHoldingPrey(false);
        if (prey == null) return;
        if (killed) {
            ModLog.info("{} ate {}", ModLog.who(this), ModLog.who(prey));
            this.onSwallowed(prey);
        } else if (prey.isAlive()) {
            ModLog.info("{} lets go of {}", ModLog.who(this), ModLog.who(prey));
        }
        this.onReleased(prey, killed);
    }

    // ---------------------------------------------------------------- the breach

    public boolean isBreaching() {
        return this.breaching;
    }

    /**
     * Leaps out of the water at a point above the surface (prey on the bank or on a boat, something hanging over
     * the water, a fish thrown to it): a great surge up and forward, jaws first; it falls back into the water.
     * {@code target} (if any) gets the POUNCE strike on the way (resolved on its hit frame).
     */
    public void breachAt(Vec3 point, @Nullable LivingEntity target) {
        double dx = point.x - this.getX();
        double dz = point.z - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        Vec3 mouth = this.mouthPoint();
        double rise = Math.max(1.0D, point.y - (this.getY() + (mouth.y - this.getY()) * 0.5D) + 1.0D);
        double vy = Mth.clamp(Math.sqrt(2.0D * 0.08D * rise) + 0.12D, 0.5D, 1.6D);
        double flight = Math.max(6.0D, vy / 0.08D);                       // ticks up to the top of the arc
        double ahead = Math.max(0.0D, h - (mouth.subtract(this.position()).horizontalDistance()) * 0.6D);
        double vh = Mth.clamp(ahead / flight * 1.2D, 0.0D, 0.9D);
        this.breaching = true;
        this.breachTicks = 0;
        this.breachLeftWater = false;
        this.breachOrigin = this.position();
        this.turnBodyToward(point.x, point.z, 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        this.setXRot(-Mth.clamp((float) (Mth.atan2(vy, Math.max(0.05D, vh)) * Mth.RAD_TO_DEG), 10.0F, 80.0F));
        double len = Math.max(1.0E-3D, h);
        this.setDeltaMovement(dx / len * vh, vy, dz / len * vh);
        this.hasImpulse = true;
        this.getNavigation().stop();
        if (target != null) this.startAttack(IndominusAction.POUNCE, target);
        else this.playAction(IndominusAction.POUNCE);
        if (this.level() instanceof ServerLevel sl) {
            float s = this.sizeFactor();
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 60, 1.5D * s, 0.5D, 1.5D * s, 0.3D);
            sl.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.5D, this.getZ(), 30, 1.2D * s, 0.6D, 1.2D * s, 0.1D);
        }
        SoundEvent splash = VanillaSounds.get("entity.player.splash.high_speed");
        if (splash != null) this.playSound(splash, 2.5F, 0.6F);
        ModLog.info("{} BREACHES at {} ({} up, {} out)", ModLog.who(this), target != null ? ModLog.who(target) : ModLog.pos(point),
                ModLog.num(rise, 1), ModLog.num(h, 1));
    }

    private void tickBreach() {
        if (!this.breaching) return;
        this.breachTicks++;
        Vec3 v = this.getDeltaMovement();
        // nose follows the arc
        this.setXRot(Mth.clamp(-(float) (Mth.atan2(v.y, Math.max(0.05D, v.horizontalDistance())) * Mth.RAD_TO_DEG), -80.0F, 80.0F));
        if (!this.isInWater()) this.breachLeftWater = true;
        if (this.breachLeftWater && this.isInWater() || this.onGround() || this.breachTicks > 80
                || !this.breachLeftWater && this.breachTicks > 12) {          // (never cleared the surface: over)
            this.breaching = false;
            double strength = Math.min(1.5D, Math.abs(v.y) + 0.3D) * this.sizeFactor();
            if (this.isInWater()) {
                if (this.level() instanceof ServerLevel sl) {
                    float s = this.sizeFactor();
                    sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 160, 3.0D * s, 0.6D, 3.0D * s, 0.4D);
                    sl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY() + 0.5D, this.getZ(), 60, 2.0D * s, 0.8D, 2.0D * s, 0.2D);
                }
                SoundEvent splash = VanillaSounds.get("entity.generic.splash");
                if (splash != null) this.playSound(splash, 4.0F, 0.5F);
                this.onSplashdown(strength);
                this.setDeltaMovement(v.multiply(0.3D, 0.2D, 0.3D));
                this.breachOrigin = null;
            }
            ModLog.debug("{} breach over ({})", ModLog.who(this), this.isInWater() ? "back in the water" : "landed out of the water");
        }
    }

    // ---------------------------------------------------------------- the lunge onto the bank

    public boolean isLunging() {
        return this.lunging;
    }

    /**
     * Surges out of the water onto the bank at prey at the water's edge (the crocodile's strike, on the scale of a
     * whale): a burst forward and up out of the shallows, the front of the body sliding out over the bank, jaws first
     * ({@code strike} lands on its hit frame) - then it slides / wriggles straight back into the water it came from,
     * with whatever it caught. It never strands itself: the slide back is driven, and if it is still out of the water
     * after it the stranded goal flops it back to the same spot.
     */
    public void lungeAt(Vec3 point, @Nullable LivingEntity target, IndominusAction strike) {
        double dx = point.x - this.getX();
        double dz = point.z - this.getZ();
        double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
        float s = this.sizeFactor();
        double mouthAhead = this.mouthPoint().subtract(this.position()).horizontalDistance();
        double need = Mth.clamp(len - mouthAhead + 0.6D, 1.0D, 4.5D * s);
        double v0 = Mth.clamp(need * 0.16D, 0.3D, 0.85D);
        double climb = Math.max(0.0D, point.y - this.getY() - this.getBbHeight() * 0.5D);
        this.lungeOrigin = this.position();
        this.breachOrigin = this.lungeOrigin;
        this.lunging = true;
        this.lungeTicks = 0;
        this.lungeSliding = false;
        this.turnBodyToward(point.x, point.z, 180.0F);
        this.yHeadRot = this.yBodyRot;
        this.setXRot(-14.0F);
        this.setDeltaMovement(dx / len * v0, Mth.clamp(0.28D + climb * 0.12D, 0.28D, 0.6D), dz / len * v0);
        this.hasImpulse = true;
        this.getNavigation().stop();
        this.setMarinePhase(MarinePhase.LUNGE);
        if (target != null) this.startAttack(strike, target);
        else this.playAction(strike);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 80, 1.6D * s, 0.4D, 1.6D * s, 0.35D);
            sl.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.5D, this.getZ(), 30, 1.2D * s, 0.5D, 1.2D * s, 0.1D);
        }
        SoundEvent splash = VanillaSounds.get("entity.player.splash.high_speed");
        if (splash != null) this.playSound(splash, 2.2F, 0.7F);
        ModLog.info("{} LUNGES out of the water at {} ({} blocks out)", ModLog.who(this),
                target != null ? ModLog.who(target) : ModLog.pos(point), ModLog.num(need, 1));
    }

    private void tickLunge() {
        if (!this.lunging) return;
        this.lungeTicks++;
        if (this.isDeadOrDying()) {
            this.lunging = false;
            return;
        }
        if (!this.lungeSliding) {
            this.setMarinePhase(MarinePhase.LUNGE);
            // the head comes down on the prey as the surge tops out
            if (this.lungeTicks > 4) this.setXRot(Mth.approachDegrees(this.getXRot(), 10.0F, 3.0F));
            if (this.lungeTicks >= 14 && !this.isAttacking() || this.lungeTicks > 26) {
                this.lungeSliding = true;
                this.lungeTicks = 0;
                ModLog.debug("{} slides back into the water", ModLog.who(this));
            }
            return;
        }
        // the slide back: straight back the way it came, facing the bank, wriggling
        this.setMarinePhase(MarinePhase.SLIDE);
        this.setXRot(Mth.approachDegrees(this.getXRot(), 0.0F, 2.0F));
        Vec3 back = new Vec3(this.lungeOrigin.x - this.getX(), 0.0D, this.lungeOrigin.z - this.getZ());
        double d = back.length();
        boolean home = this.isInWater() && this.swimmableAt(this.getX(), this.getZ(), this.getY()) && (d < 1.0D || this.lungeTicks > 20);
        if (home || this.lungeTicks > 60) {
            if (home && this.level() instanceof ServerLevel sl) {
                float s = this.sizeFactor();
                sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 50, 1.4D * s, 0.3D, 1.4D * s, 0.25D);
                SoundEvent splash = VanillaSounds.get("entity.generic.splash");
                if (splash != null) this.playSound(splash, 1.8F, 0.6F);
            }
            this.lunging = false;
            this.lungeSliding = false;
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.3D, 0.3D, 0.3D));
            ModLog.debug("{} is back in the water after its lunge{}", ModLog.who(this), home ? "" : " (still on the bank: it flops)");
            return;
        }
        if (d > 0.05D) {
            double v = Math.min(0.26D, 0.06D + d * 0.12D);
            Vec3 cur = this.getDeltaMovement();
            this.setDeltaMovement(back.x / d * v, Math.min(cur.y, this.isInWater() ? -0.02D : cur.y), back.z / d * v);
        }
    }

    // =========================================================================== the senses: blood in the water

    /** Every 2 s: blood in the water within its scent range (something hurt or dying, swimming) draws it there. */
    private void tickBloodScent() {
        double range = this.bloodScentRange();
        if (range <= 0.0D || --this.bloodCheck > 0) return;
        this.bloodCheck = 40;
        if (this.isBaby() || this.getTarget() != null || this.isRetreating() || !this.canHunt() || this.heldPrey != null
                || this.getBehaviourState() == IndominusState.SLEEP) {
            return;
        }
        LivingEntity best = null;
        double bestD = range * range;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range),
                e -> e != this && e.isAlive() && e.isInWater() && (e.hurtTime > 0 || e.getHealth() < e.getMaxHealth() * 0.5F)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (!this.isHuntable(e)) continue;
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return;
        if (this.canSee(best, true)) {
            ModLog.info("{} smells blood and sees {}", ModLog.who(this), ModLog.who(best));
            this.setTarget(best);
        } else {
            this.rushTo(best.position(), 0.8F, "smells blood in the water");
        }
    }

    // =========================================================================== ticking & damage

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickHold();
        this.tickBloodScent();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide()) return result;
        if (this.heldPrey != null) {
            // the prey fights its way free (or something lands a huge blow)
            if (source.getEntity() == this.heldPrey) this.escapeDamage += amount;
            if (this.escapeDamage >= this.escapeThreshold(this.heldPrey) || amount >= 25.0F) this.release(false);
        }
        return result;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.heldPrey != null) this.release(false);
        super.remove(reason);
    }

    // =========================================================================== young

    /**
     * Mates: live young born right there in the water (marine reptiles), or an egg laid on the bottom
     * ({@link #findNestSpot}: a water-filled spot on the floor - its egg block is waterloggable).
     */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        if (!this.givesLiveBirth()) {
            super.spawnChildFromBreeding(level, mate);
            return;
        }
        net.minecraft.server.level.ServerPlayer breeder = this.breeder(mate);
        this.setAge(6000);
        mate.setAge(6000);
        this.resetLove();
        mate.resetLove();
        level.broadcastEntityEvent(this, (byte) 18);
        AgeableMob child = this.getBreedOffspring(level, mate);
        if (!(child instanceof MarineAnimal baby)) return;
        baby.setAge(-24000);
        baby.moveTo(this.getX(), this.getY() + 0.3D, this.getZ(), this.getYRot(), 0.0F);
        DinosaurGenes a = this.getGenes();
        DinosaurGenes b = mate instanceof IndominusRex r ? r.getGenes() : null;
        baby.setGenes(a != null && b != null ? DinosaurGenes.combine(level.getRandom(), a, b) : DinosaurGenes.create(level.getRandom()));
        if (!baby.ownSexSystem() && baby.reproduction().hasSexes()) baby.setSexFromGenes(level.getRandom().nextBoolean());
        baby.setPersistenceRequired();
        level.addFreshEntityWithPassengers(baby);
        this.awardBreeding(level, breeder, mate, baby);
        baby.playAction(IndominusAction.CHIRP);
        this.playAction(IndominusAction.NUZZLE);
        ModLog.info("{} GAVE BIRTH to {} (with {})", ModLog.who(this), ModLog.who(baby), ModLog.who(mate));
    }

    /** An egg goes on the bottom: a water block over a solid floor near it (the egg block is waterloggable). */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        RandomSource random = this.getRandom();
        for (int i = 0; i < 32; i++) {
            BlockPos p = origin.offset(random.nextInt(9) - 4, -random.nextInt(8), random.nextInt(9) - 4);
            BlockState st = level.getBlockState(p);
            if (st.getFluidState().is(FluidTags.WATER) && st.getFluidState().isSource()
                    && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) {
                return p;
            }
        }
        return super.findNestSpot(level);
    }

    // =========================================================================== food items

    /** A food item it would take (fish and meat thrown into / over the water): see {@link MarineFeedGoal}. */
    public boolean wantsItem(ItemEntity item) {
        return item.isAlive() && !item.getItem().isEmpty() && this.isFood(item.getItem());
    }

    /** Eats a food item it reached. */
    public void eatItem(ItemEntity item) {
        item.getItem().shrink(1);
        if (item.getItem().isEmpty()) item.discard();
        this.onAte();
        this.playAction(IndominusAction.SWALLOW);
        ModLog.info("{} snaps up {}", ModLog.who(this), item.getItem().getHoverName().getString());
    }

    /** The boats on the water around a point (for capsizing). */
    protected List<Boat> boatsNear(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(Boat.class, new AABB(c, c).inflate(r, 4.0D, r), Entity::isAlive);
    }

    /** Footfalls out of the water are the slap of a body on the ground. */
    @Override
    protected SoundEvent footstepSound() {
        SoundEvent flop = VanillaSounds.get("entity.guardian.flop");
        return flop != null ? flop : super.footstepSound();
    }

    /** Mobs on a lead dangling over the water (the lagoon show's hanging shark). */
    public static boolean dangling(LivingEntity e) {
        return e instanceof Mob m && m.isLeashed() && !m.onGround() && !m.isInWater();
    }
}
