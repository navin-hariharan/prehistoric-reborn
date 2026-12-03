package com.prehistoricreborn.entity.sound;

/**
 * Rate limit for the calls an animal makes in reaction to what it HEARS (the Pachycephalosaurus' threat snort / bellow
 * at a bell, a goat horn, a note block - or any sound it snaps round at). A bell on a redstone clock, a villager ringing
 * it all day or a player spamming it would otherwise set it off every second: it still turns, listens and goes for the
 * noise, but its voice (and the display that goes with it) comes at most once per {@code cooldown} ticks - and a herd
 * takes turns ({@link #HERD_SPACING}) instead of all calling in the same tick.
 * <p>
 * Pure Java (game time in ticks in, yes / no out) so the anim harness can test it without Minecraft.
 */
public final class NoiseCallGate {
    /** Ticks between two herd-mates' calls at the same noise (one answers, the next a moment later). */
    public static final int HERD_SPACING = 30;
    /** A noise at least this far (blocks) from the last one it listened to is a new one: it listens again. */
    public static final double NEW_SOURCE_DISTANCE = 8.0D;

    private static final long NEVER = Long.MIN_VALUE / 4;

    private long lastCall = NEVER;
    private long lastListen = NEVER;

    /** Game time of its last call (for the herd: {@link #tryCall}'s {@code herdLastCall}). */
    public long lastCall() {
        return this.lastCall;
    }

    /** Its own cooldown is over (cheap check before looking for herd-mates). */
    public boolean ready(long now, int cooldown) {
        return now - this.lastCall >= cooldown;
    }

    /**
     * May it call now? Yes once its own cooldown is over and no herd-mate called within {@link #HERD_SPACING} ticks
     * (the newest of their {@link #lastCall()}s, or a very old time if none). A yes starts the cooldown.
     */
    public boolean tryCall(long now, int cooldown, long herdLastCall) {
        if (!this.ready(now, cooldown)) return false;
        if (now - herdLastCall < HERD_SPACING) return false;
        this.lastCall = now;
        return true;
    }

    /** May it stop and LISTEN again (the head-up, head-cocked stance)? Once per cooldown - or at once for a new noise. */
    public boolean mayListen(long now, int cooldown, boolean newSource) {
        return newSource || now - this.lastListen >= cooldown;
    }

    public void listened(long now) {
        this.lastListen = now;
    }

    /** A very old time: no call. */
    public static long never() {
        return NEVER;
    }
}
