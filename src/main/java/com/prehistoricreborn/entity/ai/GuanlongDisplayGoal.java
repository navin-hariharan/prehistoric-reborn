package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Guanlong;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Guanlong's crest display (its tall, thin, hollow crest was almost certainly for show - far too fragile to fight
 * with). A male meeting another grown male of a different family: they walk up to within a few blocks, turn side-on and
 * show their crests in profile, bobbing their heads, the crests flushed, calling - two or three bouts. Then the lesser
 * crest (a smaller or weaker animal, or a cracked crest) gives way and walks off. Between near equals in good shape it
 * can come to blows now and then - bites only, until one gives in ({@link Guanlong#startRivalFight}). A male meeting
 * a grown, unpaired female of another family courts her the same way; if she likes his crest they bond.
 * One goal instance leads the meeting (the male that started it); the other animal's goal follows it.
 */
public class GuanlongDisplayGoal extends Goal {
    private static final int DURATION = 150;
    /** A bout of head-bobbing every this many ticks (the FRILL_DISPLAY action). */
    private static final int BOUT = 46;

    private final Guanlong g;
    @Nullable
    private Guanlong partner;
    private boolean leading;
    private boolean rival;
    private int ticks;

    public GuanlongDisplayGoal(Guanlong g) {
        this.g = g;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Called by the male that starts a meeting on the other animal. */
    void join(Guanlong leader, boolean rivals) {
        this.partner = leader;
        this.leading = false;
        this.rival = rivals;
    }

    @Override
    public boolean canUse() {
        Guanlong b = this.g;
        if (this.partner != null && !this.leading) {                   // (invited by a male that started a meeting)
            if (this.partner.isAlive() && b.canDisplay()) return true;
            this.partner = null;
            return false;
        }
        if (b.isFemale() || !b.canDisplay() || b.getRandom().nextInt(160) != 0 || b.getBehaviourState() == IndominusState.SLEEP) return false;
        List<Guanlong> near = b.level().getEntitiesOfClass(Guanlong.class, b.getBoundingBox().inflate(20.0D, 5.0D, 20.0D),
                o -> o != b && o.isAlive() && !o.isBaby() && !o.isClanmate(b) && o.canDisplay());
        for (Guanlong o : near) {
            boolean rivals = !o.isFemale();
            if (!rivals && (o.getAge() != 0 || hasMate(o))) continue;    // (courting: only a grown, unpaired female)
            GuanlongDisplayGoal other = o.getDisplayGoal();
            if (other == null || other.partner != null) continue;
            this.partner = o;
            this.leading = true;
            this.rival = rivals;
            other.join(b, rivals);
            ModLog.info("{} {} {}", ModLog.who(b), rivals ? "squares up to the rival male" : "shows his crest to", ModLog.who(o));
            return true;
        }
        return false;
    }

    /** A female with a grown male of her own family about is spoken for. */
    private static boolean hasMate(Guanlong female) {
        return !female.level().getEntitiesOfClass(Guanlong.class, female.getBoundingBox().inflate(32.0D),
                o -> o != female && o.isAlive() && !o.isBaby() && !o.isFemale() && o.isClanmate(female)).isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        Guanlong p = this.partner;
        return p != null && p.isAlive() && this.ticks < DURATION && this.g.getTarget() == null && !this.g.isInWater()
                && this.g.distanceToSqr(p) < 28.0D * 28.0D;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public void tick() {
        Guanlong b = this.g;
        Guanlong p = this.partner;
        if (p == null) return;
        this.ticks++;
        b.getLookControl().setLookAt(p, 20.0F, 20.0F);
        double d = b.distanceTo(p);
        if (d > 5.0D && this.ticks < 70) {
            b.getNavigation().moveTo(p, 0.7D);                          // (struts up to it)
            return;
        }
        b.getNavigation().stop();
        // only the male shows off to a female; rivals both do
        boolean shows = this.rival || !b.isFemale();
        if (!shows) return;
        int phase = this.ticks % BOUT;
        if (phase == (this.leading ? 1 : BOUT / 2)) {
            b.crestDisplay(p, BOUT + 6);
            b.playSound(ModSounds.GUAN_DISPLAY.get(), 1.4F, b.getVoicePitch());
        }
    }

    @Override
    public void stop() {
        Guanlong b = this.g;
        Guanlong p = this.partner;
        b.stopDisplay();
        b.setDisplayCooldown(1200 + b.getRandom().nextInt(1800));
        if (p != null && this.leading && p.isAlive() && b.isAlive() && this.ticks >= DURATION - 1) {
            float sb = b.crestScore() * (0.85F + 0.3F * b.getRandom().nextFloat());
            float sp = p.crestScore() * (0.85F + 0.3F * p.getRandom().nextFloat());
            if (this.rival) {
                boolean close = Math.abs(sb - sp) < 0.08F * Math.max(sb, sp);
                if (close && b.getHealth() > b.getMaxHealth() * 0.7F && p.getHealth() > p.getMaxHealth() * 0.7F
                        && b.getRandom().nextInt(3) == 0) {
                    b.startRivalFight(p);                               // too close to call: bites settle it
                } else {
                    Guanlong loser = sb < sp ? b : p;
                    Guanlong winner = loser == b ? p : b;
                    loser.yieldTo(winner);
                    Vec3 away = DefaultRandomPos.getPosAway(loser, 16, 7, winner.position());
                    if (away != null) loser.getNavigation().moveTo(away.x, away.y, away.z, 0.9D);
                }
            } else if (!b.isFemale()) {
                // the female judges his crest (a cracked or a poor one rarely wins her)
                if (sb > 0.55F && b.getRandom().nextFloat() < Math.min(0.9F, sb)) {
                    p.acceptSuitor(b);
                } else {
                    ModLog.info("{} is not impressed by {}'s crest", ModLog.who(p), ModLog.who(b));
                    Vec3 away = DefaultRandomPos.getPosAway(p, 12, 5, b.position());
                    if (away != null) p.getNavigation().moveTo(away.x, away.y, away.z, 0.8D);
                }
            }
        }
        if (p != null && this.leading) {
            GuanlongDisplayGoal other = p.getDisplayGoal();
            if (other != null && other.partner == b) other.partner = null;
        }
        this.partner = null;
        this.leading = false;
    }
}
