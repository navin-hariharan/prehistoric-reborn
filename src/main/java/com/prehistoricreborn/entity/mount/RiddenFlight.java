package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The ridden flight of a {@link FlyingMount}: controls, physics and stamina.
 *
 * <h2>Controls</h2>
 * <ul>
 *   <li><b>Jump</b> on the ground: the take-off leap (hold to charge it - the bar fills - release to leap). In the air:
 *       a hard wingbeat that lifts it (costs stamina).</li>
 *   <li><b>Look</b> where to fly: look up to climb, down to dive. Climbing bleeds speed, diving gathers it.</li>
 *   <li><b>Forward</b>: wingbeats (speed, and the lift to climb). Let go and it glides, slowly sinking.
 *       <b>Back</b>: the wings flare - an air brake. <b>Strafe</b>: a gentle side-slip.</li>
 *   <li><b>Sprint</b> while diving: the wings fold back - a much faster stoop.</li>
 *   <li><b>Sneak</b> in the air: it comes down (with FlyingMountEvents it lands before you get off). On the ground:
 *       dismount, as usual.</li>
 *   <li>Touch down (fly into the ground gently) and it lands and walks again.</li>
 * </ul>
 * <h2>Stamina</h2>
 * A full bar is {@link FlyingMount.FlightProfile#staminaTicks} of gliding; climbing and wingbeats cost more. Out of
 * stamina it can't climb or beat its wings - it sinks and has to come down; it recovers on the ground. Over water it
 * holds itself just above the surface while it has stamina; it never carries its rider into the water - touch the water
 * and it shakes you off (see {@link #serverTick}).
 * <h2>Who runs what</h2>
 * The controlling player's client moves the mount (vanilla sends the moves to the server, like a horse's); the server
 * owns the flags and the stamina. Take-off: the client leaps at once ({@link #onJumpClient}) while the server switches
 * flight on ({@link #onJumpServer}) - gravity is off on the server too, so the anti-fly check never trips.
 */
public class RiddenFlight {
    private final Mob mount;
    private final FlyingMount flier;

    // ---- client side (the controlling player's client simulates the flight)
    private double airSpeed;
    private double boost;
    private int takeOffGrace;
    private int landGrace;

    // ---- server side
    private int airTicks;
    private int groundTicks;
    private int readoutIn;
    private int flapSoundIn;
    private boolean warnedTired;
    @Nullable
    private Vec3 lastPos;

    public <T extends Mob & FlyingMount> RiddenFlight(T mount) {
        this.mount = mount;
        this.flier = mount;
    }

    // =========================================================================== state

    /** In the air as far as this side knows: the server's flag, or (on the rider's client) a take-off just begun - and
     *  not when the rider's client has just touched down (the server's flag follows a tick or two later). */
    public boolean flyingNow() {
        if (this.takeOffGrace > 0) return true;
        if (this.landGrace > 0) return false;
        return this.flier.isFlying();
    }

    public boolean exhausted() {
        return this.flier.getFlightStamina() <= 0.02F;
    }

    // =========================================================================== jump key

    /** The rider's client, on releasing jump: leap into the air, or (flying) a hard wingbeat. */
    public void onJumpClient(int power) {
        float p = Mth.clamp(power, 0, 100) / 100.0F;
        if (!this.flyingNow()) {
            if (!this.canTakeOff()) return;
            this.takeOffGrace = 12;
            this.landGrace = 0;
            this.airSpeed = Math.max(this.airSpeed, 0.3D);
            this.boost = this.flier.flightProfile().takeOff() * (0.55D + 0.45D * p);
        } else if (!this.exhausted()) {
            this.boost = Math.max(this.boost, 0.25D + 0.25D * p);
            this.airSpeed = Math.min(this.flier.flightProfile().maxSpeed(), this.airSpeed + 0.12D * p);
        }
    }

    /** The server, when the rider releases jump. */
    public void onJumpServer(int power) {
        float p = Mth.clamp(power, 0, 100) / 100.0F;
        if (!this.flier.isFlying()) {
            if (!this.canTakeOff()) return;
            ModLog.info("{} TAKES OFF with its rider", ModLog.who(this.mount));
            this.flier.startFlying();
            this.airTicks = 0;
            this.flier.setFlightStamina(this.flier.getFlightStamina() - 0.02F);
            this.flier.playFlapSound();
        } else if (!this.exhausted()) {
            this.flier.setFlightStamina(this.flier.getFlightStamina() - 0.01F - 0.03F * p);    // a hard wingbeat
            this.flier.playFlapSound();
        }
    }

    private boolean canTakeOff() {
        return this.flier.getFlightStamina() > 0.1F && !this.mount.isInWater() && !this.mount.isBaby();
    }

    // =========================================================================== flying (the rider's client)

    /** Rider's yaw (and half the pitch) - call from tickRidden. */
    public void steerRotation(Player rider) {
        float pitch = this.flyingNow() ? Mth.clamp(rider.getXRot(), -50.0F, 70.0F) * 0.5F : 0.0F;
        this.mount.setYRot(rider.getYRot());
        this.mount.setXRot(pitch);
        this.mount.yRotO = this.mount.getYRot();
        this.mount.yBodyRot = this.mount.getYRot();
        this.mount.yHeadRot = this.mount.getYRot();
    }

    /** One tick of ridden flight (the client of the controlling player). Moves the mount. */
    public void travel(Player rider) {
        FlyingMount.FlightProfile f = this.flier.flightProfile();
        boolean tired = this.exhausted();
        float yaw = this.mount.getYRot() * Mth.DEG_TO_RAD;
        float pitchDeg = Mth.clamp(rider.getXRot(), -50.0F, 70.0F);          // + = looking down
        float pitch = pitchDeg * Mth.DEG_TO_RAD;
        double sinP = Mth.sin(pitch);
        boolean forward = rider.zza > 0.01F;
        boolean brake = rider.zza < -0.01F;
        boolean sprint = rider.isSprinting();
        boolean descend = rider.isShiftKeyDown();
        boolean stoop = sprint && sinP > 0.25D;

        // ---- air speed: diving gathers it, climbing bleeds it, wingbeats hold it at the cruise, the brake sheds it
        if (sinP > 0.0D) this.airSpeed += sinP * (stoop ? 0.07D : 0.035D);
        else this.airSpeed += sinP * (forward && !tired ? 0.012D : 0.03D);
        if (forward && !tired && this.airSpeed < f.cruise()) this.airSpeed += 0.025D;
        if (brake) this.airSpeed -= 0.04D;
        this.airSpeed -= this.airSpeed * this.airSpeed * 0.012D;            // drag
        double top = stoop ? f.diveSpeed() : f.maxSpeed();
        this.airSpeed = Mth.clamp(this.airSpeed, 0.12D, top);

        // ---- velocity along the look direction, plus lift / sink
        double cp = Mth.cos(pitch);
        Vec3 dir = new Vec3(-Mth.sin(yaw) * cp, -sinP, Mth.cos(yaw) * cp);
        Vec3 want = dir.scale(this.airSpeed);
        if (rider.xxa != 0.0F) {                                            // side-slip
            Vec3 left = new Vec3(Mth.cos(yaw), 0.0D, Mth.sin(yaw));
            want = want.add(left.scale(rider.xxa * 0.12D));
        }
        double lift = Math.min(1.0D, this.airSpeed / 0.55D);
        double sink = 0.015D + 0.05D * (1.0D - lift);                         // slow: it sinks
        double vy = want.y - sink;
        if (forward && !tired && sinP < 0.0D) vy += f.climb() * -sinP;      // climbing on wingbeats
        if (tired) vy = Math.min(vy, -0.07D);                               // out of breath: no climbing
        if (descend) vy -= 0.14D;
        vy += this.boost;
        this.boost *= 0.72D;
        if (this.boost < 0.01D) this.boost = 0.0D;
        // over water it keeps clear of the surface (while it has the strength)
        if (this.flier.refusesWater() && !tired && !descend) {
            double surface = this.waterSurfaceBelow(3);
            if (!Double.isNaN(surface)) {
                double clearance = this.mount.getY() - surface;
                if (clearance < 1.8D) vy = Math.max(vy, (1.8D - clearance) * 0.2D);
            }
        }
        want = new Vec3(want.x, vy, want.z);

        // ---- smooth toward it (inertia), move
        Vec3 v = this.mount.getDeltaMovement();
        v = v.add(want.subtract(v).scale(0.3D));
        this.mount.setDeltaMovement(v);
        this.mount.move(MoverType.SELF, v);
        if (this.mount.horizontalCollision) this.airSpeed *= 0.6D;
        this.mount.resetFallDistance();

        // ---- touched down: it lands (the server's flag follows)
        if (this.takeOffGrace <= 0 && this.mount.onGround() && v.y <= 0.05D) {
            this.landGrace = 10;
            this.airSpeed = 0.0D;
            this.boost = 0.0D;
        }
    }

    /** Called every tick on both sides (ticks the client's grace timers when not travelling). */
    public void tickClientTimers() {
        if (this.landGrace > 0) this.landGrace--;
        if (this.takeOffGrace > 0) this.takeOffGrace--;
    }

    /** Height of the water surface within {@code depth} blocks under the mount, or NaN. */
    private double waterSurfaceBelow(int depth) {
        BlockPos p = this.mount.blockPosition();
        for (int k = 0; k <= depth; k++) {
            BlockPos q = p.below(k);
            FluidState fluid = this.mount.level().getFluidState(q);
            if (!fluid.isEmpty()) return q.getY() + fluid.getHeight(this.mount.level(), q);
            if (!this.mount.level().getBlockState(q).isAir()) return Double.NaN;
        }
        return Double.NaN;
    }

    // =========================================================================== server

    /**
     * Every server tick: stamina (drains in the air with a rider - more when climbing - and recovers on the ground),
     * touch-down, the animation flags, the water rule and the rider's stamina read-out.
     */
    public void serverTick(@Nullable Player rider) {
        FlyingMount.FlightProfile f = this.flier.flightProfile();
        Vec3 pos = this.mount.position();
        Vec3 delta = this.lastPos == null ? Vec3.ZERO : pos.subtract(this.lastPos);
        this.lastPos = pos;
        float stamina = this.flier.getFlightStamina();
        if (this.flier.isFlying() && rider != null) {
            this.airTicks++;
            this.groundTicks = 0;
            double climb = Math.max(0.0D, delta.y);
            stamina -= (float) (1.0D / f.staminaTicks() + climb * 18.0D / f.staminaTicks());
            // the animation follows what the rider does: wingbeats climbing, gliding level or down, the stoop
            double hs = delta.horizontalDistance();
            boolean diving = delta.y < -0.45D && hs > 0.3D;
            boolean gliding = !diving && delta.y < 0.03D && hs > 0.2D;
            this.flier.setDiving(diving);
            this.flier.setGliding(gliding);
            if (!gliding && !diving && --this.flapSoundIn <= 0) {
                this.flier.playFlapSound();
                this.flapSoundIn = 14;
            }
            if (stamina <= 0.02F && !this.warnedTired) {
                this.warnedTired = true;
                rider.displayClientMessage(Component.translatable("message.prehistoricreborn.flight.exhausted")
                        .withStyle(ChatFormatting.RED), true);
            }
            // touch-down (the client lands it; the server sees the ground right under it)
            if (this.airTicks > 10 && this.touchingGround()) {
                ModLog.debug("{} lands with its rider", ModLog.who(this.mount));
                this.flier.stopFlying();
            }
        } else {
            this.airTicks = 0;
            if (!this.flier.isFlying()) {
                this.groundTicks++;
                stamina += this.mount.isInWater() ? 0.0F : 1.0F / 300.0F;     // ~15 s from empty on the ground
                if (stamina > 0.3F) this.warnedTired = false;
            }
        }
        this.flier.setFlightStamina(Mth.clamp(stamina, 0.0F, 1.0F));

        if (rider == null) return;
        // the water rule: it won't carry its rider into the water - in it, it shakes the rider off
        if (this.flier.refusesWater() && this.mount.isInWater()) {
            ModLog.info("{} is in the water - shakes off its rider {}", ModLog.who(this.mount), ModLog.who(rider));
            this.flier.allowDismount(true);
            try {
                rider.stopRiding();
            } finally {
                this.flier.allowDismount(false);
            }
            rider.displayClientMessage(Component.translatable("message.prehistoricreborn.flight.water")
                    .withStyle(ChatFormatting.AQUA), true);
            return;
        }
        // the stamina read-out (action bar) while flying or recovering
        if (--this.readoutIn <= 0 && rider instanceof ServerPlayer sp && (this.flier.isFlying() || this.flier.getFlightStamina() < 0.999F)
                && !(this.warnedTired && this.flier.isFlying() && this.airTicks % 40 < 20)) {
            this.readoutIn = 10;
            sp.displayClientMessage(Component.translatable("message.prehistoricreborn.flight.stamina", staminaBar(this.flier.getFlightStamina())), true);
        }
    }

    /** Something solid right under its feet. */
    public boolean touchingGround() {
        return !this.mount.level().noCollision(this.mount, this.mount.getBoundingBox().move(0.0D, -0.25D, 0.0D));
    }

    /** Ten pips, green to red. */
    public static Component staminaBar(float stamina) {
        int full = Mth.clamp(Math.round(stamina * 10.0F), 0, 10);
        ChatFormatting colour = stamina > 0.5F ? ChatFormatting.GREEN : stamina > 0.2F ? ChatFormatting.YELLOW : ChatFormatting.RED;
        return Component.literal("■".repeat(full)).withStyle(colour)
                .append(Component.literal("□".repeat(10 - full)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
