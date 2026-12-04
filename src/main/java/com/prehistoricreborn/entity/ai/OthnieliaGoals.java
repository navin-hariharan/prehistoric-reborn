package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Othnielia;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Othnielia's own goals: gleaning (low plants, and the seeds and leaves the giants knock loose round their feet),
 * keeping to the giants (the sauropods, the Stegosaurus), the herd's sentinel, and the night watch over its sleeping
 * owner.
 */
public final class OthnieliaGoals {
    private OthnieliaGoals() {
    }

    private static boolean idle(Othnielia o) {
        return o.getBehaviourState() == IndominusState.IDLE && o.getTarget() == null && !o.isActionLocked()
                && o.getFleeFrom() == null && !o.isRetreating() && !o.isSitting();
    }

    /**
     * Gleaning: hungry (or hurt, or now and then for a nibble) it looks for food - seeds, saplings, fruit and fronds lying
     * on the ground first (what a sauropod's trampling and its crashing through the canopy shake loose), then ferns, grass,
     * moss and roots; near a giant it feeds round the giant's feet (those plants count for more). It crops a mouthful
     * and chews it, then swallows. mobGriefing decides whether the plant goes.
     */
    public static class Glean extends Goal {
        private final Othnielia o;
        @Nullable
        private BlockPos plant;
        @Nullable
        private ItemEntity food;
        private int ticks;
        private int eatTicks;
        private int scanCooldown;

        public Glean(Othnielia o) {
            this.o = o;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 30 + this.o.getRandom().nextInt(30);
            boolean hungry = this.o.wantsFood() || this.o.needsHealing();
            if (!hungry && this.o.getRandom().nextInt(5) != 0) return false;
            if (!idle(this.o) || this.o.isCarrying() || this.o.isOnNightWatch()) return false;
            if (this.o.isSentinel() && !this.o.isHungry()) return false;               // the sentinel keeps watch
            if (this.o.isTame()) {
                LivingEntity owner = this.o.getOwner();
                if (this.o.isFollowing() && (owner == null || this.o.distanceToSqr(owner) > 10.0D * 10.0D)) return false;
            }
            this.food = this.findFood();
            this.plant = this.food == null ? this.findPlant() : null;
            return this.food != null || this.plant != null;
        }

        @Nullable
        private ItemEntity findFood() {
            List<ItemEntity> items = this.o.level().getEntitiesOfClass(ItemEntity.class, this.o.getBoundingBox().inflate(12.0D, 3.0D, 12.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && this.o.isFood(e.getItem()));
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : items) {
                double d = this.o.distanceToSqr(e);
                if (d < bestD) {
                    bestD = d;
                    best = e;
                }
            }
            return best;
        }

        private static int appeal(BlockState state) {
            if (state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) return 7;
            if (state.is(Blocks.TALL_GRASS) || state.is(Blocks.SHORT_GRASS)) return 6;
            if (state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.HANGING_ROOTS)) return 5;
            if (state.is(Blocks.MOSS_CARPET) || state.is(Blocks.AZALEA)) return 4;
            if (state.is(BlockTags.SMALL_FLOWERS)) return 3;
            if (state.is(Blocks.GRASS_BLOCK)) return 1;
            return 0;
        }

