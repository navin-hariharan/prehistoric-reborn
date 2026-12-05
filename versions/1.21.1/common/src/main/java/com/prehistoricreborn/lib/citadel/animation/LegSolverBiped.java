/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/animation/LegSolverQuadruped.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): paul101 (code used with permission from JurassiCraft 1)
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - turned into a two-legged (biped) variant for theropods; structure follows LegSolverQuadruped
 */
package com.prehistoricreborn.lib.citadel.animation;

/**
 * Two-legged version of Citadel's LegSolverQuadruped (left / right hind legs).
 */
public final class LegSolverBiped extends LegSolver {
    public final Leg left, right;

    /**
     * @param forward offset of the feet along the body axis (blocks before scaling, negative = behind centre)
     * @param side    sideways offset of each foot (blocks before scaling)
     * @param range   maximum height difference each leg may reach (blocks before scaling)
     */
    public LegSolverBiped(float forward, float side, float range) {
        super(new Leg(forward, side, range), new Leg(forward, -side, range));
        this.left = this.legs[0];
        this.right = this.legs[1];
    }
}
