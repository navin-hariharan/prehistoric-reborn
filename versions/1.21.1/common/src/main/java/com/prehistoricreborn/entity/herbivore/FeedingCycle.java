package com.prehistoricreborn.entity.herbivore;

/**
 * The timeline of one MEAL of a plant-eater, shared by the server (the feeding goals play the bite / chew / swallow
 * actions and eat the plant on these ticks: {@link HerbivoreGrazeGoal}, the pets' grazing goals, the Mamenchisaurus'
 * reach feeding) and the client (client/model/FeedingAnimator moves the head to the plant, bites, tugs, lifts the head
 * to chew and look round, and swallows on the same ticks). Plain numbers: the anim harness drives it too.
 * <pre>
 *   0 .. 14   the head goes down / up / out to the plant and hovers over it (a hadrosaur rises onto its hind legs
 *             for high leaves)
 *  14 .. 26   BITE 1: in, the jaws close on it (20), the tug - grass cropped upward, leaves stripped sideways, a cane
 *             pulled down
 *  26 .. 46   the head lifts part way while it chews (or gulps: a sauropod doesn't chew) and glances round
 *  46 .. 60   down again, BITE 2 (54) and its tug
 *  60 .. 88   lifted, chewing, looking round
 *  88         SWALLOW: the plant is eaten (mobGriefing permitting the block changes)
 *  88 .. 100  the swallow; the head comes back up
 * </pre>
 */
public final class FeedingCycle {
    private FeedingCycle() {
    }

    /** How it eats this food: picked by the plant (PlantFood) - the animation's style of bite and tug. */
    public enum Style {
        /** Cropping low plants at the ground: nose down, a bite and an upward tug that tears the stems. */
        GRAZE,
        /** Plucking from a shrub / bush / crop at mid height: the head comes in level, a bite and a pull back. */
        BROWSE,
        /** Stripping leaves from a branch: the jaws close on the twig and the head is dragged sideways along it. */
        STRIP,
        /** A tall stem (bamboo, cane, kelp, vines): bitten and pulled down and back. */
        PULL,
        /** Water plants: the muzzle dipped under, a bite, lifted out dripping. */
        DIP;

        private static final Style[] VALUES = values();

        public static Style of(int i) {
            return i >= 0 && i < VALUES.length ? VALUES[i] : GRAZE;
        }
    }

    /** Length of a meal (ticks). */
    public static final int LENGTH = 100;
    /** The ticks the jaws close on the plant (the TEAR action is played on these). */
    public static final int[] BITES = {20, 54};
    /** The chewing (CHEW actions). */
    public static final int[] CHEWS = {31, 37, 43, 65, 71, 77, 83};
    /** The swallow: the plant is eaten now. */
    public static final int SWALLOW = 88;

    /** The action to play on this meal tick: 1 bite, 2 chew, 3 swallow, 0 none. */
    public static int eventAt(int tick) {
        for (int b : BITES) if (tick == b) return 1;
        for (int c : CHEWS) if (tick == c) return 2;
        return tick == SWALLOW ? 3 : 0;
    }

    // ------------------------------------------------------------------------------------- client envelopes

    /** How far the head has come down / out to the plant (0 at the start of the meal .. 1). */
    public static float approach(float t) {
        return smooth(t / 14.0F);
    }

    /**
     * How much the head is lifted off the plant (0 = at it .. 1 = back to its normal carriage): up between the bites
     * while it chews, then down again for the next bite; up after the swallow.
     */
    public static float lift(float t) {
        float l = 0.0F;
        // after bite 1: up over 27..35, held, down over 42..50
        l = Math.max(l, smooth((t - 27.0F) / 8.0F) * (1.0F - smooth((t - 42.0F) / 8.0F)));
        // after bite 2: up, held through the chewing and the swallow
        l = Math.max(l, smooth((t - 61.0F) / 8.0F));
        return l;
    }

    /** The bite: 0..1 the dart in (it closes the last gap to the plant), peaking at each bite tick. */
    public static float dart(float t) {
        float d = 0.0F;
        for (int b : BITES) d = Math.max(d, smooth((t - (b - 6.0F)) / 5.0F) * (1.0F - smooth((t - (b + 3.0F)) / 4.0F)));
        return d;
    }

    /** The jaws: 0 closed .. 1 wide, opening as it comes in, snapping shut on the bite tick. */
    public static float jawOpen(float t) {
        float o = 0.0F;
        for (int b : BITES) {
            float in = smooth((t - (b - 8.0F)) / 6.0F);
            float shut = smooth((t - (b - 0.5F)) / 1.5F);
            o = Math.max(o, in * (1.0F - shut));
        }
        return o;
    }

    /** The tug after a bite (0..1..0): tearing the mouthful free. Which bite it is: {@link #biteIndex}. */
    public static float tug(float t) {
        float g = 0.0F;
        for (int b : BITES) g = Math.max(g, bell(t, b + 4.5F, 4.5F));
        return g;
    }

    /** 0 for the first bite (and before), 1 for the second: the tugs alternate sides. */
    public static int biteIndex(float t) {
        return t < (BITES[0] + BITES[1]) * 0.5F ? 0 : 1;
    }

    /** Chewing: 0..1 how much the jaws are working now (between the bites and up to the swallow). */
    public static float chewing(float t) {
        float c = smooth((t - 26.0F) / 4.0F) * (1.0F - smooth((t - 46.0F) / 4.0F));
        c = Math.max(c, smooth((t - 60.0F) / 4.0F) * (1.0F - smooth((t - 86.0F) / 3.0F)));
        return c;
    }

    /** The swallow (0..1..0) after each mouthful (a sauropod's gulp) and the final one at {@link #SWALLOW}. */
    public static float swallow(float t) {
        return Math.max(bell(t, SWALLOW + 4.0F, 7.0F), 0.6F * Math.max(bell(t, BITES[0] + 9.0F, 6.0F), bell(t, BITES[1] + 9.0F, 6.0F)));
    }

    /** Where along the neck a swallowed mouthful is (0 at the head .. 1 at the chest), or -1: a sauropod's gulp. */
    public static float bolus(float t) {
        for (int b : BITES) {
            float u = (t - (b + 4.0F)) / 18.0F;
            if (u >= 0.0F && u <= 1.0F) return u;
        }
        float u = (t - SWALLOW) / 18.0F;
        return u >= 0.0F && u <= 1.0F ? u : -1.0F;
    }

    public static float smooth(float x) {
        x = x < 0.0F ? 0.0F : Math.min(x, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    public static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }
}
