package com.prehistoricreborn.entity;

import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * The spinosaurids' fishing (Baryonyx, Suchomimus - real life: fish scales in the Baryonyx' stomach, the long
 * crocodile snouts): hungry - or now and then just peckish - with a fish in a river or lake nearby, it wades in,
 * holds still over the water, strikes (a gaff with the thumb claw or a snap of the jaws), holds the fish up in its
 * jaws, shakes it and swallows it. A pufferfish makes it sick.
 *
 * <p><b>How a species plugs in:</b> own one ({@code new RiverFishing(this, style)}, the {@link Style} giving its
 * reach, strike, mouth position, sound and config switch); add {@code new RiverFishingGoal(this, fishing)} to its goals;
 * call {@link #tick()} from {@code customServerAiStep}; call {@link #abandon()} when it picks a fight and
 * {@link #drop()} when it is startled (hurt hard); return true from {@code holdsInJaws()} (the model's jaw-hold pose).
 * Everything else (finding the fish, wading, the strike, the hold, the swallow) is done here.
 */
public final class RiverFishing {

    /** A species' way of fishing. Override what differs; the defaults are the Baryonyx'. */
    public abstract static class Style {
        /** Its config switch (IndominusConfig.baryFishing(), ...). */
        public abstract boolean enabled();

        /** The renderer scale of an adult (Baryonyx.BARYONYX_MODEL_SCALE, ...): the distances below are at that size. */
        public abstract float adultModelScale();

        /** The voice it gives as it catches the fish. */
        public abstract SoundEvent catchSound();

        /** How far (blocks, horizontally) it looks for fish. */
        public double range() {
            return 20.0D;
        }

        /** Where it strikes, ahead of the hitbox centre (blocks, adult): the thumb claws. */
        public double strikeAhead() {
            return 2.6D;
        }

        /** How far from that point a fish can be caught (blocks, adult). */
        public double reach() {
            return 2.4D;
        }

        /** The strike: the claw swipe (a gaff) by default. Its keyframe's hit tick is when it connects. */
        public IndominusAction strike() {
            return IndominusAction.CLAW_SWIPE;
        }

        /** Ticks it stands motionless over the fish before it strikes (0: strikes at once). */
        public int stillTicks() {
            return 0;
        }

        /** Where the fish is held: this far ahead of the hitbox centre and this high (blocks, at sizeScale 1). */
        public double mouthAhead() {
            return 5.6D;
        }

        public double mouthUp() {
            return 4.6D;
        }

        /** How it describes the catch in the log ("HOOKS ... with its thumb claw"). */
        public String catchVerb() {
            return "HOOKS {} out of the water with its thumb claw";
        }

        /** Ticks it holds the fish up before it swallows it. */
        public int holdTicks() {
            return 40;
        }

        /** Called when it swallows a fish (not a pufferfish): a species' extra (it already counts as a meal). */
        public void onSwallowed(AbstractFish fish) {
        }
    }

    private final IndominusRex rex;
    private final Style style;
    @Nullable
    private AbstractFish quarry;
    /** Ticks until the strike connects (counting down from the strike's hit tick), 0 = not striking. */
    private int strikeIn;
    private int misses;
    private int still;
    @Nullable
    private AbstractFish held;
    private int holdTicks;
    private int ticks;
    private int cooldown = 200;

    public RiverFishing(IndominusRex rex, Style style) {
        this.rex = rex;
        this.style = style;
    }

    /** Fishing goal: is it hungry (or idly peckish) near water with a fish in it? Picks the nearest fish it can get to. */
    public boolean wantsToFish() {
        IndominusRex r = this.rex;
        if (!this.style.enabled() || this.cooldown > 0 || r.isBaby() || r.getTarget() != null || r.isRetreating()
                || r.isActionLocked() || this.held != null || r.isSleeping() || r.getBehaviourState() != IndominusState.IDLE
                || r.shouldInvestigate() || r.isFleeing()) {
            return false;
        }
        if (!r.wantsFood() && !r.needsHealing() && r.getRandom().nextInt(8) != 0) {
            this.cooldown = 200;                                         // fed: it only fishes now and then
            return false;
        }
        this.cooldown = 60;
        AbstractFish fish = this.findFish();
        if (fish == null) return false;
        this.quarry = fish;
        this.ticks = 0;
        this.misses = 0;
        this.still = 0;
        ModLog.info("{} goes FISHING for {}", ModLog.who(r), ModLog.who(fish));
        return true;
    }

    @Nullable
    private AbstractFish findFish() {
        IndominusRex r = this.rex;
        double range = this.style.range();
        AABB area = r.getBoundingBox().inflate(range, 6.0D, range);
        List<AbstractFish> fish = r.level().getEntitiesOfClass(AbstractFish.class, area,
                f -> f.isAlive() && f.isInWater() && f.getY() > r.getY() - 6.0D);
        fish.sort(Comparator.comparingDouble(f -> r.distanceToSqr(f)));
        for (int i = 0; i < Math.min(4, fish.size()); i++) {
            AbstractFish f = fish.get(i);
            Path path = r.getNavigation().createPath(f.blockPosition(), 3);
            if (path != null && path.canReach() || r.distanceToSqr(f) < 6.0D * 6.0D) return f;
        }
        return null;
    }

    /** Going after a fish, or holding one. */
    public boolean isFishing() {
        return this.quarry != null || this.held != null;
    }

    /** Has a fish in its jaws. */
    public boolean isHolding() {
        return this.held != null;
    }

    /** Fishing goal, each tick: wade to the fish, hold still, strike, hold it up in the jaws, swallow it. */
    public void tickFishing() {
        IndominusRex r = this.rex;
        this.ticks++;
        if (this.held != null) {
            r.getNavigation().stop();
            return;                                                      // (tick() does the rest)
        }
        AbstractFish fish = this.quarry;
        if (fish == null || !fish.isAlive() || fish.isRemoved() || this.ticks > 600 || this.misses >= 4) {
            this.abandon();
            return;
        }
        float s = r.sizeScale() / this.style.adultModelScale();
        double reach = this.style.reach() * s + 0.8D;
        Vec3 at = r.position().add(Vec3.directionFromRotation(0.0F, r.yBodyRot).scale(this.style.strikeAhead() * s));
        double dx = fish.getX() - at.x;
        double dz = fish.getZ() - at.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = fish.getY() - r.getY();
        r.getLookControl().setLookAt(fish, 30.0F, 30.0F);
        if (this.strikeIn > 0) {
            r.getNavigation().stop();
            if (--this.strikeIn == 0) {
                if (h < reach + 1.0D && dy > -3.0D * s && dy < 2.5D * s) {
                    this.catchFish(fish);
                } else {
                    this.misses++;
                    this.still = 0;
                    ModLog.debug("{} strikes at {} and misses", ModLog.who(r), ModLog.who(fish));
                }
            }
            return;
        }
        if (h < reach && dy > -3.0D * s && dy < 2.0D * s && !r.isActionLocked()) {
            // in reach: still for a moment (a heron's patience), then the strike into the water
            r.getNavigation().stop();
            r.turnBodyToward(fish.getX(), fish.getZ(), 30.0F);
            if (r.isFacing(fish.getX(), fish.getZ(), 30.0F) && ++this.still > this.style.stillTicks()) {
                IndominusAction strike = this.style.strike();
                r.playAction(strike);
                this.strikeIn = Math.max(1, strike.hitTick);
            }
            return;
        }
        this.still = 0;
        if (this.ticks % 10 == 1 || r.getNavigation().isDone()) {
            r.getNavigation().moveTo(fish, r.distanceTo(fish) > 10.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK);
        }
    }

    /** Caught: the fish is flicked out of the water and held in the jaws. */
    private void catchFish(AbstractFish fish) {
        IndominusRex r = this.rex;
        ModLog.info("{} " + this.style.catchVerb(), ModLog.who(r), ModLog.who(fish));
        this.held = fish;
        this.quarry = null;
        this.holdTicks = this.style.holdTicks();
        r.setHoldingPrey(true);
        fish.setNoGravity(true);
        if (r.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, fish.getX(), fish.getY() + 0.3D, fish.getZ(), 16, 0.4D, 0.2D, 0.4D, 0.1D);
        }
        SoundEvent splash = VanillaSounds.get("entity.generic.splash");
        if (splash != null) r.playSound(splash, 1.0F, 1.0F + (r.getRandom().nextFloat() - 0.5F) * 0.3F);
        r.playSound(this.style.catchSound(), 1.4F, r.getVoicePitch());
    }

    /** Where the fish is held: crosswise in the front of the jaws (matches the model's jaw-hold pose). */
    private Vec3 mouthPoint() {
        IndominusRex r = this.rex;
        float s = r.sizeScale();
        float yaw = r.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double side = Mth.sin(r.tickCount * 0.9F + 0.7F) * 0.25D * s;               // shaken side to side
        double ahead = this.style.mouthAhead(), up = this.style.mouthUp();
        return r.position().add(fx * ahead * s - fz * side, up * s, fz * ahead * s + fx * side);
    }

    /** Every server tick (customServerAiStep): the cooldown, and the fish held in its jaws. */
    public void tick() {
        if (this.cooldown > 0) this.cooldown--;
        AbstractFish fish = this.held;
        if (fish == null) return;
        IndominusRex r = this.rex;
        if (!fish.isAlive() || fish.isRemoved() || r.isDeadOrDying() || fish.level() != r.level()) {
            this.held = null;
            r.setHoldingPrey(false);
            if (fish.isAlive()) fish.setNoGravity(false);
            return;
        }
        Vec3 mouth = this.mouthPoint().subtract(0.0D, fish.getBbHeight() * 0.5D, 0.0D);
        fish.setDeltaMovement(Vec3.ZERO);
        fish.moveTo(mouth.x, mouth.y, mouth.z, r.yBodyRot + 90.0F, 0.0F);
        if (--this.holdTicks <= 0) this.swallow(fish);
    }

    private void swallow(AbstractFish fish) {
        IndominusRex r = this.rex;
        this.held = null;
        r.setHoldingPrey(false);
        fish.setNoGravity(false);
        boolean puffer = fish instanceof Pufferfish;
        fish.discard();
        r.playAction(IndominusAction.SWALLOW);
        SoundEvent eat = VanillaSounds.get(VanillaSounds.EAT);
        if (eat != null) r.playSound(eat, 1.2F, 0.6F);
        this.cooldown = puffer ? 2400 : 300 + r.getRandom().nextInt(300);
        if (puffer) {                                                    // a mouthful of spines and poison
            r.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
            r.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            ModLog.info("{} swallowed a PUFFERFISH - it is sick", ModLog.who(r));
            return;
        }
        r.onAte();
        this.style.onSwallowed(fish);
        ModLog.info("{} swallows its fish", ModLog.who(r));
    }

    /** Startled: the fish slips out of its jaws (alive). */
    public void drop() {
        AbstractFish fish = this.held;
        if (fish == null) return;
        this.held = null;
        this.rex.setHoldingPrey(false);
        if (fish.isAlive()) {
            fish.setNoGravity(false);
            ModLog.debug("{} drops its fish", ModLog.who(this.rex));
        }
    }

    /** Stops fishing (a fight, a call, the fish got away). A fish in its jaws is swallowed on the spot. */
    public void abandon() {
        if (this.held != null) this.swallow(this.held);
        if (this.quarry != null) ModLog.debug("{} stops fishing", ModLog.who(this.rex));
        this.quarry = null;
        this.strikeIn = 0;
        this.still = 0;
        if (this.cooldown < 100) this.cooldown = 100;
    }

    /** Puts fishing off for a while (it was driven from the water). */
    public void pause(int ticks) {
        this.abandon();
        this.cooldown = Math.max(this.cooldown, ticks);
    }
}
