package com.prehistoricreborn.entity.swim;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Apatosaurus;
import com.prehistoricreborn.entity.Baryonyx;
import com.prehistoricreborn.entity.Brachiosaurus;
import com.prehistoricreborn.entity.Camarasaurus;
import com.prehistoricreborn.entity.Corythosaurus;
import com.prehistoricreborn.entity.Diplodocus;
import com.prehistoricreborn.entity.Ankylodocus;
import com.prehistoricreborn.entity.Dreadnoughtus;
import com.prehistoricreborn.entity.Edmontosaurus;
import com.prehistoricreborn.entity.Lambeosaurus;
import com.prehistoricreborn.entity.RaphusRex;
import com.prehistoricreborn.entity.Mamenchisaurus;
import com.prehistoricreborn.entity.Nigersaurus;
import com.prehistoricreborn.entity.Parasaurolophus;
import com.prehistoricreborn.entity.Ceratosaurus;
import com.prehistoricreborn.entity.Dimetrodon;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.Mutadon;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Smilodon;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.entity.Spinoraptor;
import com.prehistoricreborn.entity.Suchomimus;
import com.prehistoricreborn.entity.TyrannosaurusRex;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import org.jetbrains.annotations.Nullable;

/**
 * A REAL swimmer's settings (the animals that swim, wade and paddle in life - or in the films - see the table in the
 * README): how fast it goes in the water compared with its land speed, how deep it floats, whether it dives, how keen
 * it is to cross water and how long it stays in once it has nothing more to do there. The other animals have none:
 * they keep the plain keep-afloat behaviour (vanilla's float, slow in the water, out again as soon as they can).
 *
 * @param style        the stroke pattern of its body plan (animation)
 * @param speed        water speed / land speed at the same navigation speed (1.0 = as fast as it walks / runs)
 * @param wade         the same, wading (feet on the bottom in water too shallow to swim in)
 * @param waterlinePx  how far above its feet the surface lies while it swims at the surface, in its model's own
 *                     pixels (16 = one block at model scale 1: x modelScale() for blocks - so a hatchling floats
 *                     its own way). Picked from the swimming pose: the back awash, the head and nostrils out.
 * @param dive         whether it goes under: never, after prey in the water, or freely (and holds its breath)
 * @param waterMalus   the path-finding cost of water for it (vanilla 8: avoid; 0: no detour round a river at all)
 * @param linger       ticks it keeps swimming idle (nothing to chase, nowhere to go) before it heads for the bank
 * @param group        the config multiplier that scales its speed
 */
