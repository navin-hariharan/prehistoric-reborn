/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/animation/AnimationHandler.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): iLexiconn
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - networking goes through IAnimatedEntity#broadcastAnimation (vanilla entity events) instead of Citadel's channel
 *   - the Forge AnimationEvent start/tick events were removed (nothing listens to them here)
 */
package com.prehistoricreborn.lib.citadel.animation;

import net.minecraft.world.entity.Entity;

/**
 * Starts and ticks {@link Animation}s on both logical sides.
 *
 * @author iLexiconn (Citadel)
 */
public enum AnimationHandler {
    INSTANCE;

    /**
     * Server: starts {@code animation} and notifies all clients tracking the entity.
     */
    public <T extends Entity & IAnimatedEntity> void sendAnimationMessage(T entity, Animation animation) {
        if (entity.level().isClientSide()) {
            return;
        }
        entity.setAnimation(animation);
        entity.setAnimationTick(0);
        Animation[] all = entity.getAnimations();
        for (int i = 0; i < all.length; i++) {
            if (all[i] == animation) {
                entity.broadcastAnimation(i);
                return;
            }
        }
    }

    /**
     * Advances the current animation by one tick and clears it when finished. Call every tick on both sides.
     */
    public <T extends Entity & IAnimatedEntity> void updateAnimations(T entity) {
        if (entity.getAnimation() == null) {
            entity.setAnimation(IAnimatedEntity.NO_ANIMATION);
        } else if (entity.getAnimation() != IAnimatedEntity.NO_ANIMATION) {
            if (entity.getAnimationTick() < entity.getAnimation().getDuration()) {
                entity.setAnimationTick(entity.getAnimationTick() + 1);
            }
            if (entity.getAnimationTick() >= entity.getAnimation().getDuration()) {
                entity.setAnimationTick(0);
                entity.setAnimation(IAnimatedEntity.NO_ANIMATION);
            }
        }
    }
}
