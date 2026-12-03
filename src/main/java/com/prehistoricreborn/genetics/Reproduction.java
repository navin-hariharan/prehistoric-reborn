package com.prehistoricreborn.genetics;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * How each animal of the mod reproduces.
 * <ul>
 *   <li>{@link #SEXUAL} - every animal is male or female; a breeding pair must be one of each.</li>
 *   <li>{@link #SEX_CHANGING} - male or female too, but (as with the frog DNA in Jurassic Park) a group with no
 *       animal of the other sex can see one of them change sex: checked once a Minecraft day, 1 in 3.</li>
 *   <li>{@link #ASEXUAL} - unconfirmed sex: no males or females, no pairs. Now and then an adult lays an egg on its
 *       own: at most once every 5 Minecraft days, then a 1 in 7 chance each day (about every 12 days on average),
 *       and not while 4 or more of its kind live within 64 blocks.</li>
 * </ul>
 * The sex-changing species are the ones with frog DNA in their formula ({@link HybridFormulas}).
 */
public enum Reproduction {
    SEXUAL, SEX_CHANGING, ASEXUAL;

    private static final Map<String, Reproduction> BY_SPECIES = Map.ofEntries(
            Map.entry("tyrannosaurus_rex", SEXUAL),
            Map.entry("vastatosaurus_rex", SEXUAL),
            Map.entry("oviraptor", SEXUAL),
            Map.entry("carnotaurus", SEXUAL),
            Map.entry("allosaurus", SEXUAL),
            Map.entry("ceratosaurus", SEXUAL),
            Map.entry("herrerasaurus", SEXUAL),
            Map.entry("smilodon", SEXUAL),
            Map.entry("suchomimus", SEXUAL),
            Map.entry("compsognathus", SEXUAL),
            Map.entry("microraptor", SEXUAL),
            Map.entry("hypsilophodon", SEXUAL),
            Map.entry("microceratus", SEXUAL),
            Map.entry("pteranodon", SEXUAL),
            Map.entry("quetzalcoatlus", SEXUAL),
            Map.entry("dimorphodon", SEXUAL),
            Map.entry("triceratops", SEXUAL),
            Map.entry("styracosaurus", SEXUAL),
            Map.entry("sinoceratops", SEXUAL),
            Map.entry("protoceratops", SEXUAL),
            Map.entry("gallimimus", SEXUAL),
            Map.entry("stegosaurus", SEXUAL),
            Map.entry("pachycephalosaurus", SEXUAL),
            Map.entry("ankylosaurus", SEXUAL),
            Map.entry("parasaurolophus", SEXUAL),
            Map.entry("corythosaurus", SEXUAL),
            Map.entry("edmontosaurus", SEXUAL),
            Map.entry("lambeosaurus", SEXUAL),
            Map.entry("brachiosaurus", SEXUAL),
            Map.entry("diplodocus", SEXUAL),
            Map.entry("ankylodocus", SEXUAL),
            Map.entry("mamenchisaurus", SEXUAL),
            Map.entry("apatosaurus", SEXUAL),
            Map.entry("camarasaurus", SEXUAL),
            Map.entry("nigersaurus", SEXUAL),
            Map.entry("dreadnoughtus", SEXUAL),
            Map.entry("dimetrodon", SEXUAL),
            Map.entry("therizinosaurus", SEXUAL),
            Map.entry("mutadon", SEXUAL),
            Map.entry("spinoraptor", SEXUAL),
            Map.entry("raphus_rex", SEXUAL),
            Map.entry("baryonyx", SEXUAL),
            Map.entry("giganotosaurus", SEXUAL),
            Map.entry("spinosaurus", SEXUAL),
            Map.entry("mosasaurus", SEXUAL),
            Map.entry("dunkleosteus", SEXUAL),
            Map.entry("dilophosaurus", SEX_CHANGING),
            Map.entry("velociraptor", SEX_CHANGING),
            Map.entry("indominus_rex", SEX_CHANGING),
            Map.entry("indoraptor", SEX_CHANGING),
            Map.entry("scorpios_rex", ASEXUAL),
            Map.entry("distortus_rex", ASEXUAL));

    /** The way a species reproduces (sexual for anything not listed). */
    public static Reproduction of(ResourceLocation species) {
        return BY_SPECIES.getOrDefault(species.getPath(), SEXUAL);
    }

    public boolean hasSexes() {
        return this != ASEXUAL;
    }
}
