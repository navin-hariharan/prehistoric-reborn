package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Leaellynasaura;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Leaellynasaura's own goals: foraging (low plants - and the grass under the snow, pawed bare), the clan's sentry,
 * following the matriarch, and the huddle round her when the clan rests.
 */
public final class LeaellynasauraGoals {
    private LeaellynasauraGoals() {
    }

    private static boolean idle(Leaellynasaura l) {
        return l.getBehaviourState() == IndominusState.IDLE && l.getTarget() == null && !l.isActionLocked()
                && l.getFleeFrom() == null && !l.isRetreating() && !l.isSitting();
    }

    /**
     * Foraging: hungry (or hurt, or now and then for a nibble) it looks for plant food - fallen food first, then ferns
     * (its favourite), ripe sweet berries, grass, moss and flowers - and, the polar grazer, a thin layer of snow over the
     * turf: it paws the snow aside and crops the grass beneath (mobGriefing decides whether the snow and the plant go).
     */
    public static class Forage extends Goal {
        private final Leaellynasaura leael;
        @Nullable
        private BlockPos plant;
        @Nullable
        private ItemEntity food;
        private int ticks;
        private int eatTicks;
        private int scanCooldown;

        public Forage(Leaellynasaura leael) {
            this.leael = leael;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 30 + this.leael.getRandom().nextInt(30);
            boolean hungry = this.leael.wantsFood() || this.leael.needsHealing();
            if (!hungry && this.leael.getRandom().nextInt(5) != 0) return false;
            if (!idle(this.leael)) return false;
            if (this.leael.isSentry() && !this.leael.isHungry()) return false;               // the sentry keeps watch
            if (this.leael.isTame()) {
                LivingEntity owner = this.leael.getOwner();
                if (this.leael.isFollowing() && (owner == null || this.leael.distanceToSqr(owner) > 10.0D * 10.0D)) return false;
            }
            this.food = this.findFood();
            this.plant = this.food == null ? this.findPlant() : null;
            return this.food != null || this.plant != null;
        }

        @Nullable
        private ItemEntity findFood() {
            List<ItemEntity> items = this.leael.level().getEntitiesOfClass(ItemEntity.class, this.leael.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && this.leael.isFood(e.getItem()));
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : items) {
                double d = this.leael.distanceToSqr(e);
                if (d < bestD) {
                    bestD = d;
                    best = e;
                }
            }
            return best;
        }