public record SwimProfile(SwimStyle style, float speed, float wade, float waterlinePx, Dive dive, float waterMalus,
                          int linger, Group group) {

    public enum Dive { NONE, PREY, FREE }

    /** Which speed multiplier of the [swimming] config section applies. */
    public enum Group { SPINOSAURUS, FISH_EATERS, HADROSAURS, SAUROPODS, OTHERS, LAND }

    // ------------------------------------------------------------------------------------------- the swimmers
    // Spinosaurus: semi-aquatic, the tail a fin (Ibrahim et al. 2020) - in the water it is faster than on land.
    public static final SwimProfile SPINOSAURUS = new SwimProfile(SwimStyle.SPINOSAUR, 1.15F, 0.8F, 52.0F, Dive.FREE, 0.0F, 400, Group.SPINOSAURUS);
    // the fish-eating spinosaurids: swim and wade (fish in the gut of the Baryonyx; Camp Cretaceous' Baryonyx).
    public static final SwimProfile BARYONYX = new SwimProfile(SwimStyle.THEROPOD, 0.9F, 0.8F, 55.0F, Dive.PREY, 0.0F, 200, Group.FISH_EATERS);
    public static final SwimProfile SUCHOMIMUS = new SwimProfile(SwimStyle.THEROPOD, 0.9F, 0.8F, 57.0F, Dive.PREY, 0.0F, 200, Group.FISH_EATERS);
    // the deep, flat-sided tail (Bakker's semi-aquatic Ceratosaurus): a strong swimmer already in this mod.
    // the Spinoraptor: the Spinosaurus in it - a deep finned tail, a strong swimmer that goes under after prey.
    public static final SwimProfile SPINORAPTOR = new SwimProfile(SwimStyle.THEROPOD, 0.95F, 0.85F, 50.0F, Dive.PREY, 0.0F, 200, Group.FISH_EATERS);
    public static final SwimProfile CERATOSAURUS = new SwimProfile(SwimStyle.THEROPOD, 0.85F, 0.75F, 57.0F, Dive.PREY, 0.0F, 160, Group.FISH_EATERS);
    // large theropods left swim tracks (the Cameros basin, the Kayenta); Crichton's T. rex swims after the raft.
    public static final SwimProfile TYRANNOSAURUS = new SwimProfile(SwimStyle.THEROPOD, 0.6F, 0.55F, 54.0F, Dive.NONE, 2.0F, 60, Group.OTHERS);
    // the duck-bills: strong tails, river herds (the Parasaurolophus and Corythosaurus at the river in JP III).
    public static final SwimProfile PARASAUROLOPHUS = new SwimProfile(SwimStyle.HADROSAUR, 0.75F, 0.65F, 52.0F, Dive.NONE, 0.0F, 100, Group.HADROSAURS);
    public static final SwimProfile CORYTHOSAURUS = PARASAUROLOPHUS.withWaterline(54.0F);
    public static final SwimProfile EDMONTOSAURUS = PARASAUROLOPHUS.withWaterline(51.0F);
    public static final SwimProfile LAMBEOSAURUS = PARASAUROLOPHUS.withWaterline(54.0F);
    public static final SwimProfile MAIASAURA = PARASAUROLOPHUS.withWaterline(52.0F);
    public static final SwimProfile IGUANODON = PARASAUROLOPHUS.withWaterline(50.0F);
    // the sauropods: buoyant (air-filled bones), floating; fore-limb "punting" swim tracks.
    // (they float high: the back well out of the water)
    public static final SwimProfile BRACHIOSAURUS = new SwimProfile(SwimStyle.SAUROPOD, 0.5F, 0.55F, 51.0F, Dive.NONE, 2.0F, 80, Group.SAUROPODS);
    public static final SwimProfile DIPLODOCUS = BRACHIOSAURUS.withWaterline(36.0F);
    // (the armour is heavy: it floats lower than the Diplodocus it is built on)
    public static final SwimProfile ANKYLODOCUS = BRACHIOSAURUS.withWaterline(40.0F);
    public static final SwimProfile APATOSAURUS = BRACHIOSAURUS.withWaterline(46.0F);
    public static final SwimProfile BRONTOSAURUS = BRACHIOSAURUS.withWaterline(48.0F);   // (the shoulders a little higher)
    public static final SwimProfile MAMENCHISAURUS = BRACHIOSAURUS.withWaterline(37.0F);
    public static final SwimProfile CAMARASAURUS = BRACHIOSAURUS.withWaterline(44.0F);
    public static final SwimProfile NIGERSAURUS = BRACHIOSAURUS.withWaterline(31.0F);
    public static final SwimProfile DREADNOUGHTUS = BRACHIOSAURUS.withWaterline(48.0F);
    // (the biggest of them, its back ~8 blocks up: it wades deep before it has to swim)
    public static final SwimProfile PATAGOTITAN = BRACHIOSAURUS.withWaterline(52.0F);
    // Dimetrodon: a sprawling synapsid of the swamps and deltas that ate fish and amphibians: swims like a crocodile.
    public static final SwimProfile DIMETRODON = new SwimProfile(SwimStyle.CROCODILIAN, 0.75F, 0.6F, 15.0F, Dive.NONE, 1.0F, 120, Group.OTHERS);
    // the Beelzebufo: a frog - faster in the water than on land (ARK's), the frog kick (BeelzebufoPoser), floating with
    // only its eyes and nostrils out; it dives freely and likes to stay in a pond
    public static final SwimProfile BEELZEBUFO = new SwimProfile(SwimStyle.CROCODILIAN, 1.3F, 0.8F, 13.0F, Dive.FREE, 0.0F, 400, Group.OTHERS);
    // big cats swim well (tigers, jaguars): a strong dog-paddle.
    public static final SwimProfile SMILODON = new SwimProfile(SwimStyle.CAT, 0.55F, 0.5F, 42.0F, Dive.NONE, 4.0F, 40, Group.OTHERS);
    // the Hyaenodon: a dog-paddle too (most big land mammals swim; a scavenger follows a carcass into the shallows)
    public static final SwimProfile HYAENODON = new SwimProfile(SwimStyle.CAT, 0.5F, 0.5F, 37.0F, Dive.NONE, 4.0F, 40, Group.OTHERS);
    // the Postosuchus: a croc-line archosaur of the Triassic river plains (it drinks and wades at the rivers in Walking with
    // Dinosaurs): it swims like its crocodile cousins, the tail sweeping, the back and the head out of the water.
    public static final SwimProfile POSTOSUCHUS = new SwimProfile(SwimStyle.CROCODILIAN, 0.6F, 0.6F, 30.0F, Dive.NONE, 3.0F, 60, Group.OTHERS);
    // elephants are strong swimmers (they cross rivers and swim out to islands, the trunk held up as a snorkel): the
    // woolly mammoth paddles with its body awash, the back and the head above the water.
    public static final SwimProfile MAMMOTH = new SwimProfile(SwimStyle.QUADRUPED, 0.55F, 0.6F, 36.0F, Dive.NONE, 1.0F, 60, Group.OTHERS);
    // Arsinoitherium: a heavy browser of the Eocene mangroves and swamps (semi-aquatic habits suggested from its fore
    // limbs; the BBC's "spent most of its time in the water"): a strong paddler like a hippo or a tapir - no detour round
    // a river, it lingers in the water - the back awash, the head and the horns out.
    public static final SwimProfile ARSINOITHERIUM = new SwimProfile(SwimStyle.QUADRUPED, 0.8F, 0.8F, 46.0F, Dive.NONE, 0.0F, 400, Group.OTHERS);
    // Deinosuchus: a giant alligatoroid of the coasts and estuaries - much faster in the water than on land (The Isle:
    // "the slowest on land, one of the fastest submerged"), legs folded back and the deep tail sweeping; it floats with
    // the back awash and only the eyes and nostrils out, cruises under the water now and then, and stays in for long.
    public static final SwimProfile DEINOSUCHUS = new SwimProfile(SwimStyle.CROCODILIAN, 1.8F, 0.9F, 17.5F, Dive.FREE, 0.0F, 1600, Group.OTHERS);

    // Zhenyuanopterus: a boreopterid that fished while it swam (Lü 2010; the river-dolphin comparison) - it sits on the
    // water like a duck, paddling with its little feet, the belly awash, and fishes from there.
    public static final SwimProfile ZHENYUANOPTERUS = new SwimProfile(SwimStyle.FLIER, 0.8F, 0.8F, 46.0F, Dive.NONE, 0.0F, 1200, Group.FISH_EATERS);

    // ------------------------------------------------------------------------------------------- everyone else
    // Nearly every land animal can swim when it has to (all large living reptiles and mammals do): the rest paddle across
    // rivers and lakes the way their body plan does, slower than they move on land, and get out again as soon as they
    // have nothing more to do there. They float with the water at about the top of the hips (a NEGATIVE waterline is a
    // fraction of the hitbox height, worked out per animal: see #waterlineBlocks), cross water readily (path-finding
    // cost 2 instead of vanilla's 8: no long detour round a stream) and never dive.
    private static final float GENERIC_WATERLINE = -0.55F;
    public static final SwimProfile GENERIC_THEROPOD = new SwimProfile(SwimStyle.THEROPOD, 0.5F, 0.55F, GENERIC_WATERLINE, Dive.NONE, 2.0F, 40, Group.LAND);
    public static final SwimProfile GENERIC_QUADRUPED = new SwimProfile(SwimStyle.QUADRUPED, 0.45F, 0.55F, -0.6F, Dive.NONE, 2.0F, 40, Group.LAND);
    public static final SwimProfile GENERIC_HADROSAUR = new SwimProfile(SwimStyle.HADROSAUR, 0.6F, 0.6F, GENERIC_WATERLINE, Dive.NONE, 2.0F, 60, Group.LAND);
    public static final SwimProfile GENERIC_SAUROPOD = new SwimProfile(SwimStyle.SAUROPOD, 0.45F, 0.55F, -0.42F, Dive.NONE, 2.0F, 60, Group.LAND);
    public static final SwimProfile GENERIC_CAT = new SwimProfile(SwimStyle.CAT, 0.5F, 0.5F, -0.6F, Dive.NONE, 2.0F, 40, Group.LAND);

    /** The same swimmer floating at another waterline (a species of the same body plan, built differently). */
    public SwimProfile withWaterline(float px) {
        return new SwimProfile(this.style, this.speed, this.wade, px, this.dive, this.waterMalus, this.linger, this.group);
    }

    /** This animal's profile, or null for one that only keeps afloat. */
    @Nullable
    public static SwimProfile of(IndominusRex rex) {
        if (rex instanceof Spinosaurus) return SPINOSAURUS;
        if (rex instanceof com.prehistoricreborn.entity.Zhenyuanopterus) return ZHENYUANOPTERUS;
        if (rex instanceof Baryonyx) return BARYONYX;
        if (rex instanceof Spinoraptor) return SPINORAPTOR;
        if (rex instanceof Suchomimus) return SUCHOMIMUS;
        if (rex instanceof Ceratosaurus) return CERATOSAURUS;
        if (rex instanceof TyrannosaurusRex) return TYRANNOSAURUS;
        if (rex instanceof RaphusRex) return TYRANNOSAURUS;           // (the T. rex's body: it swims like one - ARK's DodoRex "swims quickly")
        if (rex instanceof Parasaurolophus) return PARASAUROLOPHUS;
        if (rex instanceof com.prehistoricreborn.entity.Iguanodon) return IGUANODON;
        if (rex instanceof Corythosaurus) return CORYTHOSAURUS;
        if (rex instanceof Edmontosaurus) return EDMONTOSAURUS;
        if (rex instanceof Lambeosaurus) return LAMBEOSAURUS;
        if (rex instanceof com.prehistoricreborn.entity.Maiasaura) return MAIASAURA;
        if (rex instanceof Brachiosaurus) return BRACHIOSAURUS;
        if (rex instanceof Diplodocus) return DIPLODOCUS;
        if (rex instanceof Ankylodocus) return ANKYLODOCUS;
        if (rex instanceof com.prehistoricreborn.entity.Brontosaurus) return BRONTOSAURUS;
        if (rex instanceof Apatosaurus) return APATOSAURUS;
        if (rex instanceof Mamenchisaurus) return MAMENCHISAURUS;
        if (rex instanceof Camarasaurus) return CAMARASAURUS;
        if (rex instanceof Nigersaurus) return NIGERSAURUS;
        if (rex instanceof Dreadnoughtus) return DREADNOUGHTUS;
        if (rex instanceof com.prehistoricreborn.entity.Patagotitan) return PATAGOTITAN;
        if (rex instanceof Dimetrodon) return DIMETRODON;
        if (rex instanceof com.prehistoricreborn.entity.Pyroraptor) return com.prehistoricreborn.entity.Pyroraptor.SWIM;   // the diving raptor (Dominion: under the ice)
        if (rex instanceof com.prehistoricreborn.entity.Beelzebufo) return BEELZEBUFO;
        if (rex instanceof Smilodon) return SMILODON;
        if (rex instanceof com.prehistoricreborn.entity.Hyaenodon) return HYAENODON;
        if (rex instanceof com.prehistoricreborn.entity.Postosuchus) return POSTOSUCHUS;
        if (rex instanceof com.prehistoricreborn.entity.Mammoth) return MAMMOTH;
        if (rex instanceof com.prehistoricreborn.entity.Arsinoitherium) return ARSINOITHERIUM;
        if (rex instanceof com.prehistoricreborn.entity.Deinosuchus) return DEINOSUCHUS;
        if (rex instanceof com.prehistoricreborn.entity.Kairuku) return com.prehistoricreborn.entity.Kairuku.SWIM;   // the giant penguin: flies under water
        return generic(rex);
    }

    /** Everyone else on land: the generic swimmer of its body plan (none for the sea animals and the fliers). */
    @Nullable
    private static SwimProfile generic(IndominusRex rex) {
        if (rex instanceof com.prehistoricreborn.entity.marine.MarineAnimal) return null;   // (they live in the water: their own swimming)
        SwimStyle style = baseStyle(rex);
        return switch (style) {
            case FLIER, SPINOSAUR, CROCODILIAN -> null;                     // (fliers fly over the water; the others have their own)
            case HADROSAUR -> GENERIC_HADROSAUR;
            case SAUROPOD -> GENERIC_SAUROPOD;
            case QUADRUPED -> GENERIC_QUADRUPED;
            case CAT -> GENERIC_CAT;
            case THEROPOD -> GENERIC_THEROPOD;
        };
    }

    /** The stroke pattern of any animal (the ones without a profile paddle the way their body plan does). */
    public static SwimStyle styleOf(IndominusRex rex) {
        SwimProfile p = of(rex);
        if (p != null) return p.style();
        return baseStyle(rex);
    }

    /** The stroke pattern of its body plan, by its family. */
    private static SwimStyle baseStyle(IndominusRex rex) {
        if (rex instanceof Pteranodon || rex instanceof Quetzalcoatlus || rex instanceof Dimorphodon || rex instanceof Mutadon) {
            return SwimStyle.FLIER;
        }
        if (rex instanceof com.prehistoricreborn.entity.Moganopterus) return SwimStyle.FLIER;   // floats like the other pterosaurs
        if (rex instanceof com.prehistoricreborn.entity.Tropeognathus) return SwimStyle.FLIER;   // (it floats high on the sea, wings folded)
        if (rex instanceof com.prehistoricreborn.entity.Ludodactylus) return SwimStyle.FLIER;
        if (rex instanceof com.prehistoricreborn.entity.Cearadactylus) return SwimStyle.FLIER;
        if (rex instanceof HadrosaurDinosaur) return SwimStyle.HADROSAUR;
        if (rex instanceof SauropodDinosaur) return SwimStyle.SAUROPOD;
        if (rex instanceof HerbivoreDinosaur || rex instanceof SmallPetDinosaur) return SwimStyle.QUADRUPED;   // (a biped's model maps it back)
        return SwimStyle.THEROPOD;
    }

    /**
     * Depth (blocks) at which its feet ride below the surface while it swims there: the waterline, but never so deep
     * that its eyes (the hitbox's eye height, which is what breathes in vanilla) go under - the rest of the way down
     * is made up by the model sinking into the water ({@link #sinkPx}).
     */
    public double floatDepth(IndominusRex rex) {
        double eye = rex.getEyeHeight();
        return Math.max(0.0D, Math.min(this.waterlineBlocks(rex), eye - 0.12D - 0.05D * eye));
    }

    /** The waterline, in blocks above its feet: its own (model pixels x model scale), or for the generic swimmers a
     *  fraction of its hitbox height (a negative waterlinePx). */
    public double waterlineBlocks(IndominusRex rex) {
        return this.waterlinePx < 0.0F ? -this.waterlinePx * rex.getBbHeight() : this.waterlinePx / 16.0D * rex.modelScale();
    }

    /** How far (model pixels) the model is drawn sunk into the water while swimming, below where the body floats. */
    public float sinkPx(IndominusRex rex) {
        double scale = rex.modelScale();
        return scale <= 0.0D ? 0.0F : (float) Math.max(0.0D, (this.waterlineBlocks(rex) - this.floatDepth(rex)) * 16.0D / scale);
    }

    /** One of the generic swimmers (not a real swimmer of its own). */
    public boolean isGeneric() {
        return this.waterlinePx < 0.0F;
    }

    /** The config's speed multiplier for its group. */
    public double speedMultiplier() {
        return switch (this.group) {
            case SPINOSAURUS -> IndominusConfig.swimSpinosaurusSpeed();
            case FISH_EATERS -> IndominusConfig.swimFishEaterSpeed();
            case HADROSAURS -> IndominusConfig.swimHadrosaurSpeed();
            case SAUROPODS -> IndominusConfig.swimSauropodSpeed();
            case OTHERS -> IndominusConfig.swimOtherSpeed();
            case LAND -> IndominusConfig.swimLandAnimalSpeed();
        };
    }

    /** Fast enough in the water that a plant-eater gains nothing by fleeing into it (HerbivoreWaterRefugeGoal). */
    public boolean outswimsPrey() {
        return this.speed >= 0.8F;
    }
}
