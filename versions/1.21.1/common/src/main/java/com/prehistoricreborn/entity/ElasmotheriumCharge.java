package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The Elasmotherium's HORN CHARGE - the "Siberian unicorn's" signature - as one self-contained engine, so the same charge
 * runs under the AI (the defence goal, territory, a mother guarding her calf) and under a rider (the jump key of the
 * ground mount: {@link Elasmotherium#startRiderCharge} / {@link Elasmotherium#tickRiderCharge}).
 * <ol>
 *   <li><b>Wind-up</b>: it squares up, head lowered, paws the ground twice (STOMP) and SNORTS (SNARL) - the warning.</li>
 *   <li><b>The rush</b>: a long, STRAIGHT gallop. It builds MOMENTUM over the first second (like ARK's woolly rhino: the
 *       faster it is going, the harder the horn hits - x0.35 from a standstill to x1 at full tilt), and the faster it
 *       goes the less it can TURN (4 degrees a tick when it sets off, about 1 at full speed): sidestep it at the last
 *       moment and it thunders past.</li>
 *   <li><b>The impact</b>: the first big thing in front of its horn is GORED and THROWN (damage and knockback by
 *       momentum; slowed, and a player is dazed) and the charge ends there. Small creatures (under a block wide) are
 *       tossed aside and it ploughs on. Each one is hit once per charge.</li>
 *   <li><b>Missing</b>: it overshoots - a few more strides straight on, then a long skid - and needs a moment to turn.
 *       Running into a wall at speed it staggers, dazed, and hurts itself a little; leaves, glass, panes, snow and ice in
 *       its path are smashed if [elasmotherium] chargeSmashes and mobGriefing allow.</li>
 * </ol>
 * The engine only decides the heading, the speed and the hits; {@link #driveAi()} turns that into movement for the AI.
 * Ridden, the rider's client drives it straight on at the same speed (Elasmotherium#getRiddenSpeed), turning only as
 * {@link #maxTurn()} allows, while this engine (fed the way it faces) gores, smashes and ends the charge.
 */
public final class ElasmotheriumCharge {
    /** Ticks of the AI's wind-up (pawing twice and the snort) and of a rider's shorter one. */
    public static final int WIND_UP = 34, RIDER_WIND_UP = 12;
    /** Longest rush (ticks) and how long it runs on after missing. */
    private static final int MAX_RUSH = 80, OVERSHOOT = 12;
    /** Momentum gained per tick (full speed after ~14 ticks). */
    private static final float ACCEL = 1.0F / 14.0F;

    private final Elasmotherium rhino;
    private int windUp;
    private int windUpTotal;
    private int rushTicks;
    private int overshoot;
    private int cooldown = 40;
    private float momentum;
    private Vec3 heading = Vec3.ZERO;
    @Nullable
    private LivingEntity target;
    private boolean ridden;
    private final Set<UUID> struck = new HashSet<>();

    ElasmotheriumCharge(Elasmotherium rhino) {
        this.rhino = rhino;
    }

    // =========================================================================== state

    public boolean busy() {
        return this.windUp > 0 || this.rushTicks > 0;
    }

    /** 0 standing .. 1 full gallop: how hard the horn will hit, and how little it can turn. */
    public float momentum() {
        return this.momentum;
    }

    /** The direction it is charging in (unit, horizontal). */
    public Vec3 heading() {
        return this.heading;
    }

    /** The speed it wants now, as a multiple of its movement speed (the AI's move control, or a rider's travel()). */
    public double speedFactor() {
        return IndominusRex.SPEED_CHARGE * (0.55D + 0.75D * this.momentum);
    }

    /** How far it may turn this tick (degrees): the faster, the less. */
    public float maxTurn() {
        return 4.0F - 2.9F * this.momentum;
    }

    public boolean ready() {
        return this.cooldown <= 0 && !this.busy() && this.rhino.onGround() && !this.rhino.isInWater() && !this.rhino.isBaby()
                && !this.rhino.isExhausted();
    }

    @Nullable
    public LivingEntity target() {
        return this.target;
    }

    // =========================================================================== starting / stopping

    /**
     * Squares up for a charge: at a target (the AI), or - target null - straight along {@code dir} (a rider). The rush
     * follows on its own when the wind-up ends.
     */
    public void windUp(@Nullable LivingEntity target, Vec3 dir, int ticks, boolean ridden) {
        this.target = target;
        this.ridden = ridden;
        this.windUp = Math.max(1, ticks);
        this.windUpTotal = this.windUp;
        this.heading = flat(dir, this.rhino.getYRot());
        this.momentum = 0.0F;
        this.struck.clear();
        this.rhino.getNavigation().stop();
        this.rhino.setWindingUp(true);
        if (!this.rhino.isActionLocked()) this.rhino.playAction(IndominusAction.STOMP);              // pawing the ground
        ModLog.info("{} squares up to CHARGE {}", ModLog.who(this.rhino), target != null ? ModLog.who(target) : "(ridden)");
    }

    private void beginRush() {
        this.windUp = 0;
        this.rushTicks = MAX_RUSH;
        this.overshoot = 0;
        this.rhino.setWindingUp(false);
        this.rhino.setCharging(true);
        if (this.target != null) {
            Vec3 to = new Vec3(this.target.getX() - this.rhino.getX(), 0.0D, this.target.getZ() - this.rhino.getZ());
            this.heading = flat(to, this.rhino.getYRot());
        }
        this.rhino.playChargeBellow();
        ModLog.info("{} CHARGES{}", ModLog.who(this.rhino), this.target != null ? " " + ModLog.who(this.target) : "");
    }

    /** Ends the charge (hit, missed, blocked, called off); {@code skid}: momentum carries it on a little. */
    public void stop(String why, boolean skid) {
        boolean was = this.busy();
        if (skid && this.momentum > 0.2F) this.rhino.skidForward(0.35D + 0.5D * this.momentum);
        this.windUp = 0;
        this.rushTicks = 0;
        this.overshoot = 0;
        this.momentum = 0.0F;
        this.target = null;
        this.ridden = false;
        this.struck.clear();
        this.rhino.setWindingUp(false);
        this.rhino.setCharging(false);
        if (was) {
            this.cooldown = "hit".equals(why) ? 90 + this.rhino.getRandom().nextInt(60) : 60 + this.rhino.getRandom().nextInt(60);
            ModLog.debug("{} charge over: {}", ModLog.who(this.rhino), why);
        }
    }

    // =========================================================================== every tick

    /**
     * Server tick. {@code steer}: where it would like to go (the AI: toward its target; a rider: where they look) - it
     * turns toward it only as fast as its momentum allows. Null keeps the line.
     */
    public void tick(@Nullable Vec3 steer) {
        if (this.cooldown > 0 && !this.busy()) this.cooldown--;
        if (!this.busy()) return;
        LivingEntity t = this.target;
        if (!this.ridden && (t == null || !t.isAlive() || t != this.rhino.getTarget()) || this.rhino.isInWater() || this.rhino.isRetreating()
                || this.rhino.getBehaviourState() == IndominusState.SUBMIT || this.rhino.isDeadOrDying()) {
            this.stop("called off", true);
            return;
        }
        if (this.windUp > 0) {
            this.tickWindUp(steer);
            return;
        }
        this.tickRush(steer);
    }

    private void tickWindUp(@Nullable Vec3 steer) {
        this.rhino.getNavigation().stop();
        this.rhino.setDeltaMovement(0.0D, this.rhino.getDeltaMovement().y, 0.0D);
        LivingEntity t = this.target;
        Vec3 aim = t != null ? new Vec3(t.getX() - this.rhino.getX(), 0.0D, t.getZ() - this.rhino.getZ()) : steer;
        if (aim != null && aim.lengthSqr() > 1.0E-4D) {
            this.heading = flat(aim, this.rhino.getYRot());
            this.rhino.turnBodyToward(this.rhino.getX() + this.heading.x, this.rhino.getZ() + this.heading.z, 12.0F);
        }
        if (t != null) this.rhino.getLookControl().setLookAt(t, 30.0F, 30.0F);
        int done = this.windUpTotal - this.windUp;
        if (!this.ridden && done == 14 && !this.rhino.isActionLocked()) this.rhino.playAction(IndominusAction.STOMP);   // pawing again
        if (this.windUp == Math.min(10, this.windUpTotal) && !this.rhino.isActionLocked()) this.rhino.playAction(IndominusAction.SNARL);   // the snort
        if (--this.windUp <= 0) this.beginRush();
    }

    private void tickRush(@Nullable Vec3 steer) {
        this.rushTicks--;
        this.rhino.setCharging(true);
        this.momentum = Math.min(1.0F, this.momentum + ACCEL);
        this.rhino.useStamina(this.rhino.overheated() ? 2.0F : 1.1F);
        LivingEntity t = this.target;
        Vec3 want = steer;
        if (want == null && t != null && this.overshoot <= 0) want = new Vec3(t.getX() - this.rhino.getX(), 0.0D, t.getZ() - this.rhino.getZ());
        if (want != null && want.lengthSqr() > 1.0E-4D) {
            Vec3 w = want.normalize();
            double cross = this.heading.x * w.z - this.heading.z * w.x;
            float angle = (float) Math.toDegrees(Math.atan2(cross, this.heading.dot(w)));
            float lim = this.maxTurn();
            if (Math.abs(angle) < 100.0F) this.heading = this.heading.yRot((float) Math.toRadians(-Mth.clamp(angle, -lim, lim))).normalize();
        }
        if (t != null) this.rhino.getLookControl().setLookAt(t, 30.0F, 30.0F);
        this.smash();
        // anything in front of the horn
        if (this.strike()) return;
        // missed: the target is behind it now - it runs on, then skids
        if (t != null && this.overshoot <= 0) {
            Vec3 to = new Vec3(t.getX() - this.rhino.getX(), 0.0D, t.getZ() - this.rhino.getZ());
            double d = to.length();
            if (d > 2.0D && this.heading.dot(to.scale(1.0D / d)) < -0.2D && this.rushTicks < MAX_RUSH - 6) {
                ModLog.info("{} charge MISSES {} - thunders past", ModLog.who(this.rhino), ModLog.who(t));
                this.overshoot = OVERSHOOT;
            }
        }
        if (this.overshoot > 0 && --this.overshoot <= 0) {
            this.stop("missed", true);
            return;
        }
        if (this.rhino.horizontalCollision && this.rushTicks < MAX_RUSH - 6 && this.rhino.getDeltaMovement().horizontalDistanceSqr() < 0.02D) {
            if (this.momentum > 0.5F) {
                ModLog.info("{} charges into a WALL - staggers", ModLog.who(this.rhino));
                this.rhino.hurt(this.rhino.damageSources().flyIntoWall(), 2.0F);
                this.stop("wall", false);
                this.rhino.playAction(IndominusAction.STAGGER);
            } else {
                this.stop("blocked", false);
            }
            return;
        }
        if (this.rushTicks <= 0 || this.rhino.isExhausted()) this.stop(this.rushTicks <= 0 ? "spent" : "exhausted", true);
    }

    /** AI: run along the heading at the charge's speed (the move control; no path-finding in a straight charge). */
    public void driveAi() {
        if (this.rushTicks <= 0) return;
        this.rhino.getNavigation().stop();
        Vec3 aim = this.rhino.position().add(this.heading.scale(8.0D));
        this.rhino.getMoveControl().setWantedPosition(aim.x, this.rhino.getY(), aim.z, this.speedFactor());
    }

    /** The horn meets whatever is in front: true if the charge ends here (a big one was gored). */
    private boolean strike() {
        float s = this.rhino.sizeScale() / IndominusRex.MODEL_SCALE;
        double reach = 2.0D + 4.5D * s;
        AABB box = this.rhino.getBoundingBox().inflate(reach, 1.0D, reach);
        for (LivingEntity e : this.rhino.level().getEntitiesOfClass(LivingEntity.class, box, e -> this.canStrike(e))) {
            if (!this.rhino.inArc(e, 6.0D, 40.0F, false) || this.rhino.distanceTo(e) > reach + e.getBbWidth() * 0.5D) continue;
            this.struck.add(e.getUUID());
            boolean big = e.getBbWidth() >= 0.9F || e == this.target;
            this.gore(e, big);
            if (big) {
                this.stop("hit", false);
                return true;
            }
        }
        return false;
    }

    private boolean canStrike(LivingEntity e) {
        if (e == this.rhino || !e.isAlive() || this.struck.contains(e.getUUID())) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.rhino.hasPassenger(e) || this.rhino.isFriend(e) || this.rhino.isOwnedBy(e) || e.isPassengerOfSameVehicle(this.rhino)) return false;
        // (never its owner's other animals - as the Mammoth's and the Paraceratherium's blows spare them)
        if (this.rhino.getOwnerUUID() != null && e instanceof net.minecraft.world.entity.OwnableEntity o
                && this.rhino.getOwnerUUID().equals(o.getOwnerUUID())) return false;
        if (e instanceof Elasmotherium other && (this.rhino.isSameSpecies(other) && (other.isBaby() || e != this.target))) return false;
        if (this.ridden) return !(e.getControllingPassenger() instanceof Player);
        return e == this.target || this.rhino.isEnemy(e) || !(e instanceof IndominusRex);
    }

    /** The gore: damage and a throw by momentum; slowed, and a player is dazed. */
    private void gore(LivingEntity e, boolean big) {
        float m = 0.35F + 0.65F * this.momentum;
        ModLog.info("{} GORES {} (momentum {})", ModLog.who(this.rhino), ModLog.who(e), ModLog.num(this.momentum, 2));
        this.rhino.playAction(IndominusAction.HEADBUTT);                  // the upward hook of the horn
        this.rhino.goreHit(e, this.rhino.chargeDamage() * m, 1.5F + 2.5F * m);
        if (!e.isAlive()) return;
        double up = big ? 0.45D + 0.4D * this.momentum : 0.35D;
        Vec3 side = big ? this.heading : this.heading.yRot((this.rhino.getRandom().nextBoolean() ? 1 : -1) * 1.2F);
        e.push(side.x * (0.6D + 0.9D * this.momentum), up, side.z * (0.6D + 0.9D * this.momentum));
        e.hurtMarked = true;
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this.rhino);
        if (e instanceof Player && this.momentum > 0.5F) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0), this.rhino);
    }

    /** Fragile blocks in its path go flying (leaves, glass, panes, snow, ice) - mobGriefing and the config permitting. */
    private void smash() {
        if (this.momentum < 0.4F || !IndominusConfig.elasmoChargeSmashes()
                || !this.rhino.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        AABB front = this.rhino.getBoundingBox().move(this.heading.x * 0.9D, 0.0D, this.heading.z * 0.9D).deflate(0.05D, 0.0D, 0.05D)
                .move(0.0D, 0.5D, 0.0D);
        BlockPos.betweenClosedStream(front).forEach(p -> {
            BlockState st = this.rhino.level().getBlockState(p);
            if (fragile(st)) this.rhino.level().destroyBlock(p.immutable(), true, this.rhino);
        });
    }

    /** The convention tags c:glass_blocks / c:glass_panes (the same on NeoForge, Forge and Fabric). */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_BLOCKS = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"));
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "glass_panes"));

    static boolean fragile(BlockState st) {
        return st.is(BlockTags.LEAVES) || st.is(GLASS_BLOCKS)
                || st.is(GLASS_PANES) || st.is(Blocks.SNOW) || st.is(Blocks.SNOW_BLOCK)
                || st.is(BlockTags.ICE) || st.is(Blocks.POWDER_SNOW);
    }

    private static Vec3 flat(@Nullable Vec3 v, float yawFallback) {
        if (v == null || v.x * v.x + v.z * v.z < 1.0E-6D) return Vec3.directionFromRotation(0.0F, yawFallback);
        return new Vec3(v.x, 0.0D, v.z).normalize();
    }
}
