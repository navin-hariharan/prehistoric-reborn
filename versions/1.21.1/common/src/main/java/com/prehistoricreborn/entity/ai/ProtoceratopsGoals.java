package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Protoceratops;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** The Protoceratops' own goals: digging for finds, excavating suspicious blocks, cropping tough desert plants. */
public final class ProtoceratopsGoals {
    private ProtoceratopsGoals() {
    }

    /**
     * Digging (tamed, its owner close by): standing on sand, red sand or gravel, now and then it stops and digs with its
     * broad, shovel-clawed hands and its beak (sand flying), and after a few seconds brings up what it found - and
     * carries it to its owner (PetFetchGoal delivers what it holds).
     */
    public static class Dig extends Goal {
        private final Protoceratops proto;
        private int ticks;
        private BlockPos ground = BlockPos.ZERO;

        public Dig(Protoceratops proto) {
            this.proto = proto;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return (this.proto.tickCount + this.proto.getId()) % 20 == 0 && this.proto.readyToDig();
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < 70 && this.proto.getTarget() == null && this.proto.getFleeFrom() == null && !this.proto.isSitting()
                    && this.proto.isAlive() && !this.proto.isBeakLocked();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.ground = this.proto.blockPosition().below();
            this.proto.getNavigation().stop();
            this.proto.setDigging(true);
            ModLog.debug("{} starts digging in the {}", ModLog.who(this.proto), this.proto.level().getBlockState(this.ground).getBlock());
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.proto.getNavigation().stop();
            float yaw = this.proto.yBodyRot * net.minecraft.util.Mth.DEG_TO_RAD;
            this.proto.getLookControl().setLookAt(this.proto.getX() - net.minecraft.util.Mth.sin(yaw) * 1.5D, this.proto.getY(),
                    this.proto.getZ() + net.minecraft.util.Mth.cos(yaw) * 1.5D, 20.0F, 40.0F);
            if (this.ticks % 12 == 2 && !this.proto.isActionLocked()) this.proto.digStroke(this.ground);
            if (this.ticks == 66) this.proto.finishDig(this.ground);
        }

        @Override
        public void stop() {
            this.proto.setDigging(false);
            if (this.ticks < 66) this.proto.resetDigCooldown();                     // interrupted: it tries again later
            this.ticks = 0;
        }
    }

    /**
     * Excavating (tamed, its owner close by): it sniffs out suspicious sand and gravel within a few blocks whose top is
     * open, walks over and digs it out - stroke by stroke, as a brush would (the block's own archaeology loot comes up,
     * credited to its owner) - then brings the find over.
     */
    public static class Excavate extends Goal {
        private static final int RANGE = 8;
        private final Protoceratops proto;
        @Nullable
        private BlockPos block;
        private int ticks;
        private int strokes;
        private int scanCooldown = 40;

        public Excavate(Protoceratops proto) {
            this.proto = proto;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 40 + this.proto.getRandom().nextInt(20);
            if (!this.proto.readyToExcavate()) return false;
            this.block = this.find();
            return this.block != null;
        }

        private static boolean suspicious(BlockState s) {
            return s.is(Blocks.SUSPICIOUS_SAND) || s.is(Blocks.SUSPICIOUS_GRAVEL);
        }

