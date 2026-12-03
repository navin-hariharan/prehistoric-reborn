package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Dimorphodon on the wing: short, frantic flights (the Pteranodon's flight goal, cut down for a small pterosaur with
 * weak wings). It takes off:
 * <ul>
 *   <li><b>to mob</b> what angered it, its flock or its nest, and <b>to hunt</b> small prey: it swoops in low and DIVES
 *       - jaws and claws first -, strikes and pulls up, and comes round again and again while its breath lasts (the
 *       swarm on Jurassic World's Main Street); from a perch it drops straight onto its quarry;</li>
 *   <li><b>to fish</b>: hungry, from a perch or the bank it flutters out over water and dips to snatch a fish at the
 *       surface;</li>
 *   <li><b>to ride a Pteranodon's wake</b>: a big pterosaur flying close by, it tags along behind it - gliding in its
 *       wake costs it almost nothing;</li>
 *   <li><b>to hop</b> to another perch - a trunk or a cliff face to cling to, or just somewhere else on the ground;</li>
 *   <li><b>to escape</b> a predator, up and away.</li>
 * </ul>
 * Flapping burns its stamina fast: out of breath it heads for something to cling to or glides down to land.
 */
public class DimorphodonFlightGoal extends Goal {
    private enum Mode { HUNT, DIVE, FISH, WAKE, HOP, ESCAPE, LAND }

    private final Dimorphodon bird;
    private Mode mode = Mode.HOP;
    private int ticks;
    private int modeTicks;
    private int cooldown = 60;
    private float circle;
    private int dives;
    @Nullable
    private Vec3 point;
    @Nullable
    private BlockPos water;
    @Nullable
    private Dimorphodon.ClingSpot cling;
    @Nullable
    private Pteranodon leader;

    public DimorphodonFlightGoal(Dimorphodon bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Dimorphodon b = this.bird;
        if (b.isFlying()) {                                            // (caught the air from a fall, or loaded in the air)
            LivingEntity t = b.getTarget();
            this.mode = t != null && t.isAlive() ? Mode.HUNT : Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (!IndominusConfig.dimorphFlight() || b.isBaby() || b.isStunned() || b.isActionLocked() || b.isSleeping() || this.cooldown > 0
                || b.isInWater() && b.isUnderWater()) {
            return false;
        }
        float stamina = b.getFlightStamina();
        boolean perched = b.isClinging() || b.getY() - b.groundBelow(b.getX(), b.getZ()) > 2.5D;
        float need = perched ? 0.2F : 0.4F;                            // (from height it just lets go and glides)
        if (stamina < need) return false;
        if (b.isFleeing()) return this.begin(Mode.ESCAPE, "flees into the air");
        LivingEntity target = b.getTarget();
        if (target != null && target.isAlive()) {
            double dist = b.distanceTo(target);
            if (target instanceof AbstractFish && dist < 24.0D) return this.begin(Mode.HUNT, "goes for " + ModLog.who(target) + " in the water");
            if (!b.isTargetVisible() && !b.isClinging()) return false;
            if (b.isClinging() && dist < 24.0D) return this.begin(Mode.DIVE, "drops from its perch onto " + ModLog.who(target));
            if (target.getY() - b.getY() > 1.5D && dist < 24.0D) return this.begin(Mode.HUNT, ModLog.who(target) + " is up out of reach");
            if (dist > 3.0D && dist < 32.0D && b.getRandom().nextInt(4) == 0) return this.begin(Mode.HUNT, "swoops at " + ModLog.who(target));
            return false;
        }
        if (b.wantsToFish() && stamina > 0.5F) {
            this.water = this.findWater(12);
            if (this.water != null) return this.begin(Mode.FISH, "flutters out to fish at " + this.water.toShortString());
        }
        if (b.isRestTime() && !b.isClinging() && b.getRandom().nextInt(200) == 0 && stamina > 0.5F) {
            this.cling = b.findClingSpot(b.blockPosition(), 12);
            if (this.cling != null) return this.begin(Mode.HOP, "flies up to roost on a " + this.clingKind());
        }
        if (b.isRestTime()) return false;
        Pteranodon p = this.flyingPteranodon();
        if (p != null && stamina > 0.5F && b.getRandom().nextInt(40) == 0) {
            this.leader = p;
            return this.begin(Mode.WAKE, "takes off after " + ModLog.who(p) + " to ride its wake");
        }
        if (b.isClinging() ? b.getClingTicks() > 900 + b.getRandom().nextInt(900) && b.getRandom().nextInt(20) == 0
                : b.getRandom().nextInt(700) == 0 && stamina > 0.8F) {
            this.cling = b.findClingSpot(b.blockPosition(), 16);
            return this.begin(Mode.HOP, this.cling != null ? "hops to a " + this.clingKind() : "flutters off somewhere else");
        }
        return false;
    }

    private String clingKind() {
        return this.cling != null && this.bird.level().getBlockState(this.cling.block().relative(this.cling.face()))
                .is(net.minecraft.tags.BlockTags.LOGS) ? "tree trunk" : "rock face";
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.bird), why);
        return true;
    }

    @Nullable
    private Pteranodon flyingPteranodon() {
        List<Pteranodon> list = this.bird.level().getEntitiesOfClass(Pteranodon.class, this.bird.getBoundingBox().inflate(24.0D),
                p -> p.isAlive() && p.isFlying() && !p.isVehicle());
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public boolean canContinueToUse() {
        return this.bird.isFlying() && this.bird.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.modeTicks = 0;
        this.dives = 0;
        this.point = null;
        this.circle = this.bird.getRandom().nextFloat() * 6.2831855F;
        if (!this.bird.isFlying()) this.bird.takeOff();
        if (this.mode == Mode.DIVE && this.bird.getTarget() != null) this.bird.setDiving(true);
    }

    @Override
    public void stop() {
        this.cooldown = 40 + this.bird.getRandom().nextInt(60);
        this.bird.setDiving(false);
        this.bird.setInWake(false);
        this.cling = null;
        this.leader = null;
        this.water = null;
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.bird), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
        this.bird.setInWake(false);
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Dimorphodon b = this.bird;
        this.ticks++;
        this.modeTicks++;
        LivingEntity target = b.getTarget();
        boolean hunting = target != null && target.isAlive();
        // out of breath: it looks for something to cling to, or comes down
        if (b.getFlightStamina() < 0.12F && this.mode != Mode.DIVE && this.mode != Mode.LAND && !(this.mode == Mode.HOP && this.cling != null)) {
            this.cling = b.findClingSpot(b.blockPosition(), 8);
            this.setMode(this.cling != null ? Mode.HOP : Mode.LAND);
            ModLog.debug("{} is out of breath - {}", ModLog.who(b), this.cling != null ? "makes for a perch" : "comes down");
        }
        if (hunting && (this.mode == Mode.HOP || this.mode == Mode.WAKE || this.mode == Mode.FISH) && b.getFlightStamina() > 0.25F) {
            this.setMode(Mode.HUNT);
        }
        switch (this.mode) {
            case HUNT -> this.hunt(target);
            case DIVE -> this.dive(target);
            case FISH -> this.fish();
            case WAKE -> this.wake();
            case HOP -> this.hop();
            case ESCAPE -> this.escape();
            case LAND -> this.descend();
        }
        // touched down (not in a dive): it lands
        if (b.isFlying() && this.ticks > 10 && b.onGround() && this.mode != Mode.DIVE && this.mode != Mode.FISH && !b.isInWater()) {
            b.land();
        }
    }

    /** Swoops in low over the quarry, circling tight, then dives. */
    private void hunt(@Nullable LivingEntity target) {
        Dimorphodon b = this.bird;
        if (target == null || !target.isAlive()) {
            this.setMode(Mode.LAND);
            return;
        }
        if (target instanceof AbstractFish && target.isInWater()) {               // a fish: over it, then the dip
            b.setFlyTarget(target.position().add(0.0D, 4.0D, 0.0D), 0.55D);
            if (Math.sqrt(Mth.square(target.getX() - b.getX()) + Mth.square(target.getZ() - b.getZ())) < 2.5D) {
                b.setDiving(true);
                this.setMode(Mode.DIVE);
            } else if (this.modeTicks > 200) {
                this.setMode(Mode.LAND);
            }
            return;
        }
        double alt = Math.max(target.getY() + target.getBbHeight() + 2.5D, b.groundBelow(target.getX(), target.getZ()) + 3.0D);
        this.circle += 0.11F;
        double r = 4.0D;
        b.setFlyTarget(new Vec3(target.getX() + Mth.cos(this.circle) * r, alt, target.getZ() + Mth.sin(this.circle) * r), 0.55D);
        b.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean seen = b.quarryAware(target);                                   // (seen: straight in)
        if (this.modeTicks > (seen ? 6 : 15) && b.getY() > target.getY() + 1.5D && b.hasLineOfSight(target)
                && b.getRandom().nextInt(seen ? 2 : 6) == 0) {
            if (b.getRandom().nextInt(3) == 0) b.playAction(IndominusAction.ROAR);
            b.setDiving(true);
            this.setMode(Mode.DIVE);
        } else if (this.modeTicks > 240) {
            this.setMode(Mode.LAND);                                   // no opening: it comes down
        }
    }

    /** Straight at the quarry, jaws and claws first; strikes on contact and pulls up - and comes round again. */
    private void dive(@Nullable LivingEntity target) {
        Dimorphodon b = this.bird;
        if (target == null || !target.isAlive()) {
            b.setDiving(false);
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 aim = (target instanceof AbstractFish ? target.position() : target.getEyePosition().add(0.0D, -0.2D, 0.0D))
                .add(target.getDeltaMovement().scale(2.0D));
        b.setFlyTarget(aim, 0.9D);
        b.getLookControl().setLookAt(target, 60.0F, 60.0F);
        double reach = Math.sqrt(target.getBoundingBox().distanceToSqr(b.position().add(0.0D, 0.2D, 0.0D)));
        if (reach < 0.9D || target instanceof AbstractFish && (b.isInWater() || reach < 1.4D)) {
            b.diveStrike(target);
            b.setDiving(false);
            Vec3 v = b.getDeltaMovement();
            b.setDeltaMovement(v.x, 0.45D, v.z);                        // and pulls up
            boolean again = target.isAlive() && ++this.dives < 6 && b.getFlightStamina() > 0.15F;
            this.setMode(again ? Mode.HUNT : Mode.LAND);
            return;
        }
        if (this.modeTicks > 60 || b.onGround() && reach > 2.0D) {
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.4D, b.getDeltaMovement().z);
            this.setMode(++this.dives >= 6 ? Mode.LAND : Mode.HUNT);
        }
    }

    // ---- fishing: out over the water, the dip, back to the bank

    private void fish() {
        Dimorphodon b = this.bird;
        if (this.water == null) {
            this.setMode(Mode.LAND);
            return;
        }
        double surface = this.water.getY() + 1.0D;
        Vec3 over = new Vec3(this.water.getX() + 0.5D, surface, this.water.getZ() + 0.5D);
        double flat = Math.sqrt(Mth.square(over.x - b.getX()) + Mth.square(over.z - b.getZ()));
        if (!b.isDiving()) {
            b.setFlyTarget(over.add(0.0D, 3.5D, 0.0D), 0.5D);
            if (flat < 2.0D && b.getY() > surface + 2.0D) {
                b.setDiving(true);                                     // the dip
            } else if (this.modeTicks > 260) {
                this.setMode(Mode.LAND);
            }
            return;
        }
        b.setFlyTarget(over.add(0.0D, -0.4D, 0.0D), 0.8D);
        if (b.getY() < surface + 0.5D || b.isInWater()) {
            b.scoopFish();
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.6D, b.getDeltaMovement().z);      // back up off the water
            this.water = null;
            this.cling = b.findClingSpot(b.blockPosition(), 10);
            this.setMode(this.cling != null ? Mode.HOP : Mode.LAND);
        } else if (this.modeTicks > 80) {
            b.setDiving(false);
            this.setMode(Mode.LAND);
        }
    }

    /** Open water within range: the column's top block is water. */
    @Nullable
    private BlockPos findWater(int range) {
        Dimorphodon b = this.bird;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 32; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(range * 2 + 1) - range;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(range * 2 + 1) - range;
            BlockPos top = new BlockPos(x, b.groundBelow(x, z) - 1, z);
            if (!b.level().getFluidState(top).is(FluidTags.WATER)) continue;
            double d = top.distSqr(b.blockPosition());
            if (d < bestD) {
                bestD = d;
                best = top;
            }
        }
        return best;
    }

    // ---- riding a Pteranodon's wake

    private void wake() {
        Dimorphodon b = this.bird;
        Pteranodon p = this.leader;
        if (p == null || !p.isAlive() || !p.isFlying() || b.distanceTo(p) > 40.0D || this.modeTicks > 900) {
            this.leader = null;
            this.cling = b.findClingSpot(b.blockPosition(), 12);
            this.setMode(this.cling != null ? Mode.HOP : Mode.LAND);
            return;
        }
        // behind and a little below the big wings: the air it leaves carries the small one along
        Vec3 back = p.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        back = back.lengthSqr() < 1.0E-4D ? Vec3.ZERO : back.normalize();
        Vec3 slot = p.position().subtract(back.scale(3.0D + (b.getId() % 3))).add((b.getId() % 2 == 0 ? 1.0D : -1.0D) * 1.2D, -0.5D, 0.0D);
        b.setFlyTarget(slot, Math.min(1.1D, 0.5D + p.getDeltaMovement().length()));
        b.setInWake(b.distanceToSqr(slot) < 16.0D);
    }

    // ---- hopping to a perch (a trunk / cliff face to cling to) or somewhere else on the ground

    private void hop() {
        Dimorphodon b = this.bird;
        if (this.cling != null) {
            Vec3 s = this.cling.pos();
            double d = b.position().distanceTo(s);
            Vec3 face = net.minecraft.world.phys.Vec3.atLowerCornerOf(this.cling.face().getNormal());
            // come in from the open side, level with the spot, then onto the face
            Vec3 approach = d > 3.0D ? s.subtract(face.scale(2.0D)).add(0.0D, 0.5D, 0.0D) : s;
            b.setFlyTarget(approach, d > 3.0D ? 0.5D : 0.3D);
            if (d < 0.8D || d < 1.6D && b.horizontalCollision) {
                b.startCling(s, this.cling.face());
                this.cling = null;
            } else if (this.modeTicks > 260) {
                this.cling = null;
                this.setMode(Mode.LAND);
            }
            return;
        }
        if (this.point == null) {
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double dd = 6.0D + b.getRandom().nextDouble() * 10.0D;
            double x = b.getX() + Math.cos(a) * dd, z = b.getZ() + Math.sin(a) * dd;
            this.point = new Vec3(x, b.groundBelow(x, z) + 3.0D, z);
        }
        b.setFlyTarget(this.point, 0.5D);
        if (b.position().distanceTo(this.point) < 2.0D || this.modeTicks > 200) this.setMode(Mode.LAND);
    }

    // ---- away from a predator

    private void escape() {
        Dimorphodon b = this.bird;
        if (this.point == null) {
            Vec3 away = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            LivingEntity threat = b.getLastHurtByMob();
            if (threat != null) away = b.position().subtract(threat.position()).multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
            double x = b.getX() + away.x * 14.0D, z = b.getZ() + away.z * 14.0D;
            this.point = new Vec3(x, b.groundBelow(x, z) + 5.0D, z);
        }
        b.setFlyTarget(this.point, 0.6D);
        if (b.position().distanceTo(this.point) < 2.5D || this.modeTicks > 200) {
            this.cling = b.findClingSpot(b.blockPosition(), 10);
            this.setMode(this.cling != null ? Mode.HOP : Mode.LAND);
        }
    }

    private void descend() {
        Dimorphodon b = this.bird;
        if (this.point == null) {
            // flutter down a little ahead, onto dry land
            Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            this.point = b.position().add(ahead.scale(3.0D));
            for (int i = 0; i < 12; i++) {
                double x = b.getX() + (i == 0 ? ahead.x * 3.0D : (b.getRandom().nextDouble() - 0.5D) * 16.0D);
                double z = b.getZ() + (i == 0 ? ahead.z * 3.0D : (b.getRandom().nextDouble() - 0.5D) * 16.0D);
                int y = b.groundBelow(x, z);
                if (b.level().getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty()) {
                    this.point = new Vec3(x, y, z);
                    break;
                }
            }
        }
        b.setFlyTarget(this.point, 0.35D);
        if (this.modeTicks > 160 && !b.level().getFluidState(b.blockPosition().below()).is(FluidTags.WATER)) b.land();
    }
}
