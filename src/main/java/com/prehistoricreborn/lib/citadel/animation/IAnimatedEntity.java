/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/animation/IAnimatedEntity.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - added broadcastAnimation(int) so each entity syncs through vanilla entity events instead of Citadel's packet
 */
package com.prehistoricreborn.lib.citadel.animation;

/**
 * Implemented by entities that play {@link Animation}s.
 *
 * @author Alexthe666 (Citadel)
 */
public interface IAnimatedEntity {
    /**
     * An empty animation container.
     */
    Animation NO_ANIMATION = Animation.create(0);

    /**
     * @return the current animation tick
     */
    int getAnimationTick();

    /**
     * Sets the current animation tick to the given value.
     *
     * @param tick the new tick
     */
    void setAnimationTick(int tick);

    /**
     * @return the currently playing animation
     */
    Animation getAnimation();

    /**
     * Sets the currently playing animation.
     *
     * @param animation the new animation
     */
    void setAnimation(Animation animation);

    /**
     * @return an array of all the Animations this entity can play
     */
    Animation[] getAnimations();

    /**
     * Server side: tell every tracking client that animation {@code index} (into {@link #getAnimations()}) started.
     * (Prehistoric Reborn addition - replaces Citadel's AnimationMessage packet.)
     */
    void broadcastAnimation(int index);
}
