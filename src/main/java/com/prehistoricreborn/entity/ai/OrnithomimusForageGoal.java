package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Ornithomimus;
import com.prehistoricreborn.entity.ecology.FoodChain;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The omnivore's beak: a hungry Ornithomimus forages for whatever is nearest - it runs down a small animal (a
 * chicken, a rabbit, a frog or tadpole, a silverfish or endermite: the small_prey tag, nothing bigger than a chicken)
 * and pecks it up; it snaps up a dropped egg, raids a turtle nest (one egg at a time) and pecks the ripe berries off a
 * sweet-berry bush (the bush grows them again). It never goes for anything bigger, a tamed animal or a player.
 */
public class OrnithomimusForageGoal extends Goal {
    private static final double RANGE = 12.0D;
    /** Nothing bigger than a chicken (0.4 x 0.7 blocks). */
    private static final double MAX_PREY_SIZE = 0.3D;
    private final Ornithomimus orni;
    @Nullable
    private LivingEntity prey;
    @Nullable
    private ItemEntity item;
    @Nullable
    private BlockPos block;
    private int ticks;
    private int peckCooldown;
    private int cooldown = 100;

    public OrnithomimusForageGoal(Ornithomimus orni) {
        this.orni = orni;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    /** Small enough to peck up: a small_prey animal no bigger than a chicken, not somebody's pet. */
    public static boolean isMorsel(LivingEntity e) {
        return e.isAlive() && e.getType().is(FoodChain.SMALL_PREY) && e.getBbWidth() * e.getBbHeight() <= MAX_PREY_SIZE + 1.0E-3D
                && !(e instanceof TamableAnimal t && t.isTame()) && !e.isInvisible();
    }

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) return false;
        this.cooldown = 40;
        if (!IndominusConfig.orniForaging() || !this.orni.wantsFood() || this.orni.isStampeding() || this.orni.getTarget() != null
                || this.orni.isActionLocked() || this.orni.getBehaviourState() != IndominusState.IDLE) return false;
        this.prey = null;
        this.item = null;
        this.block = null;
        double best = RANGE * RANGE;
        for (LivingEntity e : this.orni.level().getEntitiesOfClass(LivingEntity.class, this.orni.getBoundingBox().inflate(RANGE, 4.0D, RANGE),
                e -> e != this.orni && isMorsel(e) && (this.orni.isBaby() ? e.getBbWidth() * e.getBbHeight() < 0.15D : true))) {
            double d = this.orni.distanceToSqr(e);
            if (d < best && this.orni.hasLineOfSight(e)) {
                best = d;
                this.prey = e;
            }
        }
        for (ItemEntity it : this.orni.level().getEntitiesOfClass(ItemEntity.class, this.orni.getBoundingBox().inflate(RANGE, 4.0D, RANGE),
                it -> it.isAlive() && (it.getItem().is(Items.EGG) || it.getItem().is(Items.TURTLE_EGG) || it.getItem().is(Items.SWEET_BERRIES)))) {
            double d = this.orni.distanceToSqr(it) * 0.8D;            // (an egg lying there is easier than a chase)
            if (d < best) {
                best = d;
                this.prey = null;
                this.item = it;
            }
        }
        BlockPos me = this.orni.blockPosition();
        // (raiding a turtle nest / stripping a berry bush changes blocks: only with the mobGriefing game rule on)
        boolean grief = this.orni.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        if (grief) for (BlockPos p : BlockPos.betweenClosed(me.offset(-8, -2, -8), me.offset(8, 2, 8))) {
            BlockState s = this.orni.level().getBlockState(p);
            boolean ripe = s.is(Blocks.SWEET_BERRY_BUSH) && s.getValue(SweetBerryBushBlock.AGE) >= 2;
            boolean nest = s.is(Blocks.TURTLE_EGG);
            if (!ripe && !nest) continue;
            double d = this.orni.distanceToSqr(Vec3.atCenterOf(p)) * 0.9D;
            if (d < best) {
                best = d;
                this.prey = null;
                this.item = null;
                this.block = p.immutable();
            }
        }
        return this.prey != null || this.item != null || this.block != null;
    }

    @Override
    public void start() {
        this.ticks = 200;
        this.peckCooldown = 0;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.ticks <= 0 || this.orni.isStampeding() || this.orni.getTarget() != null || !IndominusConfig.orniForaging()) return false;
        if (this.prey != null) return this.prey.isAlive();
        if (this.item != null) return this.item.isAlive();
        if (this.block != null) {
            BlockState s = this.orni.level().getBlockState(this.block);
            return s.is(Blocks.TURTLE_EGG) || s.is(Blocks.SWEET_BERRY_BUSH) && s.getValue(SweetBerryBushBlock.AGE) >= 2;
        }
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks--;
        if (this.peckCooldown > 0) this.peckCooldown--;
        Vec3 at = this.prey != null ? this.prey.position() : this.item != null ? this.item.position()
                : this.block != null ? Vec3.atBottomCenterOf(this.block) : null;
        if (at == null) return;
        this.orni.getLookControl().setLookAt(at.x, at.y + 0.2D, at.z, 30.0F, 30.0F);
        double reach = 1.6D + this.orni.getBbWidth() * 0.5D;
        boolean near = this.orni.position().distanceToSqr(at.x, this.orni.getY(), at.z) < reach * reach && Math.abs(at.y - this.orni.getY()) < 2.0D;
        if (!near) {
            if (this.ticks % 6 == 0 || this.orni.getNavigation().isDone()) {
                this.orni.getNavigation().moveTo(at.x, at.y, at.z, this.prey != null ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
            }
            return;
        }
        this.orni.getNavigation().stop();
        if (this.peckCooldown > 0) return;
        this.peckCooldown = 10;
        if (this.prey != null) {                                   // the peck
            this.orni.playAction(IndominusAction.BITE);
            LivingEntity p = this.prey;
            p.hurt(this.orni.damageSources().mobAttack(this.orni), (float) this.orni.getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 1.5F);
            if (!p.isAlive()) {
                ModLog.info("{} pecks up {}", ModLog.who(this.orni), ModLog.who(p));
                this.eat();
            }
        } else if (this.item != null) {                            // an egg (or berries) off the ground
            ItemEntity it = this.item;
            it.getItem().shrink(1);
            if (it.getItem().isEmpty()) it.discard();
            this.orni.level().playSound(null, it.getX(), it.getY(), it.getZ(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.NEUTRAL, 0.6F, 1.2F);
            ModLog.info("{} snaps up an egg / berries off the ground", ModLog.who(this.orni));
            this.eat();
        } else if (this.block != null) {
            BlockState s = this.orni.level().getBlockState(this.block);
            this.orni.playAction(IndominusAction.BITE);
            if (s.is(Blocks.TURTLE_EGG)) {                         // the nest raider: one egg at a time
                int eggs = s.getValue(TurtleEggBlock.EGGS);
                this.orni.level().playSound(null, this.block, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F);
                if (eggs > 1) this.orni.level().setBlock(this.block, s.setValue(TurtleEggBlock.EGGS, eggs - 1), 3);
                else this.orni.level().destroyBlock(this.block, false);
                ModLog.info("{} raids a turtle nest", ModLog.who(this.orni));
            } else {                                               // the berries pecked off the bush
                this.orni.level().setBlock(this.block, s.setValue(SweetBerryBushBlock.AGE, 1), 2);
                this.orni.level().playSound(null, this.block, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.8F, 1.1F);
                ModLog.info("{} pecks the berries off a bush", ModLog.who(this.orni));
            }
            this.eat();
        }
    }

    private void eat() {
        this.orni.playAction(IndominusAction.CHEW);
        this.orni.onAte();
        this.prey = null;
        this.item = null;
        this.block = null;
    }

    @Override
    public void stop() {
        this.prey = null;
        this.item = null;
        this.block = null;
        this.orni.getNavigation().stop();
        this.cooldown = 100;
    }
}
