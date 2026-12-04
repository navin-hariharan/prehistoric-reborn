package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Ludodactylus;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The male's crest display at the colony (pterosaur crests were most likely for show, and bigger in males). A male
 * meeting a grown female shows her his crest; two males meeting show off at each other: they walk up, draw themselves
 * up tall with the head tipped back and the toothy jaws agape, and bob their heads in jerky clockwork ticks (the "toy";
 * LudodactylusPoser), calling. It never comes to blows: when the show is over the lesser one gives way and walks off.
 * One goal instance leads the meeting (the male that started it); the other animal's goal follows it.
 */
public class LudodactylusDisplayGoal extends Goal {
    private static final int DURATION = 120;

    private final Ludodactylus bird;
    @Nullable
    private Ludodactylus partner;
    private boolean leading;
    private boolean rival;
    private int ticks;

    public LudodactylusDisplayGoal(Ludodactylus bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Called by the male that starts a meeting on the other animal. */
    void join(Ludodactylus leader, boolean rivals) {
        this.partner = leader;
        this.leading = false;
        this.rival = rivals;
    }

    @Override
    public boolean canUse() {
        Ludodactylus b = this.bird;
        if (this.partner != null && !this.leading) {                  // (invited by a male that started a meeting)
            if (this.partner.isAlive() && b.canDisplay() && this.partnerStillLeads()) return true;
            this.partner = null;
            return false;
        }
        if (b.isFemale() || !b.canDisplay() || b.getRandom().nextInt(240) != 0 || b.getBehaviourState() == IndominusState.SLEEP) return false;
        List<Ludodactylus> near = b.level().getEntitiesOfClass(Ludodactylus.class, b.getBoundingBox().inflate(14.0D, 5.0D, 14.0D),
                o -> o != b && o.isAlive() && !o.isBaby() && o.canDisplay());
        for (Ludodactylus o : near) {
            boolean rivals = !o.isFemale();
            LudodactylusDisplayGoal other = o.getDisplayGoal();
            if (other == null || other.partner != null) continue;
            this.partner = o;
            this.leading = true;
            this.rival = rivals;
            other.join(b, rivals);
            ModLog.info("{} {} {}", ModLog.who(b), rivals ? "shows off his crest at the rival male" : "displays his crest to", ModLog.who(o));
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        Ludodactylus p = this.partner;
        return p != null && p.isAlive() && this.ticks < DURATION && this.bird.getTarget() == null && !this.bird.isFlying()
                && !this.bird.isCoughing() && this.bird.distanceToSqr(p) < 24.0D * 24.0D && (this.leading || this.partnerStillLeads());
    }

    /** (An invited animal: the male's own display goal must still be meeting it - not a stale invitation.) */
    private boolean partnerStillLeads() {
        LudodactylusDisplayGoal other = this.partner == null ? null : this.partner.getDisplayGoal();
        return other != null && other.partner == this.bird && other.leading;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public void tick() {
        Ludodactylus b = this.bird;
        Ludodactylus p = this.partner;
        if (p == null) return;
        this.ticks++;
        b.getLookControl().setLookAt(p, 20.0F, 20.0F);
        double d = b.distanceTo(p);
        if (d > 4.5D && this.ticks < 60) {
            b.getNavigation().moveTo(p, 0.6D);                         // (walks up to it on all fours)
            return;
        }
        b.getNavigation().stop();
        // the show: only the male shows off to a female; rivals both do
        boolean shows = this.rival || !b.isFemale();
        if (shows && !b.isDisplaying()) {
            b.startDisplay(DURATION - this.ticks + 10);
            if (this.leading || this.rival) b.playSound(ModSounds.LUDO_DISPLAY.get(), 1.8F, b.getVoicePitch());
        }
        if (shows && this.ticks % 40 == (this.leading ? 20 : 39)) b.playSound(ModSounds.LUDO_DISPLAY.get(), 1.4F, b.getVoicePitch());
    }

    @Override
    public void stop() {
        Ludodactylus b = this.bird;
        Ludodactylus p = this.partner;
        b.stopDisplay();
        b.setDisplayCooldown(1600 + b.getRandom().nextInt(2400));
        // the end of the show-off: the one in worse shape (between equals, at random) gives way and walks off
        if (p != null && this.rival && this.leading && p.isAlive()) {
            Ludodactylus loser = loses(b, p) ? b : p;
            Vec3 away = DefaultRandomPos.getPosAway(loser, 12, 6, (loser == b ? p : b).position());
            if (away != null) loser.getNavigation().moveTo(away.x, away.y, away.z, 0.7D);
            ModLog.info("{} gives way to {}", ModLog.who(loser), ModLog.who(loser == b ? p : b));
        }
        this.partner = null;
        this.leading = false;
    }

    private static boolean loses(Ludodactylus a, Ludodactylus b) {
        float ha = a.getHealth() / a.getMaxHealth(), hb = b.getHealth() / b.getMaxHealth();
        if (Math.abs(ha - hb) > 0.1F) return ha < hb;
        return a.getRandom().nextBoolean();
    }
}
