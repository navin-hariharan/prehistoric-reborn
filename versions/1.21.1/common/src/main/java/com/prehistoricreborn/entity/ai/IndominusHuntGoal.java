package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Movie-style hunting. Phases:
 * <ul>
 *   <li>STALK  - the quarry hasn't seen it (or not for {@code stealthForgetSeconds}: IndominusRex#quarryAware):
 *                crouched, slow and silent (no footsteps, no calls), working round out of the quarry's view, closing in</li>
 *   <li>AMBUSH - got close unseen: a snarl and an explosive charge out of nowhere</li>
 *   <li>(spotted: the quarry turned and saw it, heard it, was hit - the stalk ends at once in a full-speed CHASE; a
 *                quarry that already knows it is there is never stalked: the hunt opens with the chase)</li>
 *   <li>ROAR   - at a rival, or out of an ambush it was found in; now and then at a quarry standing its ground</li>
 *   <li>THREAT - a timid individual facing an aware quarry that stands its ground sometimes gives a brief threat display
 *                first (bristle, hiss, back up, roar) - and then charges. A quarry that runs is never displayed at.</li>
 *   <li>CHASE  - runs its quarry down (stamina-limited: after a long sprint it slows to a panting trot),
 *                snapping, clawing, stomping and tail-whipping whatever is in reach</li>
 *   <li>CHARGE - head-down sprint that commits to its line: a headbutt if it connects, otherwise it overshoots,
 *                skids and swings back round (SKID)</li>
 * </ul>
 * Eyes first: it is started by IndominusSpotGoal (the quarry was SEEN), "seeing" means inside the view cone with a
 * clear line of sight, and every attack needs the quarry in view (the tail whip: seen within the last half second,
 * i.e. it watched it dodge behind). The one exception is TOUCH: something under its belly, against its legs / flank /
 * tail, or hitting it from point blank is felt (IndominusRex#feels) - it knows exactly where that is, whirls round,
 * stomps what is under it and whips what is behind it. No cheating: out of sight it only goes where it last saw it or to the NEWEST
 * sound it heard - so a snowball thrown elsewhere sends it running there. After a while
 * without contact it gives up the chase and starts searching (see IndominusAlertGoal). If it can't path to the
 * quarry it pushes straight at it (smashing weak blocks if allowed) and eventually gives up.
 * <p>
 * <b>How it runs</b> ([hunting] config; the geometry is PursuitPlanner / PackTactics / EscapePlanner, tested in the
 * harness simulator HuntSimTest): it runs to where the quarry WILL be (the intercept, from the velocity it has seen),
 * re-plans its path only when that point has really moved, and over the last stretch of open ground it drops the path
 * and steers straight in; it lunges the last gap ({@link IndominusRex#tryPounce}); it brakes into a hairpin instead of
 * circling, and a quarry dodging round a tree trunk is met head-on round the other side. Out of sight it runs on along
 * the line the quarry took (dead reckoning) before falling back to the last spot and the search (SearchPlanner: the
 * line it took, the cover there, a widening circle). A pack shares a plan (PackBlackboard: drive, flank on the side
 * the quarry isn't watching, cut it off ahead, feint, then all in at once from different sides); alone it drives its
 * quarry against walls, cliffs and water (cornering). A quarry in deep water is swum after - or, by a non-swimmer,
 * waited for on the bank where it will come out; one perched out of reach (a pillar, a tree) is waited for out of its
 * sight (SIEGE); a player behind a shield is flanked. Each species runs in its own style (PursuitPlanner.Style).
 */
public class IndominusHuntGoal extends Goal {
    private static final int STALK = 0;
    private static final int AMBUSH = 1;
    private static final int ROAR = 2;
    private static final int THREAT = 3;
    private static final int CHASE = 4;
    private static final int CHARGE = 5;
    private static final int SKID = 6;
    /** The quarry is perched out of reach (a pillar, a tree, a roof): wait out of its sight for it to come down. */
    private static final int SIEGE = 7;

    private static final int LOSE_TRACK_TICKS = 140;

    private final IndominusRex rex;
    private int phase;
    private int phaseTicks;
    private int attackCooldown;
    private int chargeCooldown;
    private int roarCooldown;
    private int repath;
    private int unseenTicks;
    private int stuckTicks;
    /** In the water: the closest it has got to its aim, and how long since it last got closer. */
    private double waterBest = Double.MAX_VALUE;
    private int waterNoProgress;
    private boolean pathOk;
    private boolean unreachable;
    /** Ticks it has had the quarry in sight and close, but no attack could land (holed up behind a door / wall). */
    private int frustration;
    @Nullable
    private Vec3 lastKnown;
    /** Where it last actually SAW / felt the quarry (sounds can be decoys or come off a roof). */
    private Vec3 lastSeen;
    @Nullable
    private LivingEntity quarry;

    // ---- pursuit ([hunting]; PursuitPlanner)
    /** The quarry's line as SEEN (velocity smoothed from its sightings). */
    private final PursuitPlanner.Track track = new PursuitPlanner.Track();
    private final PursuitPlanner.OrbitWatch orbit = new PursuitPlanner.OrbitWatch();
    private final PursuitPlanner.CircleWatch circle = new PursuitPlanner.CircleWatch();
    private PursuitPlanner.Style style = PursuitPlanner.Style.BRUTE;
    /** Since the last sighting it has a newer fix from a sound / a pack-mate (then it goes there, no dead reckoning). */
    private boolean newerFix;
    /** Ticks left of a brake-and-pivot after it caught itself circling the quarry. */
    private int pivot;
    @Nullable
    private Vec3 pathGoal;
    private int sincePath;
    private boolean lineClear;
    private int lineCheck;
    @Nullable
    private Vec3 lineGoal;
    @Nullable
    private Vec3 reckoned;
    private double lastDist = -1.0D;
    /** Ticks the gap has been growing (an ambusher whose rush failed breaks off). */
    private int losing;
    @Nullable
    private Vec3 siegeSpot;
    private int siegeTicks;
    @Nullable
    private Vec3 bankSpot;
    private int bankCheck;
    @Nullable
    private double[] weakSide;
    private int weakCheck;
    private String tactic = "";

    public IndominusHuntGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean validTarget(@Nullable LivingEntity t) {
        if (t == null || !t.isAlive() || t.isRemoved()) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return this.rex.canAttack(t) && this.rex.canReach(t);          // flew off / dived out of reach: fight over
    }

    @Override
    public boolean canUse() {
        IndominusState s = this.rex.getBehaviourState();
        return !this.rex.isBaby() && !this.rex.isRetreating() && this.validTarget(this.rex.getTarget())
                && s != IndominusState.SLEEP && s != IndominusState.SUBMIT && !this.rex.isFeigning();
    }

    /**
     * Out of reach, but only because it has climbed up somewhere (a pillar, a tree, a roof) close by: the hunt goes on
     * as a SIEGE - it waits out of sight for it to come down.
     */
    private boolean siegeable(@Nullable LivingEntity t) {
        if (t == null || !t.isAlive() || t.isRemoved() || IndominusConfig.huntSiegeSeconds() <= 0.0D) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator() || p.getAbilities().flying)) return false;
        if (!(t instanceof Player) && !t.onGround()) return false;          // flying / swimming things are just out of reach
        if (!this.rex.canAttack(t) || t.isInWater() || this.rex.canReach(t)) return false;
        double dx = t.getX() - this.rex.getX();
        double dz = t.getZ() - this.rex.getZ();
        return t.getY() > this.rex.getY() + 1.5D && dx * dx + dz * dz < 24.0D * 24.0D;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = this.rex.getTarget();
        IndominusState s = this.rex.getBehaviourState();
        return t == this.quarry && (this.validTarget(t) || this.siegeable(t)) && !this.rex.isRetreating() && s != IndominusState.SUBMIT
                && s != IndominusState.SLEEP && !this.rex.isFeigning() && this.rex.distanceToSqr(t) < 72.0D * 72.0D;
    }

    @Override
    public void start() {
        LivingEntity t = this.rex.getTarget();
        this.quarry = t;
        this.phaseTicks = 0;
        this.repath = 0;
        this.unseenTicks = 0;
        this.stuckTicks = 0;
        this.waterBest = Double.MAX_VALUE;
        this.waterNoProgress = 0;
        this.attackCooldown = 0;
        this.chargeCooldown = 60;
        this.unreachable = false;
        this.frustration = 0;
        this.lastKnown = t == null ? null : t.position();
        this.lastSeen = this.lastKnown;
        this.track.reset();
        if (t != null) this.track.update(t.getX(), t.getZ(), 0.3D);
        this.orbit.reset();
        this.style = HuntSupport.styleOf(this.rex);
        this.newerFix = false;
        this.pivot = 0;
        this.pathGoal = null;
        this.sincePath = 99;
        this.lineCheck = 0;
        this.reckoned = null;
        this.lastDist = -1.0D;
        this.losing = 0;
        this.siegeSpot = null;
        this.siegeTicks = 0;
        this.bankSpot = null;
        this.weakSide = null;
        this.tactic = "";
        this.rex.endSearch();
        boolean fromAmbush = this.rex.consumeAmbushStrike();
        boolean revealed = this.rex.consumeAmbushRevealed();
        this.rex.endAmbush();
        IndominusState s = this.rex.getBehaviourState();
        if (s != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        if (t == null) return;

        double dist = Math.sqrt(this.rex.distanceToSqr(t));
        float size = this.size();
        boolean personLike = displaysAt(t);
        if (fromAmbush) {
            // seen and revealed: it stands there and ROARS, then charges; burst out of cover: snarl and charge
            this.enter(revealed && this.roarCooldown <= 0 ? ROAR : AMBUSH);
            return;
        }
        if (t instanceof IndominusRex) {
            // a rival in its territory: square up and roar a challenge, then go for it - to the death
            this.enter(dist > 6.0D * size && this.roarCooldown <= 0 ? ROAR : CHASE);
            return;
        }
        if (this.rex.opensWithCharge(t)) {
            ModLog.info("{} HUNT START on {} (dist {}, laser target) - CHARGES", ModLog.who(this.rex), ModLog.who(t), ModLog.num(dist, 1));
            this.enter(dist > 4.0D * size ? CHARGE : CHASE);
            this.chargeCooldown = 0;
            return;
        }
        boolean felt = this.rex.feels(t);
        // stealth: has the quarry seen it (or known of it) in the last stealthForgetSeconds? Then no sneaking at all.
        boolean aware = this.rex.quarryAware(t) || this.rex.knownTo(t);
        if (aware) this.rex.revealTo(t);
        ModLog.info("{} HUNT START on {} (dist {}, {}, quarry {})", ModLog.who(this.rex), ModLog.who(t), ModLog.num(dist, 1),
                felt ? "felt it" : "spotted", aware ? "AWARE: full-speed chase" : "unaware: stalk");
        if (felt || this.rex.opensWithPounce()) {
            this.enter(CHASE);                                   // right on top of it (or about to drop on it from a tree)
        } else if (!aware) {
            // it hasn't seen the hunter (or not for a long time): creep up on it, then the ambush from close range
            this.enter(dist > AMBUSH_RANGE * size ? STALK : AMBUSH);
        } else if (personLike && dist > 9.0D * size && t.getDeltaMovement().horizontalDistanceSqr() < 0.0025D
                && this.rex.canStartThreatDisplay() && this.rex.getRandom().nextFloat() < 0.1F + 0.3F * (1.0F - this.rex.getBoldness())) {
            this.enterThreat();                                  // a timid one facing someone who stands their ground: the
                                                                 // brief threat display, then the charge
        } else {
            // it knows: no stalk - run it down at full speed
            this.enter(CHASE);
        }
    }

    /** Closer than this (x its size) to an unaware quarry, the stalk ends in the ambush: snarl, charge, strike. */
    private static final double AMBUSH_RANGE = 10.0D;

    @Override
    public void stop() {
        this.rex.setCharging(false);
        this.rex.setStalking(false);
        this.rex.setCamouflaged(false);
        this.rex.setTargetVisible(false);
        if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.rex.setHuntTactic("");
        // lost contact with a living quarry (hid / ran / target dropped): go and search where it was last noticed
        LivingEntity q = this.quarry;
        ModLog.info("{} hunt ended (quarry {}, {})", ModLog.who(this.rex), ModLog.who(q),
                q == null || !q.isAlive() ? "dead / gone" : this.rex.isRetreating() ? "retreating" : this.unreachable ? "can't reach it" : "lost contact");
        if (q != null && q.isAlive() && !q.isRemoved() && this.rex.isAlive() && this.rex.getTarget() == null
                && this.lastKnown != null && this.rex.getBehaviourState() != IndominusState.SUBMIT && !this.rex.isRetreating()) {
            // hid somewhere with only one or two ways out? lie in wait outside, camouflaged. Otherwise search.
            // the hiding place is read from where it last SAW the quarry, not from the last noise (a decoy, a door
            // clicking on a roof...), unless that is all it has
            Vec3 hideout = this.lastSeen != null ? this.lastSeen : this.lastKnown;
            boolean ambush = q instanceof Player player && this.rex.tryBeginAmbush(hideout, player);
            // the search starts where it was last noticed and follows the line it was running on (SearchPlanner)
            if (!ambush && !this.unreachable) {
                this.rex.beginSearch(this.lastKnown, q, new Vec3(this.track.vx(), 0.0D, this.track.vz()), this.unseenTicks);
            }
        }
        this.quarry = null;
    }

    /** Who gets the full display (threat posture, roar) before the attack: people, monsters and anything big. */
    private static boolean displaysAt(LivingEntity t) {
        return t instanceof Player || t instanceof AbstractVillager || t instanceof Enemy || t.getBbWidth() >= 1.2F;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private float size() {
        return this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
    }

    private static final String[] PHASES = {"STALK", "AMBUSH", "ROAR", "THREAT", "CHASE", "CHARGE", "SKID", "SIEGE"};

    private void enter(int phase) {
        if (phase != this.phase || this.phaseTicks > 0) {
            ModLog.debug("{} hunt phase -> {} (quarry {})", ModLog.who(this.rex), PHASES[phase], ModLog.who(this.rex.getTarget()));
        }
        this.phase = phase;
        this.phaseTicks = 0;
        this.repath = 0;
        if (phase != CHARGE) this.rex.setCharging(false);
        if (phase != STALK) {
            this.rex.setStalking(false);
            this.rex.setCamouflaged(false);                       // the attack starts: the skin flashes back
        }
        if (phase == CHARGE) this.rex.setCharging(true);
    }

    private void enterThreat() {
        this.enter(THREAT);
        this.rex.markThreatDisplayed();
        this.rex.setBehaviourState(IndominusState.THREAT);
        this.rex.playAction(IndominusAction.HISS);
    }

    @Override
    public void tick() {
        LivingEntity target = this.rex.getTarget();
        if (target == null) return;
        this.phaseTicks++;
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.chargeCooldown > 0) this.chargeCooldown--;
        if (this.roarCooldown > 0) this.roarCooldown--;
        if (this.phase == THREAT) this.rex.claimState();

        // ---- what does it actually know about the quarry's position? (eyes - or touch: under it / hitting it)
        boolean sees = this.rex.canSee(target, true);
        boolean felt = this.rex.feels(target);
        boolean aware = sees || felt;
        this.rex.setTargetVisible(aware);
        if (aware) {
            this.lastKnown = target.position();
            this.lastSeen = this.lastKnown;
            this.unseenTicks = 0;
            this.track.update(target.getX(), target.getZ(), 0.3D);
            this.newerFix = false;
            this.reckoned = null;
        } else {
            this.unseenTicks++;
            this.track.coast();
            Vec3 heard = this.rex.consumeHeardTargetPos();
            if (heard != null) {
                this.lastKnown = heard;
                this.unseenTicks = Math.min(this.unseenTicks, 20);
                this.newerFix = true;
            }
            // teamwork (T. rex): a pack-mate in the same fight has it in sight - it runs to where they see it;
            // or it follows the quarry's scent (V-Rex)
            if (this.unseenTicks % 5 == 1 && (this.rex.packSees(target) || this.rex.smells(target))) {
                this.lastKnown = target.position();
                this.unseenTicks = Math.min(this.unseenTicks, 20);
                this.newerFix = true;
            }
        }
        // an enemy that hurt it, or the one that drove it off before: it means to win - it keeps looking twice as long
        boolean enemy = target == this.rex.getGrudge()
                || target == this.rex.getLastHurtByMob() && this.rex.tickCount - this.rex.getLastHurtByMobTimestamp() < 600;
        if (this.phase != SIEGE && this.unseenTicks > (enemy ? LOSE_TRACK_TICKS * 2 : LOSE_TRACK_TICKS)) {
            this.giveUp(false);
            return;
        }
        Vec3 aim = aware || this.lastKnown == null ? target.position() : this.lastKnown;
        // just slipped out of sight (behind a trunk, over a rise) with nothing newer to go on: it runs on along the
        // line the quarry took - not to the spot where it vanished
        if (!aware && !this.newerFix && this.unseenTicks < 60 && this.track.has() && IndominusConfig.huntInterception()
                && this.lastSeen != null) {
            if (this.reckoned == null || this.unseenTicks % 4 == 1) {
                double[] p = this.track.predict(this.unseenTicks, 40);
                Vec3 st = HuntSupport.standable(this.rex.level(), p[0], this.lastSeen.y, p[1]);
                this.reckoned = st != null ? st : this.lastKnown;
            }
            if (this.reckoned != null) aim = this.reckoned;
        }
        if (aware) {
            this.rex.getLookControl().setLookAt(target, 30.0F, 30.0F);
        } else {
            this.rex.getLookControl().setLookAt(aim.x, aim.y + 1.0D, aim.z, 30.0F, 30.0F);
        }
        double dist = Math.sqrt(this.rex.distanceToSqr(target));
        float size = this.size();

        if (this.phase != THREAT && this.phase != SKID && this.rex.isActionLocked()) {
            // mid-animation (roar, tail whip, stomp, stagger...): hold position, keep facing the quarry
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(aim.x, aim.z, 30.0F)) this.rex.turnBodyToward(aim.x, aim.z, 3.0F);
            return;
        }
        if (this.phase != SIEGE && !this.rex.canReach(target) && this.siegeable(target)) {
            this.enterSiege(target);
        }
        switch (this.phase) {
            case SIEGE -> this.siege(target, dist, size);
            case STALK -> this.stalk(target, aim, sees, dist, size);
            case AMBUSH -> this.ambush(target, dist, size);
            case ROAR -> this.roar(target, aim, sees, dist, size);
            case THREAT -> this.threat(target, aim, sees, dist, size);
            case CHARGE -> this.charge(target, aim, sees, dist, size);
            case SKID -> this.skid(aim);
            default -> this.chase(target, aim, sees, felt, dist, size);
        }
    }

    // ------------------------------------------------------------------ phases

    private void stalk(LivingEntity target, Vec3 aim, boolean sees, double dist, float size) {
        // spotted (the quarry turned and saw it, heard it, was hit...): the stalk is over - straight into a full-speed chase
        if (this.rex.quarryAware(target)) {
            ModLog.info("{} was SPOTTED by {} while stalking - full-speed chase", ModLog.who(this.rex), ModLog.who(target));
            this.enter(CHASE);
            return;
        }
        this.rex.setStalking(true);
        // creeping up on prey it uses its camouflage too - switched on only while the quarry isn't looking its way
        if (!this.rex.isCamouflaged() && this.phaseTicks > 20 && !(target instanceof Player p && this.rex.isWatchedBy(p))) {
            this.rex.setCamouflaged(true);
        }
        if (dist < AMBUSH_RANGE * size && sees) {
            this.enter(AMBUSH);
            return;
        }
        if (this.phaseTicks > 700) {
            this.enter(CHASE);
            return;
        }
        // stay out of its eyes: if it is coming up in front of the quarry, it circles round to its side and back
        Vec3 flank = sees ? this.flankPoint(target, dist, size) : null;
        if (flank != null) {
            this.moveTo(target, flank, false, IndominusRex.SPEED_STALK, 12);
        } else {
            this.moveTo(target, aim, sees, IndominusRex.SPEED_STALK, 12);
        }
    }

    /**
     * Stalking a quarry that faces it: a point off to the side and behind the quarry (on the side it is already on), so
     * it works round out of the quarry's view instead of walking up into it. Null: it is already behind / beside it, or
     * too close to bother (the ambush is next).
     */
    @Nullable
    private Vec3 flankPoint(LivingEntity target, double dist, float size) {
        if (dist < AMBUSH_RANGE * size * 1.3D) return null;
        Vec3 look = target.getViewVector(1.0F);
        Vec3 fwd = new Vec3(look.x, 0.0D, look.z);
        if (fwd.lengthSqr() < 1.0E-4D) return null;
        fwd = fwd.normalize();
        Vec3 toHunter = new Vec3(this.rex.getX() - target.getX(), 0.0D, this.rex.getZ() - target.getZ());
        if (toHunter.lengthSqr() < 1.0E-4D) return null;
        Vec3 u = toHunter.normalize();
        if (fwd.dot(u) < 0.2D) return null;                       // already off to its side or behind it
        // the side it is on (left or right of the quarry's gaze); out there and a little behind
        Vec3 side = new Vec3(-fwd.z, 0.0D, fwd.x);
        if (side.dot(u) < 0.0D) side = side.scale(-1.0D);
        double r = Math.min(dist, AMBUSH_RANGE * size * 1.2D);
        Vec3 p = target.position().add(side.scale(r)).subtract(fwd.scale(r * 0.5D));
        return new Vec3(p.x, target.getY(), p.z);
    }

    private void ambush(LivingEntity target, double dist, float size) {
        this.rex.setStalking(false);
        this.rex.getNavigation().stop();
        if (!this.rex.isFacing(target.getX(), target.getZ(), 20.0F)) this.rex.turnBodyToward(target.getX(), target.getZ(), 8.0F);
        if (this.phaseTicks == 1) this.rex.playAction(IndominusAction.SNARL);
        if (this.phaseTicks >= 6) {
            this.enter(CHARGE);
            this.chargeCooldown = 0;
        }
    }

    private void roar(LivingEntity target, Vec3 aim, boolean sees, double dist, float size) {
        this.rex.getNavigation().stop();
        if (!this.rex.isFacing(aim.x, aim.z, 20.0F)) {
            this.rex.turnBodyToward(aim.x, aim.z, 6.0F);
            if (this.phaseTicks < 30) return;                    // give it time to square up
        }
        if (this.roarCooldown <= 0) {
            this.rex.playAction(IndominusAction.ROAR);           // locks for the roar; tick() holds position
            this.roarCooldown = 500 + this.rex.getRandom().nextInt(300);
            return;
        }
        // roar finished
        if (sees && dist > 9.0D * size && dist < 30.0D * size) {
            this.enter(CHARGE);
            this.chargeCooldown = 0;
        } else {
            this.enter(CHASE);
        }
    }

    private void threat(LivingEntity target, Vec3 aim, boolean sees, double dist, float size) {
        this.rex.getNavigation().stop();
        if (!this.rex.isFacing(aim.x, aim.z, 25.0F)) this.rex.turnBodyToward(aim.x, aim.z, 5.0F);
        if (this.phaseTicks < 26) this.rex.getMoveControl().strafe(-0.3F, 0.0F);   // backs up while displaying
        if (this.phaseTicks == 34) {
            this.rex.playAction(IndominusAction.ROAR);
            this.roarCooldown = 500 + this.rex.getRandom().nextInt(300);
        }
        if (this.phaseTicks >= 34 + IndominusAction.ROAR.duration) {
            this.rex.setBehaviourState(IndominusState.IDLE);
            this.enter(sees && dist > 9.0D * size ? CHARGE : CHASE);
            this.chargeCooldown = 0;
        }
    }

    private void charge(LivingEntity target, Vec3 aim, boolean sees, double dist, float size) {
        this.rex.setCharging(true);
        this.rex.setStalking(false);
        if (--this.repath <= 0) {
            this.pathOk = sees ? this.rex.getNavigation().moveTo(target, IndominusRex.SPEED_CHARGE)
                    : this.rex.getNavigation().moveTo(aim.x, aim.y, aim.z, IndominusRex.SPEED_CHARGE);
            if (!this.pathOk) this.rex.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, IndominusRex.SPEED_CHARGE);
            this.repath = dist < 24.0D ? 4 : 8;           // (a far quarry barely moves on the path: re-plan less often)
        }
        this.rex.useStamina(1.5F);
        if (this.phaseTicks == 1) ModLog.debug("{} CHARGES", ModLog.who(this.rex));
        if (sees && this.rex.inArc(target, 8.0D, 50.0F, false) && !this.rex.isAttacking()) {
            this.rex.startAttack(IndominusAction.HEADBUTT, target);
            this.endCharge(false);
        } else if (this.phaseTicks > 8 && dist < 9.0D * size && !this.rex.isFacing(target.getX(), target.getZ(), 80.0F)) {
            this.endCharge(true);                                // it side-stepped: overshoot and skid
        } else if (this.phaseTicks > 60 || this.rex.isExhausted() || dist < 2.5D * size) {
            this.endCharge(false);
        }
    }

    private void endCharge(boolean missed) {
        this.rex.setCharging(false);
        this.attackCooldown = missed ? 10 : 20;
        this.chargeCooldown = 220 + this.rex.getRandom().nextInt(160);
        if (missed) {
            this.rex.getNavigation().stop();
            this.rex.skidForward(0.35D);
            this.enter(SKID);
        } else {
            this.enter(CHASE);
        }
    }

    private void skid(Vec3 aim) {
        this.rex.getNavigation().stop();
        if (this.phaseTicks > 6) this.rex.turnBodyToward(aim.x, aim.z, 7.0F);
        if (this.phaseTicks == 10) this.rex.playAction(IndominusAction.SNARL);
        if (this.phaseTicks >= 18) this.enter(CHASE);
    }

    private void chase(LivingEntity target, Vec3 aim, boolean sees, boolean felt, double dist, float size) {
        this.rex.setCharging(false);
        this.rex.setStalking(false);
        boolean personLike = displaysAt(target);

        // an ambusher (a big cat, the spinosaurs) is built for one rush: losing ground, it breaks off
        if (sees) {
            if (this.lastDist >= 0.0D && dist > this.lastDist + 0.01D) this.losing++;
            else this.losing = Math.max(0, this.losing - 2);
            this.lastDist = dist;
            if (this.style.giveUpLosing > 0 && this.losing > this.style.giveUpLosing && dist > 12.0D * size) {
                HuntSupport.log(this.rex, "rush", "{} is losing ground on {} - the rush has failed, it breaks off", ModLog.who(this.rex),
                        ModLog.who(target));
                this.giveUp(false);
                return;
            }
        }

        // fighting to WIN, not to trade blows: a creeper that starts to hiss gets room - it backs off out of the
        // blast, then goes back in once the creeper calms down (or blows up on its own)
        if (target instanceof Creeper creeper && creeper.getSwelling(1.0F) > 0.05F && dist < 8.0D * size) {
            ModLog.debugThrottled(this.rex, "creeper", 60, "{} backs off from a swelling creeper", ModLog.who(this.rex));
            Vec3 away = this.rex.position().subtract(target.position());
            away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            Vec3 to = this.rex.position().add(away.scale(9.0D * size));
            this.rex.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_RUN);
            return;
        }

        // its own species' moves (Scorpios: venom spine strike from range, a pounce)
        if (this.attackCooldown <= 0 && !this.rex.isActionLocked() && !this.rex.isAttacking()
                && this.rex.specialAttack(target, sees, dist)) {
            this.attackCooldown = 24;
            return;
        }
        // a charge across open ground
        if (sees && this.chargeCooldown <= 0 && !this.rex.isExhausted() && dist > 11.0D * size && dist < 28.0D * size
                && this.rex.getRandom().nextInt(20) == 0) {
            this.enter(CHARGE);
            if (this.rex.getRandom().nextBoolean()) this.rex.playAction(IndominusAction.SNARL);
            return;
        }
        // an occasional roar mid-chase when it has the quarry in sight but out of reach - at a rival, or at a quarry
        // standing its ground (one running for its life is run down at full speed, not roared at)
        boolean standing = target.getDeltaMovement().horizontalDistanceSqr() < 0.0025D;
        if ((target instanceof IndominusRex || personLike && standing) && sees && this.roarCooldown <= 0 && dist > 10.0D * size
                && dist < 26.0D * size && this.rex.getRandom().nextInt(120) == 0) {
            this.enter(ROAR);
            return;
        }

        boolean front = sees && this.rex.inArc(target, 7.0D, 40.0F, false);
        // only start an attack that can actually land (no animation that hits nothing):
        boolean canBite = front && this.rex.canBite(target);           // jaws can reach it, nothing in between
        boolean canClaw = front && this.rex.canClaw(target);
        // tail whip: only at a quarry it watched slip behind it a moment ago (or feels against its tail / hitting it) -
        // never at one that crept up unseen
        boolean behind = !front && this.unseenTicks <= 10 && this.rex.inArc(target, 9.5D, 70.0F, true) && this.rex.canWhip(target);
        // too close under its chest for the jaws (small prey, someone under its belly or between its legs): stomp
        boolean underfoot = (sees || felt) && dist < 4.5D * size && !canBite && this.rex.canStomp(target);
        boolean inReach = canBite || canClaw || behind || underfoot;

        // the lunge: just beyond its jaws, pulling away - a burst forward closes the last gap (see tryPounce)
        if (!inReach && sees && IndominusConfig.huntInterception() && this.attackCooldown <= 0 && !this.rex.isAttacking()
                && !this.rex.isActionLocked()) {
            double min = 4.0D * size + target.getBbWidth() * 0.5D;
            double max = min + Math.max(1.5D, 3.0D * size);
            double tx = target.getX() - this.rex.getX();
            double tz = target.getZ() - this.rex.getZ();
            double h = Math.max(1.0E-3D, Math.sqrt(tx * tx + tz * tz));
            double receding = (this.track.vx() * tx + this.track.vz() * tz) / h;
            if (PursuitPlanner.lungeWindow(dist, min, max, receding, true) && this.rex.clearSight(target)) {
                Vec3 landing = target.position().add(this.track.vx() * 6.0D, 0.0D, this.track.vz() * 6.0D);
                if (this.rex.tryPounce(target, landing)) {
                    this.setTactic(target, "lunging");
                    this.attackCooldown = Math.max(this.attackCooldown, 4);
                }
            }
        }

        // ---- holed up: it can see the quarry, it's right there, but nothing can reach it (indoors behind a door,
        //      wall or window). Don't stand at the entrance - pretend to give up and lie in wait out of sight.
        if (!inReach && sees && dist < 14.0D * size) {
            this.frustration++;
            if (this.frustration == 50) this.rex.playAction(IndominusAction.SNARL);
            // (one that follows you in through the doors - the Indoraptor - is never holed up while it has a way in)
            if (this.frustration > 90 && target instanceof Player && !this.rex.isOutdoors(target)
                    && !(this.rex.entersBuildings() && (this.pathOk || this.rex.busyGettingIn()))) {
                this.holedUp(target);
                return;
            }
            if (this.frustration > 260) {
                this.giveUp(true);
                return;
            }
        } else if (inReach) {
            this.frustration = 0;
        }

        if (inReach) {
            this.rex.getNavigation().stop();
            this.stuckTicks = 0;
            if (this.attackCooldown <= 0 && !this.rex.isAttacking() && !this.rex.isActionLocked()) {
                IndominusAction attack;
                if (underfoot && dist < 2.5D * size) {
                    attack = IndominusAction.STOMP;                  // right under its belly / between its feet
                } else if (behind) {
                    attack = IndominusAction.TAIL_WHIP;
                } else if (canBite && (!canClaw || this.rex.getRandom().nextInt(10) < 6 || dist > 6.0D * size)) {
                    attack = IndominusAction.BITE;
                } else if (canClaw) {
                    attack = IndominusAction.CLAW_SWIPE;
                } else {
                    attack = IndominusAction.STOMP;
                }
                this.rex.startAttack(attack, target);
                this.attackCooldown = attack.duration + 6 + this.rex.getRandom().nextInt(10);
            } else if (!behind && !this.rex.isFacing(target.getX(), target.getZ(), 30.0F)) {
                this.rex.turnBodyToward(target.getX(), target.getZ(), 6.0F);
            }
        } else if ((sees || felt) && dist < 10.0D * size) {
            // close but not in reach (to the side, or felt beside / behind it): turn to face, close in
            if (!this.rex.isFacing(target.getX(), target.getZ(), 30.0F)) {
                this.rex.turnBodyToward(target.getX(), target.getZ(), felt && !sees ? 9.0F : 6.0F);
            }
            // a quarry running for its life - or one that knows it is there - is run down at full speed; one that
            // hasn't noticed it (felt it under its feet, say) is closed in on at a walk
            boolean bolting = target.getDeltaMovement().horizontalDistanceSqr() > 0.01D || this.rex.quarryAware(target);
            this.pursue(target, aim, sees, bolting ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK, dist, size);
        } else {
            // run it down while it has the breath for it, then a panting trot
            boolean sprint = !this.rex.isExhausted() && dist > 8.0D * size;
            if (sprint) this.rex.useStamina(this.style.staminaUse);         // sprinters tire fast, persistence hunters slowly
            double speed = sprint ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT;
            // a sprinter (Carnotaurus) on a straight line: flat out (it commits to its line - and turns wide)
            if (sprint && this.style == PursuitPlanner.Style.SPRINTER && sees && dist > 12.0D * size
                    && this.rex.isFacing(target.getX(), target.getZ(), 25.0F)) {
                speed = IndominusRex.SPEED_CHARGE;
            }
            this.pursue(target, aim, sees, speed, dist, size);
            // reached the last known spot and still nothing: sniff the air
            if (!sees && this.lastKnown != null && this.rex.distanceToSqr(this.lastKnown) < 16.0D * size * size
                    && this.unseenTicks % 60 == 30) {
                this.rex.playAction(IndominusAction.SNIFF);
            }
        }
    }

    /** Path to the quarry (or where it was last noticed). If there is no path, push straight at it; give up eventually. */
    private void moveTo(LivingEntity target, Vec3 aim, boolean sees, double speed, int interval) {
        if (--this.repath > 0) {
            this.trackStuck(aim);
            return;
        }
        this.repath = interval;
        this.pathOk = sees ? this.rex.getNavigation().moveTo(target, speed) : this.rex.getNavigation().moveTo(aim.x, aim.y, aim.z, speed);
        if (!this.pathOk) {
            this.rex.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, speed);   // no path: shove straight at it
        }
        this.trackStuck(aim);
    }

    private void trackStuck(Vec3 aim) {
        if (this.rex.isInWater()) {
            if (this.trackWater(aim)) return;
        } else {
            this.waterBest = Double.MAX_VALUE;
            this.waterNoProgress = 0;
        }
        double moved = this.rex.getDeltaMovement().horizontalDistanceSqr();
        // no path (e.g. beyond its path-finding range) is only "stuck" if the straight shove isn't getting it anywhere
        boolean blocked = moved < (this.pathOk ? 0.0004D : 0.004D) && this.rex.distanceToSqr(aim) > 25.0D;
        if (blocked) {
            this.stuckTicks++;
            if (this.stuckTicks == 80) this.rex.playAction(IndominusAction.SNARL);     // frustrated
            if (this.stuckTicks > 240) this.giveUp(true);
        } else {
            this.stuckTicks = Math.max(0, this.stuckTicks - 2);
        }
    }

    /**
     * In the water. A path that ends in the water (no way out onto the far bank found) or has run out would leave it
     * swimming about there after its prey: it swims straight for the quarry instead (and hauls itself up the bank, see
     * SwimController). And bobbing on the water looks like moving, so it is judged by getting closer: ten seconds without
     * gaining on its aim and it gives the chase up (it then leaves the water). True if it gave up.
     */
    private boolean trackWater(Vec3 aim) {
        net.minecraft.world.level.pathfinder.Path p = this.rex.getNavigation().getPath();
        if (p == null || p.isDone() || !p.canReach()) {
            if (p != null && !p.isDone()) this.rex.getNavigation().stop();
            this.rex.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, IndominusRex.SPEED_RUN);
        }
        double dx = aim.x - this.rex.getX(), dz = aim.z - this.rex.getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d < this.waterBest - 0.75D) {
            this.waterBest = d;
            this.waterNoProgress = 0;
        } else if (++this.waterNoProgress > 200) {
            ModLog.info("{} makes no headway through the water after {} - gives up the chase", ModLog.who(this.rex),
                    this.quarry == null ? "its prey" : ModLog.who(this.quarry));
            this.waterNoProgress = 0;
            this.waterBest = Double.MAX_VALUE;
            this.giveUp(true);
            return true;
        }
        return false;
    }

    /** Quarry is safe indoors: break off (stop() then sets up the ambush away from its line of sight). */
    private void holedUp(LivingEntity target) {
        ModLog.info("{} {} is holed up where it can't be reached - pretending to give up", ModLog.who(this.rex), ModLog.who(target));
        this.lastKnown = target.position();
        this.lastSeen = this.lastKnown;
        this.unreachable = true;                                 // no searching the house it can't get into
        this.rex.ignoreTarget(target, 60);
        this.rex.setTarget(null);
    }

    /** Stop chasing: unreachable (gives up for a while) or out of contact (starts searching via stop()). */
    private void giveUp(boolean unreachable) {
        ModLog.debug("{} gives up the chase ({})", ModLog.who(this.rex), unreachable ? "unreachable" : "lost track");
        LivingEntity target = this.rex.getTarget();
        // keeps vanilla's target goals from handing the same quarry straight back
        if (target != null) this.rex.ignoreTarget(target, unreachable ? 200 : 40);
        if (unreachable) {
            this.rex.setHuntCooldown(400);
            this.unreachable = true;                             // no search: it knows where the quarry is, it just can't get there
            if (target != null) this.lastKnown = this.lastSeen = target.position();
            this.rex.playAction(IndominusAction.ROAR);           // a frustrated roar... then it pretends to leave
        }
        this.rex.setTarget(null);
    }

    // ------------------------------------------------------------------ pursuit ([hunting]: PursuitPlanner, PackTactics)

    /** What it is doing right now (Jade: "Hunting X (flanking left)"; the [hunting] debugLog when it changes). */
    private void setTactic(LivingEntity target, String t) {
        if (!t.equals(this.tactic)) {
            HuntSupport.log(this.rex, "tactic", "{} on {}: {}", ModLog.who(this.rex), ModLog.who(target), t.replace('_', ' '));
            this.tactic = t;
        }
        this.rex.setHuntTactic(t);
    }

    /** About how close (blocks, centre to centre) it must be to strike. */
    private static double reachBlocks(float size) {
        return 1.0D + 4.0D * size;
    }

    /** Deep water at the quarry (it swims - wading in the shallows doesn't count). */
    private static boolean deep(LivingEntity t) {
        return t.level().getFluidState(t.blockPosition().below()).is(FluidTags.WATER);
    }

    /**
     * WHERE to run: the intercept (where the quarry will be), the other way round a trunk it dodges behind, its role in
     * the pack's plan, the open side (cornering), round a raised shield, the bank where a swimming quarry will come
     * out - spaced off its pack-mates. Then {@link #steer}.
     */
    private void pursue(LivingEntity target, Vec3 aim, boolean sees, double speed, double dist, float size) {
        boolean smart = IndominusConfig.huntInterception();
        Vec3 goal = aim;
        String t = sees || this.newerFix ? "chasing" : "tracking";
        boolean inWater = target.isInWater() && deep(target) || target.getVehicle() instanceof Boat;
        boolean swims = HuntSupport.swims(this.rex);
        double reach = reachBlocks(size);
        if (inWater && !swims) {
            // it can't follow it in: it runs along the bank to where the quarry will have to come out
            Vec3 bank = this.bankPoint(target);
            if (bank != null) {
                goal = bank;
                t = "waiting_at_bank";
            }
            this.setTactic(target, t);
            this.steer(target, goal, sees, speed, dist, size);
            return;
        }
        if (inWater) t = "swimming_after";
        if (sees && smart) {
            double runSp = HuntSupport.runSpeed(this.rex, speed);
            PursuitPlanner.Intercept ic = PursuitPlanner.intercept(this.rex.getX(), this.rex.getZ(), runSp, this.track.x(), this.track.z(),
                    this.track.vx(), this.track.vz(), PursuitPlanner.leadFor(dist, this.style.maxLead));
            Vec3 lead = this.clampToGround(target, ic);
            if (lead != null) {
                goal = lead;
                if (lead.distanceToSqr(target.position()) > 2.5D * 2.5D && !inWater) t = "intercepting";
            }
        }
        if (smart && !inWater) {
            // a quarry dodging round a trunk / a rock: go round the other way and meet it head-on
            this.circle.tick();
            if (sees && dist < 9.0D * Math.max(1.0F, size) && (this.rex.tickCount & 1) == 0) {
                Vec3 ob = HuntSupport.obstacleNear(this.rex.level(), target.position());
                if (ob == null) this.circle.update(Double.NaN, Double.NaN, target.getX(), target.getZ());
                else this.circle.update(ob.x, ob.z, target.getX(), target.getZ());
            }
            if (this.circle.circling() && dist > reach + 0.6D && dist < 10.0D * Math.max(1.0F, size)) {
                double r = Mth.clamp(Math.hypot(this.rex.getX() - this.circle.centreX(), this.rex.getZ() - this.circle.centreZ()), 1.6D,
                        3.0D + this.rex.getBbWidth() * 0.5D);
                double[] ca = this.circle.counterAim(this.rex.getX(), this.rex.getZ(), r);
                Vec3 st = HuntSupport.standable(this.rex.level(), ca[0], target.getY(), ca[1]);
                if (st != null) {
                    goal = st;
                    t = "counter_circling";
                }
            }
        }
        // the pack's plan (PackBlackboard): its role, or alone
        PackTactics.Slot slot = sees || this.rex.packSees(target) ? PackBlackboard.slotFor(this.rex, target) : null;
        if (slot != null && slot.role() != PackTactics.Role.CHASER) {
            double gx;
            double gz;
            if (slot.role() == PackTactics.Role.STRIKE) {
                // all in at once: its own intercept, pushed out to its own side - each along its own spoke
                double off = PackTactics.strikeOffset(dist, reach);
                gx = goal.x + slot.sideX() * off;
                gz = goal.z + slot.sideZ() * off;
            } else {
                gx = slot.x();
                gz = slot.z();
            }
            Vec3 st = HuntSupport.standable(this.rex.level(), gx, target.getY(), gz);
            if (st != null) {
                goal = st;
                t = slot.role().key;
            }
        } else if (slot != null) {
            t = "driving";
            // the driver comes from the open side, pushing the quarry toward the dead end (its slot, while still far)
            if (dist > 10.0D * size + 4.0D) {
                Vec3 st = HuntSupport.standable(this.rex.level(), slot.x(), target.getY(), slot.z());
                if (st != null) goal = st;
            }
        } else if (smart && IndominusConfig.huntCornering() && sees && dist > 6.0D * size + 3.0D && dist < 32.0D) {
            // alone: a wall, a cliff or water close on one side of it - come at it from the other side and drive it in
            double[] w = this.weakSide(target);
            if (w != null) {
                double off = Math.min(4.0D, dist * 0.3D);
                Vec3 st = HuntSupport.standable(this.rex.level(), goal.x - w[0] * off, target.getY(), goal.z - w[1] * off);
                if (st != null) {
                    goal = st;
                    t = "cornering";
                }
            }
        }
        // a player behind a raised shield: round to the side it doesn't cover
        if (smart && target instanceof Player p && p.isBlocking() && dist < 8.0D * size + 3.0D) {
            Vec3 look = p.getViewVector(1.0F);
            Vec3 fwd = new Vec3(look.x, 0.0D, look.z);
            if (fwd.lengthSqr() > 1.0E-4D) {
                fwd = fwd.normalize();
                Vec3 side = new Vec3(-fwd.z, 0.0D, fwd.x);
                if (side.dot(this.rex.position().subtract(p.position())) < 0.0D) side = side.scale(-1.0D);
                double r = reach * 0.8D + p.getBbWidth();
                Vec3 st = HuntSupport.standable(this.rex.level(), p.getX() + side.x * r - fwd.x * r * 0.3D, p.getY(),
                        p.getZ() + side.z * r - fwd.z * r * 0.3D);
                if (st != null) {
                    goal = st;
                    t = "flanking_shield";
                }
            }
        }
        // pack-mates: never two on the same spot
        if (slot != null && dist < 12.0D * Math.max(1.0F, size)) {
            double[] so = PackTactics.spaceOut(goal.x, goal.z, this.rex.getX(), this.rex.getZ(), this.rex.getId(),
                    PackBlackboard.members(this.rex, target), 1.5D + this.rex.getBbWidth());
            if (so[0] != goal.x || so[1] != goal.z) {
                Vec3 st = HuntSupport.standable(this.rex.level(), so[0], goal.y, so[1]);
                if (st != null) goal = st;
            }
        }
        this.setTactic(target, t);
        this.steer(target, goal, sees, speed, dist, size);
    }

    /** The intercept point on ground it can stand on (the lead pulled back until it is), or null. */
    @Nullable
    private Vec3 clampToGround(LivingEntity target, PursuitPlanner.Intercept ic) {
        double t = ic.t();
        for (int i = 0; i < 3; i++) {
            if (t < 1.0D) return target.position();
            Vec3 st = HuntSupport.standable(this.rex.level(), this.track.x() + this.track.vx() * t, target.getY(), this.track.z() + this.track.vz() * t);
            if (st != null) return st;
            t *= 0.5D;
        }
        return target.position();
    }

    /** HOW to run there: brake into a hairpin, pivot out of an orbit, straight in over open ground, else a path. */
    private void steer(LivingEntity target, Vec3 goal, boolean sees, double speed, double dist, float size) {
        boolean smart = IndominusConfig.huntInterception();
        if (!smart) {
            this.moveTo(target, goal, sees, speed, dist < 10.0D * size ? 4 : 6);      // the old way
            return;
        }
        double reach = reachBlocks(size);
        if (this.orbit.update(this.rex.getX(), this.rex.getZ(), target.getX(), target.getZ(), reach * 3.0D + 3.0D, 300.0D)) {
            this.pivot = 15;
            HuntSupport.log(this.rex, "orbit", "{} caught itself circling {} - brakes and pivots", ModLog.who(this.rex), ModLog.who(target));
        }
        if (this.pivot > 0 && sees) {
            this.pivot--;
            goal = target.position();
            speed = Math.min(speed, IndominusRex.SPEED_TROT);
            this.setTactic(target, "pivoting");
        } else {
            float want = (float) (Mth.atan2(goal.z - this.rex.getZ(), goal.x - this.rex.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            double bearing = Mth.wrapDegrees(want - this.rex.getYRot());
            double runSp = HuntSupport.runSpeed(this.rex, speed);
            double turnRadius = runSp / Math.toRadians(speed >= IndominusRex.SPEED_RUN - 0.01D ? 8.5D : 11.0D);
            double f = PursuitPlanner.brakeFactor(bearing, Math.hypot(goal.x - this.rex.getX(), goal.z - this.rex.getZ()), turnRadius);
            if (f < 1.0D) speed = Math.max(IndominusRex.SPEED_WALK, speed * f);
        }
        double gx = goal.x - this.rex.getX();
        double gz = goal.z - this.rex.getZ();
        double dGoal = Math.sqrt(gx * gx + gz * gz);
        // the last stretch over open ground: no path - straight in (crisp, no zig-zag from node to node)
        boolean direct = false;
        if (sees && dist < Math.max(8.0D, 12.0D * size) && Math.abs(goal.y - this.rex.getY()) < 1.2D && !this.rex.isInWater()) {
            if (--this.lineCheck <= 0 || this.lineGoal == null || goal.distanceToSqr(this.lineGoal) > 1.0D) {
                this.lineClear = HuntSupport.runClear(this.rex.level(), this.rex.position(), goal, this.rex.getBbWidth(), this.rex);
                this.lineCheck = 3;
                this.lineGoal = goal;
            }
            direct = this.lineClear;
        }
        if (direct) {
            if (!this.rex.getNavigation().isDone()) this.rex.getNavigation().stop();
            this.rex.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, speed);
            this.pathOk = true;
            this.pathGoal = null;
            this.sincePath = 99;
            this.trackStuck(goal);
            return;
        }
        this.sincePath++;
        double moved = this.pathGoal == null ? 99.0D : Math.hypot(goal.x - this.pathGoal.x, goal.z - this.pathGoal.z);
        int interval = PursuitPlanner.repathInterval(dGoal) + (this.rex.getId() & 3);   // staggered between hunters
        if (PursuitPlanner.shouldRepath(moved, dGoal, this.sincePath, interval, this.rex.getNavigation().isDone())) {
            this.pathOk = this.rex.getNavigation().moveTo(goal.x, goal.y, goal.z, speed);
            if (!this.pathOk && sees) this.pathOk = this.rex.getNavigation().moveTo(target, speed);    // the quarry itself
            if (!this.pathOk) this.rex.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, speed); // no path: straight at it
            this.pathGoal = goal;
            this.sincePath = 0;
        } else {
            this.rex.getNavigation().setSpeedModifier(speed);
        }
        this.trackStuck(goal);
    }

    /** The side (unit x, z) with least room round the quarry - a wall, a cliff, water - or null (cached a second). */
    @Nullable
    private double[] weakSide(LivingEntity target) {
        if (--this.weakCheck > 0) return this.weakSide;
        this.weakCheck = 20;
        this.weakSide = EscapePlanner.weakestSide(new HuntSupport.TerrainView(this.rex.level(), Mth.floor(target.getY())), target.getX(),
                target.getZ(), 10);
        return this.weakSide;
    }

    /**
     * A quarry swimming where it can't follow: the dry bank next to the water nearest to where the quarry is heading
     * (its line over the next two seconds) - it patrols the shore to meet it there.
     */
    @Nullable
    private Vec3 bankPoint(LivingEntity target) {
        if (this.bankSpot != null && --this.bankCheck > 0) return this.bankSpot;
        this.bankCheck = 20;
        double vx = this.track.vx() * 40.0D;
        double vz = this.track.vz() * 40.0D;
        double l = Math.hypot(vx, vz);
        if (l > 12.0D) {
            vx *= 12.0D / l;
            vz *= 12.0D / l;
        }
        double px = target.getX() + vx;
        double pz = target.getZ() + vz;
        HuntSupport.TerrainView v = new HuntSupport.TerrainView(this.rex.level(), Mth.floor(target.getY()));
        Vec3 best = null;
        double bestScore = Double.MAX_VALUE;
        int found = -1;
        for (int r = 0; r <= 12; r++) {
            if (found >= 0 && r > found + 2) break;
            int n = r == 0 ? 1 : 8 * r;
            for (int k = 0; k < n; k++) {
                double a = Math.PI * 2.0D * k / n;
                int x = Mth.floor(px + Math.cos(a) * r);
                int z = Mth.floor(pz + Math.sin(a) * r);
                if (!HuntSupport.isBank(v, x, z)) continue;
                Vec3 st = v.stand(x + 0.5D, z + 0.5D);
                if (st == null) continue;
                double score = Math.hypot(st.x - px, st.z - pz) + 0.3D * Math.sqrt(this.rex.distanceToSqr(st));
                if (score < bestScore) {
                    bestScore = score;
                    best = st;
                    if (found < 0) found = r;
                }
            }
        }
        if (best != null && (this.bankSpot == null || best.distanceToSqr(this.bankSpot) > 9.0D)) {
            HuntSupport.log(this.rex, "bank", "{} can't swim after {} - runs along the bank to where it will come out ({})", ModLog.who(this.rex),
                    ModLog.who(target), ModLog.pos(best));
        }
        this.bankSpot = best;
        return best;
    }

    // ------------------------------------------------------------------ the siege (perched out of reach)

    private void enterSiege(LivingEntity target) {
        this.enter(SIEGE);
        this.siegeSpot = null;
        this.siegeTicks = 0;
        ModLog.debug("{} can't reach {} up there - lies in wait out of its sight", ModLog.who(this.rex), ModLog.who(target));
        HuntSupport.log(this.rex, "siege", "{} can't reach {} up there - lies in wait out of its sight", ModLog.who(this.rex), ModLog.who(target));
    }

    /**
     * Its quarry has climbed out of reach (a pillar, a tree, a roof) close by: it slinks off - crouched, silent - to a
     * spot nearby where the quarry can't see it, and waits for it to come down. Down again: if the quarry has
     * forgotten it in the meantime it is stalked, otherwise chased. After {@code siegeSeconds} it gives up with a
     * frustrated roar.
     */
    private void siege(LivingEntity target, double dist, float size) {
        this.siegeTicks++;
        this.setTactic(target, "besieging");
        if (this.rex.canReach(target)) {
            boolean aware = this.rex.quarryAware(target);
            HuntSupport.log(this.rex, "siege-end", "{}: {} came down - {}", ModLog.who(this.rex), ModLog.who(target), aware ? "chase" : "stalk");
            this.rex.setStalking(false);
            this.siegeSpot = null;
            this.enter(aware ? CHASE : STALK);
            return;
        }
        if (this.siegeTicks > IndominusConfig.huntSiegeSeconds() * 20.0D) {
            this.rex.setStalking(false);
            this.giveUp(true);                                    // a frustrated roar, and it leaves
            return;
        }
        if (this.siegeSpot == null && this.siegeTicks % 20 == 1) this.siegeSpot = this.findSiegeSpot(target);
        this.rex.setStalking(true);                               // silent footfalls, crouched
        Vec3 base = target.position();
        if (this.siegeSpot != null && this.rex.position().distanceToSqr(this.siegeSpot) > 2.5D * 2.5D) {
            this.moveTo(target, this.siegeSpot, false, IndominusRex.SPEED_STALK, 20);
        } else {
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(base.x, base.z, 30.0F)) this.rex.turnBodyToward(base.x, base.z, 3.0F);
            if (this.siegeTicks % 200 == 100) this.siegeSpot = null;  // now and then it shifts its hiding place
        }
        this.rex.getLookControl().setLookAt(base.x, this.rex.getEyeY(), base.z, 10.0F, 10.0F);
    }

    /** A spot 7-18 blocks from the perch, on the ground, that the quarry up there can't see (blocks, leaves). */
    @Nullable
    private Vec3 findSiegeSpot(LivingEntity target) {
        Vec3 eye = target.getEyePosition();
        float size = this.size();
        double h = this.rex.getBbHeight();
        Vec3 best = null;
        double bestScore = -Double.MAX_VALUE;
        for (int i = 0; i < 24; i++) {
            double a = this.rex.getRandom().nextDouble() * Math.PI * 2.0D;
            double r = 7.0D + 3.0D * size + this.rex.getRandom().nextDouble() * 8.0D;
            int gx = Mth.floor(target.getX() + Math.cos(a) * r);
            int gz = Mth.floor(target.getZ() + Math.sin(a) * r);
            int gy = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
            if (Math.abs(gy - this.rex.getY()) > 4.0D) continue;
            Vec3 stand = new Vec3(gx + 0.5D, gy, gz + 0.5D);
            if (!this.rex.bodyFits(stand)) continue;
            boolean hidden = !this.clearFrom(eye, stand.add(0.0D, h * 0.85D, 0.0D), target)
                    && !this.clearFrom(eye, stand.add(0.0D, h * 0.4D, 0.0D), target);
            double score = (hidden ? 50.0D : 0.0D) - Math.abs(r - 11.0D) - Math.sqrt(this.rex.distanceToSqr(stand)) * 0.2D
                    + this.rex.getRandom().nextDouble();
            if (score > bestScore) {
                bestScore = score;
                best = stand;
            }
        }
        return best;
    }

    private boolean clearFrom(Vec3 from, Vec3 to, LivingEntity viewer) {
        return this.rex.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer)).getType()
                == HitResult.Type.MISS;
    }
}
