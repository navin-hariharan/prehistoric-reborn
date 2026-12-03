package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.MarineMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Roaming the water when it has nothing else to do: it cruises from one stretch of water to the next at the depth
 * that suits it ({@link MarineAnimal#findSwimTarget}: deep water for adults, near the surface for hatchlings), now and
 * then hanging still in the water to look round, taste the water or call. It follows a path where there is one (round
 * reefs and islands) and steers straight through open water.
 */
public class MarineSwimGoal extends Goal {
    private final MarineAnimal animal;
    @Nullable
    private Vec3 spot;
    private int ticks;
    private int hover;
    private int repath;

    public MarineSwimGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    private boolean idle() {
        MarineAnimal a = this.animal;
        return a.isInWater() && a.getTarget() == null && a.getBehaviourState() == IndominusState.IDLE && !a.isActionLocked()
                && a.getHeldPrey() == null;
    }

    @Override
    public boolean canUse() {
        if (!this.idle() || this.animal.getRandom().nextInt(this.animal.isBaby() ? 20 : 30) != 0) return false;
        // following a parent (hatchling) is FollowParentGoal's job
        this.spot = this.animal.findSwimTarget(this.animal.isBaby() ? 10 : 26, null);
        return this.spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.idle() && this.spot != null && this.ticks < 500;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.hover = 0;
        this.repath = 0;
    }

    @Override
    public void stop() {
        this.spot = null;
        this.animal.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        this.ticks++;
        if (this.hover > 0) {
            if (--this.hover == 0) this.spot = a.findSwimTarget(a.isBaby() ? 10 : 26, null);
            return;
        }
        Vec3 s = this.spot;
        if (s == null) return;
        double speed = a.isBaby() ? IndominusRex.SPEED_WALK : IndominusRex.SPEED_STALK;
        if (--this.repath <= 0) {
            this.repath = 40;
            if (!a.getNavigation().moveTo(s.x, s.y, s.z, speed)) a.getNavigation().stop();
        }
        if (a.getNavigation().isDone()) a.getMoveControl().setWantedPosition(s.x, s.y, s.z, speed);   // open water: straight there
        // nosing into a wall or the shallows: give that up and head for other water
        if (a.getMoveControl() instanceof MarineMoveControl mc && mc.isBlocked()) {
            Vec3 next = a.findSwimTarget(a.isBaby() ? 10 : 26, s);
            if (next != null) {
                this.spot = next;
                this.repath = 0;
                a.getNavigation().stop();
            }
            mc.clearBlocked();
            return;
        }
        if (a.position().distanceToSqr(s) < 4.0D * Math.max(1.0D, a.sizeFactor())) {
            // there: hang in the water a moment, look round / call, then on to the next stretch
            a.getNavigation().stop();
            this.hover = 40 + a.getRandom().nextInt(60);
            if (a.getRandom().nextInt(3) == 0 && !a.isActionLocked()) {
                IndominusAction[] pool = {IndominusAction.LOOK_AROUND, IndominusAction.SNIFF, IndominusAction.RUMBLE,
                        a.isBaby() ? IndominusAction.CHIRP : IndominusAction.YAWN, IndominusAction.STRETCH_TAIL};
                a.playAction(pool[a.getRandom().nextInt(pool.length)]);
            }
        }
    }
}
