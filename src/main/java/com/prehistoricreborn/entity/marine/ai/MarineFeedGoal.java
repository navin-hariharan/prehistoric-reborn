package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Feeding time (the lagoon show): fish and meat thrown into the water, or over it, are snapped up. It swims to what
 * floats or sinks; what is still above the surface (thrown high, falling) it leaps for if it can breach. Hungry, it
 * comes from 32 blocks away; fed, a meal held out over the water still tempts it into a leap.
 */
public class MarineFeedGoal extends Goal {
    private final MarineAnimal animal;
    @Nullable
    private ItemEntity food;
    private int ticks;
    private int cooldown;

    public MarineFeedGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        MarineAnimal a = this.animal;
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if ((a.tickCount + a.getId()) % 10 != 0 || !a.isInWater() || a.getTarget() != null || a.getHeldPrey() != null
                || a.getBehaviourState() != IndominusState.IDLE && a.getBehaviourState() != IndominusState.ALERT) {
            return false;
        }
        double range = a.wantsFood() ? 32.0D : 16.0D;
        ItemEntity best = null;
        double bestD = range * range;
        for (ItemEntity item : a.level().getEntitiesOfClass(ItemEntity.class, a.getBoundingBox().inflate(range, 12.0D, range), a::wantsItem)) {
            boolean wet = item.isInWater();
            if (!wet && !(a.canBreach() && !a.isBaby() && a.overWater(item.getX(), item.getY(), item.getZ(), (int) Math.ceil(a.breachHeight())))) continue;
            if (!wet && !a.wantsFood() && item.getY() < a.getY()) continue;
            double d = a.distanceToSqr(item);
            if (d < bestD) {
                bestD = d;
                best = item;
            }
        }
        this.food = best;
        return best != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.food != null && this.food.isAlive() && this.ticks < 400 && this.animal.getTarget() == null && this.animal.isInWater();
    }

    @Override
    public void start() {
        this.ticks = 0;
        ModLog.debug("{} goes for {} in the water", ModLog.who(this.animal), this.food == null ? "?" : this.food.getItem().getHoverName().getString());
    }

    @Override
    public void stop() {
        this.food = null;
        this.cooldown = 20;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        ItemEntity item = this.food;
        if (item == null) return;
        this.ticks++;
        a.getLookControl().setLookAt(item.getX(), item.getY(), item.getZ(), 30.0F, 30.0F);
        Vec3 mouth = a.mouthPoint();
        double reach = 1.6D * Math.max(0.5D, a.sizeFactor());
        if (mouth.distanceToSqr(item.position()) < reach * reach) {
            a.eatItem(item);
            this.food = null;
            return;
        }
        if (!item.isInWater()) {
            // above the surface: under it, then the leap
            double h = Math.sqrt(Math.pow(item.getX() - a.getX(), 2) + Math.pow(item.getZ() - a.getZ(), 2));
            if (a.canBreach() && !a.isBaby() && !a.isBreaching() && h < 6.0D * a.sizeFactor() && !a.isActionLocked()) {
                a.breachAt(item.position(), null);
                return;
            }
            double top = a.maxFeetY();
            a.getMoveControl().setWantedPosition(item.getX(), Math.min(top, item.getY() - 3.0D), item.getZ(), IndominusRex.SPEED_TROT);
            return;
        }
        a.getMoveControl().setWantedPosition(item.getX(), item.getY() - (mouth.y - a.getY()), item.getZ(),
                a.wantsFood() ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK);
    }
}
