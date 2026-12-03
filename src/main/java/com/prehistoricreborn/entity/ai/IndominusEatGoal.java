package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Feeding: after a successful hunt it goes back to the KILL and feeds on the carcass (works for any prey, including
 * this mod's dinosaurs that may drop no meat), otherwise it eats meat lying on the ground. Walks over, lowers its
 * head, tears and chews, then swallows (throat bulge). Feeding resets hunger and heals it - a hurt Indominus hunts
 * precisely for this. Well-fed adults may come into breeding mood.
 */
public class IndominusEatGoal extends Goal {
    private final IndominusRex rex;
    @Nullable
    private ItemEntity food;
    @Nullable
    private Vec3 carcass;
    private int ticks;
    private int eatTicks;
    private int scanCooldown;

    public IndominusEatGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = 20;
        boolean needs = this.rex.wantsFood() || this.rex.needsHealing();
        if (!needs || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null
                || this.rex.isActionLocked()) {
            return false;
        }
        this.food = null;
        this.carcass = this.rex.getKillSpot();
        if (this.carcass != null) return true;
        List<ItemEntity> items = this.rex.level().getEntitiesOfClass(ItemEntity.class, this.rex.getBoundingBox().inflate(20.0D, 4.0D, 20.0D),
                e -> e.isAlive() && this.rex.isFood(e.getItem()));
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : items) {
            double d = this.rex.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        this.food = best;
        return best != null;
    }

    @Nullable
    private Vec3 spot() {
        if (this.carcass != null) return this.carcass;
        return this.food != null ? this.food.position() : null;
    }

    @Override
    public void start() {
        ModLog.debug("{} goes to feed", ModLog.who(this.rex));
        this.ticks = 0;
        this.eatTicks = 0;
        Vec3 s = this.spot();
        if (s != null) this.rex.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.rex.getTarget() != null) return false;
        if (this.carcass == null && (this.food == null || !this.food.isAlive())) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (this.eatTicks > 0) return s == IndominusState.FEED && this.eatTicks < 90;
        return s == IndominusState.IDLE && this.ticks < 400;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        Vec3 s = this.spot();
        if (s == null) return;
        this.rex.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
        double reach = 5.5D * this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        if (this.eatTicks == 0) {
            if (this.rex.distanceToSqr(s) < reach * reach) {
                this.rex.getNavigation().stop();
                if (!this.rex.isFacing(s.x, s.z, 25.0F)) {
                    this.rex.turnBodyToward(s.x, s.z, 5.0F);
                } else {
                    this.rex.setBehaviourState(IndominusState.FEED);
                    this.eatTicks = 1;
                }
            } else if (this.ticks % 15 == 0) {
                this.rex.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
            }
        } else {
            this.eatTicks++;
            this.rex.getNavigation().stop();
            if (this.eatTicks == 18 || this.eatTicks == 52) this.rex.playAction(IndominusAction.TEAR);
            if (this.eatTicks % 16 == 4 && this.eatTicks < 70) this.rex.playAction(IndominusAction.CHEW);
            if (this.eatTicks == 74) {
                this.rex.playAction(IndominusAction.SWALLOW);
                if (this.carcass != null) {
                    this.rex.onAteCarcass();
                } else if (this.food != null) {
                    ItemStack rest = this.food.getItem().copy();
                    rest.shrink(1);
                    if (rest.isEmpty()) {
                        this.food.discard();
                    } else {
                        this.food.setItem(rest);                // setItem so clients see the new stack size
                    }
                    this.rex.onAte();
                }
            }
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.FEED) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.food = null;
        this.carcass = null;
    }
}
