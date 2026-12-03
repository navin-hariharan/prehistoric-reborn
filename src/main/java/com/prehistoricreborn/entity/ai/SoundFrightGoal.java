package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.sound.PreyFright;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.entity.sound.SoundResponse;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Prey running from a SOUND (not a hunter it can see - that is each species' own flight goal, which always comes
 * first): {@link PreyFright} decides; this moves it. RUN straight away from where the sound came from (bent round
 * walls and drops, never back toward it; a calf runs to the adults instead), for the distance the sound earned, through
 * {@link IndominusRex#fleePoint} like every other flight; then WATCH - stopped, turned to face where the sound was,
 * head up - until {@code calmSeconds} go by without another sound; then it settles and grazes again. A frightening
 * sound while it watches sends it off again; it never walks back to look.
 * <p>
 * {@link #frighten} is the entry point (HerbivoreDinosaur / SmallPetDinosaur#onHeardAsPrey): the startle, the alarm call
 * (rate-limited, the herd taking turns), the herd taking it up a few ticks apart.
 */
public class SoundFrightGoal extends Goal {
    private final IndominusRex rex;
    private int repath;
    private int runTicks;
    private int maxRunTicks;
    private Vec3 start = Vec3.ZERO;
    @Nullable
    private IndominusRex guard;
    private PreyFright.State.Phase was = PreyFright.State.Phase.CALM;

    public SoundFrightGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    // =========================================================================== the fright (called from onHeard)

    /**
     * A frightening sound at {@code src}, {@code dist} blocks off: startle, call, run - and the herd runs too. Once per
     * burst ({@link PreyFright.State#fright}); cheap when it is already running or has just stopped.
     */
    public static void frighten(IndominusRex me, Vec3 src, SoundKind kind, float volume, double dist) {
        Level level = me.level();
        long now = level.getGameTime();
        PreyFright.State st = me.preyFright();
        double run = me.isBaby() ? Math.max(6.0D, IndominusConfig.preyFleeDistanceMin() * 0.5D)
                : PreyFright.fleeDistance(kind, volume, dist, IndominusConfig.preyFleeDistanceMin(), IndominusConfig.preyFleeDistanceMax());
        if (!st.fright(now, src.x, src.y, src.z, run, 0)) return;
        ModLog.info("{} is FRIGHTENED by a {} at {} ({} blocks) - runs {} blocks", ModLog.who(me), kind, ModLog.pos(src),
                ModLog.num(dist, 0), ModLog.num(run, 0));
        if (me.isSleeping()) me.wakeUp();
        if (st.mayStartle(now) && !me.isActionLocked()) {
            me.playAction(IndominusAction.STARTLE);
            if (me.onGround()) me.setDeltaMovement(me.getDeltaMovement().add(0.0D, 0.18D, 0.0D));
        }
        List<IndominusRex> herd = IndominusConfig.preyHerdAlarm() ? herdOf(me) : List.of();
        long herdLast = com.prehistoricreborn.entity.sound.NoiseCallGate.never();
        for (IndominusRex h : herd) herdLast = Math.max(herdLast, h.preyFright().calls.lastCall());
        if (st.calls.tryCall(now, IndominusConfig.preyAlarmCooldownTicks(), herdLast)) me.soundAlarmCall();
        int ticks = 40 + (int) (run * 8.0D);
        if (me.startSoundFlight(src, ticks, true)) st.arrived(now);   // (its own stampede runs it; then it turns and watches)
        // the herd takes it up - nearest first, a few ticks apart; they don't pass it on
        for (int i = 0; i < herd.size(); i++) {
            IndominusRex h = herd.get(i);
            double d = Math.sqrt(h.distanceToSqr(me));
            double hr = h.isBaby() ? run * 0.5D : run;
            if (h.preyFright().fright(now, src.x, src.y, src.z, hr, PreyFright.herdDelay(i, d))) {
                if (h.isSleeping()) h.wakeUp();
                if (h.startSoundFlight(src, ticks, false)) h.preyFright().arrived(now);
            }
        }
    }

    /** Its herd-mates that run from sounds too: same species, within {@link PreyFright#HERD_RADIUS}, nearest first. */
    public static List<IndominusRex> herdOf(IndominusRex me) {
        double r = PreyFright.HERD_RADIUS;
        List<IndominusRex> herd = new ArrayList<>(me.level().getEntitiesOfClass(IndominusRex.class, me.getBoundingBox().inflate(r, 6.0D, r),
                h -> h != me && h.isAlive() && !h.isNoAi() && me.isSameSpecies(h) && h.distanceToSqr(me) <= r * r
                        && h.soundResponse() == SoundResponse.PREY_FLEE));
        herd.sort((a, b) -> Double.compare(a.distanceToSqr(me), b.distanceToSqr(me)));
        return herd.size() > PreyFright.MAX_HERD ? herd.subList(0, PreyFright.MAX_HERD) : herd;
    }

    // =========================================================================== the goal

    private boolean free() {
        IndominusState s = this.rex.getBehaviourState();
        return this.rex.getTarget() == null && !this.rex.busyFleeing() && !this.rex.isRetreating()
                && s != IndominusState.SLEEP && s != IndominusState.SUBMIT && !this.rex.isPassenger();
    }

    @Override
    public boolean canUse() {
        PreyFright.State st = this.rex.preyFright();
        if (!st.isActive()) return false;
        long now = this.rex.level().getGameTime();
        // something else had it all along (a fight, a hunter's chase, asleep): the fright wears off unseen
        if (st.calmed(now, IndominusConfig.preyCalmTicks()) || st.phase(now) != PreyFright.State.Phase.WATCH
                && now - st.lastHeard() > IndominusConfig.preyCalmTicks() + 200L) {
            st.calm();
            return false;
        }
        PreyFright.State.Phase p = st.phase(now);
        return (p == PreyFright.State.Phase.RUN || p == PreyFright.State.Phase.WATCH) && this.free();
    }

    @Override
    public boolean canContinueToUse() {
        PreyFright.State st = this.rex.preyFright();
        return st.isActive() && this.free();
    }

    @Override
    public void start() {
        IndominusState s = this.rex.getBehaviourState();
        if (s == IndominusState.FEED || s == IndominusState.REST || s == IndominusState.DRINK || s == IndominusState.THREAT
                || s == IndominusState.ALERT) {
            this.rex.setBehaviourState(IndominusState.IDLE);
        }
        this.was = PreyFright.State.Phase.CALM;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        PreyFright.State st = this.rex.preyFright();
        long now = this.rex.level().getGameTime();
        PreyFright.State.Phase p = st.phase(now);
        Vec3 src = new Vec3(st.sourceX(), st.sourceY(), st.sourceZ());
        if (p != this.was) {
            if (p == PreyFright.State.Phase.RUN) {
                this.start = this.rex.position();
                this.runTicks = 0;
                this.repath = 0;
                this.maxRunTicks = 40 + (int) (st.runDistance() * 10.0D);
            } else if (p == PreyFright.State.Phase.WATCH) {
                this.rex.getNavigation().stop();
            }
            this.was = p;
        }
        if (p == PreyFright.State.Phase.RUN) {
            this.run(st, src, now);
        } else if (p == PreyFright.State.Phase.WATCH) {
            // at a safe distance: stopped, turned to face where it came from, head up
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(src.x, src.z, 40.0F)) this.rex.turnBodyToward(src.x, src.z, 6.0F);
            this.rex.getLookControl().setLookAt(src.x, src.y + 1.0D, src.z, 30.0F, 30.0F);
            if (st.calmed(now, IndominusConfig.preyCalmTicks())) {
                st.calm();
                ModLog.debug("{} calms down after the noise at {}", ModLog.who(this.rex), ModLog.pos(src));
                if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.CALM_SETTLE);
            }
        }
    }

    private void run(PreyFright.State st, Vec3 src, long now) {
        this.runTicks++;
        double gone = this.rex.position().subtract(this.start).horizontalDistance();
        double left = st.runDistance() - gone;
        if (this.rex.isBaby() && (this.repath <= 0 || this.guard == null || !this.guard.isAlive())) this.guard = this.nearestAdult();
        IndominusRex guard = this.rex.isBaby() ? this.guard : null;
        if (guard != null) {
            // a calf: to the adults, on their far side from the sound
            boolean there = this.rex.distanceToSqr(guard) < Mth.square(2.5D + guard.getBbWidth());
            if (there && guard.preyFright().phase(now) != PreyFright.State.Phase.RUN || this.runTicks > this.maxRunTicks) {
                st.arrived(now);
                return;
            }
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 8;
            Vec3 away = guard.position().subtract(src).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? Vec3.ZERO : away.normalize();
            Vec3 to = guard.position().add(away.scale(1.5D + guard.getBbWidth() * 0.5D));
            this.rex.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_RUN);
            return;
        }
        if (left < 2.0D || this.runTicks > this.maxRunTicks) {
            st.arrived(now);
            return;
        }
        if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
        this.repath = 10;
        double[] dir = PreyFright.fleeDirection(this.rex.getX(), this.rex.getZ(), src.x, src.z, this.rex.getYRot(), this::blocked);
        if (dir == null) {                                          // walled in: it holds still and watches
            st.arrived(now);
            return;
        }
        Vec3 d = new Vec3(dir[0], 0.0D, dir[1]);
        // the shared flight helper finds open ground away from a point: put that point behind it, along the chosen line
        Vec3 to = this.rex.fleePoint(this.rex.position().subtract(d.scale(8.0D)), Math.max(4, (int) Math.ceil(left)));
        if (to == null || towardSource(this.rex.position(), to, src)) to = this.straight(d, left);
        if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_RUN);
    }

    /** Would going to {@code to} take it closer to the sound than it is now (and toward it)? */
    private static boolean towardSource(Vec3 from, Vec3 to, Vec3 src) {
        Vec3 step = to.subtract(from).multiply(1.0D, 0.0D, 1.0D);
        Vec3 away = from.subtract(src).multiply(1.0D, 0.0D, 1.0D);
        return step.dot(away) < 0.0D && to.subtract(src).horizontalDistanceSqr() < away.horizontalDistanceSqr();
    }

    @Nullable
    private Vec3 straight(Vec3 d, double left) {
        double len = Math.min(left, 16.0D);
        int x = Mth.floor(this.rex.getX() + d.x * len);
        int z = Mth.floor(this.rex.getZ() + d.z * len);
        int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(y - this.rex.getY()) > 6.0D) return null;
        return new Vec3(x + 0.5D, y, z + 0.5D);
    }

    /** A wall it can't step up (two blocks high at body height) or a drop of more than 4 blocks within ~6 blocks that way. */
    private boolean blocked(double dx, double dz) {
        Level level = this.rex.level();
        int feet = Mth.floor(this.rex.getY());
        double step = Math.max(1.0D, this.rex.getBbWidth() * 0.5D + 1.0D);
        for (int i = 0; i < 3; i++) {
            double r = step + i * 2.0D;
            int x = Mth.floor(this.rex.getX() + dx * r);
            int z = Mth.floor(this.rex.getZ() + dz * r);
            BlockPos body = new BlockPos(x, feet + 1, z);
            if (!level.getBlockState(body).getCollisionShape(level, body).isEmpty()
                    && !level.getBlockState(body.above()).getCollisionShape(level, body.above()).isEmpty()) {
                return true;                                         // a wall
            }
            if (i == 1) {
                int drop = 0;
                BlockPos below = new BlockPos(x, feet - 1, z);
                while (drop < 5 && level.getBlockState(below).getCollisionShape(level, below).isEmpty()
                        && level.getFluidState(below).isEmpty()) {
                    below = below.below();
                    drop++;
                }
                if (drop >= 5) return true;                         // a cliff (water below is a refuge, not a drop)
            }
        }
        return false;
    }

    @Nullable
    private IndominusRex nearestAdult() {
        IndominusRex best = null;
        double bestD = 24.0D * 24.0D;
        for (IndominusRex h : this.rex.level().getEntitiesOfClass(IndominusRex.class, this.rex.getBoundingBox().inflate(24.0D, 6.0D, 24.0D),
                h -> h != this.rex && h.isAlive() && !h.isBaby() && this.rex.isSameSpecies(h))) {
            double d = this.rex.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        return best;
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.was = PreyFright.State.Phase.CALM;
        this.guard = null;
    }
}
