package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The male's crest display (pterosaur crests were for show - and big azhdarchid males most likely sparred for mates,
 * as storks and herons do). Two males meeting: they walk up to each other, draw themselves up tall with the beak to the
 * sky and the wings mantled (QuetzalcoatlusPoser), call, and spar with beak jabs; then one gives way and walks off.
 * Courting: a male near a grown female shows her his crest the same way. Never a fight to the death.
 * One goal instance leads the meeting (the male that started it); the other animal's goal follows it.
 */
public class QuetzalcoatlusDisplayGoal extends Goal {
    private static final int DURATION = 160;

    private final Quetzalcoatlus q;
    @Nullable
    private Quetzalcoatlus partner;
    private boolean leading;
    private boolean rival;
    private int ticks;

    public QuetzalcoatlusDisplayGoal(Quetzalcoatlus q) {
        this.q = q;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Called by the male that starts a meeting on the other animal. */
    void join(Quetzalcoatlus leader, boolean rivals) {
        this.partner = leader;
        this.leading = false;
        this.rival = rivals;
    }

    @Override
    public boolean canUse() {
        Quetzalcoatlus b = this.q;
        if (this.partner != null && !this.leading) {                  // (invited by a male that started a meeting)
            if (this.partner.isAlive() && b.canDisplay()) return true;
            this.partner = null;
            return false;
        }
        if (b.isFemale() || !b.canDisplay() || b.getRandom().nextInt(200) != 0 || b.getBehaviourState() == com.prehistoricreborn.entity.IndominusState.SLEEP) return false;
        List<Quetzalcoatlus> near = b.level().getEntitiesOfClass(Quetzalcoatlus.class, b.getBoundingBox().inflate(20.0D, 6.0D, 20.0D),
                o -> o != b && o.isAlive() && !o.isBaby() && o.canDisplay());
        for (Quetzalcoatlus o : near) {
            boolean rivals = !o.isFemale();
            if (!rivals && (b.getAge() != 0 || o.getAge() != 0)) continue;          // (only a grown female ready to breed)
            QuetzalcoatlusDisplayGoal other = goalOf(o);
            if (other == null || other.partner != null) continue;
            this.partner = o;
            this.leading = true;
            this.rival = rivals;
            other.join(b, rivals);
            ModLog.info("{} {} {}", ModLog.who(b), rivals ? "squares up to the rival male" : "displays his crest to", ModLog.who(o));
            return true;
        }
        return false;
    }

    @Nullable
    private static QuetzalcoatlusDisplayGoal goalOf(Quetzalcoatlus o) {
        return o.getDisplayGoal();
    }

    @Override
    public boolean canContinueToUse() {
        Quetzalcoatlus p = this.partner;
        return p != null && p.isAlive() && this.ticks < DURATION && this.q.getTarget() == null && !this.q.isFlying()
                && this.q.distanceToSqr(p) < 32.0D * 32.0D;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public void tick() {
        Quetzalcoatlus b = this.q;
        Quetzalcoatlus p = this.partner;
        if (p == null) return;
        this.ticks++;
        b.getLookControl().setLookAt(p, 20.0F, 20.0F);
        double d = b.distanceTo(p);
        if (d > 7.0D && this.ticks < 80) {
            b.getNavigation().moveTo(p, 0.7D);                         // (strides up to it)
            return;
        }
        b.getNavigation().stop();
        // the display: drawn up, beak raised, wings mantled - only the male shows off to a female
        boolean shows = this.rival || !b.isFemale();
        if (shows && !b.isDisplaying()) {
            b.startDisplay(DURATION - this.ticks + 10);
            if (this.leading || this.rival) b.playSound(ModSounds.QUETZ_THREAT.get(), 2.2F, b.getVoicePitch());
        }
        // rivals spar: beak jabs at each other now and then (all show, no blood)
        if (this.rival && this.ticks % 35 == (this.leading ? 10 : 27) && d < 9.0D) b.playAction(IndominusAction.HEADBUTT);
    }

    @Override
    public void stop() {
        Quetzalcoatlus b = this.q;
        Quetzalcoatlus p = this.partner;
        b.stopDisplay();
        b.setDisplayCooldown(1200 + b.getRandom().nextInt(2400));
        // the end of a sparring match: the weaker (or the lesser crest) gives way and walks off
        if (p != null && this.rival && this.leading && p.isAlive()) {
            Quetzalcoatlus loser = loses(b, p) ? b : p;
            Vec3 away = DefaultRandomPos.getPosAway(loser, 16, 7, (loser == b ? p : b).position());
            if (away != null) loser.getNavigation().moveTo(away.x, away.y, away.z, 0.8D);
            ModLog.info("{} gives way to {}", ModLog.who(loser), ModLog.who(loser == b ? p : b));
        }
        this.partner = null;
        this.leading = false;
    }

    /** The one in worse shape gives way; between equals the smaller animal (the lesser crest). */
    private static boolean loses(Quetzalcoatlus a, Quetzalcoatlus b) {
        float ha = a.getHealth() / a.getMaxHealth(), hb = b.getHealth() / b.getMaxHealth();
        if (Math.abs(ha - hb) > 0.1F) return ha < hb;
        return a.getUUID().getLeastSignificantBits() < b.getUUID().getLeastSignificantBits() == (a.getRandom().nextInt(4) != 0);
    }
}
