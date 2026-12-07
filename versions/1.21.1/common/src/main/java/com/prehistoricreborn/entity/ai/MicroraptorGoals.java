package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Microraptor;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** The Microraptor's own goals: riding on its owner's shoulder, roosting up a tree, and the lure of lights at night. */
public final class MicroraptorGoals {
    private MicroraptorGoals() {
    }

    /**
     * A tamed one following its owner hops up onto their shoulder when it is close and they aren't in a hurry (a parrot's
     * habit), and holds still up there - the entity keeps itself on the shoulder (Microraptor.tickShoulder) and hops off
     * when the owner sneaks, swims, sleeps, rides, takes off on an elytra, or there is a fight.
     */
    public static class Shoulder extends Goal {
        private final Microraptor micro;

        public Shoulder(Microraptor micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (this.micro.isOnShoulder()) return true;
            if (!this.micro.isTame() || this.micro.getRandom().nextInt(30) != 0) return false;
            LivingEntity o = this.micro.getOwner();
            return o instanceof Player owner && this.micro.wantsShoulder(owner) && owner.onGround()
                    && owner.getDeltaMovement().horizontalDistanceSqr() < 0.02D;
        }

        @Override
        public void start() {
            if (!this.micro.isOnShoulder() && this.micro.getOwner() instanceof Player owner) this.micro.hopOnShoulder(owner);
        }

        @Override
        public boolean canContinueToUse() {
            return this.micro.isOnShoulder();
        }

        @Override
        public void tick() {
            this.micro.getNavigation().stop();
        }
    }

    /**
     * At nightfall a wild one (or a tamed one left to wander) climbs the nearest tree within 12 blocks and settles on top
     * of the canopy for the night (then the shared sleep goal takes over). Hurt, hunted or woken, it gives up.
     */
    public static class Roost extends Goal {
        private final Microraptor micro;
        @Nullable
        private BlockPos spot;
        private int ticks;
        private int cooldown = 100;

        public Roost(Microraptor micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!IndominusConfig.microClimbing() || !this.micro.isRestTime() || this.micro.isBaby() || this.micro.isOnShoulder()
                    || this.micro.getTarget() != null || this.micro.getFleeFrom() != null || this.micro.isSitting()
                    || this.micro.isFollowing() || this.micro.isGliding() || this.micro.isInWater()) return false;
            IndominusState s = this.micro.getBehaviourState();
            if (s != IndominusState.IDLE && s != IndominusState.ALERT) return false;
            this.cooldown = 200;
            if (this.micro.isRoosting() && this.onCanopy()) return false;               // (already up there)
            this.spot = this.findTree();
            return this.spot != null;
        }

        /** Standing on leaves or logs, high above the ground. */
        private boolean onCanopy() {
            BlockState under = this.micro.level().getBlockState(this.micro.blockPosition().below());
            return (under.is(BlockTags.LEAVES) || under.is(BlockTags.LOGS)) && this.micro.onGround();
        }

