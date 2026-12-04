package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Beelzebufo;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** The Beelzebufo's own goals. */
public final class BeelzebufoGoals {
    private BeelzebufoGoals() {}

    /**
     * The sit-and-wait ambush of the horned frogs: hungry (or resting out a hot day), it hops to a spot of mud, soft earth
     * or a pond's shallows, digs itself in backwards until only its eyes show and waits - the toe lure working when it is
     * hungry - then strikes from the mud at whatever comes within reach. The work is done by {@link Beelzebufo#tickBury};
     * this goal only holds the legs and eyes meanwhile. Anything to fight ends it at once.
     */
    public static final class Ambush extends Goal {
        private final Beelzebufo frog;
        private int check;

        public Ambush(Beelzebufo frog) {
            this.frog = frog;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            // (back to waiting after a flick of its tongue from the mud: it is still buried)
            if (this.frog.isBuryingOrBuried() && !this.frog.isActionLocked() && this.frog.getTarget() == null) return true;
            if (--this.check > 0) return false;
            this.check = 20;
            return this.frog.isAlive() && this.frog.wantsToBury();
        }

        @Override
        public boolean canContinueToUse() {
            return this.frog.isAlive() && this.frog.isBuryingOrBuried() && this.frog.getTarget() == null && !this.frog.isRetreating()
                    && !this.frog.isFleeing() && !this.frog.isInflated();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.frog.tickBury();
        }

        @Override
        public void stop() {
            // a tongue flick from the mud (its action holds it a moment) leaves it buried; anything else digs it out
            if (this.frog.isBuried() && this.frog.isActionLocked() && this.frog.getTarget() == null && !this.frog.isInflated()) return;
            this.frog.endBury(this.frog.getTarget() == null && !this.frog.isInflated());
        }
    }

    /**
     * A tadpole swims about in its pool (it never leaves the water of its own accord): now and then a new spot in the
     * water near by. Out of the water it makes for the nearest water (Beelzebufo#tickTadpole).
     */
    public static final class TadpoleSwim extends Goal {
        private final Beelzebufo frog;

        public TadpoleSwim(Beelzebufo frog) {
            this.frog = frog;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        /** While it is a tadpole in the water this goal holds its legs (so no stroll ever takes it ashore). */
        @Override
        public boolean canUse() {
            return this.frog.isTadpole() && this.frog.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return this.frog.isTadpole() && this.frog.isInWater();
        }

        @Override
        public void tick() {
            if (!this.frog.getNavigation().isDone() || this.frog.getRandom().nextInt(40) != 0) return;
            BlockPos home = this.frog.blockPosition();
            for (int i = 0; i < 12; i++) {
                BlockPos p = home.offset(this.frog.getRandom().nextInt(13) - 6, this.frog.getRandom().nextInt(3) - 1,
                        this.frog.getRandom().nextInt(13) - 6);
                if (this.frog.level().getFluidState(p).is(FluidTags.WATER)) {
                    this.frog.getNavigation().moveTo(p.getX() + 0.5D, p.getY() + 0.2D, p.getZ() + 0.5D, IndominusRex.SPEED_WALK);
                    return;
                }
            }
        }
    }
}
