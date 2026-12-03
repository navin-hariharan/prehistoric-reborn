package com.prehistoricreborn.entity.marine;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.LookControl;

/**
 * Looking about for a swimmer: it turns only the HEAD (yHeadRot), never the x rotation. Vanilla's LookControl resets
 * the mob's x rotation to 0 every tick (resetXRotOnTick) and then pitches it toward what it looks at - but a swimmer's
 * x rotation is its whole BODY's pitch, set by {@link MarineMoveControl} (climbing, diving, the charge up from below)
 * and drawn by the renderer: the vanilla control ran right after the move control and wiped it out every tick, so the
 * animals could hardly climb or dive (the move control drives along the body's pitch) and never showed their pitch.
 */
public class MarineLookControl extends LookControl {
    private final MarineAnimal animal;

    public MarineLookControl(MarineAnimal animal) {
        super(animal);
        this.animal = animal;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        if (this.lookAtCooldown > 0) {
            this.lookAtCooldown--;
            double dx = this.wantedX - a.getX();
            double dz = this.wantedZ - a.getZ();
            if (dx * dx + dz * dz > 1.0E-4D) {
                float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                a.yHeadRot = Mth.approachDegrees(a.yHeadRot, want, this.yMaxRotSpeed);
            }
        } else {
            a.yHeadRot = Mth.approachDegrees(a.yHeadRot, a.yBodyRot, 6.0F);
        }
        float max = a.getMaxHeadYRot();
        float d = Mth.wrapDegrees(a.yHeadRot - a.yBodyRot);
        if (d > max) a.yHeadRot = a.yBodyRot + max;
        else if (d < -max) a.yHeadRot = a.yBodyRot - max;
    }
}
