package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Air-breathers (marine reptiles) come up for air: short of breath it heads straight for the surface - even in the
 * middle of a hunt, dragging what it holds - lifts its nostrils out, BLOWS (a spray of mist and a deep exhale) and
 * fills its lungs, then goes about its business. Water-breathers never use this.
 */
public class MarineBreatheGoal extends Goal {
    private final MarineAnimal animal;
    private int atSurface;
    private int ticks;
    private boolean blew;

    public MarineBreatheGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.animal.needsAir() && this.animal.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.animal.isAlive() && this.animal.isInWater() && this.ticks < 600
                && this.animal.getAirSupply() < this.animal.getMaxAirSupply() - 1;
    }

    @Override
    public void start() {
        this.atSurface = 0;
        this.ticks = 0;
        this.blew = false;
        this.animal.getNavigation().stop();
        ModLog.debug("{} surfaces to breathe (air {}/{})", ModLog.who(this.animal), this.animal.getAirSupply(), this.animal.getMaxAirSupply());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        this.ticks++;
        double top = a.maxFeetY();
        // straight up, still drifting forward a little
        Vec3 look = Vec3.directionFromRotation(0.0F, a.getYRot());
        a.getMoveControl().setWantedPosition(a.getX() + look.x * 2.0D, top + 0.2D, a.getZ() + look.z * 2.0D,
                a.getY() < top - 4.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK);
        if (a.getY() >= top - 0.4D) {
            if (a.getHeldPrey() == null) a.setMarinePhase(MarinePhase.BREATHE);
            this.atSurface++;
            if (!this.blew && this.atSurface > 4) {
                this.blew = true;
                this.blow();
            }
        }
    }

    /** The blow: a plume of spray from the nostrils and a deep exhale. */
    private void blow() {
        MarineAnimal a = this.animal;
        if (a.level() instanceof ServerLevel sl) {
            Vec3 n = a.mouthPoint().add(0.0D, 0.6D * a.sizeFactor(), 0.0D);
            for (int i = 0; i < 4; i++) {
                sl.sendParticles(ParticleTypes.SPLASH, n.x, n.y + i * 0.4D, n.z, 12, 0.25D, 0.25D, 0.25D, 0.15D);
            }
            sl.sendParticles(ParticleTypes.CLOUD, n.x, n.y + 0.6D, n.z, 6, 0.3D, 0.4D, 0.3D, 0.02D);
        }
        a.onBlow();
    }
}
