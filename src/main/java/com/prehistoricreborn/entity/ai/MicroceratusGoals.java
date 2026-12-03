package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Microceratus;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Microceratus' own goals: keeping still in the undergrowth after the herd scatters, running rings round its owner's
 * attacker (the decoy), sniffing out berries and mushrooms for its owner (foraging), and cropping plants (it eats ferns,
 * grass, flowers and berries - never meat).
 */
public final class MicroceratusGoals {
    private MicroceratusGoals() {
    }

    private static boolean idle(Microceratus m) {
        return m.getTarget() == null && m.getFleeFrom() == null && !m.isSitting() && !m.isRetreating() && !m.isActionLocked()
                && m.getBehaviourState() == IndominusState.IDLE;
    }

    /**
     * Hiding: after a scatter that ended in tall grass, ferns, a bush or flowers it crouches there and keeps still for
     * a while (a hunter can't pick it out from more than a few blocks: Microceratus.isQuarryFor). Come right up to it
     * - or a hunter does - and it bolts again.
     */
    public static class Hide extends Goal {
        private final Microceratus micro;

        public Hide(Microceratus micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.micro.isHiding() && !this.micro.isSitting() && this.micro.getFleeFrom() == null && this.micro.getTarget() == null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.micro.getNavigation().stop();
            IndominusState s = this.micro.getBehaviourState();
            if (s == IndominusState.IDLE || s == IndominusState.ALERT) this.micro.setBehaviourState(IndominusState.REST);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.micro.getNavigation().stop();
            if (this.micro.getBehaviourState() == IndominusState.REST) this.micro.claimState();
            if (this.micro.tickCount % 10 != 0) return;
            // found: someone walking right up to it, or a hunter on top of it - it bolts again
            Player p = this.micro.level().getNearestPlayer(this.micro, 2.5D);
            if (p != null && !p.isCreative() && !p.isSpectator() && !p.isShiftKeyDown() && !this.micro.isTame()) {
                this.micro.scatterHerd(p, 80);
                return;
            }
            IndominusRex rex = this.micro.bigPredatorInSight(4.0D);
            if (rex != null && !rex.isHerbivore()) this.micro.scatterHerd(rex, 120);
        }

        @Override
        public void stop() {
            if (this.micro.getBehaviourState() == IndominusState.REST) this.micro.setBehaviourState(IndominusState.IDLE);
            if (this.micro.getFleeFrom() == null && this.micro.getTarget() == null && !this.micro.isSitting()) return;
            this.micro.stopHiding();
        }
    }

    /**
     * The decoy: a tamed one doesn't fight what attacks its owner - it runs rings round it at full tilt, chirping, and
     * dodges most of its blows (Microceratus.hurt). Now and then the attacker loses patience and turns on the little
     * pest instead of its owner - with two or more of them circling it almost always does.
     */
    public static class Decoy extends Goal {
        private final Microceratus micro;
        private float angle;
        private int dir;
        private int ticks;

        public Decoy(Microceratus micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.micro.isTame() && !this.micro.isBaby() && !this.micro.isSitting() && this.micro.getDecoyTarget() != null
                    && this.micro.getHealth() > this.micro.getMaxHealth() * 0.35F;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity t = this.micro.getDecoyTarget();
            return this.canUse() && t != null && this.micro.distanceToSqr(t) < 24.0D * 24.0D;
        }

        @Override
        public void start() {
            LivingEntity t = this.micro.getDecoyTarget();
            if (t == null) return;
            this.angle = (float) Math.atan2(this.micro.getZ() - t.getZ(), this.micro.getX() - t.getX());
            this.dir = this.micro.getRandom().nextBoolean() ? 1 : -1;
            this.ticks = 0;
            this.micro.stopHiding();
            if (this.micro.getBehaviourState() != IndominusState.IDLE) this.micro.setBehaviourState(IndominusState.IDLE);
            this.micro.setDecoying(true);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.micro.getDecoyTarget();
            if (t == null) return;
            this.ticks++;
            double r = 2.2D + t.getBbWidth() * 0.8D;
            double d = Math.sqrt(this.micro.distanceToSqr(t));
            if (d < r + 1.5D) this.angle += this.dir * 0.22F;            // round and round once it's close
            if (this.micro.getRandom().nextInt(80) == 0) this.dir = -this.dir;   // a sudden change of direction
            Vec3 g = new Vec3(t.getX() + Math.cos(this.angle) * r, t.getY(), t.getZ() + Math.sin(this.angle) * r);
            if (this.ticks % 4 == 0 || this.micro.getNavigation().isDone()) {
                this.micro.getNavigation().moveTo(g.x, g.y, g.z, IndominusRex.SPEED_RUN * 1.1D);
            }
            this.micro.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (this.ticks % 40 == 10) this.micro.call(false);           // taunting chirps
            if (this.ticks % 20 != 0 || !(t instanceof Mob mob)) return;
            LivingEntity owner = this.micro.getOwner();
            if (owner == null || mob.getTarget() == this.micro) return;
            if (mob.getTarget() != owner && mob.getTarget() != null && !this.micro.isFriend(mob.getTarget())) return;
            int decoys = 1;
            for (Microceratus mate : this.micro.packmates(Microceratus.class, 12.0D)) if (mate.isDecoying() && mate.getDecoyTarget() == t) decoys++;
            if (decoys >= 2 && this.micro.getRandom().nextInt(2) == 0 || this.micro.getRandom().nextInt(5) == 0) {
                mob.setTarget(this.micro);
                ModLog.debug("{} lures {} off its owner ({} decoys)", ModLog.who(this.micro), ModLog.who(mob), decoys);
            }
        }