        @Nullable
        private BlockPos find() {
            BlockPos origin = this.proto.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-RANGE, -3, -RANGE), origin.offset(RANGE, 2, RANGE))) {
                if (!suspicious(this.proto.level().getBlockState(p))) continue;
                if (!this.proto.level().getBlockState(p.above()).getCollisionShape(this.proto.level(), p.above()).isEmpty()) continue;
                double d = p.distSqr(origin);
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
            this.strokes = 0;
            if (this.block != null) {
                this.proto.getNavigation().moveTo(this.block.getX() + 0.5D, this.block.getY() + 1.0D, this.block.getZ() + 0.5D, IndominusRex.SPEED_WALK);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.block != null && this.ticks < 400 && suspicious(this.proto.level().getBlockState(this.block))
                    && this.proto.getTarget() == null && this.proto.getFleeFrom() == null && !this.proto.isSitting() && !this.proto.isBeakLocked();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos b = this.block;
            if (b == null) return;
            Vec3 c = Vec3.atCenterOf(b);
            this.proto.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 40.0F);
            double dx = c.x - this.proto.getX(), dz = c.z - this.proto.getZ();
            double dy = this.proto.getY() - (b.getY() + 1.0D);
            boolean there = dx * dx + dz * dz < 2.2D * 2.2D && dy > -1.6D && dy < 1.5D;
            if (!there) {
                if (this.ticks % 20 == 0) this.proto.getNavigation().moveTo(c.x, b.getY() + 1.0D, c.z, IndominusRex.SPEED_WALK);
                return;
            }
            this.proto.getNavigation().stop();
            this.proto.setDigging(true);
            if (this.ticks % 11 != 0) return;
            this.proto.digStroke(b);
            if (!(this.proto.getOwner() instanceof Player owner)) return;
            BlockEntity be = this.proto.level().getBlockEntity(b);
            if (!(be instanceof BrushableBlockEntity brushable)) return;
            this.strokes++;
            // the vanilla brush: every stroke (10 ticks apart) clears a little more; the tenth turns up the find
            if (brushable.brush(this.proto.level().getGameTime(), owner, Direction.UP) || this.strokes > 14) {
                for (ItemEntity item : this.proto.level().getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(1.0D))) {
                    this.proto.markFound(item);
                }
                ModLog.info("{} digs out the suspicious block at {}", ModLog.who(this.proto), b.toShortString());
                this.proto.playAction(IndominusAction.CHIRP, true);
                this.block = null;
            }
        }

        @Override
        public void stop() {
            this.proto.setDigging(false);
            this.proto.getNavigation().stop();
            this.proto.excavateCooldown(this.block == null ? 100 : 600);
            this.block = null;
        }
    }

    /**
     * Grazing: hungry (or hurt), it looks for tough, dry plants - dead bushes and cactus tops first (the desert fare it
     * likes best), then ripe crops, berry bushes, ferns and grass - walks over, lowers its head (FEED), crops and chews,
     * then swallows. The plant is eaten (mobGriefing permitting: a cactus loses its top, a crop is cropped).
     */
    public static class Graze extends Goal {
        private final Protoceratops proto;
        @Nullable
        private BlockPos plant;
        private int ticks;
        private int eatTicks;
        private int scanCooldown;

        public Graze(Protoceratops proto) {
            this.proto = proto;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 40 + this.proto.getRandom().nextInt(20);
            if (!IndominusConfig.protoGrazing()) return false;
            if (!this.proto.wantsFood() && !this.proto.needsHealing() && this.proto.getRandom().nextInt(8) != 0) return false;
            if (this.proto.getBehaviourState() != IndominusState.IDLE || this.proto.getTarget() != null || this.proto.isActionLocked()
                    || this.proto.getFleeFrom() != null || this.proto.isSitting() || this.proto.isCarrying() || this.proto.isBeakLocked()) return false;
            // a follower doesn't wander far from its owner for a snack
            if (this.proto.isFollowing() && this.proto.getOwner() != null && this.proto.distanceToSqr(this.proto.getOwner()) > 10.0D * 10.0D) return false;
            this.plant = this.findPlant();
            return this.plant != null;
        }

        /** How much it wants this plant (0 = not food). */
        private int appeal(BlockState state, BlockPos pos) {
            Block b = state.getBlock();
            if (state.is(Blocks.DEAD_BUSH)) return 10;
            if (state.is(Blocks.CACTUS)) {                                                  // only the top of the column
                return this.proto.level().getBlockState(pos.above()).is(Blocks.CACTUS) ? 0 : 9;
            }
            if (b instanceof CropBlock crop) return crop.isMaxAge(state) ? 8 : 0;
            if (b instanceof SweetBerryBushBlock) return state.getValue(SweetBerryBushBlock.AGE) >= 2 ? 7 : 0;
            if (state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.is(Blocks.TALL_GRASS)) return 6;
            if (state.is(Blocks.SHORT_GRASS)) return 5;
            if (state.is(BlockTags.FLOWERS)) return 2;
            return 0;
        }

        @Nullable
        private BlockPos findPlant() {
            BlockPos origin = this.proto.blockPosition();
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                int dx = this.proto.getRandom().nextInt(21) - 10;
                int dz = this.proto.getRandom().nextInt(21) - 10;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int top = this.proto.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(top - origin.getY()) > 3) continue;
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos p = new BlockPos(x, top + dy, z);
                    int score = this.appeal(this.proto.level().getBlockState(p), p);
                    if (score <= 0) continue;
                    score = score * 4 - (Math.abs(dx) + Math.abs(dz)) / 4;
                    if (score > bestScore) {
                        bestScore = score;
                        best = p;
                    }
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.eatTicks = 0;
            if (this.plant != null) this.proto.getNavigation().moveTo(this.plant.getX() + 0.5D, this.plant.getY(), this.plant.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            if (this.plant == null || this.proto.getTarget() != null || this.proto.getFleeFrom() != null || this.proto.isSitting()) return false;
            if (this.eatTicks == 0 && this.appeal(this.proto.level().getBlockState(this.plant), this.plant) <= 0) return false;
            IndominusState s = this.proto.getBehaviourState();
            if (this.eatTicks > 0) return s == IndominusState.FEED && this.eatTicks <= FeedingCycle.LENGTH;
            return s == IndominusState.IDLE && this.ticks < 240;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.proto.claimState();
            BlockPos p = this.plant;
            if (p == null) return;
            Vec3 s = Vec3.atCenterOf(p);
            this.proto.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
            double dx = s.x - this.proto.getX();
            double dz = s.z - this.proto.getZ();
            if (this.eatTicks == 0) {
                // the cactus' spines: it crops the top from beside it, never walking into it
                double reach = this.proto.level().getBlockState(p).is(Blocks.CACTUS) ? 1.9D : 1.5D;
                if (dx * dx + dz * dz < reach * reach && Math.abs(s.y - this.proto.getY()) < 2.5D) {
                    this.proto.getNavigation().stop();
                    Vec3 bite = this.proto.feedTarget().bitePointOf(p);
                    if (!this.proto.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;   // (to where its beak reaches it)
                    if (!this.proto.isFacing(bite.x, bite.z, 12.0F)) {
                        this.proto.turnBodyToward(bite.x, bite.z, 8.0F);
                    } else {
                        this.proto.setBehaviourState(IndominusState.FEED);
                        this.proto.feedTarget().setPlant(p);                   // (the feeding animation: the beak on it)
                        this.eatTicks = 1;
                    }
                } else if (this.ticks % 20 == 0) {
                    this.proto.getNavigation().moveTo(s.x, p.getY(), s.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.eatTicks++;
            this.proto.getNavigation().stop();
            int event = FeedingCycle.eventAt(this.eatTicks - 1);          // (the shared meal: the animation bites on these ticks)
            if (event == 1) this.proto.playAction(IndominusAction.TEAR);     // crops a mouthful
            if (event == 2) this.proto.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.proto.playAction(IndominusAction.SWALLOW);
                this.eat(p);
            }
        }

        private void eat(BlockPos p) {
            BlockState st = this.proto.level().getBlockState(p);
            if (this.appeal(st, p) <= 0) return;
            ModLog.debug("{} crops {}", ModLog.who(this.proto), st.getBlock());
            if (this.proto.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                Block b = st.getBlock();
                if (b instanceof CropBlock crop) {
                    this.proto.level().setBlock(p, crop.getStateForAge(0), 2);
                } else if (b instanceof SweetBerryBushBlock) {
                    this.proto.level().setBlock(p, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else {
                    this.proto.level().destroyBlock(p, false, this.proto);
                }
            }
            this.proto.onAte();
            this.proto.heal(1.0F);
        }

        @Override
        public void stop() {
            this.proto.feedTarget().clear();
            if (this.proto.getBehaviourState() == IndominusState.FEED) this.proto.setBehaviourState(IndominusState.IDLE);
            this.proto.getNavigation().stop();
            this.plant = null;
        }
    }
}
