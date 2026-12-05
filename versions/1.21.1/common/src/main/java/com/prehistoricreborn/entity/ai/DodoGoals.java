package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Dodo;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The dodo's own goals: the gardener (a tamed one picks up seeds and saplings near its owner and plants them), the
 * melon rush (Ice Age: a melon is the best thing in the world), foraging for fallen fruit, berries and seeds, and the
 * fearless bird's curiosity about people.
 */
public final class DodoGoals {
    private DodoGoals() {
    }

    private static boolean idle(Dodo d) {
        return d.getBehaviourState() == IndominusState.IDLE && d.getTarget() == null && !d.isActionLocked()
                && d.getFleeFrom() == null && !d.isRetreating() && !d.isSitting() && !d.isSleeping();
    }

    private static boolean griefing(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Walks up to {@code s}, then turns to it: true once it is there, facing it. */
    private static boolean reach(Dodo d, Vec3 s, int ticks, double speed) {
        d.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
        double dx = s.x - d.getX();
        double dz = s.z - d.getZ();
        if (dx * dx + dz * dz < 1.3D * 1.3D && Math.abs(s.y - d.getY()) < 2.0D) {
            d.getNavigation().stop();
            if (!d.isFacing(s.x, s.z, 20.0F)) {
                d.turnBodyToward(s.x, s.z, 14.0F);
                return false;
            }
            return true;
        }
        if (ticks % 20 == 1) d.getNavigation().moveTo(s.x, s.y, s.z, speed);
        return false;
    }

    // =========================================================================== the gardener (tamed)

    /**
     * The dodo-tree gardener: a tamed adult near its owner (following, or wandering at home) picks up the seeds,
     * saplings, carrots and potatoes lying within 10 blocks and plants them - a crop in empty farmland, a sapling on
     * open ground (grass, dirt, podzol, moss) with room to grow - within 12 blocks of its owner (or of its home); what
     * it plants gets a bone-meal boost at once ("gizzard-sown": Temple's tambalacoque). Needs mobGriefing.
     */
    public static class Sow extends Goal {
        private final Dodo d;
        @Nullable
        private ItemEntity item;
        @Nullable
        private BlockPos spot;
        private int ticks;
        private int scan;
        private int fails;

        public Sow(Dodo d) {
            this.d = d;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Nullable
        private Vec3 centre() {
            if (this.d.isWandering() && this.d.getHome() != null) return Vec3.atCenterOf(this.d.getHome());
            LivingEntity owner = this.d.getOwner();
            return owner != null && owner.level() == this.d.level() ? owner.position() : null;
        }

        @Override
        public boolean canUse() {
            if (!this.d.isTame() || this.d.isBaby() || !IndominusConfig.dodoGardener() || !griefing(this.d.level())) return false;
            if (--this.scan > 0 || !idle(this.d)) return false;
            this.scan = 30 + this.d.getRandom().nextInt(20);
            Vec3 c = this.centre();
            if (c == null || this.d.position().distanceToSqr(c) > 16.0D * 16.0D) return false;
            ItemStack held = this.d.getHeldItem();
            if (!held.isEmpty()) {
                if (!Dodo.isPlantable(held)) return false;
                this.spot = this.findSpot(held, c);
                if (this.spot == null && ++this.fails > 6) {           // nowhere to plant it: it brings it to its owner
                    LivingEntity owner = this.d.getOwner();
                    if (owner != null) this.d.deliverHeld(owner);
                    this.d.setPlanting(false);
                    this.fails = 0;
                }
                return this.spot != null;
            }
            this.item = this.findItem(c);
            return this.item != null;
        }

        @Nullable
        private ItemEntity findItem(Vec3 c) {
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : this.d.level().getEntitiesOfClass(ItemEntity.class, this.d.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && Dodo.isPlantable(e.getItem()))) {
                if (e.position().distanceToSqr(c) > 14.0D * 14.0D) continue;
                if (this.findSpot(e.getItem(), c) == null) continue;
                double dd = this.d.distanceToSqr(e);
                if (dd < bestD) {
                    bestD = dd;
                    best = e;
                }
            }
            return best;
        }

        /** Where this can be planted, near {@code c}: empty farmland for a crop, open ground for a sapling. */
        @Nullable
        private BlockPos findSpot(ItemStack stack, Vec3 c) {
            if (!(stack.getItem() instanceof BlockItem bi)) return null;
            BlockState plant = bi.getBlock().defaultBlockState();
            Level level = this.d.level();
            boolean sapling = plant.is(BlockTags.SAPLINGS);
            BlockPos origin = BlockPos.containing(c);
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int i = 0; i < 60; i++) {
                int x = origin.getX() + this.d.getRandom().nextInt(25) - 12;
                int z = origin.getZ() + this.d.getRandom().nextInt(25) - 12;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(top - origin.getY()) > 4) continue;
                BlockPos pos = new BlockPos(x, top, z);
                if (!level.getBlockState(pos).isAir()) continue;
                BlockState below = level.getBlockState(pos.below());
                if (sapling) {
                    if (!(below.is(BlockTags.DIRT) && !below.is(Blocks.FARMLAND)) || !roomToGrow(level, pos)) continue;
                } else if (!below.is(Blocks.FARMLAND)) {
                    continue;
                }
                if (!plant.canSurvive(level, pos)) continue;
                double dd = this.d.position().distanceToSqr(Vec3.atCenterOf(pos)) + 0.3D * Vec3.atCenterOf(pos).distanceToSqr(c);
                if (dd < bestD) {
                    bestD = dd;
                    best = pos;
                }
            }
            return best;
        }

