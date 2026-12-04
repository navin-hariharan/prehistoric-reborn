package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Tropeognathus;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The lek (Walking with Dinosaurs, "Giant of the Skies": the gathering of the males at Cantabria). A male in breeding
 * colour at his colony (the keels flushed red: {@link Tropeognathus#isInColour}):
 * <ul>
 *   <li><b>The display</b>: he draws himself up on his folded wings, tosses his head with the jaws clapping, mantles
 *       his wings and calls (TropeognathusPoser). A grown female near by turns to watch; if she is ready to breed and he
 *       shows well, she comes to him (both fall in love: the egg follows the usual way).</li>
 *   <li><b>The crest duel</b>: two males in colour square up face to face and take turns swinging their heads, slapping
 *       their keel crests together with a crack of bone (all show: no wound, a shove back) until one gives way and
 *       walks or flies off. The winner takes the centre of the lek - and a female that watched may come to him.</li>
 * </ul>
 * One goal instance leads the meeting (the male that started it); the rival's goal follows it.
 */
public class TropeognathusLekGoal extends Goal {
    private static final int DISPLAY_TICKS = 140;
    private static final int DUEL_TICKS = 220;

    private final Tropeognathus t;
    @Nullable
    private Tropeognathus rival;
    private boolean leading;
    private boolean duel;
    private int ticks;
    private int slaps;
    private int cooldown = 200;

    public TropeognathusLekGoal(Tropeognathus t) {
        this.t = t;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Called by the male that starts a duel on his rival. */
    void join(Tropeognathus leader) {
        this.rival = leader;
        this.leading = false;
        this.duel = true;
    }

    @Override
    public boolean canUse() {
        Tropeognathus b = this.t;
        if (this.rival != null && !this.leading) {                       // (challenged by a male that started a duel)
            if (this.rival.isAlive() && b.canDisplay() && this.rivalStillDuels()) return true;
            this.rival = null;
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (b.isFemale() || !b.isInColour() || !b.canDisplay() || b.getBehaviourState() == IndominusState.SLEEP
                || b.getRandom().nextInt(80) != 0) {
            return false;
        }
        // a rival in colour near by: the duel
        if (IndominusConfig.tropeoCrestDuels()) {
            List<Tropeognathus> males = b.level().getEntitiesOfClass(Tropeognathus.class, b.getBoundingBox().inflate(18.0D, 6.0D, 18.0D),
                    o -> o != b && o.isAlive() && !o.isBaby() && !o.isFemale() && o.isInColour() && o.canDisplay());
            for (Tropeognathus o : males) {
                TropeognathusLekGoal other = o.getLekGoal();
                if (other == null || other.rival != null) continue;
                this.rival = o;
                this.leading = true;
                this.duel = true;
                other.join(b);
                ModLog.info("{} challenges {} to a crest duel", ModLog.who(b), ModLog.who(o));
                return true;
            }
        }
        this.rival = null;
        this.duel = false;
        this.leading = true;
        return true;                                                    // (no rival: he displays to whoever watches)
    }

    @Override
    public boolean canContinueToUse() {
        Tropeognathus b = this.t;
        if (b.getTarget() != null || b.isFlying() || b.isInWater()) return false;
        if (!this.duel) return this.ticks < DISPLAY_TICKS;
        Tropeognathus r = this.rival;
        return r != null && r.isAlive() && !r.isFlying() && this.ticks < DUEL_TICKS && b.distanceToSqr(r) < 24.0D * 24.0D
                && (this.leading || this.rivalStillDuels());
    }

    /** (A challenged male: the challenger's own lek goal must still be duelling him - not a stale challenge.) */
    private boolean rivalStillDuels() {
        TropeognathusLekGoal other = this.rival == null ? null : this.rival.getLekGoal();
        return other != null && other.rival == this.t && other.leading;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.slaps = 0;
        if (!this.duel) {
            this.t.startDisplay(DISPLAY_TICKS + 4);
            this.t.playAction(IndominusAction.ROAR);
        }
    }

    @Override
    public void tick() {
        Tropeognathus b = this.t;
        this.ticks++;
        if (!this.duel) {
            this.showOff();
            return;
        }
        Tropeognathus r = this.rival;
        if (r == null) return;
        b.getLookControl().setLookAt(r, 30.0F, 30.0F);
        double d = b.distanceTo(r);
        double close = 2.6D * b.sizeScale() / com.prehistoricreborn.entity.IndominusRex.MODEL_SCALE;
        if (d > close + 1.0D && this.ticks < 100) {
            b.getNavigation().moveTo(r, 0.6D);                          // (they walk up to each other)
            return;
        }
        b.getNavigation().stop();
        if (!b.isDisplaying()) {
            b.startDisplay(DUEL_TICKS - this.ticks + 10);
            b.setDueling(true);
            if (this.leading) b.playSound(ModSounds.TROPEO_DISPLAY.get(), 2.2F, b.getVoicePitch());
        }
        // they take turns: each swing of the head brings the keels together with a crack
        int beat = 26;
        if (this.ticks % beat == (this.leading ? 4 : 17) && d < close + 2.5D) {
            b.slap();
            this.slaps++;
            b.playSound(ModSounds.TROPEO_CLACK.get(), 1.6F, 0.9F + b.getRandom().nextFloat() * 0.2F);
            b.playVanilla("block.wood.hit", 1.2F, 0.7F + b.getRandom().nextFloat() * 0.15F);
            Vec3 push = r.position().subtract(b.position()).multiply(1.0D, 0.0D, 1.0D);
            if (push.lengthSqr() > 1.0E-4D) {
                push = push.normalize().scale(0.25D);
                r.push(push.x, 0.05D, push.z);                          // (a shove - no wound)
            }
            if (b.level() instanceof ServerLevel sl) {
                Vec3 mid = b.position().add(r.position()).scale(0.5D).add(0.0D, b.getBbHeight() * 1.3D, 0.0D);
                sl.sendParticles(ParticleTypes.CRIT, mid.x, mid.y, mid.z, 6, 0.3D, 0.3D, 0.3D, 0.1D);
            }
        }
    }

    /** The display without a rival: head tossing, jaws clapping, a call now and then; a female near by watches. */
    private void showOff() {
        Tropeognathus b = this.t;
        b.getNavigation().stop();
        if (this.ticks % 22 == 11) b.playVanilla("entity.turtle.egg_crack", 0.7F, 1.6F + b.getRandom().nextFloat() * 0.2F);   // (the jaw clap)
        if (this.ticks == 70) b.playSound(ModSounds.TROPEO_DISPLAY.get(), 2.2F, b.getVoicePitch());
        for (Tropeognathus f : this.females()) f.getLookControl().setLookAt(b, 20.0F, 20.0F);
    }

    private List<Tropeognathus> females() {
        Tropeognathus b = this.t;
        return b.level().getEntitiesOfClass(Tropeognathus.class, b.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                o -> o != b && o.isAlive() && !o.isBaby() && o.isFemale() && !o.isFlying());
    }

    @Override
    public void stop() {
        Tropeognathus b = this.t;
        Tropeognathus r = this.rival;
        b.stopDisplay();
        this.cooldown = 600 + b.getRandom().nextInt(900);
        Tropeognathus winner = b;
        if (this.duel && this.leading && r != null && r.isAlive()) {
            // the end of the duel: the one in worse shape (or the lesser crest) gives way
            Tropeognathus loser = loses(b, r) ? b : r;
            winner = loser == b ? r : b;
            Vec3 away = DefaultRandomPos.getPosAway(loser, 16, 7, winner.position());
            if (away != null) loser.getNavigation().moveTo(away.x, away.y, away.z, 0.8D);
            loser.playSound(ModSounds.TROPEO_THREAT.get(), 1.4F, loser.getVoicePitch());
            winner.takeLekCentre();
            winner.playAction(IndominusAction.ROAR);
            ModLog.info("{} gives way to {} at the lek ({} slaps)", ModLog.who(loser), ModLog.who(winner), this.slaps);
        }
        // a female that watched him comes to the winner (or to the displaying male, now and then)
        if (this.leading && (this.duel || b.getRandom().nextInt(3) == 0) && winner.lekBreeding() && winner.getAge() == 0 && winner.canFallInLove()) {
            for (Tropeognathus f : this.females()) {
                if (f.getAge() == 0 && f.canFallInLove() && !f.isInLove() && f.distanceToSqr(winner) < 16.0D * 16.0D) {
                    winner.setInLove(null);
                    f.setInLove(null);
                    ModLog.info("{} comes to {} at the lek", ModLog.who(f), ModLog.who(winner));
                    break;
                }
            }
        }
        if (this.duel && !this.leading) this.cooldown = 600 + b.getRandom().nextInt(900);
        this.rival = null;
        this.leading = false;
        this.duel = false;
    }

    /** The one in worse shape gives way; between equals, it goes either way (the bigger crest more often wins). */
    private static boolean loses(Tropeognathus a, Tropeognathus b) {
        float ha = a.getHealth() / a.getMaxHealth(), hb = b.getHealth() / b.getMaxHealth();
        if (Math.abs(ha - hb) > 0.1F) return ha < hb;
        return a.getRandom().nextBoolean();
    }
}
