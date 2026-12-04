package com.prehistoricreborn.entity.anim;

/**
 * The Beelzebufo's hop, shared by the entity (which counts the hops off over the ground it covers, client side) and its
 * model's poser (client/model/BeelzebufoPoser). A frog does not trot: slowly it crawls on all fours (the shared gait);
 * faster it HOPS - lands on its fore feet, squats, kicks off with both hind legs together and flies, the legs trailing
 * straight out behind, then tucks them and reaches for the next landing. All distances are in the animal's OWN size:
 * "own blocks" (blocks / (sizeScale / 0.5), so a froglet's hops are its size) and model units (32 to an own block: the
 * adult's model scale is 0.5). Pure arithmetic.
 */
public final class BeelzebufoHop {
    private BeelzebufoHop() {}

    /** Model units per own block (the adult's renderer scale 0.5: 16 / 0.5). */
    public static final float UNITS = 32.0F;
    /** Own ground speed (own blocks per tick) where the hop starts / is full: below it crawls (its walk ~0.052; the shared rig's trot - its legs too short for it - never shows: the hop has taken over by then). */
    public static final float FROM = 0.054F, FULL = 0.066F;
    /** How fast (per tick) the smoothed ground speed follows the real one. */
    public static final float EASE = 0.3F;
    /** How far the body travels over the planted feet in a touch-down (own blocks): the feet sweep back that far. */
    public static final float CONTACT_BLOCKS = 0.22F;
    /** The squat into a landing and the rise of the kick-off while the feet are down (model units). */
    public static final float SQUAT = 1.25F, RISE = 1.5F;

    /** One hop's length (own blocks) at this own ground speed: longer bounds the faster it goes. */
    public static float length(float speed) {
        return 0.7F + 5.0F * Math.max(0.0F, speed);
    }

    /** The share of a hop its feet are on the ground. */
    public static float contactShare(float speed) {
        return Math.max(0.1F, Math.min(0.4F, CONTACT_BLOCKS / length(speed)));
    }

    /** How high (model units) the hips fly at the top of a hop at this own speed. */
    public static float height(float speed) {
        return Math.max(4.0F, Math.min(12.0F, 3.0F + 40.0F * speed));
    }

    /** 0..1: how much of a hop (rather than the crawl) at this own ground speed. */
    public static float weight(float speed) {
        return Math.max(0.0F, Math.min(1.0F, (speed - FROM) / (FULL - FROM)));
    }

    /** The planted feet's sweep in a touch-down (model units): the body's travel while they are down. */
    public static float contactUnits() {
        return CONTACT_BLOCKS * UNITS;
    }

    /** Where in the touch-down (0..1) the hips are lowered by (model units, + = down): the squat, then the rise. */
    public static float contactDrop(float k) {
        float squat = SQUAT * (float) Math.sin(Math.PI * Math.min(1.0F, k / 0.7F));
        float rise = RISE * smooth((k - 0.45F) / 0.55F);
        return squat - rise;
    }

    /** The hips' height above the rest pose through the flight (model units, + = up), x 0..1 of the flight. */
    public static float flightLift(float x, float speed) {
        return RISE * (1.0F - x) + height(speed) * 4.0F * x * (1.0F - x);
    }

    /**
     * The hop cycle as the animal keeps it (client side, and the anim harness): counted off over the ground it covers in
     * its own size; the blend into the hop follows the speed but never drops in mid-air - a hop begun is finished (the
     * cycle runs on to the landing) - and changes by at most a fifth a tick, so starting and stopping never snap the legs.
     */
    public static final class State {
        private float phase, phaseO, ground, groundO, blend, blendO;

        /** One tick: d = the ground covered this tick in own blocks. */
        public void tick(float d) {
            this.phaseO = this.phase;
            this.groundO = this.ground;
            this.blendO = this.blend;
            this.ground += (d - this.ground) * EASE;
            float target = weight(this.ground);
            float shapeSpeed = Math.max(this.ground, FULL);
            float f = this.phase - (float) Math.floor(this.phase);
            boolean air = f >= contactShare(shapeSpeed);
            if (target < this.blend && air) target = this.blend;           // (finish the hop in the air first)
            this.blend += Math.max(-0.2F, Math.min(0.2F, target - this.blend));
            float adv = d / length(shapeSpeed);
            if (this.blend > 0.0F && air) adv = Math.max(adv, 0.06F);       // (a hop in the air carries on to its landing)
            this.phase += adv;
            if (this.phase > 1000.0F) {
                this.phase -= 1000.0F;
                this.phaseO -= 1000.0F;
            }
        }

        public float phase(float pt) {
            return this.phaseO + (this.phase - this.phaseO) * pt;
        }

        /** The own ground speed for the hop's shape (never below the full hop's). */
        public float speed(float pt) {
            return Math.max(FULL, this.groundO + (this.ground - this.groundO) * pt);
        }

        public float blend(float pt) {
            return this.blendO + (this.blend - this.blendO) * pt;
        }
    }

    private static float smooth(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }
}
