package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Mosasaurus;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Mosasaurus' hunt: the shared swimmer's hunt (sight, reach, the straight chase, the bite, the seize and the drag
 * under) with its three set pieces on top - each with its own animation phase (MarinePhase) for the model:
 * <ol>
 *   <li><b>The dive-charge</b> - prey at the surface (a swimmer, something floating, a boat): it sinks away into deep
 *       water and comes round BELOW and behind it, out of sight (STALK / DIVE), lines up under it, then drives straight
 *       up at it at a burst of speed (CHARGE, the jaws opening as it closes): the strike from beneath (bigger damage,
 *       knocks the victim up), a seize and the drag under (DRAG: the thrash and roll) - or now and then it carries on
 *       right out of the water in a full leap with its catch. A boat is RAMMED from below and capsized (or smashed: its
 *       riders go into the water, a chest boat spills its load), then it turns on the swimmers. A miss: it peels off,
 *       goes deep again and comes back for another pass.</li>
 *   <li><b>The lunge at the edge</b> - prey standing (or drinking) on a low bank by the water: it comes to the water's
 *       edge, faces it, and surges half out of the water onto the bank (LUNGE), grabs it and slides back in with it
 *       (SLIDE). It never leaves the water for more than that moment.</li>
 *   <li><b>The leap</b> - prey above the surface (hanging over the water, on a dock): the breach (the species' own
 *       special attack, as before).</li>
 * </ol>
 * Prey that is deep under water is simply chased down.
 */
public class MosasaurusHuntGoal extends MarineHuntGoal {
    private enum Plan { PURSUE, STALK, CHARGE, EDGE, RECOVER }

    private final Mosasaurus mosa;
    private Plan plan = Plan.PURSUE;
    private int planTicks;
    private int ambushCooldown;
    private int lungeCooldown;
    private boolean leapPlanned;
    private double chargeBest;
    private Vec3 recoverTo = Vec3.ZERO;

    public MosasaurusHuntGoal(Mosasaurus mosa) {
        super(mosa);
        this.mosa = mosa;
    }

    @Override
    public void start() {
        super.start();
        this.fromBelow = false;                                // (its own ambush below, not the generic one)
        this.plan = Plan.PURSUE;
        this.planTicks = 0;
        this.replan();
    }

    // ------------------------------------------------------------------------------------------ what the quarry is doing

    /** In a boat (on the water). */
    @Nullable
    private static Boat boatOf(LivingEntity t) {
        return t.getVehicle() instanceof Boat b ? b : null;
    }

    /** On top of the water: swimming at the surface, floating, or in a boat. */
    private boolean onSurface(LivingEntity t) {
        return boatOf(t) != null || t.isInWater() && !t.isUnderWater();
    }

    /** Out of the water, on the bank (within its reach: MarineAnimal#canReach). */
    private boolean onBank(LivingEntity t) {
        return !t.isInWater() && boatOf(t) == null;
    }

    private void setPlan(Plan p) {
        if (p != this.plan) ModLog.debug("{} hunt: {} -> {}", ModLog.who(this.animal), this.plan, p);
        this.plan = p;
        this.planTicks = 0;
        if (p == Plan.CHARGE) {
            this.leapPlanned = this.mosa.canBreach() && this.mosa.getRandom().nextDouble() < IndominusConfig.mosaLeapChance();
            this.chargeBest = Double.MAX_VALUE;
        }
    }

    private void replan() {
        LivingEntity t = this.quarry;
        if (t == null) return;
        if (this.onBank(t)) {
            this.setPlan(Plan.EDGE);
        } else if (this.onSurface(t) && this.mosa.quarryAware(t)) {
            // it has been seen: no sinking out of sight - straight at it at full speed, a direct charge once close
            boolean close = Math.sqrt(this.horizontalDistSqr(t)) < 16.0D * this.mosa.sizeFactor();
            this.setPlan(close && IndominusConfig.mosaDiveCharge() && this.ambushCooldown <= 0 ? Plan.CHARGE : Plan.PURSUE);
            if (this.plan == Plan.CHARGE) ModLog.info("{} was seen by {} - charges straight at it", ModLog.who(this.animal), ModLog.who(t));
        } else if (this.onSurface(t) && this.ambushCooldown <= 0 && IndominusConfig.mosaDiveCharge() && this.deepEnoughUnder(t)) {
            this.setPlan(Plan.STALK);
            ModLog.info("{} sinks out of sight to come at {} from below", ModLog.who(this.animal), ModLog.who(t));
        } else {
            this.setPlan(Plan.PURSUE);
        }
    }