        @Nullable
        private BlockPos findPlant() {
            BlockPos origin = this.o.blockPosition();
            HerbivoreDinosaur giant = IndominusConfig.othnGiantFollower() && !this.o.isTame() ? this.o.nearestGiant(14.0D) : null;
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                int dx = this.o.getRandom().nextInt(21) - 10;
                int dz = this.o.getRandom().nextInt(21) - 10;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int top = this.o.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(top - origin.getY()) > 3) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(x, top + dy, z);
                    int score = appeal(this.o.level().getBlockState(p));
                    if (score <= 0) continue;
                    score = score * 4 - (Math.abs(dx) + Math.abs(dz)) / 4;
                    if (giant != null) {                                       // round the giant's feet (but not under them)
                        double gd = Math.sqrt(giant.distanceToSqr(Vec3.atCenterOf(p)));
                        double feet = giant.getBbWidth() * 0.5D + 1.0D;
                        if (gd < feet) continue;
                        if (gd < feet + 5.0D) score += 6;
                    }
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
            if (s != null) this.o.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            if (this.o.getTarget() != null || this.o.getFleeFrom() != null || this.o.isSitting() || this.o.isOnNightWatch()) return false;
            if (this.food != null && !this.food.isAlive()) return false;
            if (this.plant != null && this.eatTicks == 0 && appeal(this.o.level().getBlockState(this.plant)) <= 0) return false;
            IndominusState s = this.o.getBehaviourState();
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
            this.o.claimState();
            Vec3 s = this.spot();
            if (s == null) return;
            this.o.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
            double dx = s.x - this.o.getX();
            double dz = s.z - this.o.getZ();
            if (this.eatTicks == 0) {
                if (dx * dx + dz * dz < 1.6D * 1.6D && Math.abs(s.y - this.o.getY()) < 2.0D) {
                    this.o.getNavigation().stop();
                    Vec3 bite = this.plant != null ? this.o.feedTarget().bitePointOf(this.plant) : s.add(0.0D, 0.1D, 0.0D);
                    if (!this.o.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;
                    if (!this.o.isFacing(bite.x, bite.z, 15.0F)) {
                        this.o.turnBodyToward(bite.x, bite.z, 12.0F);
                    } else {
                        this.o.setBehaviourState(IndominusState.FEED);
                        if (this.plant != null) this.o.feedTarget().setPlant(this.plant);
                        else this.o.feedTarget().set(bite, FeedingCycle.Style.GRAZE);
                        this.eatTicks = 1;
                    }
                } else if (this.ticks % 20 == 0) {
                    this.o.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.eatTicks++;
            this.o.getNavigation().stop();
            int event = FeedingCycle.eventAt(this.eatTicks - 1);
            if (event == 1) this.o.playAction(IndominusAction.TEAR);
            if (event == 2) this.o.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.o.playAction(IndominusAction.SWALLOW);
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
                ModLog.debug("{} gleans {}", ModLog.who(this.o), this.food.getItem());
                this.o.onAte();
                return;
            }
            if (this.plant == null) return;
            BlockState st = this.o.level().getBlockState(this.plant);
            if (appeal(st) <= 0) return;
            if (this.o.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                if (st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.ROOTED_DIRT)) {
                    this.o.level().levelEvent(2001, this.plant, Block.getId(st));
                    this.o.level().setBlock(this.plant, Blocks.DIRT.defaultBlockState(), 2);
                } else {
                    this.o.level().destroyBlock(this.plant, false, this.o);
                }
            }
            this.o.onAte();
        }

