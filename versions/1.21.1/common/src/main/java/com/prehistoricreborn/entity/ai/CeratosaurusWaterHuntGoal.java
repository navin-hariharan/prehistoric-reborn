package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Ceratosaurus;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * The Ceratosaurus' water hunting: hungry by a river or a lake, it either goes fishing (swims to a fish or a squid and
 * snaps it up) or slips into the water and lies low, waiting for something to come to the bank (the lunge). The work
 * is done by {@link Ceratosaurus#tickFishing} and {@link Ceratosaurus#tickLurk}; this goal only holds the legs and
 * eyes meanwhile. Anything to fight ends it at once.
 */
public class CeratosaurusWaterHuntGoal extends Goal {
    private final Ceratosaurus cerato;
    private int check;

    public CeratosaurusWaterHuntGoal(Ceratosaurus cerato) {
        this.cerato = cerato;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.check > 0) return false;
        this.check = 20;
        return this.cerato.isAlive() && (this.cerato.wantsToFish() || this.cerato.wantsToLurk());
    }

    @Override
    public boolean canContinueToUse() {
        return this.cerato.isAlive() && (this.cerato.isFishing() || this.cerato.isLurking()) && this.cerato.getTarget() == null
                && !this.cerato.isRetreating();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.cerato.isFishing()) this.cerato.tickFishing();
        else if (this.cerato.isLurking()) this.cerato.tickLurk();
    }

    @Override
    public void stop() {
        this.cerato.abandonFishing();
        if (this.cerato.getTarget() == null) this.cerato.endLurk(true);
        this.cerato.getNavigation().stop();
    }
}
