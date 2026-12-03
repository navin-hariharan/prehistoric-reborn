/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/animation/Animation.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - removed the deprecated numeric-id API
 */
package com.prehistoricreborn.lib.citadel.animation;

/**
 * A timed, server-synced animation (one "body animation" channel per entity).
 *
 * @author Alexthe666 (Citadel)
 */
public class Animation {
    private final int duration;

    private Animation(int duration) {
        this.duration = duration;
    }

    /**
     * @param duration the animation duration in ticks
     * @return an animation with the given duration
     */
    public static Animation create(int duration) {
        return new Animation(duration);
    }

    /**
     * @return the duration of this animation in ticks
     */
    public int getDuration() {
        return this.duration;
    }
}
