/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/animation/LegSolver.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): paul101 (code used with permission from JurassiCraft 1)
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - 1.21 API: BlockPos.containing, Entity#level(), Entity#onGround()
 *   - removed the unused "isWing" flag from Leg
 *   - Leg#strideOffset: an extra forward offset the owner may set every tick (where the foot is in its stride),
 *     added to the fixed forward offset when probing the ground; 0 by default = Citadel's original behaviour
 */
package com.prehistoricreborn.lib.citadel.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;

/**
 * Terrain-following leg solver: for each foot it measures how far the ground lies below the entity's feet,
 * smoothed over time, so the model can drop that leg onto lower terrain (steps, slopes, ledges).
 *
 * @author paul101 (Citadel; code used with permission from JurassiCraft 1)
 */
public class LegSolver {
    public final Leg[] legs;

    public LegSolver(Leg... legs) {
        this.legs = legs;
    }

    public final void update(LivingEntity entity, float scale) {
        this.update(entity, entity.yBodyRot, scale);
    }

    public final void update(LivingEntity entity, float yaw, float scale) {
        double sideTheta = yaw / (180 / Math.PI);
        double sideX = Math.cos(sideTheta) * scale;
        double sideZ = Math.sin(sideTheta) * scale;
        double forwardTheta = sideTheta + Math.PI / 2;
        double forwardX = Math.cos(forwardTheta) * scale;
        double forwardZ = Math.sin(forwardTheta) * scale;
        for (Leg leg : this.legs) {
            leg.update(entity, sideX, sideZ, forwardX, forwardZ, scale);
        }
    }

    public static class Leg {
        public final float forward;
        public final float side;
        /** Extra forward offset (blocks before scaling) set by the owner each tick: the foot's place in its stride. */
        public float strideOffset;
        private final float range;
        private float height;
        private float prevHeight;

        public Leg(float forward, float side, float range) {
            this.forward = forward;
            this.side = side;
            this.range = range;
        }

        public float getHeight(float delta) {
            return this.prevHeight + (this.height - this.prevHeight) * delta;
        }

        public void update(LivingEntity entity, double sideX, double sideZ, double forwardX, double forwardZ, float scale) {
            this.prevHeight = this.height;
            double posY = entity.getY();
            float fwd = this.forward + this.strideOffset;
            float settledHeight = this.settle(entity, entity.getX() + sideX * this.side + forwardX * fwd, posY,
                    entity.getZ() + sideZ * this.side + forwardZ * fwd, this.height);
            this.height = Mth.clamp(settledHeight, -this.range * scale, this.range * scale);
        }

        protected float settle(LivingEntity entity, double x, double y, double z, float height) {
            BlockPos pos = BlockPos.containing(x, y + 1e-3, z);
            Vec3 vec3 = new Vec3(x, y, z);
            float dist = this.getDistance(entity.level(), pos, vec3);
            if ((double) (1.0F - dist) < 0.001D) {
                dist = this.getDistance(entity.level(), pos.below(), vec3) + (float) y % 1;
            } else {
                dist = (float) ((double) dist - (1.0D - y % 1.0D));
            }
            if (entity.onGround() && height <= dist) {
                return height == dist ? height : Math.min(height + this.getFallSpeed(), dist);
            } else if (height > 0) {
                return height == dist ? height : Math.max(height - this.getRiseSpeed(), dist);
            }
            return height;
        }

        protected float getDistance(Level world, BlockPos pos, Vec3 position) {
            BlockState state = world.getBlockState(pos);
            VoxelShape shape = state.getCollisionShape(world, pos);
            if (shape.isEmpty()) {
                return 1.0F;
            }
            Optional<Vec3> closest = shape.closestPointTo(position);
            if (closest.isEmpty()) {
                return 1.0F;
            } else {
                float closestY = Math.min((float) closest.get().y, 1.0F);
                return position.y < 0.0 ? closestY : 1.0F - closestY;
            }
        }

        protected float getFallSpeed() {
            return 0.25F;
        }

        protected float getRiseSpeed() {
            return 0.25F;
        }
    }
}
