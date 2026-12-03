package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Hypsilophodon;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Hypsilophodon's own goals: foraging (low plants, roots, berries - crop raids when wild), the herd's lookout, and
 * the pathfinder that leads its owner home.
 */
public final class HypsilophodonGoals {
    private HypsilophodonGoals() {
    }

    private static boolean idle(Hypsilophodon h) {
        return h.getBehaviourState() == IndominusState.IDLE && h.getTarget() == null && !h.isActionLocked()
                && h.getFleeFrom() == null && !h.isRetreating() && !h.isSitting();
    }

    /**
     * Foraging: hungry (or hurt, or now and then for a nibble) it looks for plant food - fallen fruit and roots first,
     * then ferns (its favourite), rooted dirt and hanging roots (it grubs them up), grass and flowers, and the roots under
     * the turf as a last resort; a hungry wild one also raids farms (ripe carrots, potatoes, beetroots, berry bushes).
     * It lowers its head, crops a mouthful and chews for a long time (the cheeks), then swallows. mobGriefing decides
     * whether the plant goes.
     */
    public static class Forage extends Goal {
        private final Hypsilophodon hypsi;
        @Nullable
        private BlockPos plant;
        @Nullable
        private ItemEntity food;
        private int ticks;
        private int eatTicks;
        private int scanCooldown;

        public Forage(Hypsilophodon hypsi) {
            this.hypsi = hypsi;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 30 + this.hypsi.getRandom().nextInt(30);
            boolean hungry = this.hypsi.wantsFood() || this.hypsi.needsHealing();
            if (!hungry && this.hypsi.getRandom().nextInt(5) != 0) return false;           // (a nibble now and then)
            if (!idle(this.hypsi) || this.hypsi.isCarrying() || this.hypsi.isGuiding()) return false;
            if (this.hypsi.isLookout() && !this.hypsi.isHungry()) return false;           // the lookout keeps watch
            if (this.hypsi.isTame()) {                                                     // a follower doesn't wander off
                LivingEntity owner = this.hypsi.getOwner();
                if (this.hypsi.isFollowing() && (owner == null || this.hypsi.distanceToSqr(owner) > 10.0D * 10.0D)) return false;
            }
            this.food = this.findFood();
            this.plant = this.food == null ? this.findPlant() : null;
            return this.food != null || this.plant != null;
        }

        @Nullable
        private ItemEntity findFood() {
            List<ItemEntity> items = this.hypsi.level().getEntitiesOfClass(ItemEntity.class, this.hypsi.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && this.hypsi.isFood(e.getItem()));
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : items) {
                double d = this.hypsi.distanceToSqr(e);
                if (d < bestD) {
                    bestD = d;
                    best = e;
                }
            }
            return best;
        }

