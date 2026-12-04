package com.prehistoricreborn.entity.mount;

/**
 * How far a ground mount's saddle sinks below its standing height as it goes faster (blocks, by ground speed in blocks
 * a tick): the quadruped gait carries the body lower at a walk, lower still at a run - the rider has to sink with the
 * seat or they would float above the saddle. Measured on each model by its anim harness (ElasmoHarness /
 * ParacerHarness / MammothHarness: RideCheck prints the seat's height in every ridden phase and fails if the rider, placed with this
 * drop, would be more than a little off the seat). Plain Java (the harness compiles it): a table of (speed, drop)
 * points, linearly interpolated, flat beyond the last.
 */
public final class SeatDrop {
    /** Elasmotherium: the ridden walk (~0.22 b/t), the gallop (~0.45), the horn charge (~0.65). */
    public static final float[][] ELASMOTHERIUM = {{0.0F, 0.0F}, {0.1F, 0.1F}, {0.22F, 0.13F}, {0.45F, 0.22F}, {0.65F, 0.24F}};
    /** Paraceratherium: the ridden walk (~0.17 b/t), the heavy trot (~0.29). */
    public static final float[][] PARACERATHERIUM = {{0.0F, 0.0F}, {0.08F, 0.2F}, {0.17F, 0.28F}, {0.29F, 0.41F}};
    /** Woolly Mammoth (a bull; the front seat): the ridden walk (~0.24 b/t), the sprint charge (~0.43). */
    public static final float[][] MAMMOTH = {{0.0F, 0.0F}, {0.1F, 0.12F}, {0.18F, 0.21F}, {0.24F, 0.25F}, {0.43F, 0.5F}};
    /** How fast the drop follows the speed (a fraction a tick, as the gait eases in and out). */
    public static final float EASE = 0.1F;

    private SeatDrop() {
    }

    /** The drop (blocks, at the adult size the table was measured at) at this ground speed (blocks a tick). */
    public static float at(float[][] table, double speed) {
        if (speed <= table[0][0]) return table[0][1];
        for (int i = 1; i < table.length; i++) {
            if (speed <= table[i][0]) {
                float t = (float) ((speed - table[i - 1][0]) / (table[i][0] - table[i - 1][0]));
                return table[i - 1][1] + t * (table[i][1] - table[i - 1][1]);
            }
        }
        return table[table.length - 1][1];
    }

    /** One tick of easing the current drop toward the drop at this speed. */
    public static float ease(float current, float[][] table, double speed) {
        return current + (at(table, speed) - current) * EASE;
    }
}
