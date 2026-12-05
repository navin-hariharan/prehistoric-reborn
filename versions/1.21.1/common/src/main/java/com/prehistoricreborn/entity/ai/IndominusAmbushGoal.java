package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * The clever bit. You are holed up somewhere with only one or two ways out (see HidingSpotAnalyzer) and it can't get
 * at you - so, like the film, it pretends to give up:
 * <ol>
 *   <li>turns away and slinks off - silently, crouched - to a spot ~32 blocks away that you CAN'T see from where you
 *       are (behind blocks / in foliage), but from which it can watch the way(s) out,</li>
 *   <li>turns to face the exit and goes completely still and silent; the moment you are NOT looking its way its
 *       skin fades into the surroundings (movie camouflage),</li>
 *   <li>watches. Seeing you inside through the doorway doesn't make it move - it waits for you to step OUT;
 *       noises elsewhere only make it glance (your chance to sneak out while it looks away),</li>
 *   <li>the moment you are outside and in its eyes: camouflage drops and it charges out of the bushes,</li>
 *   <li>if you stay in long enough (random 1.5 - 5 minutes) it gives up and wanders off.</li>
 * </ol>
 */
public class IndominusAmbushGoal extends Goal {
    private static final int MOVING = 0;
    private static final int WAITING = 1;
    private static final int LEAVING = 2;
    /** Seen while camouflaged: it slowly reveals itself (the skin comes back), rises, stares... then roars and attacks. */
    private static final int REVEAL = 3;

    private final IndominusRex rex;
    private int phase;
    private int ticks;
    private int waited;
    private int repath;
    private Vec3 leaveTo;
    private int noPath;
    private int stuck;
    private Vec3 checkPos;
    private int revealTicks;
    private int revealLength;
    /** Ticks the quarry has been outside and in view without once looking its way. */
    private int unnoticedTicks;

