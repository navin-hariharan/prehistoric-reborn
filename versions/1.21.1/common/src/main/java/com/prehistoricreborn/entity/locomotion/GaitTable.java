package com.prehistoricreborn.entity.locomotion;

import com.prehistoricreborn.entity.*;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;

/**
 * Which {@link Gait} each species moves with - the user's choice "by size and build":
 * <ul>
 *   <li>AGILE (fox-like leaps across 2-4 block gaps, hops up 2 blocks, safe drops of 4-6): Velociraptor, Indoraptor,
 *       Compsognathus, Microraptor, Gallimimus, Dilophosaurus, Herrerasaurus, Rugops, Hypsilophodon, Oviraptor, Smilodon,
 *       Scorpios rex, Mutadon; more modestly the Pachycephalosaurus and the Microceratus;</li>
 *   <li>STRIDER (a 1.5-block step, strides over 1-block gaps, crashes through plants): the T. rex, the Indominus,
 *       Giganotosaurus, Spinosaurus, Allosaurus, Metriacanthosaurus, Carnotaurus, Ceratosaurus, Baryonyx, Suchomimus, the Distortus and
 *       Vastatosaurus rexes, the Therizinosaurus, the Raphus rex;</li>
 *   <li>HADROSAUR (strides 1-block gaps): the duck-bills and the Mussaurus;</li>
 *   <li>HEAVY (never leaves the ground, walks round): sauropods, ceratopsians, the Stegosaurus, the Ankylosaurus, the
 *       Vectipelta, the
 *       sprawling Dimetrodon;</li>
 *   <li>FLIER: pterosaurs on foot.</li>
 * </ul>
 * Hatchlings move with a scaled-down version (short hops, no crashing).
 */
public final class GaitTable {
    private GaitTable() {}