    /** Is there room below the quarry to get under it (a few blocks of water under its own body)? */
    private boolean deepEnoughUnder(LivingEntity t) {
        double surface = this.animal.surfaceY(t.getX(), t.getZ(), t.getY() - 0.6D);
        int depth = this.animal.waterDepthAt(t.getX(), t.getZ(), surface - 1.0D);
        return depth >= this.animal.getBbHeight() + 3.0D;
    }

    // ------------------------------------------------------------------------------------------ tick

    @Override
    public void tick() {
        Mosasaurus a = this.mosa;
        LivingEntity t = this.quarry;
        if (t == null) return;
        if (this.ambushCooldown > 0) this.ambushCooldown--;
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        Boolean tracked = this.track(t);
        if (tracked == null) return;
        boolean sees = tracked;
        if (a.isBreaching() || a.isLunging()) return;            // in the air / on the bank: the leap carries it
        if (a.getHeldPrey() != null) {
            this.dragUnder();
            this.setPlan(Plan.PURSUE);
            return;
        }
        this.planTicks++;
        // the quarry changed what it is doing: think again (not in the middle of a charge)
        boolean bank = this.onBank(t);
        if (this.plan == Plan.EDGE && !bank || this.plan != Plan.EDGE && this.plan != Plan.CHARGE && bank
                || (this.plan == Plan.STALK) && !this.onSurface(t)) {
            this.replan();
        }
        switch (this.plan) {
            case STALK -> this.stalk(t, sees);
            case CHARGE -> this.charge(t, sees);
            case EDGE -> this.edge(t, sees);
            case RECOVER -> this.recover(t);
            default -> {
                this.pursue(t, sees);
                if (this.onSurface(t) && this.ambushCooldown <= 0 && this.planTicks > 40 && this.deepEnoughUnder(t)
                        && IndominusConfig.mosaDiveCharge() && Math.sqrt(this.horizontalDistSqr(t)) > 10.0D * a.sizeFactor()) {
                    this.replan();
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------ the dive-charge

    /** Down into deep water, under and behind the quarry, quietly; then the charge. */
    private void stalk(LivingEntity t, boolean sees) {
        Mosasaurus a = this.mosa;
        float s = a.sizeFactor();
        Vec3 tp = sees ? t.position() : this.lastSeen;
        double surface = a.surfaceY(tp.x, tp.z, tp.y - 0.6D);
        int depth = a.waterDepthAt(tp.x, tp.z, surface - 1.0D);
        double floor = surface - depth;
        double y = Math.max(floor + 0.4D, surface - a.getBbHeight() - 7.0D * s);
        // behind it on our side, far enough back that the jaws (well ahead of the body) come up right under it
        Vec3 away = new Vec3(a.getX() - tp.x, 0.0D, a.getZ() - tp.z);
        double len = away.length();
        Vec3 u = len > 0.5D ? away.scale(1.0D / len) : Vec3.directionFromRotation(0.0F, a.getYRot()).scale(-1.0D);
        double mouthAhead = a.mouthPoint().subtract(a.position()).horizontalDistance();
        double back = Math.max(3.0D * s, mouthAhead * 0.5D);
        Vec3 spot = new Vec3(tp.x + u.x * back, y, tp.z + u.z * back);
        if (!a.swimmableAt(spot.x, spot.z, y)) spot = new Vec3(tp.x, y, tp.z);
        double h = Math.sqrt(this.horizontalDistSqr(t));
        boolean deep = a.getY() < y + 2.0D;
        a.setMarinePhase(a.getY() > y + 1.5D && a.getXRot() > 10.0F ? MarinePhase.DIVE : MarinePhase.STALK);
        this.steer(spot, h > 18.0D * s ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK);
        // under it and deep: the charge (or it has waited long enough; or it was spotted - seen, or hit)
        if (deep && h < mouthAhead + 5.0D * s || this.planTicks > 260 || a.hurtTime > 0 && this.planTicks > 20
                || a.quarryAware(t) && this.planTicks > 5) {
            ModLog.info("{} CHARGES up at {} from below", ModLog.who(a), ModLog.who(t));
            this.setPlan(Plan.CHARGE);
            a.playAction(IndominusAction.SNARL);
        }
    }

    /** The burst up from below: jaws first at the quarry (or the hull of its boat). */
    private void charge(LivingEntity t, boolean sees) {
        Mosasaurus a = this.mosa;
        float s = a.sizeFactor();
        Boat boat = boatOf(t);
        Vec3 c = boat != null ? new Vec3(boat.getX(), boat.getY() + 0.1D, boat.getZ()) : t.getBoundingBox().getCenter();
        if (!sees) c = this.lastSeen.add(0.0D, t.getBbHeight() * 0.5D, 0.0D);
        Vec3 mouth = a.mouthPoint();
        double md = mouth.distanceTo(c);
        a.setMarinePhase(boat != null && md < 5.0D * s ? MarinePhase.RAM : MarinePhase.CHARGE);
        // aim the body so that its jaws arrive on the target
        Vec3 aim = this.jawsAim(c);
        a.getNavigation().stop();
        a.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, IndominusRex.SPEED_CHARGE * 1.3D);
        if (a.level() instanceof ServerLevel sl && a.tickCount % 2 == 0) {
            Vec3 tail = a.bodyPoint(-6.0F, 1.0F);
            sl.sendParticles(ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 6, 0.6D * s, 0.4D * s, 0.6D * s, 0.05D);
        }
        boolean free = !a.isActionLocked() && !a.isAttacking();
        if (free && boat != null && boat.isAlive()) {
            // the ram: the snout (or the body) hits the hull from below
            boolean hit = md < 2.8D * s || a.getBoundingBox().inflate(0.6D).intersects(boat.getBoundingBox());
            if (hit && IndominusConfig.mosaBoats()) {
                a.ramBoat(boat, t);
                this.endCharge(40, "rams the boat");
                return;
            }
        }
        if (free && boat == null) {
            // the leap: carrying on up through the surface with it
            double surface = a.surfaceY(c.x, c.z, c.y - 0.6D);
            double rise = a.getDeltaMovement().y;
            if (this.leapPlanned && rise > 0.15D && md < 4.5D * s && mouth.y > surface - 4.0D * s && c.y > surface - 1.5D) {
                a.markAmbushStrike();
                a.breachAt(c.add(0.0D, 0.5D, 0.0D), t);
                this.endCharge(60, "leaps out of the water with it");
                return;
            }
            if (a.canBiteMarine(t)) {
                a.markAmbushStrike();
                boolean seize = a.canSeize(t) && a.getRandom().nextInt(4) != 0;
                a.startAttack(seize ? IndominusAction.GRAB : IndominusAction.BITE, t);
                this.attackCooldown = 20;
                this.endCharge(seize ? 30 : 50, seize ? "seizes it from below" : "strikes from below");
                return;
            }
        }
        // a miss: it shot past (its jaws are above the quarry and drawing away), or the charge ran out
        if (md < this.chargeBest) this.chargeBest = md;
        boolean past = md > this.chargeBest + 3.0D * s && mouth.y > c.y;
        if (past || this.planTicks > 60) {
            this.endCharge(70 + a.getRandom().nextInt(60), "misses");
        }
    }

    private void endCharge(int cooldown, String what) {
        Mosasaurus a = this.mosa;
        this.ambushCooldown = cooldown;
        ModLog.info("{} {} ({})", ModLog.who(a), what, ModLog.who(this.quarry));
        LivingEntity t = this.quarry;
        if (t != null && what.equals("misses")) {
            // peel off, down and away, and come round again
            Vec3 away = a.position().subtract(t.position()).multiply(1.0D, 0.0D, 1.0D);
            Vec3 u = away.lengthSqr() > 0.25D ? away.normalize() : Vec3.directionFromRotation(0.0F, a.getYRot());
            float s = a.sizeFactor();
            double surface = a.surfaceY(a.getX(), a.getZ(), a.getY());
            this.recoverTo = new Vec3(a.getX() + u.x * 12.0D * s, surface - a.getBbHeight() - 5.0D * s, a.getZ() + u.z * 12.0D * s);
            this.setPlan(Plan.RECOVER);
        } else {
            this.setPlan(Plan.PURSUE);
        }
    }

    /** After a miss: away and down, then round for another pass. */
    private void recover(LivingEntity t) {
        Mosasaurus a = this.mosa;
        a.setMarinePhase(MarinePhase.STALK);
        this.steer(this.recoverTo, IndominusRex.SPEED_TROT);
        if (a.position().distanceToSqr(this.recoverTo) < 9.0D * a.sizeFactor() || this.planTicks > 70) this.replan();
    }

    // ------------------------------------------------------------------------------------------ the lunge at the edge

    /** Prey on the bank: up to the water's edge facing it, then the surge out onto the bank. */
    private void edge(LivingEntity t, boolean sees) {
        Mosasaurus a = this.mosa;
        float s = a.sizeFactor();
        Vec3 tp = sees ? t.position() : this.lastSeen;
        Vec3 c = t.getBoundingBox().getCenter();
        Vec3 mouth = a.mouthPoint();
        double mh = Math.sqrt(Math.pow(c.x - mouth.x, 2) + Math.pow(c.z - mouth.z, 2));
        double surface = a.surfaceY(a.getX(), a.getZ(), a.getY());
        double above = t.getY() - surface;
        boolean free = !a.isActionLocked() && !a.isAttacking();
        // within its jaws already (the head reaches out over the bank): just take it
        if (free && sees && a.canBiteMarine(t)) {
            boolean seize = a.canSeize(t);
            a.startAttack(seize ? IndominusAction.GRAB : IndominusAction.BITE, t);
            this.attackCooldown = 20;
            return;
        }
        // something above the water (a dock, hanging over it): the leap (its special attack handles it)
        if (free && sees && above > 2.5D && a.specialAttack(t, true, mouth.distanceTo(c))) return;
        // the lunge: facing it, at the edge, a low bank, close enough for the surge to carry its jaws there
        double reach = a.biteReach() * s + 4.5D * s;
        if (free && sees && a.canLunge() && this.lungeCooldown <= 0 && a.isInWater() && above > -1.0D && above < 2.5D
                && mh < reach && mh > 1.0D && a.isFacing(c.x, c.z, 25.0F) && a.strikeClear(a.headCenter(), t)) {
            this.lungeCooldown = 100 + a.getRandom().nextInt(60);
            a.markAmbushStrike();
            a.lungeAt(c, t, a.canSeize(t) ? IndominusAction.GRAB : IndominusAction.BITE);
            return;
        }
        // to the water's edge nearest it, at the top of the water; there, turn to face it and wait, watching
        double y = a.maxFeetY() - 0.2D;
        Vec3 edge = this.edgeToward(tp, y);
        double toEdge = Math.sqrt(Math.pow(edge.x - a.getX(), 2) + Math.pow(edge.z - a.getZ(), 2));
        boolean blocked = a.getMoveControl() instanceof com.prehistoricreborn.entity.marine.MarineMoveControl mc && mc.isBlocked();
        if (toEdge > 1.5D && !blocked) {
            this.steer(edge, mh > 14.0D * s ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK);
        } else {
            a.getNavigation().stop();
            a.turnBodyToward(c.x, c.z, a.turnRateDegrees());
            a.yHeadRot = Mth.approachDegrees(a.yHeadRot, a.yBodyRot, 10.0F);
            if (a.getY() < y - 0.5D) a.getMoveControl().setWantedPosition(a.getX(), y, a.getZ(), IndominusRex.SPEED_WALK);
        }
        a.setMarinePhase(MarinePhase.STALK);
    }
}