        /** How much it wants this plant (0 = not food). */
        private int appeal(BlockState state) {
            Block b = state.getBlock();
            boolean raider = !this.hypsi.isTame() && IndominusConfig.hypsiCropRaiding() && this.hypsi.wantsFood();
            if (b instanceof CropBlock crop) {
                boolean root = state.is(Blocks.CARROTS) || state.is(Blocks.POTATOES) || state.is(Blocks.BEETROOTS);
                return raider && root && crop.isMaxAge(state) ? 9 : 0;
            }
            if (b instanceof SweetBerryBushBlock) return raider && state.getValue(SweetBerryBushBlock.AGE) >= 2 ? 8 : 0;
            if (state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) return 7;
            if (state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.HANGING_ROOTS)) return 6;
            if (state.is(Blocks.TALL_GRASS) || state.is(Blocks.SHORT_GRASS)) return 5;
            if (state.is(Blocks.MOSS_CARPET) || state.is(Blocks.AZALEA)) return 4;
            if (state.is(BlockTags.SMALL_FLOWERS)) return 3;
            if (state.is(Blocks.GRASS_BLOCK)) return 1;                                    // the roots under the turf
            return 0;
        }

        @Nullable
        private BlockPos findPlant() {
            BlockPos origin = this.hypsi.blockPosition();
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                int dx = this.hypsi.getRandom().nextInt(21) - 10;
                int dz = this.hypsi.getRandom().nextInt(21) - 10;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int top = this.hypsi.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(top - origin.getY()) > 3) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(x, top + dy, z);
                    int score = this.appeal(this.hypsi.level().getBlockState(p));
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

        @Nullable
        private Vec3 spot() {
            if (this.food != null) return this.food.position();
            return this.plant != null ? Vec3.atCenterOf(this.plant) : null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.eatTicks = 0;
            Vec3 s = this.spot();
            if (s != null) this.hypsi.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            if (this.hypsi.getTarget() != null || this.hypsi.getFleeFrom() != null || this.hypsi.isSitting() || this.hypsi.isGuiding()) return false;
            if (this.food != null && !this.food.isAlive()) return false;
            if (this.plant != null && this.eatTicks == 0 && this.appeal(this.hypsi.level().getBlockState(this.plant)) <= 0) return false;
            IndominusState s = this.hypsi.getBehaviourState();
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
            this.hypsi.claimState();
            Vec3 s = this.spot();
            if (s == null) return;
            this.hypsi.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
            double dx = s.x - this.hypsi.getX();
            double dz = s.z - this.hypsi.getZ();
            if (this.eatTicks == 0) {
                if (dx * dx + dz * dz < 1.6D * 1.6D && Math.abs(s.y - this.hypsi.getY()) < 2.0D) {
                    this.hypsi.getNavigation().stop();
                    Vec3 bite = this.plant != null ? this.hypsi.feedTarget().bitePointOf(this.plant) : s.add(0.0D, 0.1D, 0.0D);
                    if (!this.hypsi.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;   // (to where its beak reaches it)
                    if (!this.hypsi.isFacing(bite.x, bite.z, 15.0F)) {
                        this.hypsi.turnBodyToward(bite.x, bite.z, 12.0F);
                    } else {
                        this.hypsi.setBehaviourState(IndominusState.FEED);
                        if (this.plant != null) this.hypsi.feedTarget().setPlant(this.plant);   // (the feeding animation: the beak on it)
                        else this.hypsi.feedTarget().set(bite, FeedingCycle.Style.GRAZE);
                        this.eatTicks = 1;
                    }
                } else if (this.ticks % 20 == 0) {
                    this.hypsi.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.eatTicks++;
            this.hypsi.getNavigation().stop();
            // crops (or grubs up) a mouthful, and chews it a long time, the cheeks full (the shared meal's ticks)
            int event = FeedingCycle.eventAt(this.eatTicks - 1);
            if (event == 1) this.hypsi.playAction(IndominusAction.TEAR);
            if (event == 2) this.hypsi.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.hypsi.playAction(IndominusAction.SWALLOW);
                this.eat();
            }
        }

        private void eat() {
            if (this.food != null) {
                if (!this.food.isAlive()) return;
                ItemStack rest = this.food.getItem().copy();
                rest.shrink(1);
                if (rest.isEmpty()) this.food.discard();
                else this.food.setItem(rest);
                this.hypsi.onAte();
                return;
            }
            if (this.plant == null) return;
            BlockState st = this.hypsi.level().getBlockState(this.plant);
            if (this.appeal(st) <= 0) return;
            ModLog.debug("{} forages on {}", ModLog.who(this.hypsi), st.getBlock());
            if (this.hypsi.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                Block b = st.getBlock();
                if (b instanceof CropBlock crop) {
                    this.hypsi.level().setBlock(this.plant, crop.getStateForAge(0), 2);
                } else if (b instanceof SweetBerryBushBlock) {
                    this.hypsi.level().setBlock(this.plant, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else if (st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.ROOTED_DIRT)) {
                    this.hypsi.level().levelEvent(2001, this.plant, Block.getId(st));
                    this.hypsi.level().setBlock(this.plant, Blocks.DIRT.defaultBlockState(), 2);
                } else {
                    this.hypsi.level().destroyBlock(this.plant, false, this.hypsi);
                }
            }
            this.hypsi.onAte();
        }

        @Override
        public void stop() {
            this.hypsi.feedTarget().clear();
            if (this.hypsi.getBehaviourState() == IndominusState.FEED) this.hypsi.setBehaviourState(IndominusState.IDLE);
            this.hypsi.getNavigation().stop();
            this.food = null;
            this.plant = null;
        }
    }

    /**
     * The herd's lookout: it stops where it is, stands tall and turns its head about (stretching its neck up now and
     * then), while the others feed. It sees much further than they do (Hypsilophodon.tickHerd).
     */
    public static class Lookout extends Goal {
        private final Hypsilophodon hypsi;
        private int ticks;
        private float lookYaw;

        public Lookout(Hypsilophodon hypsi) {
            this.hypsi = hypsi;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.hypsi.isLookout() && idle(this.hypsi) && !this.hypsi.isHungry() && this.hypsi.getRandom().nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.hypsi.isLookout() && idle(this.hypsi) && this.ticks < 400;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.lookYaw = this.hypsi.getYRot();
            this.hypsi.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.hypsi.setAlertLevel(Math.max(this.hypsi.getAlertLevel(), 0.55F));     // stands tall, eyes wide, legs flexed
            if (this.ticks % 40 == 0) this.lookYaw = this.hypsi.getYRot() + (this.hypsi.getRandom().nextFloat() - 0.5F) * 220.0F;
            float r = this.lookYaw * Mth.DEG_TO_RAD;
            this.hypsi.getLookControl().setLookAt(this.hypsi.getX() - Mth.sin(r) * 8.0D, this.hypsi.getEyeY() + 0.6D,
                    this.hypsi.getZ() + Mth.cos(r) * 8.0D, 12.0F, 30.0F);
            if (this.hypsi.wantsToLookAround() && !this.hypsi.isActionLocked()) {
                this.hypsi.playAction(this.hypsi.getRandom().nextBoolean() ? IndominusAction.STRETCH_NECK : IndominusAction.LOOK_AROUND);
            }
        }

        @Override
        public void stop() {
            this.ticks = 0;
        }
    }

    /**
     * The pathfinder: shown a compass, a tamed one leads its owner to where the compass points (their bed, the world
     * spawn, a lodestone, where they died - see Hypsilophodon.mobInteract). It runs a stretch ahead towards it (any
     * distance: it picks its way 14 blocks at a time, round whatever blocks the way), then stops, looks back and calls
     * until its owner catches up. It tells its owner how far there is to go; it gives up if they leave it far behind.
     */
    public static class Guide extends Goal {
        private final Hypsilophodon hypsi;
        @Nullable
        private Player owner;
        private int repath;
        private int waitCalls;
        private int stuck;
        private Vec3 lastPos = Vec3.ZERO;

        public Guide(Hypsilophodon hypsi) {
            this.hypsi = hypsi;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.hypsi.isGuiding() || !this.hypsi.isTame() || this.hypsi.isSitting() || this.hypsi.getTarget() != null
                    || this.hypsi.getFleeFrom() != null || this.hypsi.isRetreating()) return false;
            if (!(this.hypsi.getOwner() instanceof Player p) || p.level() != this.hypsi.level() || p.isSpectator()) return false;
            this.owner = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.repath = 0;
            this.stuck = 0;
            this.lastPos = this.hypsi.position();
            if (this.hypsi.getBehaviourState() != IndominusState.IDLE) this.hypsi.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public void stop() {
            this.owner = null;
            this.hypsi.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            BlockPos target = this.hypsi.getGuideTarget();
            Player p = this.owner;
            if (target == null || p == null) return;
            Vec3 goal = Vec3.atBottomCenterOf(target);
            double toGoal = horizontal(this.hypsi.position(), goal);
            double ownerToGoal = horizontal(p.position(), goal);
            if (ownerToGoal < 5.0D || toGoal < 3.0D && this.hypsi.distanceToSqr(p) < 8.0D * 8.0D) {
                this.hypsi.stopGuiding("arrived");
                return;
            }
            double behind = this.hypsi.distanceTo(p);
            if (behind > 72.0D) {
                this.hypsi.stopGuiding("lost");
                return;
            }
            if (this.hypsi.tickCount % 40 == 0) {
                p.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide.distance",
                        this.hypsi.getDisplayName(), (int) ownerToGoal), true);
            }
            // too far ahead (or at the goal before its owner): wait, looking back and calling
            if (behind > 12.0D || toGoal < 3.0D) {
                this.hypsi.getNavigation().stop();
                this.hypsi.getLookControl().setLookAt(p, 30.0F, 30.0F);
                if (++this.waitCalls % 70 == 0) this.hypsi.call(false);
                this.repath = 0;
                return;
            }
            this.waitCalls = 0;
            if (--this.repath > 0 && !this.hypsi.getNavigation().isDone()) return;
            this.repath = 15;
            // stuck behind something? try a detour to one side
            if (this.hypsi.position().distanceToSqr(this.lastPos) < 0.5D) this.stuck++;
            else this.stuck = 0;
            this.lastPos = this.hypsi.position();
            Vec3 way = this.waypoint(goal, toGoal, this.stuck);
            double speed = p.isSprinting() || behind < 4.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT;
            this.hypsi.getNavigation().moveTo(way.x, way.y, way.z, speed);
        }

        /** A point up to 14 blocks along the way (swung aside when it is stuck), on the ground there. */
        private Vec3 waypoint(Vec3 goal, double toGoal, int stuck) {
            if (toGoal < 14.0D && stuck == 0) return goal;
            Vec3 dir = new Vec3(goal.x - this.hypsi.getX(), 0.0D, goal.z - this.hypsi.getZ()).normalize();
            if (stuck > 0) {
                float swing = (stuck % 2 == 0 ? 1 : -1) * Math.min(100.0F, 40.0F * ((stuck + 1) / 2)) * Mth.DEG_TO_RAD;
                dir = dir.yRot(swing);
            }
            double step = Math.min(14.0D, toGoal);
            int x = Mth.floor(this.hypsi.getX() + dir.x * step);
            int z = Mth.floor(this.hypsi.getZ() + dir.z * step);
            int y = this.hypsi.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - this.hypsi.getY()) > 12.0D) y = Mth.floor(this.hypsi.getY());   // (a cave below, a cliff above)
            return new Vec3(x + 0.5D, y, z + 0.5D);
        }

        private static double horizontal(Vec3 a, Vec3 b) {
            double dx = a.x - b.x, dz = a.z - b.z;
            return Math.sqrt(dx * dx + dz * dz);
        }
    }
}
