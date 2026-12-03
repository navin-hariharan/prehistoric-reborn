package com.prehistoricreborn.entity.sound;

/**
 * What kind of noise the Indominus heard. Decides whether it cares, how far it carries and how it reacts.
 * <p>
 * Hearing policy: it listens for PLAYERS (footsteps, voices, eating, blocks, thrown/shot objects landing),
 * other Prehistoric Reborn DINOSAURS, doors / redstone MECHANISMS (whoever works them), EXPLOSIONS (from up to
 * 250 blocks), lit FUSES such as creepers and TNT (32 blocks) and - only when it is hungry or hurt - the calls of
 * PREY animals. Every other mob's sounds (vanilla or other mods) are ignored.
 */
public enum SoundKind {
    /** Other player-made noise: blocks broken / placed, splashes, item use... */
    NOISE(1.0F, 0, false),
    /** A player's footsteps (never heard while sneaking). */
    STEP(1.0F, 0, false),
    /** Doors, trapdoors, fence gates, levers, buttons, pressure plates, bells, note blocks, pistons, chests... */
    MECHANISM(1.35F, 0, false),
    /** A thrown or shot object (by a player or a dinosaur) hitting something - lures it to where it LANDED. */
    IMPACT(1.45F, 0, false),
    /** Sounds a player makes directly (hurt, eating, attacking, drinking...). */
    PLAYER(1.15F, 0, false),
    /** Another Prehistoric Reborn dinosaur (not an Indominus). */
    DINOSAUR(1.1F, 0, false),
    /** Prey animal calls - only listened to when it is hungry or needs to heal. */
    CREATURE(1.0F, 0, false),
    /** Another Indominus. */
    CONSPECIFIC(0.4F, 0, false),
    /** A lit fuse: creeper hiss, primed TNT (or similar) - heard from 32 blocks. */
    FUSE(1.3F, 32, true),
    /** An explosion (TNT, creepers, bombs from other mods) - heard from 250 blocks; it goes to see what happened. */
    EXPLOSION(1.6F, 250, true),
    /** Something being hurt by a player right nearby. */
    THREAT(1.2F, 0, true);

    /** Multiplier on loudness: how attention-grabbing this kind of sound is. */
    public final float interest;
    /** Fixed hearing distance in blocks (0 = scales with the sound's volume and the hearingRange config). */
    public final int fixedRange;
    /** Alarming: may startle and makes it snarl / hiss. */
    public final boolean alarming;

    SoundKind(float interest, int fixedRange, boolean alarming) {
        this.interest = interest;
        this.fixedRange = fixedRange;
        this.alarming = alarming;
    }
}