    public static Gait.Build buildOf(IndominusRex rex) {
        if (rex instanceof Pteranodon || rex instanceof Quetzalcoatlus || rex instanceof Dimorphodon) return Gait.Build.FLIER;
        if (rex instanceof com.prehistoricreborn.entity.Zhenyuanopterus) return Gait.Build.FLIER;
        if (rex instanceof com.prehistoricreborn.entity.Moganopterus) return Gait.Build.FLIER;   // a big fishing pterosaur
        if (rex instanceof com.prehistoricreborn.entity.Tropeognathus) return Gait.Build.FLIER;   // (a pterosaur on its folded wings)
        if (rex instanceof com.prehistoricreborn.entity.Ludodactylus) return Gait.Build.FLIER;
        if (rex instanceof com.prehistoricreborn.entity.Cearadactylus) return Gait.Build.FLIER;
        if (rex instanceof SauropodDinosaur || rex instanceof Triceratops || rex instanceof Styracosaurus || rex instanceof Sinoceratops
                || rex instanceof Protoceratops || rex instanceof Stegosaurus || rex instanceof Ankylosaurus || rex instanceof Dimetrodon
                || rex instanceof com.prehistoricreborn.entity.Vectipelta) {
            return Gait.Build.HEAVY;
        }
        if (rex instanceof Chasmosaurus) return Gait.Build.HEAVY;              // a ceratopsian: never leaves the ground
        if (rex instanceof com.prehistoricreborn.entity.Mammoth) return Gait.Build.HEAVY;   // ~6 t on pillar legs: an elephant never jumps
        if (rex instanceof com.prehistoricreborn.entity.Deinotherium) return Gait.Build.HEAVY;   // ten tonnes on pillar legs: never leaves the ground
        if (rex instanceof com.prehistoricreborn.entity.Elasmotherium) return Gait.Build.HEAVY;   // a 3.5 t rhino: gallops, never leaps
        if (rex instanceof com.prehistoricreborn.entity.Arsinoitherium) return Gait.Build.HEAVY;   // graviportal pillars: never leaves the ground
        if (rex instanceof Paraceratherium) return Gait.Build.STRIDER;         // 4.8 m legs: a 1.5-block step, strides 1-block gaps, no leaps
        if (rex instanceof com.prehistoricreborn.entity.Megatherium) return Gait.Build.HEAVY;   // the 4-tonne ground sloth: a slow plod, no leaps
        if (rex instanceof com.prehistoricreborn.entity.Deinosuchus) return Gait.Build.HEAVY;   // a 5 t crocodilian on short legs: never leaves the ground
        if (rex instanceof HadrosaurDinosaur) return Gait.Build.HADROSAUR;
        if (rex instanceof com.prehistoricreborn.entity.Mussaurus) return Gait.Build.HADROSAUR;   // a ton on two legs (its young on four): strides 1-block gaps, no leaps
        if (rex instanceof Spinoraptor) return Gait.Build.AGILE;               // the Velociraptor's legs, a heavier body
        if (rex instanceof Proceratosaurus) return Gait.Build.AGILE;           // small, light and agile: leaps
        if (rex instanceof Rugops) return Gait.Build.AGILE;                    // a small, light abelisaurid (Herrerasaurus-sized)
        if (rex instanceof Achillobator) return Gait.Build.AGILE;              // a raptor, heavy-set: shorter leaps
        if (rex instanceof com.prehistoricreborn.entity.Utahraptor) return Gait.Build.AGILE;   // the biggest raptor: heavy, short leaps
        if (rex instanceof com.prehistoricreborn.entity.Titanis) return Gait.Build.AGILE;   // a terror bird: long runner's legs, leaps
        if (rex instanceof Ornithomimus) return Gait.Build.AGILE;              // the smaller ostrich-mimic (a Gallimimus: its leaps too)
        if (rex instanceof Coelurus) return Gait.Build.AGILE;                  // a light, long-legged sprinter
        if (rex instanceof com.prehistoricreborn.entity.Guanlong) return Gait.Build.AGILE;   // long, slim runner's legs
        if (rex instanceof com.prehistoricreborn.entity.Segisaurus) return Gait.Build.AGILE;   // a goose-sized dune sprinter
        if (rex instanceof Chilesaurus) return Gait.Build.AGILE;               // a small biped, but stout-legged: no great leaper
        if (rex instanceof com.prehistoricreborn.entity.Troodon) return Gait.Build.AGILE;   // a long-legged, light paravian: leaps
        if (rex instanceof com.prehistoricreborn.entity.Othnielia) return Gait.Build.AGILE;   // a small, light runner (the Hypsilophodon's build)
        if (rex instanceof com.prehistoricreborn.entity.Alvarezsaurus) return Gait.Build.AGILE;   // a tiny, long-legged runner
        if (rex instanceof Leaellynasaura) return Gait.Build.AGILE;            // a small, light, long-legged runner
        if (rex instanceof com.prehistoricreborn.entity.Beelzebufo) return Gait.Build.AGILE;   // a frog: leaps gaps, hops up, drops unhurt
        if (rex instanceof com.prehistoricreborn.entity.Hyaenodon) return Gait.Build.AGILE;   // a mid-sized runner on short, sturdy legs (default leaps)
        if (rex instanceof com.prehistoricreborn.entity.Postosuchus) return Gait.Build.STRIDER;   // ~500 kg on long, pillar-erect legs: strides, no leaps
        if (rex instanceof com.prehistoricreborn.entity.Leptictidium) return Gait.Build.AGILE;   // a tiny hopper on long hind legs
        if (rex instanceof com.prehistoricreborn.entity.Dodo) return Gait.Build.HEAVY;   // a plump, flightless bird on short, stout legs: no leaper
        if (rex instanceof com.prehistoricreborn.entity.Kairuku) return Gait.Build.AGILE;   // a penguin: short two-footed hops up rocks (see below)
        if (rex instanceof Velociraptor || rex instanceof Indoraptor || rex instanceof Compsognathus || rex instanceof Microraptor
                || rex instanceof Gallimimus || rex instanceof Dilophosaurus || rex instanceof Herrerasaurus || rex instanceof Hypsilophodon
                || rex instanceof Oviraptor || rex instanceof Smilodon || rex instanceof ScorpiosRex || rex instanceof Mutadon
                || rex instanceof Pachycephalosaurus || rex instanceof Microceratus) {
            return Gait.Build.AGILE;
        }
        if (rex.getBbWidth() < 1.2F && !(rex instanceof Therizinosaurus)) return Gait.Build.AGILE;
        return Gait.Build.STRIDER;
    }

