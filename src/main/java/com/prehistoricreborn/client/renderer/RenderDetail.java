package com.prehistoricreborn.client.renderer;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;

/** Level of detail shared by the dinosaur renderers. */
final class RenderDetail {
    /** Blocks of distance per unit of model scale beyond which the teeth are under a pixel or two (48 blocks for an
     *  adult Indominus, 17 for a Dilophosaurus, a third of that for hatchlings). */
    private static final double TEETH_RANGE = 40.0D;

    private RenderDetail() {}

    /** Far enough off that the small details (the teeth) are left out. */
    static boolean distant(EntityRenderDispatcher dispatcher, IndominusRex entity) {
        double range = TEETH_RANGE * entity.modelScale();
        return dispatcher.distanceToSqr(entity) > range * range;
    }
}