        @Override
        public void stop() {
            this.o.feedTarget().clear();
            if (this.o.getBehaviourState() == IndominusState.FEED) this.o.setBehaviourState(IndominusState.IDLE);
            this.o.getNavigation().stop();
            this.food = null;
            this.plant = null;
        }
    }

    /**
     * Keeping to the giants: a wild one with no sauropod (or Stegosaurus) near goes to the nearest within 48 blocks and
     * stays a few blocks off its flank - beside it, never in front of its feet; its herd follows (PetPackGoal).
     */
    public static class FollowGiants extends Goal {
        private final Othnielia o;
        @Nullable
        private HerbivoreDinosaur giant;
        private int repath;
        private int cooldown;
        private int ticks;

        public FollowGiants(Othnielia o) {
            this.o = o;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--this.cooldown > 0) return false;
            this.cooldown = 40 + this.o.getRandom().nextInt(40);
            if (!IndominusConfig.othnGiantFollower() || this.o.isTame() || !idle(this.o)) return false;
            HerbivoreDinosaur g = this.o.nearestGiant(48.0D);
            if (g == null) return false;
            double d = this.o.distanceTo(g);
            if (d < g.getBbWidth() * 0.5D + 9.0D) return false;            // close enough already
            this.giant = g;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.giant != null && this.giant.isAlive() && idle(this.o) && this.ticks < 400
                    && this.o.distanceTo(this.giant) > this.giant.getBbWidth() * 0.5D + 5.0D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.repath = 0;
            ModLog.debug("{} goes to keep near {}", ModLog.who(this.o), ModLog.who(this.giant));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.giant == null || --this.repath > 0) return;
            this.repath = 20;
            // beside it: off its flank, on the side it is coming from
            float yaw = this.giant.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 fwd = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
            Vec3 side = new Vec3(-fwd.z, 0.0D, fwd.x);
            if (side.dot(this.o.position().subtract(this.giant.position())) < 0.0D) side = side.scale(-1.0D);
            Vec3 to = this.giant.position().add(side.scale(this.giant.getBbWidth() * 0.5D + 4.0D)).add(fwd.scale(-1.0D));
            double speed = this.o.distanceTo(this.giant) > 20.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
            this.o.getNavigation().moveTo(to.x, to.y, to.z, speed);
        }

        @Override
        public void stop() {
            this.giant = null;
            this.o.getNavigation().stop();
        }
    }

    /**
     * The herd's sentinel: it stops, stands tall and turns its head about (stretching its neck up now and then) while
     * the others feed; it sees much further than they do (Othnielia.tickHerd), and its alarm warns the giants too.
     */
    public static class Sentinel extends Goal {
        private final Othnielia o;
        private int ticks;
        private float lookYaw;

        public Sentinel(Othnielia o) {
            this.o = o;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.o.isSentinel() && idle(this.o) && !this.o.isHungry() && this.o.getRandom().nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.o.isSentinel() && idle(this.o) && this.ticks < 400;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.lookYaw = this.o.getYRot();
            this.o.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            look(this.o, this.ticks, this);
        }

        float lookYaw() {
            return this.lookYaw;
        }

        void setLookYaw(float y) {
            this.lookYaw = y;
        }

        @Override
        public void stop() {
            this.ticks = 0;
        }
    }

    /** Standing tall and scanning about (the sentinel, the night watch). */
    static void look(Othnielia o, int ticks, Sentinel s) {
        o.setAlertLevel(Math.max(o.getAlertLevel(), 0.6F));
        if (ticks % 40 == 0) s.setLookYaw(o.getYRot() + (o.getRandom().nextFloat() - 0.5F) * 220.0F);
        float r = s.lookYaw() * Mth.DEG_TO_RAD;
        o.getLookControl().setLookAt(o.getX() - Mth.sin(r) * 8.0D, o.getEyeY() + 0.6D, o.getZ() + Mth.cos(r) * 8.0D, 12.0F, 30.0F);
        if (o.wantsToLookAround() && !o.isActionLocked()) {
            o.playAction(o.getRandom().nextBoolean() ? IndominusAction.STRETCH_NECK : IndominusAction.LOOK_AROUND);
        }
    }

    /**
     * The night watch: its owner asleep nearby, it goes and stands by the bed, awake, scanning about (its companion tick
     * wakes the owner if a monster comes).
     */
    public static class NightWatch extends Goal {
        private final Othnielia o;
        private final Sentinel scan;
        private int ticks;

        public NightWatch(Othnielia o) {
            this.o = o;
            this.scan = new Sentinel(o);
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.o.isOnNightWatch() && !this.o.isSitting() && this.o.getTarget() == null && this.o.getFleeFrom() == null
                    && this.o.getOwner() instanceof Player;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.ticks = 0;
            if (this.o.isSleeping()) this.o.wakeUp();
            if (this.o.getBehaviourState() != IndominusState.IDLE) this.o.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (!(this.o.getOwner() instanceof Player p)) return;
            if (this.o.distanceToSqr(p) > 4.0D * 4.0D) {
                if (this.ticks % 20 == 1) this.o.getNavigation().moveTo(p, IndominusRex.SPEED_WALK);
                return;
            }
            this.o.getNavigation().stop();
            look(this.o, this.ticks, this.scan);
        }

        @Override
        public void stop() {
            this.o.getNavigation().stop();
        }
    }
}
