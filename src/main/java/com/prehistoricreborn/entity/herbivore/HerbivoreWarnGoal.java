package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Territory (for {@link HerbivoreDinosaur#territorial()} species): a player who comes within
 * {@link HerbivoreDinosaur#warnRadius()} is WARNED - it turns to face them in its threat display, bellows and snorts,
 * tosses its head and paws the ground. Back off and it calms down; keep coming (inside
 * {@link HerbivoreDinosaur#chargeRadius()}) or hang about for long, and it CHARGES (it takes them on as an enemy: see
 * HerbivoreDefendGoal). It is touchier with calves about (a wider circle), less so when you sneak; it never warns the
 * player it imprinted on, and creative / spectator players are ignored.
 */
public class HerbivoreWarnGoal extends Goal {
    private final HerbivoreDinosaur rex;
    @Nullable
    private Player intruder;
    private int ticks;
    private int cooldown;

    public HerbivoreWarnGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private double radius(Player p) {
        double r = this.rex.warnRadius();
        if (!this.rex.calvesNear(16.0D).isEmpty()) r *= 1.5D;
        if (p.isShiftKeyDown()) r *= 0.6D;
        return r;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!this.rex.territorial() || this.rex.isBaby() || this.rex.isLethargic() || this.rex.getTarget() != null
                || this.rex.isFleeing() || this.rex.isInLove() || (this.rex.tickCount + this.rex.getId()) % 5 != 0) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.ALERT && s != IndominusState.FEED) return false;
        Player best = null;
        double bestD = Double.MAX_VALUE;
        for (Player p : this.rex.level().players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive() || this.rex.isFriend(p)) continue;
            double r = this.radius(p);
            double d = this.rex.distanceToSqr(p);
            if (d < r * r && d < bestD && this.rex.hasLineOfSight(p)) {
                bestD = d;
                best = p;
            }
        }
        this.intruder = best;
        return best != null;
    }

    @Override
    public boolean canContinueToUse() {
        Player p = this.intruder;
        if (p == null || !p.isAlive() || p.isCreative() || p.isSpectator() || this.rex.getTarget() != null || this.rex.isFleeing()) return false;
        double r = this.radius(p) + 4.0D;
        return this.rex.distanceToSqr(p) < r * r && this.rex.getBehaviourState() == IndominusState.THREAT;
    }

    @Override
    public void start() {
        this.ticks = 0;
        Player p = this.intruder;
        if (p == null) return;
        ModLog.info("{} WARNS {} off", ModLog.who(this.rex), p.getName().getString());
        this.rex.getNavigation().stop();
        this.rex.setBehaviourState(IndominusState.THREAT);
        this.rex.playAction(IndominusAction.FRILL_DISPLAY);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Player p = this.intruder;
        if (p == null) return;
        this.ticks++;
        this.rex.claimState();
        this.rex.getNavigation().stop();
        this.rex.turnBodyToward(p.getX(), p.getZ(), 10.0F);
        this.rex.getLookControl().setLookAt(p, 30.0F, 30.0F);
        if (!this.rex.isActionLocked()) {
            if (this.ticks % 50 == 25) this.rex.playAction(IndominusAction.STOMP);          // pawing the ground
            else if (this.ticks % 50 == 0) this.rex.playAction(this.ticks % 100 == 0 ? IndominusAction.ROAR : IndominusAction.SNARL);
        }
        double d = Math.sqrt(this.rex.distanceToSqr(p));
        double charge = this.rex.chargeRadius() * (p.isShiftKeyDown() ? 0.7D : 1.0D);
        if (d < charge || this.ticks > 160) {
            ModLog.info("{} CHARGES the intruder {} (ignored the warning)", ModLog.who(this.rex), p.getName().getString());
            this.rex.setBehaviourState(IndominusState.IDLE);
            this.rex.engage(p, 600);
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.THREAT) {
            this.rex.setBehaviourState(IndominusState.IDLE);
            if (this.rex.getTarget() == null) this.rex.playAction(IndominusAction.CALM_SETTLE);
        }
        this.intruder = null;
        this.cooldown = 60;
    }
}
