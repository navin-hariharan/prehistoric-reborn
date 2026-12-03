package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Taking to the water to escape (a semi-aquatic plant-eater - the Corythosaurus - running from a land predator): with
 * deep water (2+ blocks) within reach that lies away from the hunter, it makes for it instead of running across open
 * ground, wades in and swims out from the bank, keeping the water between itself and the hunter until the danger has
 * passed (then the usual leave-water goal brings it back out). It outswims the land hunters (give the species a high
 * WATER_MOVEMENT_EFFICIENCY). It does NOT do this from a hunter that is at home in the water itself (a Baryonyx, a
 * Spinosaurus, a Ceratosaurus, a Mosasaurus - anything that swims well), and gives up if the hunter follows it in and
 * closes.
 *
 * <p>To plug in: {@code goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this))} (above the flight / stampede goals)
 * and make water cheap to path through ({@code setPathfindingMalus(PathType.WATER, 0)}, also WATER_BORDER).
 */
public class HerbivoreWaterRefugeGoal extends Goal {
    private static final int SEARCH = 22;
    private static final int MAX_TICKS = 900;

    private final HerbivoreDinosaur rex;
    @Nullable
    private Vec3 target;
    private int ticks;
    private int repath;
    private int searchCooldown;
    private int giveUpCooldown;

    public HerbivoreWaterRefugeGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    /** At home in the water itself: no refuge from this one there. */
    public static boolean swimsWell(LivingEntity e) {
        if (e instanceof WaterAnimal || e instanceof com.prehistoricreborn.entity.marine.MarineAnimal) return true;
        if (e instanceof IndominusRex r && r.swimProfile() != null && r.swimProfile().outswimsPrey()
                && com.prehistoricreborn.entity.swim.SwimController.active(r) != null) return true;   // (a real swimmer: entity/swim)
        return e.getAttributes().hasAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY)
                && e.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) >= 0.5D;
    }

    @Override
    public boolean canUse() {
        if (this.giveUpCooldown > 0) {
            this.giveUpCooldown--;
            return false;
        }
        if (!this.rex.isFleeing() || this.rex.getBehaviourState() == IndominusState.SLEEP || this.rex.isLethargic()) return false;
        LivingEntity p = this.rex.getRunningFrom();
        if (p == null || swimsWell(p)) return false;
        if (this.rex.isInWater() && this.deep(this.rex.blockPosition())) {
            this.target = this.rex.position();
            return true;                                                   // already in: stay out in the deep water
        }
        if (--this.searchCooldown > 0) return false;
        this.searchCooldown = 20;
        this.target = this.findWater(p.position());
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.rex.isFleeing() || this.ticks >= MAX_TICKS || this.rex.getBehaviourState() == IndominusState.SLEEP) return false;
        LivingEntity p = this.rex.getRunningFrom();
        if (p == null || !p.isAlive()) return false;
        // the hunter came in after it and is closing: back to running on land / along the bank
        if (p.isInWater() && this.rex.isInWater() && this.rex.distanceToSqr(p) < 5.0D * 5.0D) {
            this.giveUpCooldown = 200;
            return false;
        }
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.repath = 0;
        IndominusState s = this.rex.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.SLEEP) this.rex.setBehaviourState(IndominusState.IDLE);
        ModLog.info("{} takes to the WATER to escape {} ({})", ModLog.who(this.rex), ModLog.who(this.rex.getRunningFrom()),
                this.target == null ? "-" : ModLog.pos(this.target));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        LivingEntity p = this.rex.getRunningFrom();
        if (p == null) return;
        if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
        this.repath = 15;
        if (this.rex.isInWater()) {
            // out in the water: swim on away from the hunter while there is deep water that way, else hold here
            Vec3 further = this.findWater(p.position());
            if (further != null && further.distanceToSqr(p.position()) > this.rex.distanceToSqr(p)) this.target = further;
        }
        if (this.target == null) return;
        if (this.rex.position().distanceToSqr(this.target) < 2.5D * 2.5D) {
            this.rex.getNavigation().stop();
            this.rex.getLookControl().setLookAt(p, 20.0F, 20.0F);
            return;
        }
        this.rex.getNavigation().moveTo(this.target.x, this.target.y, this.target.z,
                this.rex.isInWater() ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_RUN);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.target = null;
    }

    /** Deep water (two blocks of it) here. */
    private boolean deep(BlockPos pos) {
        return this.rex.level().getFluidState(pos).is(FluidTags.WATER) && this.rex.level().getFluidState(pos.below()).is(FluidTags.WATER);
    }

    /** The nearest deep water within reach that lies further from the hunter than it is now (the surface block). */
    @Nullable
    private Vec3 findWater(Vec3 from) {
        Vec3 me = this.rex.position();
        double mine = me.distanceToSqr(from);
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int bx = this.rex.getBlockX(), bz = this.rex.getBlockZ();
        for (int dx = -SEARCH; dx <= SEARCH; dx += 2) {
            for (int dz = -SEARCH; dz <= SEARCH; dz += 2) {
                int x = bx + dx, z = bz + dz;
                int top = this.rex.level().getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                if (Math.abs(top - this.rex.getBlockY()) > 6) continue;
                m.set(x, top, z);
                if (!this.deep(m) || !this.deep(m.below())) continue;              // 3 deep: room to swim
                Vec3 c = new Vec3(x + 0.5D, top, z + 0.5D);
                if (c.distanceToSqr(from) <= mine) continue;                      // not towards the hunter
                double d = c.distanceToSqr(me) - 0.3D * c.distanceToSqr(from);    // close by, and well away from it
                if (d < bestD) {
                    bestD = d;
                    best = c;
                }
            }
        }
        return best;
    }
}
