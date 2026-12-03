package com.prehistoricreborn.entity;

/**
 * Continuous behaviour states. Exactly one is active at a time; it is synced to clients and the
 * animation system blends smoothly between them (see IndominusAnimState).
 */
public enum IndominusState {
    IDLE(0.10F),
    ALERT(0.22F),     // heard something: listening pose, head tracking the sound
    SLEEP(0.045F),    // lying down, curled
    REST(0.06F),      // sitting / crouched rest
    THREAT(0.12F),    // threat display: body puffed, tail raised, spikes bristled
    SUBMIT(0.10F),    // submission: head low, tail tucked, backing off
    FEED(0.09F),      // head down eating
    DRINK(0.09F),     // head down drinking
    NEST(0.07F);      // crouched over eggs

    /** Per-tick blend rate used by the client to fade this state's pose in and out. */
    public final float blendRate;

    IndominusState(float blendRate) {
        this.blendRate = blendRate;
    }

    public static IndominusState byId(int id) {
        IndominusState[] values = values();
        return id >= 0 && id < values.length ? values[id] : IDLE;
    }
}
