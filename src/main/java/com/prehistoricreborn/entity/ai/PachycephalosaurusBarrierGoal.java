package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Pachycephalosaurus;
import com.prehistoricreborn.entity.anim.PachyRamAnim;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * "No hiding from it": the Pachycephalosaurus comes through the door (or fence) you hide behind - and on in after you.
 * <p>
 * It runs when the animal has someone to get at that it cannot reach - the player it holds a grudge against
 * ({@link Pachycephalosaurus#taunt}: hit it, shot or threw anything at it, ignored its warning, made a loud noise
 * near it) gone behind a door, a gate or a fence, or a loud noise (a bell, a goat horn, a note block) from the other
 * side of one - and while it chases that player inside a building. It finds the barrier in the way (the block between
 * it and them, else a door / gate / fence / wall / pane near them that leads through -
 * #prehistoricreborn:pachycephalosaurus_barriers; a weak wall of the rammable tag only if there is nothing else; the
 * geometry is {@link BarrierPlanner}'s), then:
 * <ol>
 *   <li>(a noise) it stops and LISTENS, head up, then turns toward it;</li>
 *   <li>walks up to the barrier, lines up square in front of it and SIZES IT UP - head down, dome to the front, a snort;</li>
 *   <li>PAWS the ground (two scrapes of a hind foot, dirt flying), BACKS UP for a run-up and CHARGES;</li>
 *   <li>the dome hits the barrier: if it holds, it cracks a little further (the block-breaking overlay, splinters, the
 *       door groans), the animal recoils (IMPACT) and shakes its head (DAZED), backs up and charges again - glass pane 1
 *       ram, wooden fence / gate 2, wooden door 3, wall 4, iron door 6 (x barrierToughness);</li>
 *   <li>the last ram SMASHES it (dropped as an item, or destroyed - barrierDrops): it lurches through, tosses its head
 *       with a bellow, and whoever hid right behind takes the full ram;</li>
 *   <li>it BARGES IN: head low, straight through the doorway along its middle (its own drive, not the path finder: the
 *       gap is only just wider than it), until its whole body is inside;</li>
 *   <li>and CHASES them through the house: after them room to room, butting them with the dome, and the next door they
 *       shut behind them goes the same way. Back out in the open, the ordinary fight takes over again.</li>
 * </ol>
 * mobGriefing off (or smashBlocks off): it never breaks a block. A wooden door, a fence gate or a wooden trapdoor it
 * NUDGES open with its dome (as a villager would open a door) and barges through. A fence, a wall, a pane or an iron
 * door - nothing it can open - it rams in vain (futileRams times: a thud, no cracks) and then gives up on that barrier.
 * <p>
 * The client poses all of it from the synced phase ({@link PachyRamAnim}, PachycephalosaurusPoser).
 */
public class PachycephalosaurusBarrierGoal extends Goal {
    private enum Mode { LISTEN_ONLY, INVESTIGATE, BARRIER, CHASE }

    private enum Step { LISTEN, WALK, APPROACH, CLOSE_IN, SIZE_UP, PAW, BACK_UP, CHARGE, IMPACT, DAZED, SMASH, NUDGE, BARGE, CHASE }

    /** How far ahead of its centre the dome is in the ramming pose (blocks, adult - measured on the posed model). */
    private static final double DOME_REACH = 1.75D;
    /** The run-up it backs off for (blocks, if there is room). */
    private static final double RUN_UP = 3.0D;
    private static final double BACK_SPEED = 0.085D;
    /** How fast it drives through a doorway (blocks per tick: a determined trot). */
    private static final double BARGE_SPEED = 0.19D;
    /** How far around the quarry it looks for a way through (blocks). */
    private static final int SCAN = 8;
    /** How far it keeps track of the one it holds a grudge against (blocks; farther, it has lost them - for now). */
    private static final double TRACK = 24.0D;

    private final Pachycephalosaurus rex;
    private Mode mode = Mode.BARRIER;
    private Step step = Step.WALK;
    private int stepTicks;
    private int ticks;
    private int checkCooldown;
    private boolean listenFirst;
    @Nullable
    private Player quarry;
    @Nullable
    private Vec3 noise;
    // ---- the barrier: the bottom block of the 2-high column it rams, the side it attacks from, its near face
    @Nullable
    private Barrier barrier;
    private int hits;
    private int futile;
    private boolean broken;
    private boolean charging;
    private boolean done;
    // ---- barging in, and the chase indoors
    private double bargeBest;
    private int bargeProgressAt;
    private int repath;
    private int attackCooldown;
    private int unreachable;
    /** Barriers it gave up on (packed pos -> game time it may try again). */
    private final Map<Long, Long> failed = new HashMap<>();
    /** Rams a barrier has already taken (packed pos -> {rams, game time}): an attack that was broken off resumes. */
    private final Map<Long, long[]> damage = new HashMap<>();

    public PachycephalosaurusBarrierGoal(Pachycephalosaurus rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    // =========================================================================== choosing

    @Override
    public boolean canUse() {
        Pachycephalosaurus r = this.rex;
        if (r.isBaby() || !r.isAlive() || r.isFleeing() || r.isRetreating() || r.isInWater() || r.getContestPartner() != null
                || r.getBehaviourState() == IndominusState.SUBMIT || r.getBehaviourState() == IndominusState.SLEEP) {
            return false;
        }
        // (in the air - a hop, a knock-back - the path finder can't plan: look again once it has landed)
        if (!r.onGround()) return false;
        Vec3 heard = r.getNoise(160);
        // a NEW noise makes it stop and listen at once; the same bell rung over and over only once per
        // noiseCallCooldownSeconds (it still goes for it - every 15-20 ticks, like the grudge - but no listening loop)
        boolean fresh = heard != null && r.noiseAge() < 8 && r.getTarget() == null && r.mayListen(heard);
        if (this.checkCooldown > 0 && !fresh) {
            this.checkCooldown--;
            return false;
        }
        this.checkCooldown = 15 + r.getRandom().nextInt(6);
        this.done = false;
        Player p = r.getGrudgePlayer();
        if (p != null && r.distanceToSqr(p) > TRACK * TRACK && !r.hasLineOfSight(p)) p = null;
        if (p == null && heard == null) return false;
        this.quarry = p;
        this.noise = heard;
        this.listenFirst = fresh;
        this.barrier = null;
        Vec3 goal = p != null ? p.position() : heard;
        Path path = p != null ? r.getNavigation().createPath(p, 0) : r.getNavigation().createPath(BlockPos.containing(goal), 0);
        if (path != null && path.canReach()) {
            if (p != null) {
                if (r.getTarget() != p) r.pursue(p);                      // can get at them: the chase
                if (IndominusConfig.pachyBarrierRam() && (this.indoors(p) || this.indoors(r))) {
                    this.mode = Mode.CHASE;                                // in a building: its own chase, through the doorways
                    return true;
                }
                this.mode = Mode.LISTEN_ONLY;                              // in the open: the ordinary fight (HerbivoreDefendGoal)
                return fresh;
            }
            this.mode = Mode.INVESTIGATE;                                  // a noise it can walk to
            return true;
        }
        Barrier b = IndominusConfig.pachyBarrierRam() ? this.findBarrier(goal, path) : null;
        if (b == null) {
            this.checkCooldown = 40;                                       // no way through: don't search again too soon
            if (p != null) ModLog.debugThrottled(r, "nobarrier", 200, "{} can't get at {} and finds no way through",
                    ModLog.who(r), p.getName().getString());
            this.mode = Mode.LISTEN_ONLY;
            return fresh;
        }
        this.barrier = b;
        this.mode = Mode.BARRIER;
        r.setBarrierTarget(b.base);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        Pachycephalosaurus r = this.rex;
        return !this.done && this.ticks < 2400 && r.isAlive() && !r.isFleeing() && !r.isRetreating() && !r.isInWater()
                && r.getBehaviourState() != IndominusState.SUBMIT;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.futile = 0;
        this.broken = false;
        this.done = false;
        this.unreachable = 0;
        this.repath = 0;
        this.rex.getNavigation().stop();
        if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        // a charge the fight goal had started (at you, behind the door) is called off: this is how it gets in. The
        // target stays - it is still after you (and the action-lock goal, which only runs without one, stays out of it)
        this.rex.cancelCharge();
        if (this.quarry != null && this.rex.getTarget() == null) this.rex.pursue(this.quarry);
        if (this.mode == Mode.BARRIER && this.barrier != null) {
            this.takeOn(this.barrier);
            this.enter(this.listenFirst ? Step.LISTEN : Step.APPROACH);
            return;
        }
        this.enter(this.listenFirst ? Step.LISTEN : this.mode == Mode.CHASE ? Step.CHASE : Step.WALK);
    }

    /** Sets about this barrier (resuming the rams it already took, if it was at it a moment ago). */
    private void takeOn(Barrier b) {
        this.barrier = b;
        this.mode = Mode.BARRIER;
        this.hits = 0;
        this.futile = 0;
        this.broken = false;
        long[] hurt = this.damage.get(b.base.asLong());
        if (hurt != null && this.rex.level().getGameTime() - hurt[1] < 400L) this.hits = (int) Math.min(hurt[0], b.hitsNeeded - 1);
        this.rex.setBarrierTarget(b.base);
        ModLog.info("{} goes for the {} at {} to get at {} ({})", ModLog.who(this.rex), b.describe(), b.base.toShortString(),
                this.quarry != null ? this.quarry.getName().getString() : "the " + this.rex.getNoiseName(),
                b.open ? "mobGriefing off: it will push it open" : b.futile ? "it cannot break it" : b.hitsNeeded + " rams");
    }

    @Override
    public void stop() {
        this.rex.setBarrierPhase(PachyRamAnim.NONE, 0);
        this.rex.setBarrierBusy(false);
        if (this.charging) this.rex.setCharging(false);
        this.charging = false;
        if (this.barrier != null && !this.broken && this.hits == 0) this.barrier.crack(this.rex, -1);
        this.rex.getNavigation().stop();
        this.rex.setBarrierTarget(null);
        this.barrier = null;
        this.quarry = null;
        this.noise = null;
    }

    private void enter(Step s) {
        this.step = s;
        this.stepTicks = 0;
        Barrier b = this.barrier;
        int strength = b == null ? 0 : b.futile ? PachyRamAnim.HEAVY : b.strength;
        int phase = switch (s) {
            case LISTEN -> PachyRamAnim.LISTEN;
            case SIZE_UP -> PachyRamAnim.SIZE_UP;
            case PAW -> PachyRamAnim.PAW;
            case BACK_UP -> PachyRamAnim.BACK_UP;
            case CHARGE -> PachyRamAnim.CHARGE;
            case IMPACT -> PachyRamAnim.IMPACT;
            case DAZED -> PachyRamAnim.DAZED;
            case SMASH -> PachyRamAnim.SMASH;
            case NUDGE -> PachyRamAnim.NUDGE;
            case BARGE -> PachyRamAnim.BARGE;
            default -> PachyRamAnim.NONE;
        };
        this.rex.setBarrierPhase(phase, strength);
        // from squaring up until it is through, it is "at the door": its head right up against / into the frame
        this.rex.setBarrierBusy(s != Step.LISTEN && s != Step.WALK && s != Step.APPROACH && s != Step.CHASE);
        boolean charge = s == Step.CHARGE;
        if (charge != this.charging) this.rex.setCharging(charge);
        this.charging = charge;
    }

    // =========================================================================== the sequence

    @Override
    public void tick() {
        Pachycephalosaurus r = this.rex;
        this.ticks++;
        this.stepTicks++;
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.quarry != null && (!this.quarry.isAlive() || r.getGrudgePlayer() != this.quarry)) this.quarry = null;
        Barrier b = this.barrier;
        if (b != null && !this.broken && this.atBarrier() && !b.stillThere(r.level())) {
            ModLog.info("{}: the {} is open / gone - through it", ModLog.who(r), b.describe());
            this.through();
            return;
        }
        if ((this.mode == Mode.BARRIER || this.mode == Mode.CHASE) && this.quarry == null && this.noise == null && !this.broken) {
            this.done = true;                                              // lost interest: nothing to get at any more
            return;
        }
        switch (this.step) {
            case LISTEN -> this.listen();
            case WALK -> this.walk();
            case APPROACH -> this.approach();
            case CLOSE_IN -> this.closeIn();
            case SIZE_UP -> this.sizeUp();
            case PAW -> this.paw();
            case BACK_UP -> this.backUp();
            case CHARGE -> this.charge();
            case IMPACT -> this.impact();
            case DAZED -> this.dazed();
            case SMASH -> this.smash();
            case NUDGE -> this.nudge();
            case BARGE -> this.barge();
            case CHASE -> this.chase();
        }
    }

    /** Working on a barrier that is still meant to be in the way (not yet broken / opened / through). */
    private boolean atBarrier() {
        return switch (this.step) {
            case APPROACH, CLOSE_IN, SIZE_UP, PAW, BACK_UP, CHARGE, IMPACT, DAZED -> true;
            default -> false;
        };
    }

    /** Head up, still, turning toward the noise. */
    private void listen() {
        Pachycephalosaurus r = this.rex;
        this.hold();
        Vec3 at = this.noise != null ? this.noise : this.quarry != null ? this.quarry.getEyePosition() : null;
        if (at != null) {
            r.getLookControl().setLookAt(at.x, at.y, at.z, 30.0F, 30.0F);
            if (this.stepTicks > 6) r.turnBodyToward(at.x, at.z, 5.0F);
        }
        if (this.stepTicks == 3 && r.noiseCall()) r.playSound(ModSounds.PACHY_AMBIENT.get(), 1.0F, r.getVoicePitch() * 1.1F);   // a questioning grunt
        if (this.stepTicks < PachyRamAnim.LISTEN_TICKS) return;
        switch (this.mode) {
            case BARRIER -> this.enter(Step.APPROACH);
            case INVESTIGATE -> this.enter(Step.WALK);
            case CHASE -> this.enter(Step.CHASE);
            default -> this.finish();
        }
    }

    /** To the noise (no barrier in the way, or through it now): then a look round. */
    private void walk() {
        Pachycephalosaurus r = this.rex;
        Vec3 to = this.noise;
        if (to == null) {
            this.finish();
            return;
        }
        if (r.position().distanceToSqr(to) < 3.0D * 3.0D || this.stepTicks > 240) {
            Vec3 heard = this.noise;
            r.clearNoise();
            this.noise = null;
            this.mode = Mode.LISTEN_ONLY;
            if (r.mayListen(heard)) {
                this.enter(Step.LISTEN);                                   // nothing there: it stands and listens a while
            } else {
                this.checkCooldown = 40;                                   // the same bell again and again: it just stands there
                this.finish();
            }
            return;
        }
        if (this.stepTicks % 20 == 1) r.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_TROT);
    }

    /** Up to the barrier (a few blocks in front of it, square on). */
    private void approach() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) {
            this.finish();
            return;
        }
        Vec3 stand = b.lanePoint(this.standOff());
        double d = r.position().subtract(stand).horizontalDistance();
        if (d < 1.4D) {
            this.enter(Step.CLOSE_IN);
            return;
        }
        if (this.stepTicks > 260 || this.stepTicks > 40 && r.getNavigation().isDone() && d > 3.0D) {
            ModLog.info("{} can't get to the {} - gives up on it", ModLog.who(r), b.describe());
            this.giveUp(b);
            return;
        }
        if (this.stepTicks % 15 == 1) r.getNavigation().moveTo(stand.x, stand.y, stand.z, IndominusRex.SPEED_RUN);
        Vec3 c = b.faceCentre(1.0D);
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
    }

    /** The last steps, lining up exactly. */
    private void closeIn() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) return;
        Vec3 stand = b.lanePoint(this.standOff());
        r.getNavigation().stop();
        double d = r.position().subtract(stand).horizontalDistance();
        Vec3 c = b.faceCentre(1.0D);
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        if (d < 0.3D || this.stepTicks > 40) {
            this.hold();
            if (b.open) this.enter(Step.NUDGE);
            else this.enter(Step.SIZE_UP);
            return;
        }
        r.getMoveControl().setWantedPosition(stand.x, r.getY(), stand.z, IndominusRex.SPEED_WALK * 0.8D);
    }

    /** How far from the face it stands: to ram, a stride back; to push a door open, the dome against it. */
    private double standOff() {
        Barrier b = this.barrier;
        double reach = this.reach();
        double want = b != null && b.open ? reach + 0.05D : reach + 0.55D;
        return b == null ? want : Math.max(reach + 0.02D, Math.min(want, b.maxStand));
    }

    private double reach() {
        return DOME_REACH * this.rex.getScale();
    }

    /** Squares up: square on to the barrier, head down, a snort. */
    private void sizeUp() {
        Pachycephalosaurus r = this.rex;
        this.hold();
        this.faceBarrier(8.0F);
        if (this.stepTicks == 5) this.voice(ModSounds.PACHY_THREAT.get(), 1.4F, r.getVoicePitch());
        if (this.stepTicks >= PachyRamAnim.SIZE_UP_TICKS) this.enter(this.hits == 0 ? Step.PAW : Step.BACK_UP);
    }

    /** Pawing the ground: two scrapes, dirt kicked up behind, a snort with the first. */
    private void paw() {
        Pachycephalosaurus r = this.rex;
        this.hold();
        this.faceBarrier(8.0F);
        int t = this.stepTicks - PachyRamAnim.PAW_LEAN;
        if (t == 1) this.voice(ModSounds.PACHY_THREAT.get(), 1.2F, r.getVoicePitch() * 0.95F);
        // each scrape drags back over the ground from ~42 % to ~72 % of its 14 ticks
        if (t > 0 && t % PachyRamAnim.PAW_SCRAPE == 8 && t < 2 * PachyRamAnim.PAW_SCRAPE) this.scrape();
        if (this.stepTicks >= PachyRamAnim.PAW_TICKS) this.enter(Step.BACK_UP);
    }

    private void scrape() {
        Pachycephalosaurus r = this.rex;
        float yaw = r.yBodyRot * Mth.DEG_TO_RAD;
        // the right foot, just behind the hips (right of the body: -x of the model)
        double fx = r.getX() - Mth.cos(yaw) * 0.2D * r.getScale() + Mth.sin(yaw) * 0.3D;
        double fz = r.getZ() - Mth.sin(yaw) * 0.2D * r.getScale() - Mth.cos(yaw) * 0.3D;
        BlockPos below = BlockPos.containing(fx, r.getY() - 0.2D, fz);
        BlockState ground = r.level().getBlockState(below);
        if (ground.isAir()) return;
        r.playSound(ground.getSoundType().getStepSound(), 0.9F, 0.7F);
        if (r.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), fx + Mth.sin(yaw) * 0.25D, r.getY() + 0.1D,
                    fz - Mth.cos(yaw) * 0.25D, 10, 0.12D, 0.05D, 0.12D, 0.12D);
        }
    }

    /** Backs straight off, still facing it, for a run-up. */
    private void backUp() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) return;
        r.getNavigation().stop();
        r.getMoveControl().setWantedPosition(r.getX(), r.getY(), r.getZ(), 0.0D);
        this.faceBarrier(10.0F);
        double dist = b.distance(r.position());
        double want = Math.min(this.reach() + RUN_UP, b.maxStand);
        if (this.stepTicks == 2 && this.hits > 0) this.voice(ModSounds.PACHY_THREAT.get(), 1.1F, r.getVoicePitch() * 1.05F);
        boolean blocked = this.stepTicks > 6 && r.horizontalCollision;
        if (dist >= want - 0.05D || this.stepTicks > 50 || blocked) {
            this.hold();
            this.enter(Step.CHARGE);
            return;
        }
        // straight back along the lane, drifting onto its centre line
        Vec3 lat = b.lateral(r.position());
        Vec3 v = b.out.scale(BACK_SPEED).subtract(lat.scale(0.12D));
        r.setDeltaMovement(v.x, r.getDeltaMovement().y, v.z);
    }

    /** The charge: head down, straight at it. */
    private void charge() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) return;
        r.getNavigation().stop();
        Vec3 aim = b.lanePoint(-1.5D);
        r.getMoveControl().setWantedPosition(aim.x, r.getY(), aim.z, IndominusRex.SPEED_CHARGE * 1.15D);
        Vec3 c = b.faceCentre(1.0D);
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        r.useStamina(0.6F);
        double dist = b.distance(r.position());
        double closing = Math.max(0.0D, -r.getDeltaMovement().dot(b.out));
        if (dist <= this.reach() + closing * 0.5D) {
            this.contact();
            return;
        }
        if (this.stepTicks > 30 || this.stepTicks > 8 && r.horizontalCollision && closing < 0.02D) {
            ModLog.debug("{}: the charge at the {} stalled - backs up again", ModLog.who(r), b.describe());
            this.enter(Step.BACK_UP);
        }
    }

    /** The dome meets the barrier. */
    private void contact() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) return;
        this.hold();
        Vec3 at = b.faceCentre(1.0D);
        r.crack(at, 1.6F);
        if (b.futile) {
            this.futile++;
            ModLog.info("{} rams the {} - in vain ({} of {})", ModLog.who(r), b.describe(), this.futile, IndominusConfig.pachyFutileRams());
            b.thud(r, at, false);
            this.recoil(b, 0.34D);
            this.enter(Step.IMPACT);
            return;
        }
        this.hits++;
        if (this.hits >= b.hitsNeeded) {
            ModLog.info("{} SMASHES through the {} at {} ({} rams)", ModLog.who(r), b.describe(), b.base.toShortString(), this.hits);
            b.smash(r);
            this.broken = true;
            this.damage.remove(b.base.asLong());
            // whoever hid right behind it takes the full ram
            Player p = this.quarry;
            if (p != null && b.distance(p.position()) < 0.2D && b.distance(p.position()) > -3.2D && b.lateral(p.position()).length() < 1.6D) {
                r.ramThrough(p);
            }
            Vec3 in = b.out.scale(-0.22D);
            r.setDeltaMovement(in.x, r.getDeltaMovement().y, in.z);
            r.hasImpulse = true;
            r.passThrough(100);
            this.enter(Step.SMASH);
            return;
        }
        ModLog.info("{} rams the {} ({} of {})", ModLog.who(r), b.describe(), this.hits, b.hitsNeeded);
        this.damage.put(b.base.asLong(), new long[]{this.hits, r.level().getGameTime()});
        b.thud(r, at, true);
        b.crack(r, Math.min(9, (int) (10.0F * this.hits / b.hitsNeeded)));
        this.recoil(b, b.strength == PachyRamAnim.HEAVY ? 0.36D : 0.3D);
        this.enter(Step.IMPACT);
    }

    private void recoil(Barrier b, double strength) {
        Vec3 back = b.out.scale(strength);
        this.rex.setDeltaMovement(back.x, 0.04D, back.z);
        this.rex.hasImpulse = true;
    }

    /** Thrown back by the blow (the push does the stagger; the poses do the rest). */
    private void impact() {
        this.rex.getNavigation().stop();
        this.rex.getMoveControl().setWantedPosition(this.rex.getX(), this.rex.getY(), this.rex.getZ(), 0.0D);
        if (this.stepTicks >= PachyRamAnim.IMPACT_TICKS) this.enter(Step.DAZED);
    }

    /** Shakes it off - then again, or gives up (in vain too often). */
    private void dazed() {
        Pachycephalosaurus r = this.rex;
        this.hold();
        Barrier b = this.barrier;
        if (this.stepTicks == 3) this.voice(ModSounds.PACHY_AMBIENT.get(), 1.0F, r.getVoicePitch() * 0.85F);
        if (this.stepTicks < PachyRamAnim.DAZED_TICKS) return;
        if (b != null && b.futile && this.futile >= IndominusConfig.pachyFutileRams()) {
            ModLog.info("{} can't get through the {} - gives up", ModLog.who(r), b.describe());
            this.voice(ModSounds.PACHY_THREAT.get(), 1.5F, r.getVoicePitch() * 0.9F);   // a frustrated snort
            this.giveUp(b);
            return;
        }
        this.enter(Step.BACK_UP);
    }

    /** Through: the lurch, the head toss and the bellow. */
    private void smash() {
        Pachycephalosaurus r = this.rex;
        if (this.stepTicks == 7) this.voice(ModSounds.PACHY_CALL.get(), 2.0F, r.getVoicePitch());
        if (this.stepTicks > 4) {
            r.getNavigation().stop();
            r.getMoveControl().setWantedPosition(r.getX(), r.getY(), r.getZ(), 0.0D);
        }
        if (this.stepTicks >= PachyRamAnim.SMASH_TICKS) this.through();
    }

    /** mobGriefing off: presses the door / gate / trapdoor open with its dome. */
    private void nudge() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        this.hold();
        this.faceBarrier(8.0F);
        if (b != null && this.stepTicks == PachyRamAnim.NUDGE_OPEN_TICK) {
            ModLog.info("{} pushes the {} at {} open with its dome", ModLog.who(r), b.describe(), b.base.toShortString());
            b.open(r);
            this.broken = true;
            r.passThrough(100);
        }
        if (this.stepTicks >= PachyRamAnim.NUDGE_TICKS) this.through();
    }

    /** The barrier is out of the way: in through the gap (then after them, or on to the noise). */
    private void through() {
        Pachycephalosaurus r = this.rex;
        this.broken = true;
        r.passThrough(100);
        Barrier b = this.barrier;
        // (right in front of it - where the last ram or the nudge leaves it: straight in. Farther off - someone else
        // opened it while it was still on its way - the path finder takes it in through the doorway)
        if (b != null && (this.quarry != null || this.noise != null) && b.inward(r.position()) < BarrierPlanner.bargeDepth(b.opt)
                && b.distance(r.position()) < 4.0D && b.lateral(r.position()).length() < 1.2D) {
            ModLog.info("{} barges in through the {} at {}", ModLog.who(r), b.describe(), b.base.toShortString());
            this.bargeBest = b.inward(r.position());
            this.bargeProgressAt = 0;
            this.enter(Step.BARGE);
            return;
        }
        this.inside();
    }

    /**
     * Barging in: head low, straight through the doorway along its middle - its own drive, not the path finder's (the
     * gap is barely wider than it: an open door's panel leaves 13/16 of a block), with nothing of its head caught on
     * the frame - until the whole body is inside.
     */
    private void barge() {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) {
            this.inside();
            return;
        }
        r.getNavigation().stop();
        r.getMoveControl().setWantedPosition(r.getX(), r.getY(), r.getZ(), 0.0D);
        r.passThrough(40);
        double in = b.inward(r.position());
        if (in >= BarrierPlanner.bargeDepth(b.opt)) {
            this.inside();
            return;
        }
        if (in > this.bargeBest + 0.02D) {
            this.bargeBest = in;
            this.bargeProgressAt = this.stepTicks;
        }
        if (this.stepTicks - this.bargeProgressAt > 16 || this.stepTicks > 70) {
            ModLog.info("{} is held up in the doorway of the {} ({} blocks in) - on after them on foot", ModLog.who(r), b.describe(),
                    ModLog.num(in, 2));
            this.inside();
            return;
        }
        // the first strides are a lunge (the burst through the splinters), then a steady, determined walk
        double speed = this.stepTicks < 5 ? 0.11D + 0.02D * this.stepTicks : BARGE_SPEED;
        double[] v = BarrierPlanner.bargeVelocity(b.opt, r.getX(), r.getZ(), speed);
        r.setDeltaMovement(v[0], r.getDeltaMovement().y, v[1]);
        Vec3 into = b.lanePoint(-3.0D);
        r.turnBodyToward(into.x, into.z, 18.0F);
        Player p = this.quarry;
        if (p != null) r.getLookControl().setLookAt(p, 30.0F, 30.0F);
        else r.getLookControl().setLookAt(into.x, r.getEyeY(), into.z, 30.0F, 30.0F);
        if (this.stepTicks == 2) this.voice(ModSounds.PACHY_THREAT.get(), 1.3F, r.getVoicePitch() * 0.95F);
    }

    /** Inside (through the barrier): after them through the house - or on to the noise. */
    private void inside() {
        Pachycephalosaurus r = this.rex;
        r.setBarrierTarget(null);
        r.passThrough(30);
        this.barrier = null;
        this.broken = false;
        this.hits = 0;
        if (this.quarry != null) {
            this.mode = Mode.CHASE;
            this.unreachable = 0;
            this.repath = 0;
            if (r.getTarget() == null) r.pursue(this.quarry);
            this.enter(Step.CHASE);
            return;
        }
        if (this.noise != null) {
            this.mode = Mode.INVESTIGATE;
            this.enter(Step.WALK);
            return;
        }
        this.finish();
    }

    /**
     * After them through the house: room to room by the path finder (an open door or a broken one is no obstacle), the
     * dome when it gets to them, and the next door they shut behind them rammed down (or pushed open) the same way.
     * Back out in the open, the ordinary fight takes over.
     */
    private void chase() {
        Pachycephalosaurus r = this.rex;
        Player p = this.quarry;
        if (p == null) {
            this.finish();
            return;
        }
        r.getLookControl().setLookAt(p, 30.0F, 30.0F);
        if (r.getTarget() == null) r.pursue(p);
        double dist = r.distanceTo(p);
        boolean sees = r.hasLineOfSight(p);
        double butt = this.reach() + 0.45D + p.getBbWidth() * 0.5D;
        if (sees && dist <= butt && Math.abs(p.getY() - r.getY()) < 2.0D) {
            r.getNavigation().stop();
            r.turnBodyToward(p.getX(), p.getZ(), 15.0F);
            if (this.attackCooldown <= 0 && !r.isAttacking() && r.isFacing(p.getX(), p.getZ(), 35.0F)) {
                r.startAttack(IndominusAction.HEADBUTT, p);                // the dome, up close
                this.attackCooldown = 22 + r.getRandom().nextInt(8);
            }
            return;
        }
        if (r.isAttacking()) return;
        if (--this.repath > 0) return;
        this.repath = 10;
        if (!r.onGround()) {
            this.repath = 2;
            return;
        }
        Path path = r.getNavigation().createPath(p, 1);
        if (path != null && path.canReach()) {
            this.unreachable = 0;
            if (this.stepTicks > 40 && !this.indoors(p) && !this.indoors(r)) {
                ModLog.info("{} chases {} back out into the open", ModLog.who(r), p.getName().getString());
                this.finish();                                             // out in the open: the ordinary fight
                return;
            }
            r.getNavigation().moveTo(path, IndominusRex.SPEED_RUN);
            return;
        }
        // shut in again (an inner door, a gate): through that too
        Barrier b = IndominusConfig.pachyBarrierRam() ? this.findBarrier(p.position(), path) : null;
        if (b != null) {
            this.takeOn(b);
            this.enter(Step.APPROACH);
            return;
        }
        this.unreachable += 10;
        if (path != null) r.getNavigation().moveTo(path, IndominusRex.SPEED_RUN);   // as near as it can get
        if (this.unreachable > 160) {
            ModLog.info("{} can't get at {} - leaves off", ModLog.who(r), p.getName().getString());
            r.playSound(ModSounds.PACHY_THREAT.get(), 1.4F, r.getVoicePitch() * 0.9F);
            this.checkCooldown = 60;
            this.finish();
        }
    }

    /** Under a roof (in a house, a barn, a cave). */
    private boolean indoors(net.minecraft.world.entity.Entity e) {
        return !this.rex.isOutdoors(e);
    }

    private void finish() {
        Pachycephalosaurus r = this.rex;
        if (this.quarry != null && r.getTarget() == null) r.pursue(this.quarry);
        if (this.mode != Mode.BARRIER && this.mode != Mode.CHASE) r.clearNoise();
        this.done = true;                                                  // (ends the goal)
        this.rex.setBarrierPhase(PachyRamAnim.NONE, 0);
    }

    private void giveUp(Barrier b) {
        this.failed.put(b.base.asLong(), this.rex.level().getGameTime() + 900L);
        this.rex.clearNoise();
        this.noise = null;
        this.done = true;
        this.rex.setBarrierPhase(PachyRamAnim.NONE, 0);
    }

    /**
     * Its snorts and bellow at the barrier: after a player it holds a grudge against, every one (the ram sequence as it
     * was); after a mere noise (a bell rung behind the door), rate-limited like its other calls at noises.
     */
    private void voice(SoundEvent sound, float volume, float pitch) {
        if (this.quarry != null || this.rex.noiseCall()) this.rex.playSound(sound, volume, pitch);
    }

    /** Standing still (its own legs: no drift from an old move order). */
    private void hold() {
        Pachycephalosaurus r = this.rex;
        r.getNavigation().stop();
        r.getMoveControl().setWantedPosition(r.getX(), r.getY(), r.getZ(), 0.0D);
        Vec3 v = r.getDeltaMovement();
        r.setDeltaMovement(v.x * 0.5D, v.y, v.z * 0.5D);
    }

    /** Square on to the barrier: facing straight down the lane, eyes on it. */
    private void faceBarrier(float step) {
        Pachycephalosaurus r = this.rex;
        Barrier b = this.barrier;
        if (b == null) return;
        r.turnBodyToward(r.getX() - b.out.x * 8.0D, r.getZ() - b.out.z * 8.0D, step);
        Vec3 c = b.faceCentre(1.0D);
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
    }

    // =========================================================================== finding the way through

    /**
     * The barrier between it and {@code goal} ({@link BarrierPlanner#options}: straight along the line to it, else any
     * near them - or near where its path gave out - with ground to stand on in front and a way on behind), weighed by
     * how hard it is; the first of the best three it can walk up to.
     */
    @Nullable
    private Barrier findBarrier(Vec3 goal, @Nullable Path path) {
        Level level = this.rex.level();
        long now = level.getGameTime();
        for (Iterator<Map.Entry<Long, Long>> it = this.failed.entrySet().iterator(); it.hasNext(); ) {
            if (it.next().getValue() < now) it.remove();
        }
        for (Iterator<Map.Entry<Long, long[]>> it = this.damage.entrySet().iterator(); it.hasNext(); ) {
            if (now - it.next().getValue()[1] > 400L) it.remove();
        }
        boolean walls = IndominusConfig.pachyRamWalls();
        LevelCells cells = new LevelCells(level);
        int[] end = null;
        if (path != null && path.getEndNode() != null) {
            BlockPos e = path.getEndNode().asBlockPos();
            end = new int[]{e.getX(), e.getY(), e.getZ()};
        }
        Vec3 me = this.rex.position();
        List<BarrierPlanner.Option> found = BarrierPlanner.options(cells, me.x, me.y, me.z, goal.x, goal.y, goal.z, end, SCAN, walls);
        List<Barrier> options = new ArrayList<>();
        double reach = this.reach();
        for (BarrierPlanner.Option o : found) {
            BlockPos base = new BlockPos(o.x, o.y, o.z);
            if (this.failed.containsKey(base.asLong())) continue;
            // another of the herd is already battering this one: leave it to it (it will follow through the gap)
            if (!level.getEntitiesOfClass(Pachycephalosaurus.class, new AABB(base).inflate(12.0D),
                    other -> other != this.rex && other.isAlive() && base.equals(other.getBarrierTarget())).isEmpty()) {
                continue;
            }
            Barrier b = new Barrier(o);
            if (!b.measure(level)) continue;
            if (b.futile && IndominusConfig.pachyFutileRams() <= 0) continue;
            if (o.maxStand < reach + 0.05D) continue;                     // no room in front to get its head to it
            b.score = o.score + (b.futile ? 8.0D : 0.0D) + (b.hitsNeeded - 1) * 0.5D
                    + (!b.open && o.maxStand < reach + 0.35D ? 2.0D : 0.0D);   // (cramped: hardly a run-up)
            options.add(b);
        }
        options.sort((x, y) -> Double.compare(x.score, y.score));
        int tried = 0;
        for (Barrier b : options) {
            if (++tried > 3) break;
            Vec3 stand = b.lanePoint(Math.max(reach + 0.02D, Math.min(reach + 0.55D, b.maxStand)));
            if (this.rex.position().subtract(stand).horizontalDistanceSqr() < 1.0D) return b;   // already there
            Path to = this.rex.getNavigation().createPath(BlockPos.containing(stand.x, stand.y + 0.1D, stand.z), 1);
            if (to != null && to.canReach()) return b;
            ModLog.debug("{}: can't walk up to the {} at {}", ModLog.who(this.rex), b.describe(), b.base.toShortString());
        }
        return null;
    }

    /** The world as {@link BarrierPlanner} sees it. */
    private static final class LevelCells implements BarrierPlanner.Cells {
        private final Level level;
        private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

        LevelCells(Level level) {
            this.level = level;
        }

        @Override
        public double[] box(int x, int y, int z) {
            BlockState s = this.level.getBlockState(this.at.set(x, y, z));
            if (s.isAir()) return null;
            VoxelShape shape = s.getCollisionShape(this.level, this.at);
            if (shape.isEmpty()) return null;
            AABB bb = shape.bounds();
            return new double[]{bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ};
        }

        @Override
        public boolean fluid(int x, int y, int z) {
            return !this.level.getFluidState(this.at.set(x, y, z)).isEmpty();
        }

        @Override
        public int kind(int x, int y, int z) {
            BlockState s = this.level.getBlockState(this.at.set(x, y, z));
            return kindOf(this.level, this.at, s);
        }

        @Override
        public int axis(int x, int y, int z) {
            BlockState s = this.level.getBlockState(this.at.set(x, y, z));
            if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock) {
                return s.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING).getAxis() == Direction.Axis.X ? 0 : 2;
            }
            return -1;
        }
    }

    /** What a block is to the animal (BarrierPlanner's kinds): an open door, gate or trapdoor is no barrier. */
    static int kindOf(Level level, BlockPos p, BlockState s) {
        if (s.isAir() || s.getCollisionShape(level, p).isEmpty()) return BarrierPlanner.NONE;
        if (s.is(Pachycephalosaurus.BARRIERS)) {
            if (s.getBlock() instanceof DoorBlock) return s.getValue(DoorBlock.OPEN) ? BarrierPlanner.NONE : BarrierPlanner.DOOR;
            if (s.getBlock() instanceof FenceGateBlock) return s.getValue(FenceGateBlock.OPEN) ? BarrierPlanner.NONE : BarrierPlanner.GATE;
            if (s.getBlock() instanceof TrapDoorBlock && s.getValue(TrapDoorBlock.OPEN)) return BarrierPlanner.NONE;
            return BarrierPlanner.BARRIER;
        }
        if (s.is(Pachycephalosaurus.RAMMABLE) && !s.is(BlockTags.LEAVES)) return BarrierPlanner.WEAK_WALL;
        return BarrierPlanner.NONE;
    }

    // =========================================================================== one barrier

    /** The 2-high column it rams (or opens): the bottom block, the side it comes from, how hard it is. */
    private static final class Barrier {
        final BarrierPlanner.Option opt;
        final BlockPos base;
        /** From the barrier toward its side (the way it backs off). */
        final Direction side;
        final Vec3 out;
        /** The farthest from the face it can stand in the lane in front (blocks). */
        final double maxStand;
        int hitsNeeded = 1;
        int strength = PachyRamAnim.MEDIUM;
        /** mobGriefing off and it can be opened: it pushes it open. */
        boolean open;
        /** It can neither break nor open it: it rams in vain. */
        boolean futile;
        double score;
        String name = "barrier";

        Barrier(BarrierPlanner.Option o) {
            this.opt = o;
            this.base = new BlockPos(o.x, o.y, o.z);
            Direction d = Direction.NORTH;
            for (Direction h : Direction.Plane.HORIZONTAL) {
                if (h.getStepX() == o.dx && h.getStepZ() == o.dz) d = h;
            }
            this.side = d;
            this.out = new Vec3(o.dx, 0.0D, o.dz);
            this.maxStand = o.maxStand;
        }

        /** Works out how many rams it takes / whether it can open it. False: nothing there after all. */
        boolean measure(Level level) {
            boolean grief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && IndominusConfig.smashBlocks();
            int most = 0;
            boolean unbreakable = false, openable = true, heavy = false, any = false;
            for (int k = 0; k < 2; k++) {
                BlockPos p = this.base.above(k);
                BlockState s = level.getBlockState(p);
                if (s.getCollisionShape(level, p).isEmpty()) continue;
                any = true;
                if (k == 0 || this.name.equals("barrier")) this.name = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().replace('_', ' ');
                if (!canOpen(level, p, s)) openable = false;
                int h = hitsFor(level, p, s);
                if (h < 0) unbreakable = true;
                most = Math.max(most, h);
                if (isIron(level, p, s) || s.is(BlockTags.WALLS) || s.requiresCorrectToolForDrops()) heavy = true;
            }
            if (!any) return false;
            this.hitsNeeded = Math.max(1, most);
            this.strength = heavy ? PachyRamAnim.HEAVY : this.hitsNeeded <= 1 ? PachyRamAnim.LIGHT : PachyRamAnim.MEDIUM;
            if (grief && !unbreakable) return true;
            if (!grief && openable) {
                this.open = true;
                return true;
            }
            this.futile = true;
            return true;
        }

        /** Rams to break it (-1: it can't). */
        static int hitsFor(Level level, BlockPos p, BlockState s) {
            float hardness = s.getDestroySpeed(level, p);
            if (hardness < 0.0F) return -1;
            boolean iron = isIron(level, p, s);
            if (iron && !IndominusConfig.pachyRamIronDoors()) return -1;
            int n = Mth.ceil(Math.max(0.3F, hardness));
            if (s.is(BlockTags.WALLS)) n *= 2;
            else if (iron) n += 1;
            else if (s.requiresCorrectToolForDrops()) n += 2;
            n = Mth.clamp(n, 1, 8);
            return Math.max(1, (int) Math.round(n * IndominusConfig.pachyBarrierToughness()));
        }

        static boolean isIron(Level level, BlockPos p, BlockState s) {
            if (s.getBlock() instanceof DoorBlock) return !DoorBlock.isWoodenDoor(level, p);
            if (s.getBlock() instanceof TrapDoorBlock) return !s.is(BlockTags.WOODEN_TRAPDOORS);
            return s.is(Blocks.IRON_BARS);
        }

        /** What a villager could open: wooden doors, fence gates, wooden trapdoors. */
        static boolean canOpen(Level level, BlockPos p, BlockState s) {
            if (s.getBlock() instanceof DoorBlock) return DoorBlock.isWoodenDoor(level, p);
            if (s.getBlock() instanceof FenceGateBlock) return true;
            if (s.getBlock() instanceof TrapDoorBlock) return s.is(BlockTags.WOODEN_TRAPDOORS);
            return false;
        }

        String describe() {
            return this.name;
        }

        /** Is it still in the way (not broken, not opened - by it or by someone else)? */
        boolean stillThere(Level level) {
            for (int k = 0; k < 2; k++) {
                BlockPos p = this.base.above(k);
                BlockState s = level.getBlockState(p);
                if (s.getCollisionShape(level, p).isEmpty()) continue;
                if (kindOf(level, p, s) != BarrierPlanner.NONE) return true;
                // (a block of a weak wall it is ramming counts as there; an open door's panel at the side does not)
                if (!(s.getBlock() instanceof DoorBlock) && !(s.getBlock() instanceof FenceGateBlock) && !(s.getBlock() instanceof TrapDoorBlock)) {
                    return true;
                }
            }
            return false;
        }

        /** The point on the near face's centre line, {@code up} blocks above the doorway's floor. */
        Vec3 faceCentre(double up) {
            return new Vec3(this.opt.faceX(), this.opt.doorFloor + up, this.opt.faceZ());
        }

        /** The point in the lane in front, {@code d} blocks out from the face (on its floor). */
        Vec3 lanePoint(double d) {
            return new Vec3(this.opt.faceX() + this.out.x * d, this.opt.floorAt(d), this.opt.faceZ() + this.out.z * d);
        }

        /** How far out from the face a position is (negative: through / behind it). */
        double distance(Vec3 pos) {
            return (pos.x - this.opt.faceX()) * this.out.x + (pos.z - this.opt.faceZ()) * this.out.z;
        }

        /** How far in past the column's centre line a position is (blocks; negative: still outside). */
        double inward(Vec3 pos) {
            return -((pos.x - (this.base.getX() + 0.5D)) * this.out.x + (pos.z - (this.base.getZ() + 0.5D)) * this.out.z);
        }

        /** Sideways offset of a position from the lane's centre line. */
        Vec3 lateral(Vec3 pos) {
            Vec3 d = new Vec3(pos.x - this.opt.faceX(), 0.0D, pos.z - this.opt.faceZ());
            return d.subtract(this.out.scale(d.dot(this.out)));
        }

        /** The block-breaking overlay on the column (stage 0..9; -1 clears it). */
        void crack(Pachycephalosaurus rex, int stage) {
            Level level = rex.level();
            for (int k = 0; k < 2; k++) {
                BlockPos p = this.base.above(k);
                if (stage >= 0 && level.getBlockState(p).getCollisionShape(level, p).isEmpty()) continue;
                level.destroyBlockProgress(k == 0 ? rex.getId() : -rex.getId() - 1000000, p, stage);
            }
        }

        /** A ram that doesn't break it: the block's own knock (a door groans as when zombies batter it), splinters. */
        void thud(Pachycephalosaurus rex, Vec3 at, boolean damaging) {
            Level level = rex.level();
            BlockState s = level.getBlockState(this.base);
            if (s.getCollisionShape(level, this.base).isEmpty()) s = level.getBlockState(this.base.above());
            if (s.getBlock() instanceof DoorBlock) {
                level.levelEvent(DoorBlock.isWoodenDoor(level, this.base) ? 1019 : 1020, this.base, 0);   // zombie at the door
            } else {
                level.playSound(null, this.base, s.getSoundType().getHitSound(), SoundSource.BLOCKS, 1.6F, 0.6F);
                level.playSound(null, this.base, s.getSoundType().getBreakSound(), SoundSource.BLOCKS, damaging ? 0.7F : 0.3F, 0.55F);
            }
            if (level instanceof ServerLevel sl) {
                Vec3 p = at.add(this.out.scale(0.15D));
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.x, p.y, p.z, damaging ? 22 : 8,
                        0.25D + Math.abs(this.out.z) * 0.2D, 0.35D, 0.25D + Math.abs(this.out.x) * 0.2D, 0.15D);
            }
        }

        /** The last ram: the column is smashed (dropped as items, or destroyed) - only the barrier's own two blocks. */
        void smash(Pachycephalosaurus rex) {
            Level level = rex.level();
            boolean drops = IndominusConfig.pachyBarrierDrops();
            BlockState s = level.getBlockState(this.base);
            if (s.getBlock() instanceof DoorBlock) level.levelEvent(1021, this.base, 0);       // the door crashes in
            this.crack(rex, -1);
            for (int k = 0; k < 2; k++) {
                BlockPos p = this.base.above(k);
                BlockState st = level.getBlockState(p);
                if (st.getCollisionShape(level, p).isEmpty()) continue;
                if (level instanceof ServerLevel sl) {
                    Vec3 c = Vec3.atCenterOf(p);
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y, c.z, 30, 0.3D, 0.4D, 0.3D, 0.25D);
                }
                level.destroyBlock(p, drops, rex);
            }
        }

        /** mobGriefing off: opens it as a villager would (wooden door, fence gate, wooden trapdoor). */
        void open(Pachycephalosaurus rex) {
            Level level = rex.level();
            Direction going = this.side.getOpposite();
            for (int k = 0; k < 2; k++) {
                BlockPos p = this.base.above(k);
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof DoorBlock door) {
                    if (!door.isOpen(s)) door.setOpen(rex, level, s, p, true);
                    return;                                                  // (both halves)
                }
                if (s.getBlock() instanceof FenceGateBlock && !s.getValue(FenceGateBlock.OPEN)) {
                    BlockState o = s.setValue(FenceGateBlock.OPEN, true);
                    if (o.getValue(FenceGateBlock.FACING) == going.getOpposite()) o = o.setValue(FenceGateBlock.FACING, going);   // swings away
                    level.setBlock(p, o, 10);
                    level.playSound(null, p, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 1.0F, 0.95F);
                    level.gameEvent(rex, GameEvent.BLOCK_OPEN, p);
                } else if (s.getBlock() instanceof TrapDoorBlock && !s.getValue(TrapDoorBlock.OPEN)) {
                    level.setBlock(p, s.setValue(TrapDoorBlock.OPEN, true), 10);
                    level.playSound(null, p, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.95F);
                    level.gameEvent(rex, GameEvent.BLOCK_OPEN, p);
                }
            }
        }
    }
}