        /** Thin snow (1-2 layers) lying on turf: the grass under it. */
        private boolean snowOverGrass(BlockPos pos, BlockState state) {
            return IndominusConfig.leaellynSnowGrazing() && state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) <= 2
                    && this.leael.level().getBlockState(pos.below()).is(BlockTags.DIRT);
        }

        /** How much it wants this plant (0 = not food). */
        private int appeal(BlockPos pos, BlockState state) {
            Block b = state.getBlock();
            if (b instanceof SweetBerryBushBlock) return this.leael.wantsFood() && state.getValue(SweetBerryBushBlock.AGE) >= 2 ? 8 : 0;
            if (state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) return 7;
            if (this.snowOverGrass(pos, state)) return 6;
            if (state.is(Blocks.TALL_GRASS) || state.is(Blocks.SHORT_GRASS)) return 5;
            if (state.is(Blocks.MOSS_CARPET) || state.is(Blocks.AZALEA)) return 4;
            if (state.is(BlockTags.SMALL_FLOWERS)) return 3;
            if (state.is(Blocks.GRASS_BLOCK)) return 1;
            return 0;
        }

        @Nullable
        private BlockPos findPlant() {
            BlockPos origin = this.leael.blockPosition();
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                int dx = this.leael.getRandom().nextInt(21) - 10;
                int dz = this.leael.getRandom().nextInt(21) - 10;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int top = this.leael.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(top - origin.getY()) > 3) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(x, top + dy, z);
                    int score = this.appeal(p, this.leael.level().getBlockState(p));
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
            if (s != null) this.leael.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            if (this.leael.getTarget() != null || this.leael.getFleeFrom() != null || this.leael.isSitting()) return false;
            if (this.food != null && !this.food.isAlive()) return false;
            if (this.plant != null && this.eatTicks == 0 && this.appeal(this.plant, this.leael.level().getBlockState(this.plant)) <= 0) return false;
            IndominusState s = this.leael.getBehaviourState();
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
            this.leael.claimState();
            Vec3 s = this.spot();
            if (s == null) return;
            this.leael.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
            double dx = s.x - this.leael.getX();
            double dz = s.z - this.leael.getZ();
            if (this.eatTicks == 0) {
                if (dx * dx + dz * dz < 1.6D * 1.6D && Math.abs(s.y - this.leael.getY()) < 2.0D) {
                    this.leael.getNavigation().stop();
                    Vec3 bite = this.plant != null ? this.leael.feedTarget().bitePointOf(this.plant) : s.add(0.0D, 0.1D, 0.0D);
                    if (!this.leael.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;
                    if (!this.leael.isFacing(bite.x, bite.z, 15.0F)) {
                        this.leael.turnBodyToward(bite.x, bite.z, 12.0F);
                    } else {
                        this.leael.setBehaviourState(IndominusState.FEED);
                        if (this.plant != null) this.leael.feedTarget().setPlant(this.plant);
                        else this.leael.feedTarget().set(bite, FeedingCycle.Style.GRAZE);
                        this.eatTicks = 1;
                        // pawing the snow aside first
                        if (this.plant != null && this.snowOverGrass(this.plant, this.leael.level().getBlockState(this.plant))) {
                            this.leael.playAction(IndominusAction.SCRATCH);
                        }
                    }
                } else if (this.ticks % 20 == 0) {
                    this.leael.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.eatTicks++;
            this.leael.getNavigation().stop();
            int event = FeedingCycle.eventAt(this.eatTicks - 1);
            if (event == 1) this.leael.playAction(IndominusAction.TEAR);
            if (event == 2) this.leael.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.leael.playAction(IndominusAction.SWALLOW);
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
                this.leael.onAte();
                return;
            }
            if (this.plant == null) return;
            BlockState st = this.leael.level().getBlockState(this.plant);
            if (this.appeal(this.plant, st) <= 0) return;
            ModLog.debug("{} forages on {}", ModLog.who(this.leael), st.getBlock());
            if (this.leael.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                Block b = st.getBlock();
                if (b instanceof SweetBerryBushBlock) {
                    this.leael.level().setBlock(this.plant, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else if (st.is(Blocks.SNOW)) {                                     // the snow pawed away, the grass cropped
                    this.leael.level().levelEvent(2001, this.plant, Block.getId(st));
                    this.leael.level().removeBlock(this.plant, false);
                    BlockPos turf = this.plant.below();
                    if (this.leael.level().getBlockState(turf).is(Blocks.GRASS_BLOCK)) {
                        this.leael.level().setBlock(turf, Blocks.DIRT.defaultBlockState(), 2);
                    }
                } else if (st.is(Blocks.GRASS_BLOCK)) {
                    this.leael.level().levelEvent(2001, this.plant, Block.getId(st));
                    this.leael.level().setBlock(this.plant, Blocks.DIRT.defaultBlockState(), 2);
                } else {
                    this.leael.level().destroyBlock(this.plant, false, this.leael);
                }
            }
            this.leael.onAte();
        }

        @Override
        public void stop() {
            this.leael.feedTarget().clear();
            if (this.leael.getBehaviourState() == IndominusState.FEED) this.leael.setBehaviourState(IndominusState.IDLE);
            this.leael.getNavigation().stop();
            this.food = null;
            this.plant = null;
        }
    }

    /**
     * The clan's sentry: it stops, stands tall and turns its big eyes about (stretching its neck up now and then) while
     * the others feed; it sees much further than they do, and clicks "all clear" now and then (Leaellynasaura.tickClan).
     */
    public static class Sentry extends Goal {
        private final Leaellynasaura leael;
        private int ticks;
        private float lookYaw;

        public Sentry(Leaellynasaura leael) {
            this.leael = leael;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.leael.isSentry() && idle(this.leael) && !this.leael.isHungry() && this.leael.getRandom().nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.leael.isSentry() && idle(this.leael) && this.ticks < 400;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.lookYaw = this.leael.getYRot();
            this.leael.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.leael.setAlertLevel(Math.max(this.leael.getAlertLevel(), 0.55F));
            if (this.ticks % 40 == 0) this.lookYaw = this.leael.getYRot() + (this.leael.getRandom().nextFloat() - 0.5F) * 220.0F;
            float r = this.lookYaw * Mth.DEG_TO_RAD;
            this.leael.getLookControl().setLookAt(this.leael.getX() - Mth.sin(r) * 8.0D, this.leael.getEyeY() + 0.5D,
                    this.leael.getZ() + Mth.cos(r) * 8.0D, 12.0F, 30.0F);
            if (this.leael.wantsToLookAround() && !this.leael.isActionLocked()) {
                this.leael.playAction(this.leael.getRandom().nextBoolean() ? IndominusAction.STRETCH_NECK : IndominusAction.LOOK_AROUND);
            }
        }

        @Override
        public void stop() {
            this.ticks = 0;
        }
    }

    /** The clan follows its eldest: a wild one that has strayed more than 10 blocks from its matriarch goes back to her. */
    public static class FollowMatriarch extends Goal {
        private final Leaellynasaura leael;
        @Nullable
        private Leaellynasaura lead;
        private int repath;

        public FollowMatriarch(Leaellynasaura leael) {
            this.leael = leael;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.leael.isTame() || this.leael.isSentry() || !idle(this.leael) || this.leael.isSleeping()) return false;
            this.lead = this.leael.getMatriarch();
            return this.lead != null && this.leael.distanceToSqr(this.lead) > 10.0D * 10.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.lead != null && this.lead.isAlive() && idle(this.leael) && this.leael.distanceToSqr(this.lead) > 4.0D * 4.0D;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            if (this.lead == null || --this.repath > 0) return;
            this.repath = 15;
            double speed = this.leael.distanceToSqr(this.lead) > 20.0D * 20.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
            this.leael.getNavigation().moveTo(this.lead, speed);
        }

        @Override
        public void stop() {
            this.lead = null;
            this.leael.getNavigation().stop();
        }
    }

    /**
     * The huddle: when the clan rests (midday, a snowstorm) each goes to lie down close beside its matriarch - so they
     * sleep in a heap, tails wrapped round them, warm (Leaellynasaura heals a huddled one in the cold).
     */
    public static class Huddle extends Goal {
        private final Leaellynasaura leael;
        @Nullable
        private Leaellynasaura lead;
        private int ticks;

        public Huddle(Leaellynasaura leael) {
            this.leael = leael;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.leael.isTame() || !this.leael.isRestTime() || this.leael.isSleeping() || !idle(this.leael)) return false;
            this.lead = this.leael.getMatriarch();
            return this.lead != null && this.leael.distanceToSqr(this.lead) > 2.0D * 2.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.lead != null && this.lead.isAlive() && this.ticks < 200 && idle(this.leael)
                    && this.leael.distanceToSqr(this.lead) > 1.6D * 1.6D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            if (this.lead != null) this.leael.getNavigation().moveTo(this.lead, IndominusRex.SPEED_WALK);
        }

        @Override
        public void tick() {
            if (this.lead != null && ++this.ticks % 20 == 0) this.leael.getNavigation().moveTo(this.lead, IndominusRex.SPEED_WALK);
        }

        @Override
        public void stop() {
            this.lead = null;
            this.leael.getNavigation().stop();
        }
    }
}
