package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.block.OviraptorEggBlock;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Oviraptor;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The egg thief (and, tamed, the egg fetcher).
 * <ul>
 *   <li>Dropped eggs: it snaps them up. A wild one eats them; a tamed one carries them to its owner and drops them at
 *       the owner's feet.</li>
 *   <li>Chickens: it pesters one (no harm done) until it panics - and now and then the fright makes it drop an egg.</li>
 *   <li>Wild ones only (config "raidNests"): it breaks into turtle nests and steals other dinosaurs' eggs while the
 *       parents are away.</li>
 * </ul>
 */
public class OviraptorEggGoal extends Goal {
    private enum Job { PICK_UP, CHICKEN, TURTLE_NEST, DINO_EGG, DELIVER }

    private final Oviraptor ovi;
    private Job job;
    private ItemEntity item;
    private Chicken chicken;
    private BlockPos block;
    private int ticks;
    private int pecks;
    private int scanCooldown = 60;
    private int chickenCooldown = 600;
    private int raidCooldown = 1200;

    public OviraptorEggGoal(Oviraptor ovi) {
        this.ovi = ovi;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean busy() {
        if (this.ovi.isSitting() || this.ovi.getTarget() != null || this.ovi.getFleeFrom() != null || this.ovi.isRetreating()) return true;
        IndominusState s = this.ovi.getBehaviourState();
        return s != IndominusState.IDLE && s != IndominusState.ALERT;
    }

    @Override
    public boolean canUse() {
        if (this.chickenCooldown > 0) this.chickenCooldown--;
        if (this.raidCooldown > 0) this.raidCooldown--;
        if (this.busy()) return false;
        // a pet with something in its beak takes it home first
        if (this.ovi.isCarrying()) {
            if (!this.ovi.isTame()) return false;                 // (a wild one just eats it)
            LivingEntity owner = this.ovi.getOwner();
            if (owner == null || owner.level() != this.ovi.level()) return false;
            this.job = Job.DELIVER;
            return true;
        }
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = 30 + this.ovi.getRandom().nextInt(30);
        if (this.findDroppedEgg()) return true;
        if (this.ovi.isBaby()) return false;
        if (this.chickenCooldown <= 0 && this.findChicken()) return true;
        return !this.ovi.isTame() && this.raidCooldown <= 0 && IndominusConfig.oviRaidNests()
                && this.ovi.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) && this.findNestToRaid();
    }

    // ------------------------------------------------------------------- finding

    private boolean findDroppedEgg() {
        LivingEntity owner = this.ovi.getOwner();
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : this.ovi.level().getEntitiesOfClass(ItemEntity.class, this.ovi.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                e -> e.isAlive() && !e.hasPickUpDelay() && e.getItem().is(Items.EGG))) {
            // a pet leaves alone the eggs lying at its owner's feet (it probably put them there)
            if (this.ovi.isTame() && owner != null && e.distanceToSqr(owner) < 6.0D * 6.0D) continue;
            double d = this.ovi.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return false;
        this.item = best;
        this.job = Job.PICK_UP;
        return true;
    }

    private boolean findChicken() {
        if (this.ovi.getRandom().nextInt(4) != 0) return false;
        Chicken best = null;
        double bestD = Double.MAX_VALUE;
        for (Chicken c : this.ovi.level().getEntitiesOfClass(Chicken.class, this.ovi.getBoundingBox().inflate(14.0D, 4.0D, 14.0D),
                c -> c.isAlive() && !c.isBaby() && c.getLastHurtByMob() == null)) {
            double d = this.ovi.distanceToSqr(c);
            if (d < bestD) {
                bestD = d;
                best = c;
            }
        }
        if (best == null) return false;
        this.chicken = best;
        this.job = Job.CHICKEN;
        return true;
    }

