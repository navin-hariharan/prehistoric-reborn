package com.prehistoricreborn.entity.swim;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Ceratosaurus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Swimming for the REAL swimmers (a {@link SwimProfile}; the others keep vanilla's keep-afloat). Called from
 * IndominusRex (travel, the server AI tick, the client tick); everything else in the mod sees an animal that simply
 * moves through the water better:
 * <ul>
 *   <li><b>Speed</b>: vanilla moves a mob through water at a fraction of its land speed (a sixth, or two thirds with
 *       WATER_MOVEMENT_EFFICIENCY, which is halved once its feet leave the bottom). Before vanilla's water physics run
 *       this adds just the thrust that brings it to {@link SwimProfile#speed} x its land speed at the same navigation
 *       speed - so a chase, a stroll or a herd crossing a river all swim at the right pace, in proportion to the
 *       animal (the Spinosaurus faster than it walks, a sauropod at half its pace).</li>
 *   <li><b>Floating</b>: instead of vanilla's hop-and-sink float (a mob jumps whenever the water is over its jump
 *       threshold) it rides smoothly at its own depth - the surface at {@link SwimProfile#waterlinePx} up its body:
 *       the back awash, the head and nostrils out (a spring to that height after vanilla's physics; the float goal
 *       stands down meanwhile, see SwimFloatGoal). Water too shallow to float in: it wades on the bottom.</li>
 *   <li><b>Diving</b>: the Spinosaurus cruises submerged now and then and dives after prey under the water, and the
 *       fish-eaters duck under after prey; all come up again for air (a third of their breath left).</li>
 *   <li><b>Hauling out</b>: swimming into a bank it can climb (up to ~1.6 blocks above the water), it heaves itself
 *       up it instead of bumping along the edge - no more being stuck at a one-block lip.</li>
 *   <li><b>Staying in</b>: crossing a river on its way somewhere, chasing, fishing - the leave-water goal waits until
 *       it has had nothing to do in the water for its {@link SwimProfile#linger} (or is short of breath).</li>
 *   <li><b>Splashes</b> (client): a splash and a soft paddling sound on each stroke at the surface, bubbles below.</li>
 * </ul>
 */
public final class SwimController {
    /** Land drift per tick per unit of (speed x forward input): 1 / (1 - 0.6 x 0.91) - see LivingEntity#travel. */
    private static final double LAND_GAIN = 1.0D / (1.0D - 0.546D);
    /** How fast it rises up a bank it is hauling itself onto (blocks per tick). */
    private static final double HAUL_SPEED = 0.24D;
    /** Highest bank above the water it can haul itself onto (blocks; its step height is 1.6). */
    private static final double HAUL_ABOVE_WATER = 1.6D;
    /** It comes up for air with this much of its breath left. */
    private static final float SURFACE_AT_AIR = 0.3F;

    private SwimController() {
    }

    // =========================================================================== who

    /** The profile in force (null: not a real swimmer, or real swimming is switched off in the config). */
    @Nullable
    public static SwimProfile active(IndominusRex rex) {
        SwimProfile p = rex.swimProfile();
        if (p == null || !IndominusConfig.swimRealSwimming()) return null;
        return p.isGeneric() && !IndominusConfig.swimLandAnimals() ? null : p;
    }

    /** Lying in wait on the bottom (the Spinosaurus' and the Ceratosaurus' ambushes own the body meanwhile; the
     *  Deinosuchus dragging its prey under). */
    public static boolean paused(IndominusRex rex) {
        return rex instanceof Spinosaurus s && s.isLurking() || rex instanceof Ceratosaurus c && c.isLurking()
                || rex instanceof com.prehistoricreborn.entity.Deinosuchus d && d.controlsOwnDepth();   // (dragging its prey under)
    }

    /** Floating on its own (and not vanilla's): a live real swimmer in the water, not lying in wait. */
    public static boolean controlsBuoyancy(IndominusRex rex) {
        return active(rex) != null && rex.isAlive() && rex.isInWater() && !paused(rex);
    }

    /**
     * Swimming (feet off the bottom) - the animation and the leave-water goal read this. A real swimmer floats lower
     * than vanilla's threshold, so it counts as swimming once its feet are off the bottom and the water is over half its
     * float depth; standing on the bottom in water shallower than that it is wading.
     */
    public static boolean isSwimming(IndominusRex rex, double fluid, double threshold) {
        SwimProfile p = active(rex);
        if (p == null || paused(rex)) return fluid > threshold * 0.9D;
        double depth = p.floatDepth(rex);
        return fluid > depth * 0.95D || !rex.onGround() && fluid > Math.min(depth * 0.5D, threshold * 0.9D);
    }

    /** How deep the water is at its feet, as a fraction of its float depth (0 dry .. 1 deep enough to swim). */
    public static float depthRatio(IndominusRex rex, double fluid, double threshold) {
        SwimProfile p = active(rex);
        double depth = p != null ? p.floatDepth(rex) : threshold;
        return depth <= 0.0D ? 0.0F : (float) Mth.clamp(fluid / depth, 0.0D, 2.0D);
    }

    // =========================================================================== movement (server)

    /** Before vanilla's water physics: the extra thrust that brings it to its profile's speed. */
    public static void beforeTravel(IndominusRex rex, Vec3 input) {
        SwimProfile p = active(rex);
        if (p == null || !rex.isInWater() || paused(rex) || input.lengthSqr() < 1.0E-6D) return;
        double s = rex.getSpeed();
        if (s <= 0.0D) return;
        // vanilla (LivingEntity#travel, in water): drag and thrust blend toward the land values by the efficiency,
        // which counts half once the feet are off the bottom
        double eff = rex.getAttributes().hasAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY)
                ? rex.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) : 0.0D;
        boolean wading = rex.onGround();
        if (!wading) eff *= 0.5D;
        double drag = 0.8D + (0.546D - 0.8D) * eff;
        double thrust = 0.02D + (s - 0.02D) * eff;
        double ratio = (wading ? p.wade() : p.speed()) * p.speedMultiplier();
        // drift per tick = thrust x |input| / (1 - drag); on land it is s x |input| x LAND_GAIN
        double want = ratio * LAND_GAIN * s * (1.0D - drag);
        if (want > thrust) rex.moveRelative((float) (want - thrust), input);
    }

    /** After vanilla's water physics: float at its depth (or dive), and haul itself up a bank it swims into. */
    public static void afterTravel(IndominusRex rex) {
        SwimProfile p = active(rex);
        if (p == null || !rex.isInWater() || paused(rex) || !rex.isAlive()) return;
        SwimState st = rex.swimState();
        Level level = rex.level();
        double surface = surfaceY(level, rex.position(), rex.getBbHeight() + 2.0D);
        if (Double.isNaN(surface)) return;
        Vec3 v = rex.getDeltaMovement();
        // ---- hauling out: swimming into a bank it can climb, it heaves itself up (and keeps rising a moment more)
        if (rex.horizontalCollision && rex.zza > 0.01F && canHaul(rex, surface)) st.haulTicks = 3;   // (while it pushes, +3 to clear the lip)
        if (st.haulTicks > 0) {
            st.haulTicks--;
            rex.setDeltaMovement(v.x, Math.max(v.y, HAUL_SPEED), v.z);
            return;
        }
        // ---- float at its depth (or follow the dive)
        double target = surface - p.floatDepth(rex);
        double dive = diveTarget(rex, p, st, surface);
        if (!Double.isNaN(dive)) target = dive;
        double err = target - rex.getY();
        if (err < 0.0D && rex.onGround()) return;                 // too shallow to float: it wades on the bottom
        double want = Mth.clamp(err * 0.12D, Double.isNaN(dive) ? -0.08D : -0.14D, 0.12D);
        rex.setDeltaMovement(v.x, v.y + (want - v.y) * 0.3D, v.z);
    }

    /** Where its feet go while diving (NaN: at the surface). */
    private static double diveTarget(IndominusRex rex, SwimProfile p, SwimState st, double surface) {
        if (p.dive() == SwimProfile.Dive.NONE || !IndominusConfig.swimDiving()) return Double.NaN;
        if (rex.getAirSupply() < rex.getMaxAirSupply() * SURFACE_AT_AIR) {          // up for air
            st.diveTicks = 0;
            return Double.NaN;
        }
        double bottom = bottomY(rex.level(), rex.position(), 12);
        LivingEntity t = rex.getTarget();
        if (t != null && t.isAlive() && t.isUnderWater() && t.getY() + t.getBbHeight() < surface - 0.4D
                && t.distanceToSqr(rex) < 24.0D * 24.0D) {
            // after prey under the water: down to its level, jaws first
            return Math.max(bottom + 0.05D, Math.min(surface - p.floatDepth(rex), t.getY() - rex.getBbHeight() * 0.3D));
        }
        if (st.diveTicks > 0 && p.dive() == SwimProfile.Dive.FREE) {
            return Math.max(bottom + 0.2D, surface - rex.getBbHeight() - 0.8D);      // cruising under, sail and all
        }
        return Double.NaN;
    }

    /** A bank right ahead it can climb out onto: solid footing at most HAUL_ABOVE_WATER above the water. */
    private static boolean canHaul(IndominusRex rex, double surface) {
        Level level = rex.level();
        float yaw = rex.getYRot() * Mth.DEG_TO_RAD;
        double reach = rex.getBbWidth() * 0.5D + 0.6D;
        double px = rex.getX() - Mth.sin(yaw) * reach;
        double pz = rex.getZ() + Mth.cos(yaw) * reach;
        int y0 = Mth.floor(rex.getY());
        int y1 = Mth.floor(surface + HAUL_ABOVE_WATER);
        for (int y = y0 + 1; y <= y1 + 1; y++) {
            BlockPos at = BlockPos.containing(px, y, pz);
            BlockPos under = at.below();
            boolean solidUnder = !level.getBlockState(under).getCollisionShape(level, under).isEmpty();
            boolean free = level.getBlockState(at).getCollisionShape(level, at).isEmpty()
                    && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty();
            if (solidUnder && free) return y <= y1 + 1 && y - rex.getY() > 0.4D;      // a ledge (higher than a step)
        }
        return false;
    }

    // =========================================================================== bookkeeping (server AI tick)

    public static void serverTick(IndominusRex rex) {
        SwimProfile p = active(rex);
        SwimState st = rex.swimState();
        if (p == null) {
            st.idleTicks = 0;
            st.diveTicks = 0;
            return;
        }
        if (!st.malusSet) {                          // keen to cross water (a species may have made it cheaper already)
            st.malusSet = true;
            if (rex.getPathfindingMalus(PathType.WATER) > p.waterMalus()) rex.setPathfindingMalus(PathType.WATER, p.waterMalus());
            if (rex.getPathfindingMalus(PathType.WATER_BORDER) > p.waterMalus()) rex.setPathfindingMalus(PathType.WATER_BORDER, p.waterMalus());
        }
        boolean swimming = rex.isInWater() && rex.isSwimmingDeep();
        if (swimming) {
            boolean busy = rex.getTarget() != null || !rex.getNavigation().isDone() || rex.isActionLocked();
            st.idleTicks = busy ? 0 : st.idleTicks + 1;
        } else {
            st.idleTicks = 0;
        }
        // ---- the free dive (Spinosaurus): now and then, swimming somewhere with full lungs, it goes under for a while
        if (st.diveCooldown > 0) st.diveCooldown--;
        if (st.diveTicks > 0) {
            st.diveTicks--;
            if (!swimming || rex.getAirSupply() < rex.getMaxAirSupply() * (SURFACE_AT_AIR + 0.1F) || rex.getTarget() != null
                    && !rex.getTarget().isUnderWater()) {
                st.diveTicks = 0;
            }
            if (st.diveTicks == 0) {
                st.diveCooldown = 300 + rex.getRandom().nextInt(400);
                ModLog.debug("{} surfaces", ModLog.who(rex));
            }
        } else if (p.dive() == SwimProfile.Dive.FREE && IndominusConfig.swimDiving() && swimming && st.diveCooldown <= 0
                && rex.getTarget() == null && !rex.getNavigation().isDone() && !rex.isBaby()
                && rex.getAirSupply() >= rex.getMaxAirSupply() && rex.getRandom().nextInt(200) == 0) {
            double surface = surfaceY(rex.level(), rex.position(), rex.getBbHeight() + 2.0D);
            double bottom = bottomY(rex.level(), rex.position(), 16);
            if (!Double.isNaN(surface) && surface - bottom > rex.getBbHeight() + 1.5D) {
                st.diveTicks = 200 + rex.getRandom().nextInt(400);
                ModLog.debug("{} dives - cruising under the water", ModLog.who(rex));
            }
        }
    }

    /** May the leave-water goal start (a real swimmer stays in while it has a reason to, or until its linger is up)? */
    public static boolean readyToLeave(IndominusRex rex) {
        SwimProfile p = active(rex);
        if (p == null) return true;
        return rex.swimState().idleTicks >= p.linger() || rex.getAirSupply() < rex.getMaxAirSupply() / 3;
    }

    // =========================================================================== the water around it

    /** The water's surface above this point (NaN if there is no water here within {@code reach} blocks up). */
    public static double surfaceY(Level level, Vec3 at, double reach) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at).mutable();
        FluidState f = level.getFluidState(p);
        if (!f.is(FluidTags.WATER)) {                       // feet just above the water? look one down
            p.move(0, -1, 0);
            f = level.getFluidState(p);
            if (!f.is(FluidTags.WATER)) return Double.NaN;
        }
        int top = (int) Math.ceil(at.y + reach);
        while (p.getY() < top) {
            BlockPos above = p.above();
            FluidState fa = level.getFluidState(above);
            if (!fa.is(FluidTags.WATER)) return p.getY() + f.getHeight(level, p);
            p.set(above);
            f = fa;
        }
        return p.getY() + 1.0D;
    }

    /** The bottom (top of the first solid block) below this point, at most {@code reach} blocks down. */
    public static double bottomY(Level level, Vec3 at, int reach) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at).mutable();
        for (int i = 0; i < reach; i++) {
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) return p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
            p.move(0, -1, 0);
        }
        return at.y - reach;
    }

    // =========================================================================== splashes (client)

    /**
     * Client, each stroke (IndominusAnimState#consumeStroke): at the surface a splash beside the body and a soft
     * paddling sound, louder for a bigger animal and a harder stroke; under the water a few bubbles.
     */
    public static void strokeEffects(IndominusRex rex, float strength, boolean left) {
        Level level = rex.level();
        float s = rex.sizeScale() / IndominusRex.MODEL_SCALE;
        float yaw = rex.yBodyRot * Mth.DEG_TO_RAD;
        double side = (left ? 0.55D : -0.55D) * rex.getBbWidth();
        double x = rex.getX() + Mth.cos(yaw) * side;
        double z = rex.getZ() + Mth.sin(yaw) * side;
        if (rex.isUnderWater()) {
            for (int i = 0; i < 2 + (int) (4 * s); i++) {
                level.addParticle(ParticleTypes.BUBBLE, x + (rex.getRandom().nextDouble() - 0.5D) * s,
                        rex.getY() + rex.getBbHeight() * (0.3D + 0.4D * rex.getRandom().nextDouble()),
                        z + (rex.getRandom().nextDouble() - 0.5D) * s, 0.0D, 0.06D, 0.0D);
            }
            return;
        }
        double surface = surfaceY(level, rex.position(), rex.getBbHeight() + 2.0D);
        if (Double.isNaN(surface)) return;
        int n = 3 + (int) (strength * 8.0F * Math.min(2.0F, s));
        for (int i = 0; i < n; i++) {
            level.addParticle(ParticleTypes.SPLASH, x + (rex.getRandom().nextDouble() - 0.5D) * 1.2D * s, surface + 0.05D,
                    z + (rex.getRandom().nextDouble() - 0.5D) * 1.2D * s, 0.0D, 0.0D, 0.0D);
        }
        if (strength > 0.35F && rex.getRandom().nextInt(3) == 0) {
            level.addParticle(ParticleTypes.BUBBLE_POP, x, surface + 0.05D, z, 0.0D, 0.02D, 0.0D);
        }
        SoundEvent sound = VanillaSounds.get(rex.isBaby() || s < 0.4F ? "entity.generic.swim" : "entity.player.swim");
        if (sound != null && !rex.isSilent()) {
            float volume = Mth.clamp((0.12F + 0.25F * strength) * (0.4F + s), 0.05F, 0.9F);
            float pitch = Mth.clamp(1.25F - 0.35F * s, 0.55F, 1.6F) + (rex.getRandom().nextFloat() - 0.5F) * 0.1F;
            level.playLocalSound(x, surface, z, sound, rex.getSoundSource(), volume, pitch, false);
        }
    }

    /** Client: a wading footfall throws up a little water. */
    public static void wadeSplash(IndominusRex rex, float strength, boolean left) {
        Level level = rex.level();
        double surface = surfaceY(level, rex.position(), rex.getBbHeight() + 2.0D);
        if (Double.isNaN(surface)) return;
        float s = rex.sizeScale() / IndominusRex.MODEL_SCALE;
        float yaw = rex.yBodyRot * Mth.DEG_TO_RAD;
        double side = (left ? 0.4D : -0.4D) * rex.getBbWidth();
        double x = rex.getX() + Mth.cos(yaw) * side;
        double z = rex.getZ() + Mth.sin(yaw) * side;
        for (int i = 0; i < 2 + (int) (strength * 6.0F * Math.min(2.0F, s)); i++) {
            level.addParticle(ParticleTypes.SPLASH, x + (rex.getRandom().nextDouble() - 0.5D) * s, surface + 0.05D,
                    z + (rex.getRandom().nextDouble() - 0.5D) * s, 0.0D, 0.0D, 0.0D);
        }
    }
}