        /** The top of the nearest tree: a trunk column (logs under its crown) at least 4 blocks tall. */
        @Nullable
        private BlockPos findTree() {
            BlockPos at = this.micro.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    int x = at.getX() + dx, z = at.getZ() + dz;
                    int top = this.micro.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    if (top < at.getY() + 4 || top > at.getY() + 24) continue;
                    BlockPos crown = new BlockPos(x, top - 1, z);
                    if (!this.micro.level().getBlockState(crown).is(BlockTags.LEAVES)) continue;
                    boolean trunk = false;
                    for (int dy = 1; dy <= 8 && !trunk; dy++) trunk = this.micro.level().getBlockState(crown.below(dy)).is(BlockTags.LOGS);
                    if (!trunk) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) {
                        bestD = d;
                        best = new BlockPos(x, top, z);
                    }
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.micro.setRoosting(true);
            ModLog.debug("{} goes to roost in the tree at {}", ModLog.who(this.micro), this.spot.toShortString());
            this.micro.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, IndominusRex.SPEED_TROT);
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && this.ticks < 900 && this.micro.isRestTime() && this.micro.getTarget() == null
                    && this.micro.getFleeFrom() == null && !this.micro.isOnShoulder() && !this.micro.isSitting()
                    && this.micro.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.spot == null) return;                  // (settled, or ended: a background tick can come after)
            this.ticks++;
            Vec3 c = Vec3.atBottomCenterOf(this.spot);
            double h2 = (c.x - this.micro.getX()) * (c.x - this.micro.getX()) + (c.z - this.micro.getZ()) * (c.z - this.micro.getZ());
            if (this.micro.getY() > this.spot.getY() - 1.5D && h2 < 2.5D * 2.5D && this.micro.onGround()) {
                // up on the crown: settle down for the night
                ModLog.debug("{} roosts on top of the tree", ModLog.who(this.micro));
                this.micro.getNavigation().stop();
                this.micro.playAction(IndominusAction.YAWN);
                this.micro.setBehaviourState(IndominusState.SLEEP);
                this.spot = null;
                return;
            }
            if (this.ticks % 20 == 0) {
                this.micro.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_TROT);
            }
        }

        @Override
        public void stop() {
            if (this.micro.getBehaviourState() != IndominusState.SLEEP) this.micro.setRoosting(false);
            this.micro.getNavigation().stop();
            this.spot = null;
            this.cooldown = 400;
        }
    }

    /**
     * Drawn to light (Jurassic World Dominion): at night a wild one goes to a lantern, torch or lit campfire within 10
     * blocks, peers at it and pecks at it - and may knock a lantern down (Microraptor.pokeLight).
     */
    public static class Lights extends Goal {
        private final Microraptor micro;
        @Nullable
        private BlockPos light;
        private int ticks;
        private int cooldown = 200;
        private int pokes;

        public Lights(Microraptor micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            this.cooldown = 100;
            if (!IndominusConfig.microLanterns() || this.micro.isTame() || this.micro.isBaby() || !this.micro.level().isNight()
                    || this.micro.getTarget() != null || this.micro.getFleeFrom() != null || this.micro.isGliding()
                    || this.micro.getBehaviourState() != IndominusState.IDLE || this.micro.getRandom().nextInt(3) != 0) return false;
            this.light = this.findLight();
            return this.light != null;
        }

        @Nullable
        private BlockPos findLight() {
            BlockPos at = this.micro.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-10, -3, -10), at.offset(10, 5, 10))) {
                if (!Microraptor.isLight(this.micro.level().getBlockState(p))) continue;
                double d = p.distSqr(at);
                if (d < bestD) {
                    bestD = d;
                    best = p.immutable();
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.pokes = 0;
            ModLog.debug("{} is drawn to the light at {}", ModLog.who(this.micro), this.light.toShortString());
            this.micro.getNavigation().moveTo(this.light.getX() + 0.5D, this.light.getY(), this.light.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            return this.light != null && this.ticks < 400 && this.micro.getTarget() == null && this.micro.getFleeFrom() == null
                    && Microraptor.isLight(this.micro.level().getBlockState(this.light)) && this.pokes < 4;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            Vec3 c = Vec3.atCenterOf(this.light);
            this.micro.getLookControl().setLookAt(c.x, c.y, c.z, 20.0F, 40.0F);
            double d2 = this.micro.position().add(0.0D, 0.3D, 0.0D).distanceToSqr(c);
            if (d2 < 1.6D * 1.6D) {
                this.micro.getNavigation().stop();
                if (this.ticks % 30 == 0 && !this.micro.isActionLocked()) {
                    this.pokes++;
                    this.micro.pokeLight(this.light);
                }
            } else if (this.ticks % 20 == 0) {
                this.micro.getNavigation().moveTo(c.x, this.light.getY(), c.z, IndominusRex.SPEED_WALK);
            }
        }

        @Override
        public void stop() {
            this.light = null;
            this.micro.getNavigation().stop();
            this.cooldown = 600 + this.micro.getRandom().nextInt(600);
        }
    }
}