    private boolean findNestToRaid() {
        if (this.ovi.getRandom().nextInt(3) != 0) return false;
        Level level = this.ovi.level();
        BlockPos origin = this.ovi.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -3, -10), origin.offset(10, 3, 10))) {
            BlockState s = level.getBlockState(p);
            if (s.is(Blocks.TURTLE_EGG)) {
                this.block = p.immutable();
                this.job = Job.TURTLE_NEST;
                return true;
            }
            if (s.getBlock() instanceof IndominusEggBlock && !(s.getBlock() instanceof OviraptorEggBlock) && !this.guarded(p)) {
                this.block = p.immutable();
                this.job = Job.DINO_EGG;
                return true;
            }
        }
        this.raidCooldown = 400;
        return false;
    }

    /** A parent is home: it doesn't dare. */
    private boolean guarded(BlockPos egg) {
        for (IndominusRex rex : this.ovi.level().getEntitiesOfClass(IndominusRex.class, new AABB(egg).inflate(20.0D))) {
            if (!(rex instanceof Oviraptor) && !rex.isBaby() && egg.equals(rex.getNestPos())) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------- doing

    @Override
    public void start() {
        this.ticks = 0;
        this.pecks = 0;
        if (this.ovi.getBehaviourState() == IndominusState.ALERT) this.ovi.setBehaviourState(IndominusState.IDLE);
        ModLog.debug("{} egg job: {}", ModLog.who(this.ovi), this.job);
        this.repath();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.busy() || this.ticks > 600) return false;
        return switch (this.job) {
            case PICK_UP -> this.item != null && this.item.isAlive() && !this.ovi.isCarrying();
            case CHICKEN -> this.chicken != null && this.chicken.isAlive() && this.pecks < 3 && this.ovi.distanceToSqr(this.chicken) < 24.0D * 24.0D;
            case TURTLE_NEST -> this.block != null && this.ovi.level().getBlockState(this.block).is(Blocks.TURTLE_EGG);
            case DINO_EGG -> this.block != null && this.ovi.level().getBlockState(this.block).getBlock() instanceof IndominusEggBlock;
            case DELIVER -> this.ovi.isCarrying() && this.ovi.getOwner() != null && this.ovi.getOwner().isAlive();
        };
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private Vec3 goal() {
        return switch (this.job) {
            case PICK_UP -> this.item.position();
            case CHICKEN -> this.chicken.position();
            case TURTLE_NEST, DINO_EGG -> Vec3.atBottomCenterOf(this.block);
            case DELIVER -> this.ovi.getOwner().position();
        };
    }

    private void repath() {
        Vec3 g = this.goal();
        double speed = this.job == Job.CHICKEN ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
        if (this.job == Job.DELIVER && this.ovi.distanceToSqr(g) > 12.0D * 12.0D) speed = IndominusRex.SPEED_TROT;
        this.ovi.getNavigation().moveTo(g.x, g.y, g.z, speed);
    }

    @Override
    public void tick() {
        this.ticks++;
        Vec3 g = this.goal();
        this.ovi.getLookControl().setLookAt(g.x, g.y + 0.3D, g.z, 30.0F, 30.0F);
        double reach = this.job == Job.DELIVER ? 2.5D : 1.6D;
        if (this.ovi.distanceToSqr(g) > reach * reach) {
            if (this.ticks % 15 == 0 || this.ovi.getNavigation().isDone()) this.repath();
            return;
        }
        this.ovi.getNavigation().stop();
        if (this.ovi.isActionLocked()) return;
        switch (this.job) {
            case PICK_UP -> this.pickUp();
            case CHICKEN -> this.pesterChicken();
            case TURTLE_NEST -> this.raidTurtleNest();
            case DINO_EGG -> this.stealDinoEgg();
            case DELIVER -> this.deliver();
        }
    }

    private void pickUp() {
        ItemStack stack = this.item.getItem();
        this.ovi.setHeldItem(stack.copyWithCount(1));
        stack.shrink(1);
        if (stack.isEmpty()) this.item.discard();
        else this.item.setItem(stack);
        this.ovi.playAction(IndominusAction.EGG_NUDGE);
        ModLog.debug("{} picks up an egg", ModLog.who(this.ovi));
        if (!this.ovi.isTame()) this.ovi.eatHeld();
    }

    /** Peck - the chicken bolts (vanilla panic), and the fright sometimes makes it lay. */
    private void pesterChicken() {
        if (this.ticks % 12 != 0) return;
        this.pecks++;
        this.ovi.turnBodyToward(this.chicken.getX(), this.chicken.getZ(), 30.0F);
        this.ovi.playAction(IndominusAction.BITE);
        this.chicken.setLastHurtByMob(this.ovi);                     // vanilla PanicGoal: it runs
        SoundEvent squawk = VanillaSounds.get(VanillaSounds.CHICKEN_HURT);
        if (squawk != null) this.chicken.playSound(squawk, 0.8F, 1.2F);
        if (this.ovi.getRandom().nextFloat() < 0.4F) {
            SoundEvent plop = VanillaSounds.get(VanillaSounds.CHICKEN_EGG);
            if (plop != null) this.chicken.playSound(plop, 1.0F, (this.ovi.getRandom().nextFloat() - this.ovi.getRandom().nextFloat()) * 0.2F + 1.0F);
            this.chicken.spawnAtLocation(Items.EGG);
            ModLog.debug("{} frightens {} into dropping an egg", ModLog.who(this.ovi), ModLog.who(this.chicken));
            this.pecks = 3;                                       // done: next it goes for the egg
            this.scanCooldown = 5;
        }
        if (this.pecks >= 3) this.chickenCooldown = 1200 + this.ovi.getRandom().nextInt(1200);
    }

    private void raidTurtleNest() {
        if (this.ticks % 10 != 0) return;
        Level level = this.ovi.level();
        BlockState s = level.getBlockState(this.block);
        this.ovi.playAction(IndominusAction.BITE);
        SoundEvent crack = VanillaSounds.get(VanillaSounds.TURTLE_EGG_BREAK);
        if (crack != null) level.playSound(null, this.block, crack, SoundSource.BLOCKS, 0.7F, 0.9F + this.ovi.getRandom().nextFloat() * 0.2F);
        int eggs = s.getValue(TurtleEggBlock.EGGS);
        if (eggs > 1) {
            level.setBlock(this.block, s.setValue(TurtleEggBlock.EGGS, eggs - 1), 2);
            level.levelEvent(2001, this.block, Block.getId(s));
        } else {
            level.destroyBlock(this.block, false);
        }
        this.ovi.onAte();
        ModLog.info("{} raids a turtle nest at {}", ModLog.who(this.ovi), this.block.toShortString());
        this.raidCooldown = 2400 + this.ovi.getRandom().nextInt(2400);
        this.block = null;
    }

    private void stealDinoEgg() {
        if (this.ticks % 10 != 0) return;
        Level level = this.ovi.level();
        BlockState s = level.getBlockState(this.block);
        if (this.guarded(this.block)) {                           // the parent came back: forget it
            this.block = null;
            return;
        }
        this.ovi.playAction(IndominusAction.BITE);
        SoundEvent crack = VanillaSounds.get(VanillaSounds.TURTLE_EGG_BREAK);
        if (crack != null) level.playSound(null, this.block, crack, SoundSource.BLOCKS, 0.8F, 0.8F);
        level.destroyBlock(this.block, false);
        this.ovi.onAte();
        ModLog.info("{} STOLE a dinosaur egg ({}) at {}", ModLog.who(this.ovi), s.getBlock().getDescriptionId(), this.block.toShortString());
        this.raidCooldown = 4800 + this.ovi.getRandom().nextInt(4800);
        this.block = null;
    }

    /** Drops the egg at its owner's feet, with a chirp. */
    private void deliver() {
        LivingEntity owner = this.ovi.getOwner();
        ItemStack held = this.ovi.getHeldItem();
        this.ovi.setHeldItem(ItemStack.EMPTY);
        Vec3 at = owner.position().add(this.ovi.position().subtract(owner.position()).normalize().scale(0.6D));
        ItemEntity drop = new ItemEntity(this.ovi.level(), at.x, owner.getY() + 0.2D, at.z, held);
        drop.setDeltaMovement(Vec3.ZERO);
        drop.setDefaultPickUpDelay();
        this.ovi.level().addFreshEntity(drop);
        this.ovi.playAction(IndominusAction.CHIRP);
        ModLog.debug("{} brings {} an egg", ModLog.who(this.ovi), owner.getName().getString());
    }

    @Override
    public void stop() {
        this.ovi.getNavigation().stop();
        this.item = null;
        this.chicken = null;
        this.block = null;
        this.job = null;
    }
}
