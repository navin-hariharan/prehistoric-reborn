package com.prehistoricreborn.entity.sauropod;

import com.prehistoricreborn.entity.IndominusPart;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;

/**
 * An extra hitbox along a sauropod's long neck or tail (beyond the five every dinosaur has: head, neck, tail base, mid
 * and tip). Sized in real blocks for an adult, scaled with the hatchling; placed every tick by {@link SauropodDinosaur}
 * along the neck / tail curve. Hits and right-clicks go to the animal like any other part.
 */
public class SauropodPart extends IndominusPart {
    private final float realWidth;
    private final float realHeight;
    private float partScale = 1.0F;

    public SauropodPart(SauropodDinosaur parent, String name, float width, float height, float damageScale) {
        super(parent, name, 0.0F, 0.0F, width, height, damageScale);
        this.realWidth = width;
        this.realHeight = height;
    }

    /** Hatchlings: shrink with the model (1 = an adult). */
    void setPartScale(float scale) {
        if (Math.abs(scale - this.partScale) > 1.0E-3F) {
            this.partScale = scale;
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.realWidth * this.partScale, this.realHeight * this.partScale);
    }
}