    /** The gait for this animal as it is now (its size, its attributes, its navigation's door settings). */
    public static Gait of(IndominusRex rex) {
        Gait.Build build = buildOf(rex);
        double w = rex.getBbWidth(), h = rex.getBbHeight();
        double step = rex.getAttributes().hasAttribute(Attributes.STEP_HEIGHT) ? rex.getAttributeValue(Attributes.STEP_HEIGHT) : 1.0D;
        double safeFall = rex.getAttributes().hasAttribute(Attributes.SAFE_FALL_DISTANCE) ? rex.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) : 3.0D;
        Gait.Builder b = Gait.builder(build, w, h);
        int drop;
        switch (build) {
            case AGILE -> {
                int gap = 3;
                double up = 2.0D;
                drop = 5;
                if (rex instanceof Velociraptor || rex instanceof Indoraptor || rex instanceof Smilodon || rex instanceof Gallimimus) {
                    gap = 4;
                    drop = 6;
                }
                if (rex instanceof Gallimimus) up = 1.5D;                       // a runner, not a climber
                if (rex instanceof Proceratosaurus) {                           // small and light: long leaps for its size
                    gap = 4;
                    drop = 5;
                }
                if (rex instanceof com.prehistoricreborn.entity.Troodon) {      // long legs: long leaps; a 50 kg landing
                    gap = 4;
                    drop = 5;
                }
                if (rex instanceof Coelurus) {                                  // long legs, light bones: long leaps, safe drops
                    gap = 4;
                    drop = 6;
                }
                if (rex instanceof com.prehistoricreborn.entity.Guanlong) gap = 4;   // light and long-legged: it leaps gaps
                if (rex instanceof com.prehistoricreborn.entity.Alvarezsaurus) {   // ~3 kg on long legs: short gaps, safe drops
                    gap = 3;
                    drop = 5;
                }
                if (rex instanceof Spinoraptor) {                               // raptor leaps, a heavier landing
                    gap = 4;
                    drop = 6;
                }
                if (rex instanceof com.prehistoricreborn.entity.Titanis) {     // ~150 kg on long legs: a runner's 4-block leap, not a climber
                    gap = 4;
                    up = 1.5D;
                    drop = 5;
                }
                if (rex instanceof Achillobator) {                              // ~350 kg: a 3-block leap, a 5-block drop (the agile
                    gap = 3;                                                    // raptors manage 4 and 6)
                    drop = 5;
                }
                if (rex instanceof com.prehistoricreborn.entity.Utahraptor) {   // ~500 kg on short, thick feet: a 3-block leap, a
                    gap = 3;                                                    // 5-block drop
                    drop = 5;
                }
                if (rex instanceof Chilesaurus) {                               // sturdy legs, not a runner's: short hops, a careful drop
                    gap = 2;
                    up = 1.5D;
                    drop = 4;
                }
                if (rex instanceof Pachycephalosaurus || rex instanceof Microceratus) {
                    gap = 2;
                    up = 1.5D;
                    drop = 4;
                }
                if (rex instanceof Microraptor) drop = 10;                        // it glides down
                if (rex instanceof com.prehistoricreborn.entity.Leptictidium) {   // a kilogram on springy legs: short hops, safe drops
                    gap = 2;
                    up = 1.5D;
                    drop = 4;
                }
                if (rex instanceof com.prehistoricreborn.entity.Kairuku) {        // a penguin hops up a rock, never across a gap
                    gap = 1;
                    up = 1.0D;
                    drop = 3;
                }
                b.leap(gap, up).stepUp(Math.max(step, 1.0D));
                // the faster, longer-legged leapers launch harder
                double vh = rex instanceof Compsognathus || rex instanceof Microraptor || rex instanceof Microceratus ? 0.85D : 0.95D;
                if (rex instanceof com.prehistoricreborn.entity.Segisaurus) vh = 0.85D;   // small: the compy's little hops
                if (rex instanceof com.prehistoricreborn.entity.Leptictidium) vh = 0.8D;  // tiny: little hops
                if (rex instanceof com.prehistoricreborn.entity.Kairuku) vh = 0.6D;      // a 60 kg penguin: a small two-footed hop
                b.launch(vh, up >= 2.0D ? 0.78D : 0.66D);
                b.timing(w < 0.6D ? 3 : w < 1.0D ? 4 : 5, w < 0.6D ? 3 : 4);
            }
            case STRIDER -> {
                drop = 4;
                b.stepUp(Math.max(step, 1.5D)).stride(1).crashes(w >= 1.5D);
            }
            case HADROSAUR -> {
                drop = 3;
                b.stepUp(Math.max(step, 1.25D)).stride(1).crashes(w >= 1.5D);
            }
            case HEAVY -> {
                drop = rex instanceof SauropodDinosaur ? 3 : 2;
                b.stepUp(Math.max(step, 1.0D)).crashes(w >= 1.5D);
            }
            default -> {
                drop = 6;
                b.stepUp(Math.max(step, 1.0D));
            }
        }
        b.safeDrop((int) Math.max(1.0D, Math.min(drop, safeFall - 1.0D)));
        // hatchlings: small hops, no crashing through anything
        if (rex.isBaby()) {
            b.crashes(false);
            if (build == Gait.Build.AGILE) b.leap(2, 1.5D);
            else b.stride(build == Gait.Build.HEAVY ? 0 : 1);
            b.safeDrop(3);
        }
        // swimming and fire, as the species' path-finding malus says (semi-aquatic animals: water is cheap)
        float water = rex.getPathfindingMalus(PathType.WATER);
        b.water(water < 0.0F ? -1.0D : 2.0D + water, 0.3D + Math.max(0.0F, water) * 0.1D);
        float fire = rex.getPathfindingMalus(PathType.DAMAGE_FIRE);
        b.fire(fire < 0.0F ? -1.0D : Math.max(4.0D, fire));
        PathNavigation nav = rex.getNavigation();
        if (nav instanceof GroundPathNavigation ground) b.doors(ground.canPassDoors(), canOpenDoors(ground));
        return b.build();
    }

    private static boolean canOpenDoors(GroundPathNavigation ground) {
        // (vanilla's canOpenDoors() returns canPassDoors - read the evaluator itself)
        return ground.getNodeEvaluator() != null && ground.getNodeEvaluator().canOpenDoors();
    }
}