        @Override
        public void stop() {
            this.micro.setDecoying(false);
            this.micro.getNavigation().stop();
            if (this.micro.getHealth() <= this.micro.getMaxHealth() * 0.35F && this.micro.getDecoyTarget() != null) {
                this.micro.flee(this.micro.getDecoyTarget(), 100);         // badly hurt: it gives up and runs
                this.micro.endDecoy();
            }
        }
    }

    /**
     * Foraging: a tamed one following its owner stops now and then to sniff the air, then trots off to the ripe berry
     * bush, glow berries, mushroom (or, now and then, wild flower) it found nearby, harvests it and carries it back in
     * its beak (PetFetchGoal hands it over at its owner's feet).
     */
    public static class Forage extends Goal {
        private final Microceratus micro;
        @Nullable
        private BlockPos spot;
        private int ticks;
        private int sniff;

        public Forage(Microceratus micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.micro.canForage() || !idle(this.micro) || this.micro.getRandom().nextInt(20) != 0) return false;
            LivingEntity owner = this.micro.getOwner();
            if (owner == null || this.micro.distanceToSqr(owner) > 12.0D * 12.0D) return false;
            this.spot = this.find();
            this.micro.foraged(this.spot != null);
            return this.spot != null;
        }

        @Nullable
        private BlockPos find() {
            BlockPos origin = this.micro.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            boolean flowers = this.micro.getRandom().nextInt(4) == 0;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 2, 10))) {
                BlockState st = this.micro.level().getBlockState(p);
                if (st.isAir()) continue;
                if (!flowers && st.is(BlockTags.SMALL_FLOWERS)) continue;
                if (this.micro.harvest(p, true) == null) continue;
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
            this.sniff = 20;
            this.micro.getNavigation().stop();
            this.micro.playAction(IndominusAction.SNIFF);
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && this.ticks < 300 && this.micro.getTarget() == null && this.micro.getFleeFrom() == null
                    && !this.micro.isSitting() && !this.micro.isCarrying() && !this.micro.isDecoying();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.spot == null) return;
            this.ticks++;
            Vec3 c = Vec3.atCenterOf(this.spot);
            this.micro.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 40.0F);
            if (this.sniff > 0) {                                        // nose up, sniffing, before it sets off
                this.sniff--;
                return;
            }
            double dx = c.x - this.micro.getX();
            double dz = c.z - this.micro.getZ();
            double dy = this.spot.getY() - this.micro.getY();
            if (dx * dx + dz * dz > 1.3D * 1.3D || dy < -1.5D || dy > 2.0D) {
                if (this.ticks % 15 == 1 || this.micro.getNavigation().isDone()) {
                    this.micro.getNavigation().moveTo(c.x, this.spot.getY(), c.z, IndominusRex.SPEED_TROT);
                }
                return;
            }
            this.micro.getNavigation().stop();
            if (this.micro.isActionLocked()) return;
            ItemStack got = this.micro.harvest(this.spot, false);
            this.micro.playAction(IndominusAction.TEAR);
            if (got != null && !got.isEmpty()) {
                this.micro.setHeldItem(got);
                ModLog.debug("{} forages {} for its owner", ModLog.who(this.micro), got);
            }
            this.spot = null;
        }

        @Override
        public void stop() {
            this.spot = null;
            this.micro.getNavigation().stop();
        }
    }

    /**
     * Cropping: hungry (or now and then for a nibble) it trots to a fern, a tuft of grass, a flower or a ripe berry
     * bush close by, puts its head down and crops it with its beak (FEED, chewing), then swallows. The bush is
     * stripped, the plant eaten (mobGriefing permitting) - hunger gone, a little health back.
     */
    public static class Nibble extends Goal {
        private final Microceratus micro;
        @Nullable
        private BlockPos plant;
        private int ticks;
        private int eatTicks;
        private int scanCooldown = 40;

        public Nibble(Microceratus micro) {
            this.micro = micro;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private static int appeal(BlockState st) {
            if (st.getBlock() instanceof SweetBerryBushBlock) return st.getValue(SweetBerryBushBlock.AGE) >= 2 ? 8 : 0;
            if (st.is(Blocks.FERN) || st.is(Blocks.LARGE_FERN)) return 7;
            if (st.is(Blocks.SHORT_GRASS) || st.is(Blocks.TALL_GRASS)) return 5;
            if (st.is(BlockTags.SMALL_FLOWERS) && !st.is(Blocks.WITHER_ROSE)) return 4;
            return 0;
        }

        @Override
        public boolean canUse() {
            if (--this.scanCooldown > 0) return false;
            this.scanCooldown = 40 + this.micro.getRandom().nextInt(40);
            if (!this.micro.wantsFood() && !this.micro.needsHealing() && this.micro.getRandom().nextInt(8) != 0) return false;
            if (!idle(this.micro) || this.micro.isHiding() || this.micro.isCarrying() || this.micro.isDecoying()) return false;
            this.plant = this.find();
            return this.plant != null;
        }

        @Nullable
        private BlockPos find() {
            BlockPos origin = this.micro.blockPosition();
            BlockPos best = null;
            int bestScore = 0;
            for (int i = 0; i < 40; i++) {
                BlockPos p = origin.offset(this.micro.getRandom().nextInt(13) - 6, this.micro.getRandom().nextInt(3) - 1,
                        this.micro.getRandom().nextInt(13) - 6);
                int score = appeal(this.micro.level().getBlockState(p));
                if (score <= 0) continue;
                score = score * 4 - (Math.abs(p.getX() - origin.getX()) + Math.abs(p.getZ() - origin.getZ())) / 2;
                if (score > bestScore) {
                    bestScore = score;
                    best = p;
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.eatTicks = 0;
            if (this.plant != null) this.micro.getNavigation().moveTo(this.plant.getX() + 0.5D, this.plant.getY(), this.plant.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            if (this.plant == null || this.micro.getTarget() != null || this.micro.getFleeFrom() != null || this.micro.isSitting()) return false;
            if (this.eatTicks == 0 && appeal(this.micro.level().getBlockState(this.plant)) <= 0) return false;
            IndominusState s = this.micro.getBehaviourState();
            if (this.eatTicks > 0) return s == IndominusState.FEED && this.eatTicks <= FeedingCycle.LENGTH;
            return s == IndominusState.IDLE && this.ticks < 200;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.plant == null) return;
            this.ticks++;
            Vec3 c = Vec3.atBottomCenterOf(this.plant);
            this.micro.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 40.0F);
            if (this.eatTicks == 0) {
                double dx = c.x - this.micro.getX();
                double dz = c.z - this.micro.getZ();
                if (dx * dx + dz * dz < 1.0D && Math.abs(c.y - this.micro.getY()) < 1.5D) {
                    this.micro.getNavigation().stop();
                    Vec3 bite = this.micro.feedTarget().bitePointOf(this.plant);
                    if (!this.micro.feedTarget().closeIn(bite, IndominusRex.SPEED_WALK * 0.6D)) return;   // (to where its beak reaches it)
                    if (!this.micro.isFacing(bite.x, bite.z, 15.0F)) {
                        this.micro.turnBodyToward(bite.x, bite.z, 12.0F);
                        return;
                    }
                    this.micro.setBehaviourState(IndominusState.FEED);
                    this.micro.feedTarget().setPlant(this.plant);             // (the feeding animation: the beak on it)
                    this.eatTicks = 1;
                } else if (this.ticks % 20 == 0 || this.micro.getNavigation().isDone()) {
                    this.micro.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.micro.claimState();
            this.eatTicks++;
            this.micro.getNavigation().stop();
            int event = FeedingCycle.eventAt(this.eatTicks - 1);          // (the shared meal: the animation bites on these ticks)
            if (event == 1) this.micro.playAction(IndominusAction.TEAR);
            if (event == 2) this.micro.playAction(IndominusAction.CHEW);
            if (event == 3) {
                this.micro.playAction(IndominusAction.SWALLOW);
                this.eat();
            }
        }

        private void eat() {
            if (this.plant == null) return;
            BlockState st = this.micro.level().getBlockState(this.plant);
            if (appeal(st) <= 0) return;
            if (this.micro.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                if (st.getBlock() instanceof SweetBerryBushBlock) {
                    this.micro.level().setBlock(this.plant, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else if (!st.is(BlockTags.SMALL_FLOWERS) || this.micro.getRandom().nextInt(3) == 0) {
                    this.micro.level().destroyBlock(this.plant, false, this.micro);
                }
            }
            ModLog.debug("{} crops {}", ModLog.who(this.micro), st.getBlock());
            this.micro.heal(1.0F);
            this.micro.onAte();
        }

        @Override
        public void stop() {
            this.micro.feedTarget().clear();
            if (this.micro.getBehaviourState() == IndominusState.FEED) this.micro.setBehaviourState(IndominusState.IDLE);
            this.micro.getNavigation().stop();
            this.plant = null;
        }
    }
}
