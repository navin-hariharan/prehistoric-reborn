package com.prehistoricreborn.entity.sound;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * How often the animals use their VOICES: mostly quiet, like real animals. A grazing herd is heard munching and
 * breathing, with a grunt or a contact call now and then - not a call on every mouthful.
 * <ul>
 *   <li>The ambient sound (vanilla's random timer, {@link #ambientInterval}): every ~25 s for small pets and
 *       plant-eaters, ~37 s for the bigger plant-eaters, ~47 s for hunters (a predator doesn't advertise), ~54 s for
 *       the sauropods; babies a little more often. It is played at a modest volume ({@link #ambientVolume}), so it
 *       doesn't carry across the map.</li>
 *   <li>The herd rule ({@link #mayAmbient}): the more of its own kind are near, the rarer each one's idle call, and
 *       one that has just heard a herd-mate call keeps quiet - ten animals sound like a herd, not like ten alarms.</li>
 *   <li>Idle actions ({@link #QUIET_ACTIONS}: chewing, sniffing, yawning, nuzzling, nudging eggs...) never use the
 *       voice; a non-voice sound mapped to one (the bite's crunch, a sniff, a dig) is played softly.</li>
 *   <li>Calm calls ({@link #CALL_ACTIONS}: chirps, rumbles while nothing is going on) share one budget with the
 *       ambient sound ({@link #CALL_GAP_IDLE}) and keep to the herd rule; when something IS going on (a hunt, a
 *       threat, being hurt, the herd alarm) they go through at once.</li>
 *   <li>Roars, threats and attacks are never held back: they only come on real triggers anyway.</li>
 * </ul>
 * tools/sound_tools/audit_chatter.py reads the numbers here to estimate every animal's calls a minute.
 */
public final class VoiceGate {
    private VoiceGate() {
    }

    // ---- the ambient sound: base interval in ticks (vanilla adds a random wait of ~40 ticks on top)
    /** Small pets and small plant-eaters: one every ~25 s. */
    public static final int SMALL_INTERVAL = 460;
    /** Small hunters (and the small flyers): ~30 s. */
    public static final int SMALL_PREDATOR_INTERVAL = 560;
    /** The bigger plant-eaters: ~37 s. */
    public static final int HERBIVORE_INTERVAL = 700;
    /** Hunters: ~47 s - and their ambient is a low growl or a breath, never the hunting roar. */
    public static final int PREDATOR_INTERVAL = 900;
    /** Sea reptiles and whales: ~47 s. */
    public static final int MARINE_INTERVAL = 900;
    /** Sauropods and other giants: ~54 s of low, infrequent rumbles. */
    public static final int GIANT_INTERVAL = 1040;
    /** Babies call a little more often. */
    public static final float BABY_SCALE = 0.6F;

    // ---- size classes (the entity type's width, blocks)
    public static final float SMALL_WIDTH = 0.9F;
    public static final float LARGE_WIDTH = 1.9F;
    public static final float GIANT_WIDTH = 3.5F;

    // ---- how loud the ambient sound is (vanilla: it carries attenuation distance x max(1, volume))
    public static final float SMALL_AMBIENT_VOLUME = 0.6F;
    public static final float MEDIUM_AMBIENT_VOLUME = 0.8F;
    public static final float LARGE_AMBIENT_VOLUME = 1.0F;
    public static final float GIANT_AMBIENT_VOLUME = 1.5F;

    // ---- the herd rule
    /** Herd-mates (the same species) within this many blocks count. */
    public static final double HERD_RADIUS = 24.0D;
    /** A herd-mate that called in the last 5 s hushes an idle call. */
    public static final int HERD_HUSH = 100;
    /** An idle call goes ahead with chance 1 / (1 + HERD_DAMPING x herd-mates near). */
    public static final float HERD_DAMPING = 0.5F;

    // ---- calls
    /** Calm calls at most once per 15 s for one animal, and never sooner than this share of its ambient interval
     *  after its last call (a hunter: ~34 s); babies every 15 s at most. */
    public static final int CALL_GAP_IDLE = 300;
    public static final float CALL_GAP_SHARE = 0.75F;
    /** Even urgent calls: never two voice sounds within 0.8 s. */
    public static final int CALL_GAP_URGENT = 16;
    /** A calm call is no louder than the ambient x this. */
    public static final float CALM_CALL_VOLUME = 1.5F;
    /** Non-voice sounds of idle actions (a sniff, the bite's crunch, a dig). */
    public static final float QUIET_VOLUME = 0.5F;
    /** Chewing (many a meal): softer still. */
    public static final float CHEW_VOLUME = 0.3F;

    /** Idle / maintenance actions: never a voice. */
    public static final Set<IndominusAction> QUIET_ACTIONS = EnumSet.of(
            IndominusAction.CHEW, IndominusAction.TEAR, IndominusAction.SWALLOW, IndominusAction.LAP,
            IndominusAction.SNIFF, IndominusAction.SCRATCH, IndominusAction.GROOM, IndominusAction.SHAKE,
            IndominusAction.STRETCH_NECK, IndominusAction.STRETCH_LEGS, IndominusAction.STRETCH_TAIL,
            IndominusAction.YAWN, IndominusAction.NUZZLE, IndominusAction.EGG_NUDGE, IndominusAction.LOOK_AROUND,
            IndominusAction.CALM_SETTLE, IndominusAction.DREAM_TWITCH, IndominusAction.GET_UP, IndominusAction.CLAW_TAP,
            IndominusAction.SMILE);
    /** Social calls: rationed while calm, free when something is going on. */
    public static final Set<IndominusAction> CALL_ACTIONS = EnumSet.of(IndominusAction.CHIRP, IndominusAction.RUMBLE);

    /** The last part of an event name that is not a voice (footfalls, digging, crunching, sniffing, breathing...). */
    private static final Set<String> NON_VOICE = Set.of("step", "step_far", "step_run", "dig", "crunch", "sniff",
            "snuffle", "breath", "pant", "snort", "gulp", "lick", "peck", "clack", "click", "claw_tap", "scrape", "flap",
            "swim", "dive", "blow", "spray", "tongue", "heartbeat", "sneeze", "rattle", "spine", "armour", "club", "ram",
            "stab", "grip", "lash", "shove", "headslap", "snap", "spit", "pin", "spar", "stand", "feed", "beep", "cough",
            "death_roll", "charge");
    private static final Map<SoundEvent, Boolean> VOICE = new IdentityHashMap<>();

    /** Is this sound a voice (a call, grunt, roar...)? Vanilla sounds (eating, drinking, sniffing) are not. */
    public static boolean isVoice(SoundEvent sound) {
        synchronized (VOICE) {
            return VOICE.computeIfAbsent(sound, s -> {
                ResourceLocation id = s.getLocation();
                if (!PrehistoricReborn.MODID.equals(id.getNamespace())) return false;
                String path = id.getPath();
                return !NON_VOICE.contains(path.substring(path.lastIndexOf('.') + 1));
            });
        }
    }

    // =========================================================================== the ambient sound

    /** The ambient interval (ticks) by size and diet, x the species' {@link IndominusRex#chattiness()}. */
    public static int ambientInterval(IndominusRex r) {
        float width = r.getType().getWidth();
        boolean plants = r instanceof SmallPetDinosaur || r.isHerbivore();
        int base;
        if (r instanceof SauropodDinosaur || width >= GIANT_WIDTH) base = GIANT_INTERVAL;
        else if (r instanceof MarineAnimal) base = MARINE_INTERVAL;
        else if (width < SMALL_WIDTH) base = plants ? SMALL_INTERVAL : SMALL_PREDATOR_INTERVAL;
        else base = plants ? HERBIVORE_INTERVAL : PREDATOR_INTERVAL;
        float scale = (r.isBaby() ? BABY_SCALE : 1.0F) / Math.max(0.1F, r.chattiness());
        return Math.max(60, Math.round(base * scale));
    }

    /** The ambient sound's volume by size: the giants' low rumbles carry, a small animal's grunt doesn't. */
    public static float ambientVolume(IndominusRex r) {
        float width = r.getType().getWidth();
        float v;
        if (r instanceof SauropodDinosaur || width >= GIANT_WIDTH) v = GIANT_AMBIENT_VOLUME;
        else if (width < SMALL_WIDTH) v = SMALL_AMBIENT_VOLUME;
        else if (width < LARGE_WIDTH) v = MEDIUM_AMBIENT_VOLUME;
        else v = LARGE_AMBIENT_VOLUME;
        return r.isBaby() ? Math.min(v, SMALL_AMBIENT_VOLUME) : v;
    }

    /** May it make its idle call now? Not right after its own last call, not over a herd-mate, rarer in a crowd. */
    public static boolean mayAmbient(IndominusRex r) {
        long now = r.level().getGameTime();
        if (now - r.lastVoiceTime() < ambientInterval(r) / 2) return false;
        int mates = 0;
        for (IndominusRex o : r.level().getEntitiesOfClass(IndominusRex.class, r.getBoundingBox().inflate(HERD_RADIUS),
                o -> o != r && o.isAlive() && o.getType() == r.getType())) {
            if (now - o.lastVoiceTime() < HERD_HUSH) return false;
            mates++;
        }
        return mates == 0 || r.getRandom().nextFloat() * (1.0F + HERD_DAMPING * mates) < 1.0F;
    }

    // =========================================================================== actions

    /** Is something going on (hunting, threatened, hurt, fleeing, alarmed)? Then calls are not rationed. */
    public static boolean calm(IndominusRex r) {
        if (r.getTarget() != null || r.hurtTime > 0 || r.isRetreating()) return false;
        IndominusState s = r.getBehaviourState();
        return s == IndominusState.IDLE || s == IndominusState.FEED || s == IndominusState.DRINK || s == IndominusState.REST
                || s == IndominusState.NEST || s == IndominusState.SLEEP;
    }

    /**
     * The volume an action's sound plays at, or a negative number for none: idle actions keep their voice to
     * themselves, calm calls are rationed (urgent: a call that answers, warns or greets its owner - never held
     * back but for a 0.8 s gap).
     */
    public static float actionVolume(IndominusRex r, IndominusAction action, SoundEvent sound, float volume, boolean urgent) {
        boolean voice = isVoice(sound);
        if (QUIET_ACTIONS.contains(action)) {
            if (voice) return -1.0F;
            return Math.min(volume, action == IndominusAction.CHEW ? CHEW_VOLUME : QUIET_VOLUME);
        }
        if (!voice || !CALL_ACTIONS.contains(action)) return volume;
        long now = r.level().getGameTime();
        if (urgent || !calm(r)) return now - r.lastVoiceTime() < CALL_GAP_URGENT ? -1.0F : volume;
        if (r.getBehaviourState() == IndominusState.SLEEP) return -1.0F;
        int gap = callGap(r);
        if (now - r.lastVoiceTime() < gap || herdHushed(r)) return -1.0F;
        return Math.min(volume, Math.max(ambientVolume(r), 1.0F) * CALM_CALL_VOLUME);
    }

    /** The shortest time (ticks) between its calm calls. */
    public static int callGap(IndominusRex r) {
        int gap = Math.max(CALL_GAP_IDLE, Math.round(ambientInterval(r) * CALL_GAP_SHARE));     // (ambientInterval has the baby scale)
        return r.isBaby() ? CALL_GAP_IDLE : gap;
    }

    /** Has a herd-mate (its own species, within HERD_RADIUS) called in the last HERD_HUSH ticks? Then it keeps quiet. */
    public static boolean herdHushed(IndominusRex r) {
        long now = r.level().getGameTime();
        for (IndominusRex o : r.level().getEntitiesOfClass(IndominusRex.class, r.getBoundingBox().inflate(HERD_RADIUS),
                o -> o != r && o.isAlive() && o.getType() == r.getType())) {
            if (now - o.lastVoiceTime() < HERD_HUSH) return true;
        }
        return false;
    }
}