    public IndominusAmbushGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.isAmbushing() && this.rex.getTarget() == null && !this.rex.isRetreating();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.phase == LEAVING) return this.ticks < 400 && this.rex.getTarget() == null && !this.rex.isRetreating();
        return this.canUse();
    }

    @Override
    public void start() {
        ModLog.debug("{} ambush: slinking off to its hiding spot {}", ModLog.who(this.rex), ModLog.pos(this.rex.getAmbushSpot()));
        this.phase = MOVING;
        this.ticks = 0;
        this.waited = 0;
        this.repath = 0;
        this.noPath = 0;
        this.stuck = 0;
        this.checkPos = this.rex.position();
        this.unnoticedTicks = 0;
        this.rex.setStalking(true);                              // silent footfalls, crouched
        this.rex.setBehaviourState(IndominusState.IDLE);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.rex.setStalking(false);
        this.rex.setRevealing(false);
        this.rex.setCamouflaged(false);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void settle() {
        this.rex.getNavigation().stop();
        this.phase = WAITING;
        this.waited = 0;
        this.rex.setAmbushWaiting(true);
    }

    private void beginReveal(Player quarry, double dist) {
        this.phase = REVEAL;
        this.revealTicks = 0;
        this.revealLength = dist < 16.0D ? 35 : 70;               // close: quick; far: a slow, dreadful reveal
        ModLog.info("{} is SEEN by {} ({} blocks) - slowly reveals itself", ModLog.who(this.rex), ModLog.who(quarry),
                ModLog.num(dist, 0));
        this.rex.getNavigation().stop();
        this.rex.setRevealing(true);                               // client: the camouflage fades out over ~3 s
        this.rex.setStalking(false);                               // rises out of its crouch
        this.rex.playAction(IndominusAction.RUMBLE);               // a low, rolling growl
    }

    /** The reveal: it rises, turns its head and then its body to the quarry, eyes locked on... then strikes (roar). */
    private void reveal(Player quarry) {
        this.revealTicks++;
        this.rex.getNavigation().stop();
        this.rex.getLookControl().setLookAt(quarry, 10.0F, 10.0F);
        if (this.revealTicks > 10 && !this.rex.isFacing(quarry.getX(), quarry.getZ(), 15.0F)) {
            this.rex.turnBodyToward(quarry.getX(), quarry.getZ(), 2.5F);
        }
        if (this.revealTicks == this.revealLength * 2 / 3) this.rex.playAction(IndominusAction.HISS);
        if (this.revealTicks >= this.revealLength) this.rex.strikeFromAmbush(quarry, IndominusRex.STRIKE_REVEALED);
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.phase == LEAVING) {
            if (--this.repath <= 0 && this.leaveTo != null) {
                this.rex.getNavigation().moveTo(this.leaveTo.x, this.leaveTo.y, this.leaveTo.z, IndominusRex.SPEED_WALK);
                this.repath = 60;
            }
            return;
        }
        Player quarry = this.rex.getAmbushQuarry();
        Vec3 spot = this.rex.getAmbushSpot();
        List<Vec3> exits = this.rex.getAmbushExits();
        if (quarry == null || spot == null || exits.isEmpty() || !quarry.isAlive() || quarry.isRemoved()
                || quarry.level() != this.rex.level() || quarry.isCreative() || quarry.isSpectator()) {
            this.rex.endAmbush();
            return;
        }
        Vec3 exit = exits.get(0);
        if (exits.size() > 1) exit = exit.add(exits.get(1)).scale(0.5D);

        if (this.phase == REVEAL) {
            this.reveal(quarry);
            return;
        }

        // ---- the quarry is OUTSIDE and in its eyes (it knows where to look: works at night too)
        boolean outsideInView = this.rex.spotsFromAmbush(quarry) || this.rex.canSee(quarry, false) && this.rex.isOutdoors(quarry);
        if (outsideInView) {
            double dist = this.rex.distanceTo(quarry);
            if (!this.rex.isCamouflaged()) {
                this.rex.strikeFromAmbush(quarry);                // not hidden yet: it simply bursts out
                return;
            }
            if (this.rex.isSpottedThroughCamo(quarry) || dist < 12.0D) {
                this.beginReveal(quarry, dist);                  // you look right at it... and it starts to appear
                return;
            }
            // out, but hasn't looked its way: it watches, perfectly still, head tracking - until you're getting away
            this.unnoticedTicks++;
            this.rex.getNavigation().stop();
            this.rex.getLookControl().setLookAt(quarry, 4.0F, 4.0F);
            if (this.unnoticedTicks > 160 || dist > 44.0D) {
                this.rex.strikeFromAmbush(quarry, IndominusRex.STRIKE_STALK);   // drops the camouflage and stalks
            }
            return;
        }
        this.unnoticedTicks = Math.max(0, this.unnoticedTicks - 2);

        if (this.phase == MOVING) {
            // walking away as if it had given up - it doesn't look back
            double d = this.rex.position().distanceToSqr(spot);
            if (--this.repath <= 0) {
                if (!this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, IndominusRex.SPEED_WALK)) this.noPath++;
                this.repath = 40;
            }
            if (d < 2.5D * 2.5D || this.ticks > 900 || this.rex.getNavigation().isDone() && d < 8.0D * 8.0D) {
                this.settle();
                return;
            }
            if (this.ticks % 40 == 0) {
                boolean moved = this.rex.position().distanceToSqr(this.checkPos) > 1.0D;
                this.checkPos = this.rex.position();
                this.stuck = moved ? 0 : this.stuck + 1;
            }
            if (this.noPath >= 1 || this.stuck >= 2) {
                // can't get there (no path / not moving): another hiding place - or make do with where it is
                this.noPath = 0;
                this.stuck = 0;
                this.repath = 0;
                if (this.rex.repickAmbushSpot()) return;
                if (!this.rex.inSightOf(quarry) && this.rex.position().distanceTo(exit) > 12.0D) {
                    ModLog.info("{} can't reach a better hiding place - lies in wait right here", ModLog.who(this.rex));
                    this.settle();
                } else {
                    // stuck in plain view of the quarry: no point pretending - it leaves (and will be back)
                    ModLog.info("{} can't get to any hiding place out of {}'s sight - abandons the ambush", ModLog.who(this.rex),
                            ModLog.who(quarry));
                    this.rex.endAmbush();
                    this.rex.ignoreTarget(quarry, 400);
                }
            }
            return;
        }

        // ---- WAITING: still, silent, camouflaged, eyes on the way out
        this.rex.getNavigation().stop();
        this.waited++;
        // camouflage only switches on while you are not looking at it (nobody sees it vanish)
        if (!this.rex.isCamouflaged() && this.waited > 20) {
            if (!this.rex.isWatchedBy(quarry)) {
                this.rex.setCamouflaged(true);
            } else {
                ModLog.debugThrottled(this.rex, "camo-watched", 100, "{} waits to camouflage: {} is looking its way", ModLog.who(this.rex),
                        ModLog.who(quarry));
            }
        }
        if (!this.rex.isFacing(exit.x, exit.z, 15.0F)) this.rex.turnBodyToward(exit.x, exit.z, 2.0F);
        Vec3 glance = this.rex.getGlance();
        Vec3 look = glance != null ? glance : exit;
        this.rex.getLookControl().setLookAt(look.x, look.y + 1.0D, look.z, 6.0F, 6.0F);   // slow, deliberate head turns

        if (this.waited > this.rex.getAmbushMax()) {
            // you stayed in long enough: it gives up and wanders off
            ModLog.info("{} GIVES UP the ambush on {} after {} s and wanders off", ModLog.who(this.rex), ModLog.who(quarry), this.waited / 20);
            this.rex.endAmbush();
            this.rex.ignoreTarget(quarry, 1200);
            this.phase = LEAVING;
            this.ticks = 0;
            this.repath = 0;
            Vec3 away = this.rex.position().subtract(exit);
            away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            double r = 40.0D + this.rex.getRandom().nextDouble() * 20.0D;
            int x = Mth.floor(this.rex.getX() + away.x * r);
            int z = Mth.floor(this.rex.getZ() + away.z * r);
            this.leaveTo = new Vec3(x + 0.5D, this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5D);
        }
    }
}
