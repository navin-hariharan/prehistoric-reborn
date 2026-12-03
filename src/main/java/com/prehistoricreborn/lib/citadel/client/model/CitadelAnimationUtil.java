/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/client/model/AdvancedEntityModel.java and AdvancedModelBox.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - the procedural helpers the mod uses (faceTarget, chainSwing, chainWave) turned into static methods on vanilla
 *     ModelPart; the ones it doesn't use were left out
 *   - movementScale became an explicit parameter-free constant of 1 (Citadel's default)
 */
package com.prehistoricreborn.lib.citadel.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Citadel's procedural animation helpers for vanilla model parts.
 *
 * @author Alexthe666 (Citadel)
 */
public final class CitadelAnimationUtil {

    private CitadelAnimationUtil() {}

    /** Rotates the given parts to face a yaw / pitch (degrees), split evenly over the parts. */
    public static void faceTarget(float yaw, float pitch, float rotationDivisor, ModelPart... boxes) {
        float actualRotationDivisor = rotationDivisor * boxes.length;
        float yawAmount = yaw / (180.0F / (float) Math.PI) / actualRotationDivisor;
        float pitchAmount = pitch / (180.0F / (float) Math.PI) / actualRotationDivisor;
        for (ModelPart box : boxes) {
            box.yRot += yawAmount;
            box.xRot += pitchAmount;
        }
    }

    /** Swings (Y axis) a chain of parts like a wave travelling along it. */
    public static void chainSwing(ModelPart[] boxes, float speed, float degree, double rootOffset, float swing, float swingAmount) {
        float offset = calculateChainOffset(rootOffset, boxes);
        for (int index = 0; index < boxes.length; index++) {
            boxes[index].yRot += calculateChainRotation(speed, degree, swing, swingAmount, offset, index);
        }
    }

    /** Waves (X axis) a chain of parts. */
    public static void chainWave(ModelPart[] boxes, float speed, float degree, double rootOffset, float swing, float swingAmount) {
        float offset = calculateChainOffset(rootOffset, boxes);
        for (int index = 0; index < boxes.length; index++) {
            boxes[index].xRot += calculateChainRotation(speed, degree, swing, swingAmount, offset, index);
        }
    }

    private static float calculateChainRotation(float speed, float degree, float swing, float swingAmount, float offset, int boxIndex) {
        return Mth.cos(swing * speed + offset * boxIndex) * swingAmount * degree;
    }

    private static float calculateChainOffset(double rootOffset, ModelPart... boxes) {
        return (float) ((rootOffset * Math.PI) / (2 * boxes.length));
    }
}
