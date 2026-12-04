package com.prehistoricreborn.entity.anim;

/**
 * The Leptictidium's hop, shared by the entity (which counts the hops off over the ground it covers, client side) and
 * its model's poser (client/model/LeptictidiumPoser). A kilogram on legs a few centimetres long: the shared gait cycle
 * (IndominusAnimState: one stride per ~4 leg lengths) would pump its legs a dozen times a second at a run - so it
 * bounds on its own, longer cycle: several of its body lengths a hop, ~4-5 hops a second; a brief touch-down sweeps
 * the feet back under it (as far as its legs reach, ~0.08 blocks), the rest of the hop it flies. Pure arithmetic.
 */
public final class LeptictidiumHop {
    private LeptictidiumHop() {}

    /** Ground speed (blocks per tick) where the hop starts / is full: its walk (~0.06) is on all fours, its trot (~0.11)
     *  and its run (~0.16) are hops. */
    public static final float FROM = 0.07F, FULL = 0.085F;
    /** How fast (per tick) the smoothed ground speed follows the real one (the change of gait takes a couple of ticks:
     *  slower, and the shared gait's fast little steps would show through the cross-fade). */
    public static final float EASE = 0.3F;
    /** How far back its feet sweep under it while they are down (blocks). */
    public static final float CONTACT_BLOCKS = 0.08F;

    /** One hop's length (blocks) at this ground speed: longer bounds the faster it goes. */
    public static float length(float speed) {
        return 0.25F + 2.8F * Math.max(0.0F, speed);
    }

    /** The share of a hop its feet are on the ground. */
    public static float contactShare(float speed) {
        return Math.max(0.08F, Math.min(0.3F, CONTACT_BLOCKS / length(speed)));
    }

    /** How high (model px) the hips fly at the top of a hop at this speed. */
    public static float height(float speed) {
        return Math.max(4.0F, Math.min(14.0F, 4.0F + 45.0F * speed));
    }

    /** 0..1: how much of a hop (rather than the walk on all fours) at this ground speed. */
    public static float weight(float speed) {
        return Math.max(0.0F, Math.min(1.0F, (speed - FROM) / (FULL - FROM)));
    }
}
