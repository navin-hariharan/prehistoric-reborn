package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The plant an animal is eating, shared with the client so the FEEDING animation (client/model/FeedingAnimator) can put
 * the mouth exactly on it: the server's feeding goal calls {@link #set} when the meal starts and {@link #clear} when it
 * ends; the client eases the aim in and out and counts the meal's ticks ({@link FeedingCycle}). The owner (a
 * {@link HerbivoreDinosaur} or a small pet) defines the two synced values and implements {@link FeedingPose} through
 * this object, and calls {@link #tickClient()} every client tick.
 * <p>
 * Synced: the bite point's block, and one int: bit 0 a meal is on, bits 1-3 the {@link FeedingCycle.Style}, bits 4-21
 * the point within the block (3 x 6 bits), bits 22-29 a meal counter (a new meal restarts the client's clock).
 */
public final class FeedTarget {
    private final IndominusRex owner;
    private final EntityDataAccessor<BlockPos> posData;
    private final EntityDataAccessor<Integer> specData;
    // ---- server
    private int seq;
    @Nullable
    private Vec3 point;
    // ---- client
    private float aim, aimO;
    private int meal;
    private int lastSeq = -1;
    private boolean hasPoint;
    private double px, py, pz, pxO, pyO, pzO;
    private int style;

    public FeedTarget(IndominusRex owner, EntityDataAccessor<BlockPos> posData, EntityDataAccessor<Integer> specData) {
        this.owner = owner;
        this.posData = posData;
        this.specData = specData;
    }

    // =========================================================================== server

    /** A meal starts: the mouth goes to this point (world coordinates), eaten in this style. */
    public void set(Vec3 bite, FeedingCycle.Style style) {
        BlockPos bp = BlockPos.containing(bite);
        int fx = quant(bite.x - bp.getX());
        int fy = quant(bite.y - bp.getY());
        int fz = quant(bite.z - bp.getZ());
        this.seq = this.seq + 1 & 0xFF;
        this.point = new Vec3(bp.getX() + fx / 63.0D, bp.getY() + fy / 63.0D, bp.getZ() + fz / 63.0D);
        this.owner.getEntityData().set(this.posData, bp);
        this.owner.getEntityData().set(this.specData, 1 | style.ordinal() << 1 | fx << 4 | fy << 10 | fz << 16 | this.seq << 22);
    }

    /**
     * A meal of this plant block starts: the bite point and style from {@link PlantFood} (a block it doesn't know - a
     * species' own fare - is bitten at its top, plucked like a bush).
     */
    public void setPlant(BlockPos pos) {
        Vec3 bite = this.bitePointOf(pos);
        net.minecraft.world.level.block.state.BlockState st = this.owner.level().getBlockState(pos);
        PlantFood.Kind k = PlantFood.kindOf(st, this.owner.level(), pos);
        this.set(bite, k != null ? k.style : FeedingCycle.Style.BROWSE);
    }

    /** Where the mouth closes on this plant block (see {@link PlantFood#bitePoint}). */
    public Vec3 bitePointOf(BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState st = this.owner.level().getBlockState(pos);
        PlantFood.Kind k = PlantFood.kindOf(st, this.owner.level(), pos);
        return k != null ? PlantFood.bitePoint(k, st, pos, this.owner.headCenter()) : new Vec3(pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D);
    }

    private int closeTicks;

    /**
     * Server, before a meal: brings the animal to where its mouth reaches the bite point at that height (its feeding
     * envelope, {@link FeedingEnvelope#reach}), steering the last bit itself; true once it is there (or has tried for
     * a couple of seconds - the head then makes up the difference as far as it can). Call each tick while approaching.
     */
    public boolean closeIn(Vec3 bite, double speed) {
        double[] band = FeedingEnvelope.reach(this.owner, bite.y - this.owner.getY());
        if (band == null) return true;
        double dx = bite.x - this.owner.getX(), dz = bite.z - this.owner.getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d >= band[0] - 0.05D && d <= band[1] + 0.05D || ++this.closeTicks > 50) {
            this.closeTicks = 0;
            return true;
        }
        double k = d < 1.0E-3D ? 0.0D : (d - 0.5D * (band[0] + band[1])) / d;
        this.owner.getNavigation().stop();
        this.owner.getMoveControl().setWantedPosition(this.owner.getX() + dx * k, this.owner.getY(), this.owner.getZ() + dz * k, speed);
        return false;
    }

    /** The meal is over (or interrupted). */
    public void clear() {
        this.point = null;
        this.closeTicks = 0;
        int spec = this.owner.getEntityData().get(this.specData);
        if ((spec & 1) != 0) this.owner.getEntityData().set(this.specData, spec & ~1);
    }

    /** Server: the bite point of the meal on now, or null. */
    @Nullable
    public Vec3 point() {
        return this.point;
    }

    private static int quant(double f) {
        return Mth.clamp((int) Math.round(f * 63.0D), 0, 63);
    }

    // =========================================================================== client

    /** Every client tick: eases the aim in (a meal on and the animal in its FEED state) or out; counts the meal's ticks. */
    public void tickClient() {
        int spec = this.owner.getEntityData().get(this.specData);
        boolean on = (spec & 1) != 0 && this.owner.getBehaviourState() == IndominusState.FEED && !this.owner.isDeadOrDying();
        BlockPos bp = this.owner.getEntityData().get(this.posData);
        double tx = bp.getX() + (spec >> 4 & 63) / 63.0D;
        double ty = bp.getY() + (spec >> 10 & 63) / 63.0D;
        double tz = bp.getZ() + (spec >> 16 & 63) / 63.0D;
        int s = spec >> 22 & 0xFF;
        this.pxO = this.px;
        this.pyO = this.py;
        this.pzO = this.pz;
        if (on) {
            if (s != this.lastSeq) {
                this.lastSeq = s;
                this.meal = 0;
            } else {
                this.meal = Math.min(this.meal + 1, 10000);
            }
            this.style = spec >> 1 & 7;
            if (!this.hasPoint || this.aim < 0.02F) {           // a fresh meal: straight to the new plant
                this.px = this.pxO = tx;
                this.py = this.pyO = ty;
                this.pz = this.pzO = tz;
                this.hasPoint = true;
            } else {                                              // (the same meal moving on: eased)
                this.px += (tx - this.px) * 0.3D;
                this.py += (ty - this.py) * 0.3D;
                this.pz += (tz - this.pz) * 0.3D;
            }
        }
        this.aimO = this.aim;
        float want = on ? 1.0F : 0.0F;
        this.aim += (want - this.aim) * 0.16F + Math.signum(want - this.aim) * 0.012F;
        this.aim = Mth.clamp(this.aim, 0.0F, 1.0F);
        if (this.aim <= 0.0F && !on) this.hasPoint = false;
    }

    public float aim(float pt) {
        float a = Mth.lerp(pt, this.aimO, this.aim);
        return a * a * (3.0F - 2.0F * a);
    }

    public float mealTime(float pt) {
        return this.meal + pt;
    }

    public int style() {
        return this.style;
    }

    /**
     * The bite point in the model's frame (see {@link FeedingPose#feedTarget}): relative to the animal's (interpolated)
     * position, turned into its body's frame and divided by the size the renderer draws it at (its sizeScale).
     */
    public boolean modelPoint(float pt, float[] out) {
        if (!this.hasPoint) return false;
        IndominusRex e = this.owner;
        double dx = Mth.lerp(pt, this.pxO, this.px) - Mth.lerp(pt, e.xo, e.getX());
        double dy = Mth.lerp(pt, this.pyO, this.py) - Mth.lerp(pt, e.yo, e.getY());
        double dz = Mth.lerp(pt, this.pzO, this.pz) - Mth.lerp(pt, e.zo, e.getZ());
        float yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        double fwd = -Mth.sin(yaw) * dx + Mth.cos(yaw) * dz;
        double left = Mth.cos(yaw) * dx + Mth.sin(yaw) * dz;
        float k = 16.0F / Math.max(0.01F, e.sizeScale());
        out[0] = (float) (left * k);
        out[1] = (float) (24.0D - dy * k);
        out[2] = (float) (-fwd * k);
        return true;
    }
}
