package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Indoraptor's game with a player it has spotted (before the hunt proper - IndominusHuntGoal - takes over):
 * <ul>
 *   <li><b>While you look at it, it pretends not to be looking at you</b>: it stops dead, stands at ease, turns its
 *       head away - sniffs the floor, looks round, grooms - and holds still.</li>
 *   <li><b>The moment you look away it creeps closer</b>, low and silent, its eyes on you.</li>
 *   <li><b>It taps its claws</b> - tick, tick, tick - to make you turn round (and when you do, it isn't looking).</li>
 *   <li>Close, while you watch it, it may <b>smile</b>.</li>
 *   <li>Watched too long, it <b>slinks off sideways</b> as if it had lost interest - and circles round to come at you
 *       from another side.</li>
 *   <li>Then it <b>strikes</b>: when it gets close behind your back, or is right in your face - a pounce, a bite, or,
 *       if you are asleep or haven't seen it, the slow reach of a long arm.</li>
 * </ul>
 * Fight back (hurt it), sprint at it, or take too long, and the game is over: it means to kill.
 */
public class IndoraptorStalkGoal extends Goal {
    private static final int MAX_TICKS = 1300;

    private final Indoraptor raptor;
    @Nullable
    private Player quarry;
    private int ticks;
    private int watchedTicks;
    private int repath;
    private int tapCooldown;
    private int smileCooldown;
    private int flankTicks;
    private boolean wasWatched;
    private float lookAwayYaw;
    @Nullable
    private Vec3 flankTo;

    public IndoraptorStalkGoal(Indoraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean playable(@Nullable LivingEntity t) {
        if (!(t instanceof Player p) || !p.isAlive() || p.isCreative() || p.isSpectator() || p.isInWater()) return false;
        IndominusState s = this.raptor.getBehaviourState();
        if (s == IndominusState.SLEEP || s == IndominusState.SUBMIT || this.raptor.isFeigning() || this.raptor.isRetreating()) return false;
        if (this.raptor.isCommitted() || this.raptor.isBaby()) return false;
        // it played its game once it has been hurt by you? No - then it just means to kill
        return !(p == this.raptor.getLastHurtByMob() && this.raptor.tickCount - this.raptor.getLastHurtByMobTimestamp() < 1200);
    }

    @Override
    public boolean canUse() {
        LivingEntity t = this.raptor.getTarget();
        // only as a hunt opens (it never breaks off a chase to start playing)
        if (!this.raptor.trickReady() || !this.playable(t) || this.raptor.tickCount - this.raptor.getTargetSince() > 20) return false;
        double d = this.raptor.distanceTo(t);
        return d > 5.5D && d < 40.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return this.quarry != null && this.raptor.getTarget() == this.quarry && this.playable(this.quarry) && this.ticks < MAX_TICKS
                && this.raptor.distanceTo(this.quarry) < 48.0D;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.quarry = (Player) this.raptor.getTarget();
        this.ticks = 0;
        this.watchedTicks = 0;
        this.repath = 0;
        this.tapCooldown = 80;
        this.smileCooldown = 200;
        this.flankTo = null;
        this.wasWatched = false;
        this.raptor.endSearch();
        this.raptor.endAmbush();
        if (this.raptor.getBehaviourState() != IndominusState.IDLE) this.raptor.setBehaviourState(IndominusState.IDLE);
        ModLog.info("{} begins its GAME with {}: it pretends not to look while it creeps closer", ModLog.who(this.raptor),
                ModLog.who(this.quarry));
    }

    @Override
    public void stop() {
        this.raptor.setStalking(false);
        this.raptor.markTrickUsed();
        if (this.raptor.getTarget() != null) this.raptor.commit();     // whatever ended it, the hunt proper starts now
        this.quarry = null;
        this.flankTo = null;
    }

    @Override
    public void tick() {
        Player p = this.quarry;
        if (p == null) return;
        this.ticks++;
        if (this.tapCooldown > 0) this.tapCooldown--;
        if (this.smileCooldown > 0) this.smileCooldown--;
        Indoraptor r = this.raptor;
        if (r.isActionLocked() || r.isAttacking()) {
            r.getNavigation().stop();
            return;
        }
        double dist = r.distanceTo(p);
        boolean sees = r.canSee(p, true);
        boolean watched = r.isWatchedBy(p);
        r.setTargetVisible(sees);

        // ---- it is close enough: the game is over
        if (dist < 3.0D || dist < 5.5D && !watched && sees) {
            this.strike(p, watched, dist);
            return;
        }
        // you came at it: sprinting straight at it
        if (watched && p.isSprinting() && dist < 12.0D && movingToward(p, r)) {
            ModLog.debug("{} - {} charges at it: the game is over", ModLog.who(r), ModLog.who(p));
            r.commit();
            return;
        }

        if (watched) {
            this.pretend(p, dist);
        } else {
            this.creep(p, dist, sees);
        }
        this.wasWatched = watched;
    }

    /** You are looking at it: it stops, stands at ease and looks anywhere but at you. */
    private void pretend(Player p, double dist) {
        Indoraptor r = this.raptor;
        this.watchedTicks++;
        r.setStalking(false);
        if (this.flankTo == null) {
            r.getNavigation().stop();
        }
        float toYou = (float) (Mth.atan2(p.getZ() - r.getZ(), p.getX() - r.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        if (!this.wasWatched) {
            // you just turned round: the head snaps away, as if it had been looking elsewhere all along
            this.lookAwayYaw = toYou + (r.getRandom().nextBoolean() ? 1 : -1) * (70.0F + r.getRandom().nextFloat() * 50.0F);
            int pick = r.getRandom().nextInt(10);
            if (pick < 3) r.playAction(IndominusAction.SNIFF);
            else if (pick < 5) r.playAction(IndominusAction.LOOK_AROUND);
            else if (pick == 5) r.playAction(IndominusAction.GROOM);
        }
        float rad = this.lookAwayYaw * Mth.DEG_TO_RAD;
        Vec3 away = r.position().add(-Mth.sin(rad) * 6.0D, 0.3D, Mth.cos(rad) * 6.0D);
        r.getLookControl().setLookAt(away.x, away.y, away.z, 40.0F, 40.0F);
        // never squared up to you: the body drifts round toward where it "is looking"
        if (Math.abs(Mth.wrapDegrees(toYou - r.yBodyRot)) < 45.0F) r.turnBodyToward(away.x, away.z, 2.5F);
        // close, and you are watching: a slow, cold smile
        if (dist < 10.0D && this.smileCooldown <= 0 && r.getRandom().nextInt(90) == 0) {
            r.playAction(IndominusAction.SMILE);
            this.smileCooldown = 400;
        }
        // you've watched it a long time: it slinks off sideways as if it had lost interest... and circles round
        if (this.watchedTicks > 220 && this.flankTo == null) {
            Vec3 from = r.position().subtract(p.position());
            double a = Math.atan2(from.z, from.x) + (r.getRandom().nextBoolean() ? 1.0D : -1.0D) * Math.toRadians(95.0D);
            double rr = Math.max(9.0D, Math.min(18.0D, dist));
            this.flankTo = new Vec3(p.getX() + Math.cos(a) * rr, p.getY(), p.getZ() + Math.sin(a) * rr);
            this.flankTicks = 0;
            this.watchedTicks = 0;
            ModLog.debug("{} slinks off as if it lost interest in {} - circling round", ModLog.who(r), ModLog.who(p));
        }
        if (this.flankTo != null) this.flank();
    }

    /** You are looking away: it creeps closer, low and silent, eyes on you - and sometimes taps its claws. */
    private void creep(Player p, double dist, boolean sees) {
        Indoraptor r = this.raptor;
        this.watchedTicks = Math.max(0, this.watchedTicks - 2);
        r.setStalking(true);
        r.getLookControl().setLookAt(p, 30.0F, 30.0F);
        if (this.flankTo != null) {
            this.flank();
            return;
        }
        if (--this.repath <= 0) {
            this.repath = 8;
            double speed = dist > 16.0D ? IndominusRex.SPEED_WALK : IndominusRex.SPEED_STALK * 1.15D;
            if (!r.getNavigation().moveTo(p, speed)) r.getMoveControl().setWantedPosition(p.getX(), p.getY(), p.getZ(), speed);
        }
        // the claws, ticking on the floor behind you: turn round...
        if (dist < 12.0D && this.tapCooldown <= 0 && r.getRandom().nextInt(70) == 0) {
            r.getNavigation().stop();
            r.playAction(IndominusAction.CLAW_TAP);
            this.tapCooldown = 240;
            ModLog.debug("{} taps its claws behind {}", ModLog.who(r), ModLog.who(p));
        }
    }

    private void flank() {
        Indoraptor r = this.raptor;
        Vec3 to = this.flankTo;
        if (to == null) return;
        this.flankTicks++;
        if (--this.repath <= 0) {
            this.repath = 10;
            r.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_TROT);
        }
        if (r.position().distanceToSqr(to) < 4.0D || this.flankTicks > 200 || r.getNavigation().isDone() && this.flankTicks > 20) {
            this.flankTo = null;
            this.repath = 0;
        }
    }

    /** The end of the game: the slow reach (asleep / not looking, close), a pounce, or a bite. */
    private void strike(Player p, boolean watched, double dist) {
        Indoraptor r = this.raptor;
        r.commit();
        r.setStalking(false);
        r.getNavigation().stop();
        ModLog.info("{} STRIKES at {} ({}, {} blocks)", ModLog.who(r), ModLog.who(p), watched ? "face to face" : "from behind",
                ModLog.num(dist, 1));
        if (Indoraptor.unaware(r, p) && dist < 3.3D && r.reachReady()) {
            r.slowReach(p);
        } else if (dist > 3.3D && r.onGround()) {
            r.pounceAt(p);
        } else {
            r.turnBodyToward(p.getX(), p.getZ(), 90.0F);
            r.startAttack(IndominusAction.BITE, p);
        }
    }

    private static boolean movingToward(Player p, Indoraptor r) {
        Vec3 v = new Vec3(p.getX() - p.xo, 0.0D, p.getZ() - p.zo);
        if (v.lengthSqr() < 1.0E-4D) return false;
        Vec3 to = r.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D);
        return to.lengthSqr() > 1.0E-4D && v.normalize().dot(to.normalize()) > 0.7D;
    }

}
