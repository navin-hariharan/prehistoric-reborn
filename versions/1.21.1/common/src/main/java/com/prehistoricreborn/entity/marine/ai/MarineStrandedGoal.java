package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Stranded out of the water (washed up, the water drained away, a breach that came down on the bank, hatched on the
 * beach): it can't walk. It heaves itself toward the nearest water in floundering flops - turning to face it, then a
 * lurch forward with each heave, the smaller it is the further - until it is back in. (Meanwhile it dries out /
 * suffocates: {@link MarineAnimal#baseTick}.)
 */
public class MarineStrandedGoal extends Goal {
    private final MarineAnimal animal;
    @Nullable
    private Vec3 water;
    private int flopCooldown;
    private int searchCooldown;

    public MarineStrandedGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.animal.isStranded() && this.animal.onGround();
    }

    @Override
    public boolean canContinueToUse() {
        return this.animal.isStranded();
    }

    @Override
    public void start() {
        this.water = null;
        this.searchCooldown = 0;
        this.flopCooldown = 10;
        this.animal.getNavigation().stop();
        ModLog.info("{} is STRANDED out of the water", ModLog.who(this.animal));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        a.getNavigation().stop();
        if (this.water == null && --this.searchCooldown <= 0) {
            this.water = this.findWater();
            this.searchCooldown = 40;
        }
        if (this.water == null) return;
        a.turnBodyToward(this.water.x, this.water.z, a.isBaby() ? 30.0F : 8.0F);
        a.yHeadRot = a.yBodyRot;
        if (--this.flopCooldown > 0 || !a.onGround()) return;
        // a heave toward the water (hatchlings flip along quickly; an adult barely shifts its bulk)
        float s = Math.max(0.3F, a.sizeFactor());
        this.flopCooldown = a.isBaby() ? 8 + a.getRandom().nextInt(6) : 14 + a.getRandom().nextInt(10);
        double dx = this.water.x - a.getX();
        double dz = this.water.z - a.getZ();
        double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
        double push = a.isBaby() ? 0.32D : 0.22D + 0.04D / s;
        boolean facing = a.isFacing(this.water.x, this.water.z, 40.0F);
        a.setDeltaMovement(dx / len * push * (facing ? 1.0D : 0.3D), a.isBaby() ? 0.38D : 0.3D, dz / len * push * (facing ? 1.0D : 0.3D));
        a.hasImpulse = true;
        SoundEvent flop = VanillaSounds.get("entity.guardian.flop");
        if (flop != null) a.playSound(flop, a.isBaby() ? 0.6F : 1.6F, a.isBaby() ? 1.2F : 0.6F);
        if (a.position().distanceToSqr(this.water) < 1.5D) this.water = null;   // (in the shallows: look again)
    }

    /** The nearest water it can get back into: where it came from if that is close, else rings outward. */
    @Nullable
    private Vec3 findWater() {
        MarineAnimal a = this.animal;
        Vec3 last = a.lastWater();
        if (last != null && last.distanceToSqr(a.position()) < 24.0D * 24.0D
                && a.level().getFluidState(BlockPos.containing(last)).is(FluidTags.WATER)) return last;   // (still water: not drained, filled in)
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int r = 1; r <= 16; r++) {
            Vec3 best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    for (int dy = -4; dy <= 2; dy++) {
                        p.set(a.getBlockX() + dx, a.getBlockY() + dy, a.getBlockZ() + dz);
                        if (!a.level().getFluidState(p).is(FluidTags.WATER)) continue;
                        double d = dx * dx + dz * dz + dy * dy * 0.5D;
                        if (d < bestD) {
                            bestD = d;
                            best = new Vec3(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
                        }
                        break;
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }
}
