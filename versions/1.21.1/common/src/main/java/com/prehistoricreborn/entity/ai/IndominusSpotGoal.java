package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The ONLY way the Indominus picks a target: it has to SEE it with its eyes.
 * <p>
 * Every other tick it looks for huntable creatures inside its view cone (centred on where its head is pointing),
 * with a clear line of sight from its eyes (leaves and blocks hide you), within a sight range that shrinks in the
 * dark, for sneaking players and for invisible ones. Being seen fills a per-creature detection meter - faster when
 * close, moving or sprinting, slower when sneaking or standing still - and it drains again once out of view.
 * <ul>
 *   <li>meter &gt; 0.3: "huh?" - it turns its head, goes alert and walks over to check (you can still slip away)</li>
 *   <li>meter full: spotted - the hunt starts</li>
 *   <li>within ~5 blocks of its eyes and in view: spotted instantly</li>
 * </ul>
 * Standing behind it, being close, or being heard never makes it a target: sounds only make it investigate.
 * (Only TOUCH bypasses the eyes: walking under it / into it, or hitting it from point blank - see IndominusRex#feel.)
 */
public class IndominusSpotGoal extends Goal {
    private static final float SUSPICIOUS = 0.3F;

    private final IndominusRex rex;
    private final Map<LivingEntity, Float> meter = new WeakHashMap<>();
    private int scan;
    /** What it is peering at (between looks round it keeps its eyes on it). */
    @org.jetbrains.annotations.Nullable
    private LivingEntity watching;
    private int suspicionCooldown;

    public IndominusSpotGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        IndominusState s = this.rex.getBehaviourState();
        return this.rex.getTarget() == null && !this.rex.isBaby() && s != IndominusState.SLEEP && s != IndominusState.SUBMIT
                && !this.rex.isFeigning();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void stop() {
        this.meter.clear();
        this.watching = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.suspicionCooldown > 0) this.suspicionCooldown--;
        // a look round every 4 ticks (staggered between animals); the meter moves twice as far per look, as it did every 2
        if ((++this.scan + this.rex.getId()) % 4 != 0) {
            if (this.watching != null && this.watching.isAlive()) this.rex.getLookControl().setLookAt(this.watching, 20.0F, 20.0F);
            return;
        }
        this.watching = null;

        // drain everything a little; what is still in view is topped up below
        Iterator<Map.Entry<LivingEntity, Float>> it = this.meter.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Float> e = it.next();
            float v = e.getValue() - 0.06F;
            if (v <= 0.0F || !e.getKey().isAlive()) {
                it.remove();
            } else {
                e.setValue(v);
            }
        }

        LivingEntity suspect = null;
        float suspicion = 0.0F;
        // (only the part of the vision box its view cone covers - about half: the same creatures, half the search)
        for (LivingEntity candidate : this.rex.level().getEntitiesOfClass(LivingEntity.class,
                this.rex.viewConeBounds(this.rex.getBoundingBox().inflate(IndominusRex.VISION_RANGE, 20.0D, IndominusRex.VISION_RANGE)),
                // (the view cone first: visionGain is 0 outside it anyway, and it is far cheaper than isHuntable's food-chain
                // rules - most of what is round an animal is behind or beside it)
                e -> e != this.rex && e.isAlive() && e != this.rex.getAmbushQuarry()
                        && this.rex.inViewCone(e, IndominusRex.VIEW_HALF_ANGLE) && this.rex.isHuntable(e))) {
            float gain = this.rex.visionGain(candidate);
            if (gain <= 0.0F) continue;
            // first sight of an unbonded stranger of its own kind: sometimes courtship instead of a fight
            if (candidate instanceof IndominusRex other && this.rex.tryCourt(other)) continue;
            if (candidate instanceof IndominusRex) gain *= 3.0F;     // a rival in its territory is noticed fast
            // whatever just shot / hit it: the moment it is in view it is picked out (before any prey around)
            if (candidate == this.rex.getLastHurtByMob() && this.rex.tickCount - this.rex.getLastHurtByMobTimestamp() < 400
                    || candidate == this.rex.getGrudge()) {
                gain *= 4.0F;                                       // ... and so is the enemy that drove it off
            }
            float value = Math.min(1.0F, this.meter.getOrDefault(candidate, 0.0F) + 0.06F + 2.0F * gain);
            this.meter.put(candidate, value);
            if (ModLog.tracing()) ModLog.debugThrottled(this.rex, "meter-" + candidate.getId(), 20, "{} sees {} - detection {}", ModLog.who(this.rex),
                    ModLog.who(candidate), ModLog.num(value, 2));
            if (value >= 1.0F) {
                ModLog.info("{} SPOTTED {}", ModLog.who(this.rex), ModLog.who(candidate));
                this.meter.clear();
                this.rex.setTarget(candidate);                    // spotted -> IndominusHuntGoal takes over
                return;
            }
            if (value > suspicion) {
                suspicion = value;
                suspect = candidate;
            }
        }
        if (suspect != null) {
            this.watching = suspect;
            this.rex.getLookControl().setLookAt(suspect, 20.0F, 20.0F);
            if (suspicion > SUSPICIOUS && this.suspicionCooldown <= 0) {
                this.rex.onGlimpse(suspect.position());           // "something moved over there" -> go and look
                this.suspicionCooldown = 30;
            }
        }
    }
}
