/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/client/model/LegArticulator.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): paul101 (code used with permission from JurassiCraft 1)
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - works on vanilla ModelPart; articulateLegPair is a direct port
 *   - added articulateBiped (lateral body roll + pair articulation) modelled on articulateQuadruped
 *   - takes the leg heights / scale as floats so it has no entity dependency
 */
package com.prehistoricreborn.lib.citadel.client.model;

import net.minecraft.client.model.geom.ModelPart;

/**
 * Applies {@link com.prehistoricreborn.lib.citadel.animation.LegSolver} heights to a model so the feet follow
 * uneven terrain: the body drops onto the lower side and the leg on higher ground bends.
 *
 * @author paul101 (Citadel; code used with permission from JurassiCraft 1)
 */
public final class LegArticulator {

    private LegArticulator() {}

    /**
     * Two-legged articulation (based on articulateQuadruped's hind-leg half).
     *
     * @param sc          blocks-to-model scale (the renderer scale of the entity)
     * @param heightLeft  how far the ground lies below the left foot (blocks)
     * @param heightRight how far the ground lies below the right foot (blocks)
     * @param sideSpacing distance between the two feet in blocks (for the body roll)
     */
    public static void articulateBiped(float sc, float heightLeft, float heightRight, float sideSpacing, ModelPart body,
                                       ModelPart leftThigh, ModelPart leftCalf, ModelPart leftFoot,
                                       ModelPart rightThigh, ModelPart rightCalf, ModelPart rightFoot,
                                       float rotThigh, float rotCalf, float rotFoot) {
        if (heightLeft > 0.0F || heightRight > 0.0F) {
            float avg = avg(heightLeft, heightRight);
            float roll = (float) Math.atan2(heightLeft - heightRight, Math.max(0.1F, sideSpacing * sc)) * 0.5F;
            body.y += 16.0F / sc * avg;
            body.zRot += roll;
            leftThigh.zRot -= roll;
            rightThigh.zRot -= roll;
            articulateLegPair(sc, heightLeft, heightRight, avg, -avg, leftThigh, leftCalf, leftFoot, rightThigh, rightCalf, rightFoot,
                    rotThigh, rotCalf, rotFoot);
        }
    }

    public static void articulateLegPair(float sc, float heightLeft, float heightRight, float avg, float offsetY,
                                         ModelPart leftThigh, ModelPart leftCalf, ModelPart leftFoot,
                                         ModelPart rightThigh, ModelPart rightCalf, ModelPart rightFoot,
                                         float rotThigh, float rotCalf, float rotFoot) {
        float difLeft = Math.max(0.0F, heightRight - heightLeft);
        float difRight = Math.max(0.0F, heightLeft - heightRight);
        leftThigh.y += 16.0F / sc * (Math.max(heightLeft, avg) + offsetY);
        rightThigh.y += 16.0F / sc * (Math.max(heightRight, avg) + offsetY);
        leftThigh.xRot -= rotThigh * difLeft;
        leftCalf.xRot += rotCalf * difLeft;
        rightThigh.xRot -= rotThigh * difRight;
        rightCalf.xRot += rotCalf * difRight;
        rightFoot.xRot -= rotFoot * Math.min(0.0F, heightRight - heightLeft);
        leftFoot.xRot -= rotFoot * Math.min(0.0F, heightLeft - heightRight);
    }

    private static float avg(float a, float b) {
        return (a + b) / 2;
    }
}
