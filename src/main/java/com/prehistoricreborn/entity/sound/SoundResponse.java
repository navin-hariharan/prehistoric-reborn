package com.prehistoricreborn.entity.sound;

import java.util.Map;

/**
 * What an animal does about a sound it can't place (the per-species hearing policy - see IndominusRex#onHeard and
 * {@link PreyFright}):
 * <ul>
 *   <li>{@link #INVESTIGATE} - the hunters: freeze, turn, walk over, sniff and look round (IndominusAlertGoal).</li>
 *   <li>{@link #PREY_FLEE} - small and mid-sized prey: startle, give the alarm and RUN away from where the sound came
 *       from (the herd runs too), then stop at a safe distance, turn and watch it; they never go and look.</li>
 *   <li>{@link #STAND_GROUND} - the big, armed plant-eaters: turn to FACE the sound in an alert stance, the calves come
 *       in to the adults (the calf ring against a creature); they never walk toward it. A predator found that way is met
 *       as one that is seen (a threat display, the charge).</li>
 *   <li>{@link #CALM} - a tamed pet beside its owner (or told to sit): a glance, nothing more.</li>
 * </ul>
 * Pure Java (no Minecraft types) so the anim harness can test the table (PreyFrightTest).
 */
public enum SoundResponse {
    INVESTIGATE,
    PREY_FLEE,
    STAND_GROUND,
    CALM;

    /** Only the hunters walk over to a sound to see what made it. */
    public boolean investigates() {
        return this == INVESTIGATE;
    }

    /** Every species that is not a hunter (entity id path -> response). Anything not listed: see {@link #forSpecies}. */
    private static final Map<String, SoundResponse> TABLE = Map.ofEntries(
            // small / mid prey: they run
            Map.entry("hypsilophodon", PREY_FLEE),
            Map.entry("gallimimus", PREY_FLEE),
            Map.entry("parasaurolophus", PREY_FLEE),
            Map.entry("corythosaurus", PREY_FLEE),
            Map.entry("edmontosaurus", PREY_FLEE),
            Map.entry("lambeosaurus", PREY_FLEE),
            Map.entry("protoceratops", PREY_FLEE),
            Map.entry("microceratus", PREY_FLEE),
            Map.entry("oviraptor", PREY_FLEE),
            Map.entry("compsognathus", PREY_FLEE),
            // the big, armed plant-eaters: they face it
            Map.entry("triceratops", STAND_GROUND),
            Map.entry("styracosaurus", STAND_GROUND),
            Map.entry("sinoceratops", STAND_GROUND),
            Map.entry("ankylosaurus", STAND_GROUND),
            Map.entry("stegosaurus", STAND_GROUND),
            Map.entry("therizinosaurus", STAND_GROUND),
            Map.entry("pachycephalosaurus", STAND_GROUND),
            Map.entry("brachiosaurus", STAND_GROUND),
            Map.entry("diplodocus", STAND_GROUND),
            Map.entry("ankylodocus", STAND_GROUND),
            Map.entry("apatosaurus", STAND_GROUND),
            Map.entry("mamenchisaurus", STAND_GROUND),
            Map.entry("camarasaurus", STAND_GROUND),
            Map.entry("nigersaurus", STAND_GROUND),
            Map.entry("dreadnoughtus", STAND_GROUND),
            // hunters, even small ones: they still skulk over to look (the Microraptor; the Dimorphodon flushes into the
            // air at a blast - Dimorphodon#onHeard - but otherwise hunts by sound like the others)
            Map.entry("microraptor", INVESTIGATE),
            Map.entry("dimorphodon", INVESTIGATE));

    /**
     * The species' response ({@code id}: the entity type's id path, e.g. "gallimimus"). Not in the table: a plant-eater
     * stands its ground, anything else investigates.
     */
    public static SoundResponse forSpecies(String id, boolean herbivore) {
        SoundResponse r = TABLE.get(id);
        if (r != null) return r;
        return herbivore ? STAND_GROUND : INVESTIGATE;
    }

    /**
     * For one animal right now: a tamed one (any small pet, the Microraptor too) told to sit, or with its owner within
     * reach, is CALM ({@code ownerNear});
     * a tamed one away from its owner reacts as its kind does. With {@code fleeFromSounds} off (config) prey only stands
     * and looks (STAND_GROUND) - still never walking over.
     */
    public static SoundResponse resolve(SoundResponse species, boolean tame, boolean sitting, boolean ownerNear, boolean fleeFromSounds) {
        if (tame && (sitting || ownerNear)) return CALM;
        if (species == INVESTIGATE) return INVESTIGATE;
        if (species == PREY_FLEE && !fleeFromSounds) return STAND_GROUND;
        return species;
    }
}
