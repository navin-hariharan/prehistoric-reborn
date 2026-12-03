/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/client/model/container/Transform.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - unchanged apart from package
 */
package com.prehistoricreborn.lib.citadel.client.model;

/**
 * Accumulated rotation / offset of one model part inside a keyframe.
 *
 * @author Alexthe666 (Citadel)
 */
public class Transform {
    private float rotationX;
    private float rotationY;
    private float rotationZ;
    private float offsetX;
    private float offsetY;
    private float offsetZ;

    public float getRotationX() { return this.rotationX; }
    public float getRotationY() { return this.rotationY; }
    public float getRotationZ() { return this.rotationZ; }
    public float getOffsetX() { return this.offsetX; }
    public float getOffsetY() { return this.offsetY; }
    public float getOffsetZ() { return this.offsetZ; }

    public void addRotation(float x, float y, float z) {
        this.rotationX += x;
        this.rotationY += y;
        this.rotationZ += z;
    }

    public void addOffset(float x, float y, float z) {
        this.offsetX += x;
        this.offsetY += y;
        this.offsetZ += z;
    }
}
