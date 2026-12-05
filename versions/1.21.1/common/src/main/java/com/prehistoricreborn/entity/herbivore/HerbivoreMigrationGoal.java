package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The herd MIGRATION (reusable; the Edmontosaurus first - the great herds of Walking with Dinosaurs' "Journey North" and
 * Prehistoric Planet's Arctic): every few days the herd's LEADER (the oldest adult, with a herd of its own) sets off
 * on a long walk in one direction, a leg of ~20 blocks at a time, waiting at the end of each leg until most of the
 * herd has caught up; the others simply follow their leader (HerbivoreFollowGoal / HerbivoreHerdGoal). The next
 * migration heads back the other way (there and back, as the seasons turn). Hunger, danger, night and a fight
 * interrupt it; it carries on from where it was once that is over (the destination is saved with the animal).
 * <p>
 * To plug in: implement {@link Migrant} on the HerbivoreDinosaur and add this goal (priority 6, alongside following
 * the herd): {@code this.goalSelector.addGoal(6, new HerbivoreMigrationGoal(this));}
 */
public class HerbivoreMigrationGoal extends Goal {

    /** What a migratory plant-eater keeps (its destination is saved in its NBT by the species). */
    public interface Migrant {
        /** Where the herd is heading (null when it is not migrating). */
        @Nullable
        BlockPos migrationTarget();

        void setMigrationTarget(@Nullable BlockPos target);

        /** The compass bearing (degrees, Minecraft yaw) of its last migration: the next one heads back. */
        float migrationHeading();

        void setMigrationHeading(float yaw);

        /** Whether migrations are on (config). */
        boolean migrates();

        /** Ticks between migrations (each one waits at least this long after the last ended). */
        int migrationInterval();

        /** How far one migration goes (blocks). */
        int migrationDistance();

        /** Ticks left until the next migration may start (counted down by the species, saved with it). */
        int migrationCooldown();

        void setMigrationCooldown(int ticks);
    }

    private final HerbivoreDinosaur mob;
    private final Migrant migrant;
    private int legTicks;
    private int waitTicks;
    @Nullable
    private Vec3 leg;

    public <T extends HerbivoreDinosaur & Migrant> HerbivoreMigrationGoal(T mob) {
        this.mob = mob;
        this.migrant = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    /** It leads a herd of at least three adults of its kind. */
    private boolean leadsHerd() {
        return !this.mob.isBaby() && this.mob.getHerdLeader() == null && this.mob.herdSize(this.mob.herdRadius() * 2.0D) >= 3;
    }

    private boolean free() {
        IndominusState s = this.mob.getBehaviourState();
        return (s == IndominusState.IDLE || s == IndominusState.ALERT) && this.mob.getTarget() == null && !this.mob.isFleeing()
                && !this.mob.isHungry() && !this.mob.isThirsty() && !this.mob.isInLove() && !this.mob.isActionLocked()
                && this.mob.level().isDay();
    }

    @Override
    public boolean canUse() {
        if (!this.migrant.migrates() || this.mob.getRandom().nextInt(40) != 0 || !this.free() || !this.leadsHerd()) return false;
        if (this.migrant.migrationTarget() == null) {
            if (this.migrant.migrationCooldown() > 0) return false;
            // the next migration heads back the way the last one came (with some drift)
            float yaw = Mth.wrapDegrees(this.migrant.migrationHeading() + 180.0F + (this.mob.getRandom().nextFloat() - 0.5F) * 60.0F);
            double d = this.migrant.migrationDistance();
            double rad = yaw * Mth.DEG_TO_RAD;
            BlockPos to = BlockPos.containing(this.mob.getX() - Mth.sin((float) rad) * d, this.mob.getY(), this.mob.getZ() + Mth.cos((float) rad) * d);
            this.migrant.setMigrationHeading(yaw);
            this.migrant.setMigrationTarget(to);
            ModLog.info("{} leads its herd ({} adults) on a MIGRATION toward {} ({} blocks)", ModLog.who(this.mob),
                    this.mob.herdSize(this.mob.herdRadius() * 2.0D), to.toShortString(), (int) d);
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.migrant.migrationTarget() != null && this.free() && !this.mob.isBaby() && this.mob.getHerdLeader() == null;
    }

    @Override
    public void start() {
        this.leg = null;
        this.waitTicks = 0;
        this.legTicks = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.leg = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BlockPos target = this.migrant.migrationTarget();
        if (target == null) return;
        Vec3 goal = Vec3.atBottomCenterOf(target);
        double left = Math.sqrt(this.mob.distanceToSqr(goal.x, this.mob.getY(), goal.z));
        if (left < 12.0D) {                                   // arrived: the herd settles to graze here
            ModLog.info("{}'s herd has MIGRATED: it settles at {}", ModLog.who(this.mob), target.toShortString());
            this.migrant.setMigrationTarget(null);
            this.migrant.setMigrationCooldown(this.migrant.migrationInterval());
            return;
        }
        if (this.waitTicks > 0) {                             // waiting for the herd to catch up
            this.waitTicks--;
            if (this.waitTicks % 20 == 0 && this.herdCaughtUp()) this.waitTicks = 0;
            return;
        }
        if (this.leg == null || this.mob.getNavigation().isDone() || ++this.legTicks > 400) {
            if (this.leg != null) {                           // end of a leg: wait for the stragglers
                this.leg = null;
                if (!this.herdCaughtUp()) {
                    this.waitTicks = 200;
                    return;
                }
            }
            this.legTicks = 0;
            Vec3 to = DefaultRandomPos.getPosTowards(this.mob, 20, 7, goal, Math.PI / 4.0D);
            if (to == null) to = DefaultRandomPos.getPosTowards(this.mob, 12, 7, goal, Math.PI / 2.0D);
            if (to == null) {                                 // no way on (sea, cliffs): give this migration up
                ModLog.info("{} finds no way on and ends its migration", ModLog.who(this.mob));
                this.migrant.setMigrationTarget(null);
                this.migrant.setMigrationCooldown(this.migrant.migrationInterval() / 2);
                return;
            }
            this.leg = to;
            this.mob.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_WALK);
        }
    }

    /** Most of the herd is with it again. */
    private boolean herdCaughtUp() {
        double r = this.mob.herdRadius() * 1.25D;
        int near = this.mob.herdSize(r);
        int all = this.mob.herdSize(this.mob.herdRadius() * 4.0D);
        return near * 3 >= all * 2;
    }
}