        /** No tree, sapling or wall right beside it, open sky above. */
        private static boolean roomToGrow(Level level, BlockPos pos) {
            if (!level.canSeeSky(pos)) return false;
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 1, 2))) {
                if (p.equals(pos)) continue;
                BlockState s = level.getBlockState(p);
                if (s.is(BlockTags.SAPLINGS) || s.is(BlockTags.LOGS) || s.isSolid()) return false;
            }
            return true;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.d.setPlanting(this.item != null || this.spot != null);
        }

        @Override
        public boolean canContinueToUse() {
            if (!idle(this.d) && this.d.getBehaviourState() != IndominusState.IDLE) return false;
            if (this.d.getTarget() != null || this.d.getFleeFrom() != null || this.d.isSitting() || this.ticks > 300) return false;
            if (this.item != null) return this.item.isAlive();
            return this.spot != null && this.d.level().getBlockState(this.spot).isAir();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.d.claimState();
            if (this.item != null) {
                if (reach(this.d, this.item.position(), this.ticks, IndominusRex.SPEED_WALK)) {
                    this.d.pickUp(this.item, 1);
                    this.d.playAction(IndominusAction.CHEW);
                    ModLog.debug("{} picks up {} to plant", ModLog.who(this.d), this.d.getHeldItem());
                    Vec3 c = this.centre();
                    this.item = null;
                    this.spot = c == null ? null : this.findSpot(this.d.getHeldItem(), c);
                    this.ticks = 0;
                }
                return;
            }
            if (this.spot == null) return;
            if (reach(this.d, Vec3.atBottomCenterOf(this.spot), this.ticks, IndominusRex.SPEED_WALK)) this.plant();
        }

        private void plant() {
            BlockPos pos = this.spot;
            ItemStack held = this.d.getHeldItem();
            this.spot = null;
            if (pos == null || !(held.getItem() instanceof BlockItem bi)) return;
            Level level = this.d.level();
            BlockState plant = bi.getBlock().defaultBlockState();
            if (!level.getBlockState(pos).isAir() || !plant.canSurvive(level, pos)) return;
            level.setBlock(pos, plant, 3);
            this.d.playAction(IndominusAction.EGG_NUDGE);                    // pressed in with the beak
            this.d.playSound(com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(plant, level, pos, this.d).getPlaceSound(), 0.8F, 1.0F);
            ItemStack rest = held.copy();
            rest.shrink(1);
            this.d.setHeldItem(rest);
            boolean sprouted = IndominusConfig.dodoGizzardSown() && BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
            if (sprouted) level.levelEvent(1505, pos, 15);
            this.d.countPlanted();
            this.fails = 0;
            if (rest.isEmpty()) this.d.setPlanting(false);
            ModLog.info("{} plants {} at {}{}", ModLog.who(this.d), held.getHoverName().getString(), pos.toShortString(),
                    sprouted ? " - it sprouts at once" : "");
        }

        @Override
        public void stop() {
            this.item = null;
            this.spot = null;
            this.d.getNavigation().stop();
            if (!Dodo.isPlantable(this.d.getHeldItem())) this.d.setPlanting(false);
        }
    }

    // =========================================================================== the melon rush (Ice Age)

    /**
     * A melon! A melon slice lying about or a melon block within 20 blocks and it rushes it (the whole wild flock comes
     * too, flapping and honking - "the last three melons"); a slice it gobbles; a melon block a wild one pecks to pieces
     * (mobGriefing: four pecks and it bursts into slices, which the flock then fights over). A tamed one never touches a
     * melon block (your farm is safe) - only slices.
     */
    public static class MelonRush extends Goal {
        private final Dodo d;
        @Nullable
        private ItemEntity slice;
        @Nullable
        private BlockPos melon;
        private int ticks;
        private int pecks;
        private int scan;

        public MelonRush(Dodo d) {
            this.d = d;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.dodoMelonCraze() || --this.scan > 0 || !idle(this.d) || this.d.isCarrying()) return false;
            this.scan = 20 + this.d.getRandom().nextInt(20);
            if (this.d.isTame()) {
                LivingEntity owner = this.d.getOwner();
                if (this.d.isFollowing() && (owner == null || this.d.distanceToSqr(owner) > 10.0D * 10.0D)) return false;
            } else if (!this.d.wantsFood() && this.d.getRandom().nextInt(3) != 0) {
                return false;                                            // (a full dodo still can't resist, now and then)
            }
            this.slice = null;
            this.melon = null;
            double bestD = 20.0D * 20.0D;
            for (ItemEntity e : this.d.level().getEntitiesOfClass(ItemEntity.class, this.d.getBoundingBox().inflate(20.0D, 4.0D, 20.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && e.getItem().is(Items.MELON_SLICE))) {
                double dd = this.d.distanceToSqr(e);
                if (dd < bestD) {
                    bestD = dd;
                    this.slice = e;
                }
            }
            if (this.slice == null && !this.d.isTame() && griefing(this.d.level())) this.melon = this.findMelon();
            return this.slice != null || this.melon != null;
        }

        @Nullable
        private BlockPos findMelon() {
            BlockPos origin = this.d.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-12, -2, -12), origin.offset(12, 2, 12))) {
                if (!this.d.level().getBlockState(p).is(Blocks.MELON)) continue;
                double dd = p.distSqr(origin);
                if (dd < bestD) {
                    bestD = dd;
                    best = p.immutable();
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.pecks = 0;
            this.d.wingDisplay(25, true);
            if (!this.d.isTame()) {
                for (Dodo mate : this.d.packmates(Dodo.class, 12.0D)) {       // the whole flock wants it
                    if (!mate.isTame() && mate.getTarget() == null && mate.getFleeFrom() == null && !mate.isSleeping()) {
                        Vec3 s = this.slice != null ? this.slice.position() : Vec3.atCenterOf(this.melon);
                        mate.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_TROT);
                    }
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            if (this.d.getTarget() != null || this.d.getFleeFrom() != null || this.d.isSitting() || this.ticks > 400) return false;
            if (this.slice != null) return this.slice.isAlive();
            return this.melon != null && this.d.level().getBlockState(this.melon).is(Blocks.MELON);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.d.claimState();
            if (this.slice != null) {
                if (reach(this.d, this.slice.position(), this.ticks, IndominusRex.SPEED_TROT)) {
                    this.d.pickUp(this.slice, 1);                            // (onPickedUp: gobbled, and the squabble)
                    this.slice = null;
                }
                return;
            }
            if (this.melon == null) return;
            Vec3 s = Vec3.atBottomCenterOf(this.melon);
            if (!reach(this.d, s, this.ticks, IndominusRex.SPEED_TROT)) return;
            if (this.ticks % 12 != 0) return;
            this.d.playAction(IndominusAction.BITE);                            // peck
            this.d.level().levelEvent(2001, this.melon, net.minecraft.world.level.block.Block.getId(Blocks.MELON.defaultBlockState()));
            if (++this.pecks >= 4) {
                this.d.level().destroyBlock(this.melon, true, this.d);           // it bursts into slices
                this.d.squabble();
                ModLog.info("{} pecks a melon to pieces at {}", ModLog.who(this.d), this.melon.toShortString());
                this.melon = null;
            }
        }

        @Override
        public void stop() {
            this.slice = null;
            this.melon = null;
            this.d.getNavigation().stop();
        }
    }

    // =========================================================================== foraging

    /**
     * Pecking about: hungry (or now and then for a nibble) it eats fruit, berries and seeds lying about, picks the
     * berries off a sweet berry bush (the bush stays) and pecks the seeds out of the grass (mobGriefing: the grass goes).
     */
    public static class Forage extends Goal {
        private final Dodo d;
        @Nullable
        private BlockPos plant;
        @Nullable
        private ItemEntity food;
        private int ticks;
        private int eatTicks;
        private int scan;

        public Forage(Dodo d) {
            this.d = d;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.scan > 0) return false;
            this.scan = 30 + this.d.getRandom().nextInt(30);
            boolean hungry = this.d.wantsFood() || this.d.needsHealing();
            if (!hungry && this.d.getRandom().nextInt(5) != 0) return false;
            if (!idle(this.d) || this.d.isCarrying()) return false;
            if (this.d.isTame()) {
                LivingEntity owner = this.d.getOwner();
                if (this.d.isFollowing() && (owner == null || this.d.distanceToSqr(owner) > 10.0D * 10.0D)) return false;
            }
            this.food = this.findFood();
            this.plant = this.food == null ? this.findPlant() : null;
            return this.food != null || this.plant != null;
        }

        @Nullable
        private ItemEntity findFood() {
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : this.d.level().getEntitiesOfClass(ItemEntity.class, this.d.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && this.d.isFood(e.getItem())
                            && !(this.d.isTame() && Dodo.isPlantable(e.getItem())))) {    // (a tamed one plants those)
                double dd = this.d.distanceToSqr(e);
                if (dd < bestD) {
                    bestD = dd;
                    best = e;
                }
            }
            return best;
        }

        private static int appeal(BlockState state) {
            if (state.is(Blocks.SWEET_BERRY_BUSH)) return state.getValue(SweetBerryBushBlock.AGE) >= 2 ? 8 : 0;
            if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)) return 5;
            if (state.is(Blocks.FERN)) return 3;
            return 0;
        }

        @Nullable
        private BlockPos findPlant() {
            BlockPos origin = this.d.blockPosition();
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                int dx = this.d.getRandom().nextInt(17) - 8;
                int dz = this.d.getRandom().nextInt(17) - 8;
                int top = this.d.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin.getX() + dx, origin.getZ() + dz);
                if (Math.abs(top - origin.getY()) > 3) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(origin.getX() + dx, top + dy, origin.getZ() + dz);
                    BlockState st = this.d.level().getBlockState(p);
                    if (st.is(Blocks.SWEET_BERRY_BUSH) && !griefing(this.d.level())) continue;   // (no berry picking without mobGriefing)
                    int score = appeal(st) * 4 - (Math.abs(dx) + Math.abs(dz)) / 4;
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
        }

        @Override
        public boolean canContinueToUse() {
            if (this.d.getTarget() != null || this.d.getFleeFrom() != null || this.d.isSitting()) return false;
            if (this.food != null && !this.food.isAlive()) return false;
            if (this.plant != null && this.eatTicks == 0 && appeal(this.d.level().getBlockState(this.plant)) <= 0) return false;
            IndominusState s = this.d.getBehaviourState();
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
            this.d.claimState();
            Vec3 s = this.spot();
            if (s == null) return;
            if (this.eatTicks == 0) {
                this.d.getLookControl().setLookAt(s.x, s.y, s.z, 30.0F, 40.0F);
                double dx = s.x - this.d.getX();
                double dz = s.z - this.d.getZ();
                if (dx * dx + dz * dz < 1.5D * 1.5D && Math.abs(s.y - this.d.getY()) < 2.0D) {
                    this.d.getNavigation().stop();
                    Vec3 bite = this.plant != null ? this.d.feedTarget().bitePointOf(this.plant) : s.add(0.0D, 0.1D, 0.0D);
                    if (!this.d.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;
                    if (!this.d.isFacing(bite.x, bite.z, 15.0F)) {
                        this.d.turnBodyToward(bite.x, bite.z, 12.0F);
                    } else {
                        this.d.setBehaviourState(IndominusState.FEED);
                        if (this.plant != null) this.d.feedTarget().setPlant(this.plant);
                        else this.d.feedTarget().set(bite, FeedingCycle.Style.GRAZE);
                        this.eatTicks = 1;
                    }
                } else if (this.ticks % 20 == 1) {
                    this.d.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.eatTicks++;
            this.d.getNavigation().stop();
            int event = FeedingCycle.eventAt(this.eatTicks - 1);
            if (event == 1) this.d.playAction(IndominusAction.TEAR);
            if (event == 3) {
                this.d.playAction(IndominusAction.SWALLOW);
                this.eat();
            }
        }

        private void eat() {
            Level level = this.d.level();
            if (this.food != null) {
                if (!this.food.isAlive()) return;
                ItemStack rest = this.food.getItem().copy();
                boolean melon = rest.is(Items.MELON_SLICE);
                rest.shrink(1);
                if (rest.isEmpty()) this.food.discard();
                else this.food.setItem(rest);
                this.d.onAte();
                if (melon) this.d.squabble();
                return;
            }
            if (this.plant == null) return;
            BlockState st = level.getBlockState(this.plant);
            if (appeal(st) <= 0) return;
            if (st.is(Blocks.SWEET_BERRY_BUSH)) {
                if (!griefing(level)) return;                                 // (picking the berries changes the bush: mobGriefing, as a fox)
                level.setBlock(this.plant, st.setValue(SweetBerryBushBlock.AGE, 1), 2);    // the berries picked, the bush left
                this.d.playSound(net.minecraft.sounds.SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.7F, 1.1F);
            } else if (griefing(level)) {
                level.destroyBlock(this.plant, false, this.d);
            }
            this.d.onAte();
        }

        @Override
        public void stop() {
            this.d.feedTarget().clear();
            if (this.d.getBehaviourState() == IndominusState.FEED) this.d.setBehaviourState(IndominusState.IDLE);
            this.d.getNavigation().stop();
            this.food = null;
            this.plant = null;
        }
    }

    // =========================================================================== fearless curiosity

    /**
     * Fearless (it never learned to fear people): now and then a wild one waddles up to a player nearby, stops a step
     * away, cocks its head and looks them over - and if they hold out food it flaps its wings and honks.
     */
    public static class Curious extends Goal {
        private final Dodo d;
        @Nullable
        private Player player;
        private int ticks;

        public Curious(Dodo d) {
            this.d = d;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.d.isTame() || !IndominusConfig.dodoNaive() || !idle(this.d) || this.d.getRandom().nextInt(200) != 0) return false;
            this.player = this.d.level().getNearestPlayer(this.d.getX(), this.d.getY(), this.d.getZ(), 12.0D,
                    e -> e instanceof Player p && !p.isSpectator() && e.isAlive());
            return this.player != null && this.d.distanceToSqr(this.player) > 2.5D * 2.5D;
        }

        @Override
        public void start() {
            this.ticks = 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.player != null && this.player.isAlive() && this.ticks < 160 && this.d.getTarget() == null
                    && this.d.getFleeFrom() == null && this.d.getBehaviourState() == IndominusState.IDLE;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.player == null) return;
            this.d.getLookControl().setLookAt(this.player, 30.0F, 30.0F);
            if (this.d.distanceToSqr(this.player) > 2.2D * 2.2D) {
                if (this.ticks % 20 == 1) this.d.getNavigation().moveTo(this.player, IndominusRex.SPEED_WALK);
                return;
            }
            this.d.getNavigation().stop();
            if (!this.d.isPeering()) {
                this.d.peerAt(this.player, 50 + this.d.getRandom().nextInt(40));
                boolean food = this.d.isFood(this.player.getMainHandItem()) || this.d.isFood(this.player.getOffhandItem());
                if (food) this.d.wingDisplay(30, true);
                else if (this.d.getRandom().nextInt(3) == 0) this.d.playAction(IndominusAction.CHIRP);
            }
        }

        @Override
        public void stop() {
            this.player = null;
            this.d.getNavigation().stop();
        }
    }
}
