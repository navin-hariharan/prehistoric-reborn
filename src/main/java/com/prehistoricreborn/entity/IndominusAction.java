package com.prehistoricreborn.entity;

import com.prehistoricreborn.lib.citadel.animation.Animation;
import org.jetbrains.annotations.Nullable;

/**
 * One-shot animations. Started on the server with {@link IndominusRex#playAction}, sent to clients as an
 * entity event byte (EVENT_BASE + ordinal) and layered additively on top of the current state/locomotion.
 *
 * duration = animation length in ticks, lock = ticks the entity is held in place (0 = may keep moving),
 * hit = tick at which an attack deals damage (attacks only).
 * <p>
 * Actions marked {@code keyframed} are full-body animations: they run on the entity's single Citadel-style
 * animation channel ({@link com.prehistoricreborn.lib.citadel.animation.IAnimatedEntity}), are authored as
 * keyframes with {@link com.prehistoricreborn.lib.citadel.client.model.ModelAnimator}, and attacks deal their
 * damage when the synced animation tick reaches {@code hitTick}.
 */
public enum IndominusAction {
    ROAR(52, 48, -1, true),
    BITE(14, 0, 7, true),
    CLAW_SWIPE(16, 0, 9, true),
    TAIL_WHIP(24, 20, 11, true),
    STOMP(22, 18, 13, true),
    HEADBUTT(18, 8, 8, true),
    FLINCH(10, 0, -1),
    STAGGER(28, 22, -1),
    RECOIL(14, 6, -1),
    STARTLE(18, 16, -1),
    ALERT_SNAP(10, 0, -1),
    CALM_SETTLE(40, 18, -1),
    SHAKE(36, 34, -1),
    SNIFF(44, 34, -1),
    SCRATCH(50, 48, -1),
    GROOM(56, 54, -1),
    STRETCH_NECK(50, 48, -1),
    STRETCH_LEGS(54, 52, -1),
    STRETCH_TAIL(40, 38, -1),
    CHEW(14, 0, -1),
    TEAR(16, 0, -1),
    SWALLOW(16, 0, -1),
    LAP(12, 0, -1),
    CHIRP(14, 0, -1),
    RUMBLE(44, 0, -1),
    HISS(32, 18, -1),
    SNARL(34, 0, -1),
    NUZZLE(44, 0, -1),
    LOOK_AROUND(80, 0, -1),
    GET_UP(32, 30, -1),
    YAWN(44, 32, -1),
    DREAM_TWITCH(12, 0, -1),
    EGG_NUDGE(40, 0, -1),
    // ---- Scorpios rex (appended: keeps every earlier id)
    /** Tail arches up over the back like a scorpion's, then flicks: venomous quills fly (hit tick 13). */
    SPINE_STRIKE(26, 14, 13, true),
    /** Crouch, spring, arms and claws thrown forward; lands on the quarry (hit tick 10). */
    POUNCE(22, 0, 10, true),
    // ---- Distortus rex
    /** The huge right hand reaches out, closes on the prey (hit tick 9) and lifts it up to its face. */
    GRAB(26, 10, 9, true),
    // ---- Indoraptor
    /** Crouch to a door, claws tick on the wood, hook round its edge and draw it open (the door opens on tick 22). */
    DOOR_OPEN(40, 38, -1, true),
    /** One hand's long claws tick on the floor / a door in a rolling sequence: the impatient drumming. */
    CLAW_TAP(32, 0, -1),
    /** The slow reach of one long arm toward its victim, fingers spread - then the claws snap shut (hit tick 32). */
    REACH(44, 40, 32, true),
    /** A slow, cold "smile": jaws part, head tilts, eyes narrow. */
    SMILE(36, 0, -1),
    /** One long arm comes up and the claws jab a button / pull a lever (on tick 7) - to open an iron door. */
    PRESS(16, 8, -1, true),
    /** Dilophosaurus: the threat display - head up, jaws open, the frill fanned and rattling. */
    FRILL_DISPLAY(40, 36, -1, true),
    /** Dilophosaurus: rears back and spits venom at the face (the venom flies on tick 13). */
    SPIT(26, 24, 13, true);

    /** Entity-event ids 70..(70+values-1); vanilla uses ids below 70. */
    public static final int EVENT_BASE = 70;
    private static final IndominusAction[] VALUES = values();

    public final int duration;
    public final int lock;
    public final int hitTick;
    public final boolean keyframed;
    /** Citadel animation object for this action (used by keyframed ones). */
    public final Animation animation;

    IndominusAction(int duration, int lock, int hitTick) {
        this(duration, lock, hitTick, false);
    }

    IndominusAction(int duration, int lock, int hitTick, boolean keyframed) {
        this.duration = duration;
        this.lock = lock;
        this.hitTick = hitTick;
        this.keyframed = keyframed;
        this.animation = Animation.create(duration);
    }

    /** All keyframed (body) animations, in a fixed order - the index is what gets synced. */
    public static final Animation[] BODY_ANIMATIONS = java.util.Arrays.stream(VALUES).filter(a -> a.keyframed)
            .map(a -> a.animation).toArray(Animation[]::new);

    @Nullable
    public static IndominusAction fromAnimation(Animation animation) {
        for (IndominusAction a : VALUES) {
            if (a.animation == animation) return a;
        }
        return null;
    }

    public byte eventId() {
        return (byte) (EVENT_BASE + this.ordinal());
    }

    @Nullable
    public static IndominusAction fromEvent(byte id) {
        int index = id - EVENT_BASE;
        return index >= 0 && index < VALUES.length ? VALUES[index] : null;
    }

    public boolean isAttack() {
        return this.hitTick >= 0;
    }
}
