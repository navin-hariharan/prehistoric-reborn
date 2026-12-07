package com.prehistoricreborn.genetics;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What the Hybridizer can make (the original {@code Hybrid.getDinosaurs()} lists, for this mod's animals). Every
 * ingredient must be a 100 % DNA disc; the discs in the machine must be exactly the listed species, no more.
 *
 * <p>Stage 1 needs only Minecraft animals; stage 2 adds the DNA of a creature you have hatched; the hybrids need two
 * of them. So the order is fixed: Oviraptor / Dilophosaurus, then T. rex, then the V-Rex and the hybrids.
 */
public final class HybridFormulas {
    public enum Tier { STAGE_1, STAGE_2, HYBRID }

    public record Formula(ResourceLocation result, Tier tier, List<ResourceLocation> parents) {}

    public static final List<Formula> ALL = new ArrayList<>();

    static {
        add("oviraptor", Tier.STAGE_1, "minecraft:chicken", "minecraft:parrot");
        add("dilophosaurus", Tier.STAGE_1, "minecraft:frog", "minecraft:llama", "minecraft:chicken");
        add("velociraptor", Tier.STAGE_1, "minecraft:chicken", "minecraft:wolf", "minecraft:fox");
        add("baryonyx", Tier.STAGE_1, "minecraft:chicken", "minecraft:salmon", "minecraft:turtle");
        add("carnotaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:goat", "minecraft:wolf");
        add("allosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:wolf", "minecraft:hoglin");
        add("ceratosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:fox", "minecraft:hoglin");
        add("herrerasaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:fox", "minecraft:cat");
        add("proceratosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:fox", "minecraft:parrot");   // the parrot: the crest and its display
        add("compsognathus", Tier.STAGE_1, "minecraft:chicken", "minecraft:rabbit", "minecraft:silverfish");
        add("hypsilophodon", Tier.STAGE_1, "minecraft:chicken", "minecraft:rabbit", "minecraft:goat");
        add("dodo", Tier.STAGE_1, "minecraft:chicken", "minecraft:parrot", "minecraft:pig");   // a flightless bird: the chicken's body and eggs, the parrot's hooked beak (and a pigeon's cousin's colours), the pig's plump, fearless, food-loving bulk
        add("kairuku", Tier.STAGE_1, "minecraft:chicken", "minecraft:dolphin", "minecraft:salmon");   // a bird; the dolphin: a diver that "flies" under water in pods and leaps out of it; the salmon: its prey and the sea
        add("leptictidium", Tier.STAGE_1, "minecraft:rabbit", "minecraft:fox", "minecraft:armadillo");   // the hopper's long legs; the fox's nose and ears; the armadillo: an insect-eating mammal that roots in the litter
        add("leaellynasaura", Tier.STAGE_2, "prehistoricreborn:hypsilophodon", "minecraft:fox", "minecraft:polar_bear");
        add("microraptor", Tier.STAGE_1, "minecraft:chicken", "minecraft:parrot", "minecraft:bat");
        add("pteranodon", Tier.STAGE_1, "minecraft:parrot", "minecraft:phantom", "minecraft:salmon");
        add("dimorphodon", Tier.STAGE_1, "minecraft:parrot", "minecraft:bat", "minecraft:cod");
        add("triceratops", Tier.STAGE_1, "minecraft:chicken", "minecraft:cow", "minecraft:goat");
        add("protoceratops", Tier.STAGE_1, "minecraft:chicken", "minecraft:armadillo", "minecraft:rabbit");
        add("gallimimus", Tier.STAGE_1, "minecraft:chicken", "minecraft:horse", "minecraft:rabbit");
        add("microceratus", Tier.STAGE_1, "minecraft:chicken", "minecraft:rabbit", "minecraft:cat");
        add("ankylosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:armadillo", "minecraft:turtle");
        add("stegosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:pig", "minecraft:armadillo");
        add("pachycephalosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:goat", "minecraft:sheep");
        add("stygimoloch", Tier.STAGE_2, "prehistoricreborn:pachycephalosaurus", "minecraft:goat", "minecraft:rabbit");   // the dome-head made small and spiky: the goat's horns, the rabbit's quickness
        add("parasaurolophus", Tier.STAGE_1, "minecraft:chicken", "minecraft:cow", "minecraft:horse");
        add("iguanodon", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:horse", "minecraft:armadillo");   // the horse-like head, the armadillo's claws (the thumb spikes)
        add("brachiosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:camel", "minecraft:sniffer");
        add("mosasaurus", Tier.STAGE_1, "minecraft:dolphin", "minecraft:guardian", "minecraft:turtle");
        add("dunkleosteus", Tier.STAGE_1, "minecraft:cod", "minecraft:guardian", "minecraft:pufferfish");
        add("livyatan", Tier.STAGE_2, "prehistoricreborn:mosasaurus", "minecraft:dolphin", "minecraft:squid");
        add("smilodon", Tier.STAGE_1, "minecraft:ocelot", "minecraft:wolf", "minecraft:polar_bear");
        add("hyaenodon", Tier.STAGE_1, "minecraft:wolf", "minecraft:fox", "minecraft:hoglin");
        add("titanis", Tier.STAGE_1, "minecraft:chicken", "minecraft:wolf", "minecraft:ravager");   // a bird; the wolf: a pursuit hunter in pairs; the ravager: the size and the battering head
        add("mammoth", Tier.STAGE_1, "minecraft:sniffer", "minecraft:polar_bear", "minecraft:llama");   // the sniffer: a big shaggy grazer with a snout that digs; the polar bear: life in the cold; the llama: the woolly coat
        add("paraceratherium", Tier.STAGE_1, "minecraft:horse", "minecraft:camel", "minecraft:llama");   // a long-legged, long-necked odd-toed giant: the horse (its order, the perissodactyls), the camel (the desert and the drought), the llama (the long neck)
        add("dimetrodon", Tier.STAGE_1, "minecraft:frog", "minecraft:armadillo", "minecraft:hoglin");
        add("deinosuchus", Tier.STAGE_1, "minecraft:turtle", "minecraft:hoglin", "minecraft:cod");
        add("beelzebufo", Tier.STAGE_1, "minecraft:frog", "minecraft:slime", "minecraft:turtle");   // the frog; the slime: its sticky tongue and paste; the turtle: the armoured head, the pond
        add("guanlong", Tier.STAGE_1, "minecraft:chicken", "minecraft:parrot", "minecraft:wolf");   // the parrot: its crest and colours; the wolf: its family packs
        add("tyrannosaurus_rex", Tier.STAGE_2, "prehistoricreborn:dilophosaurus", "minecraft:ravager", "minecraft:chicken");
        add("tarbosaurus", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:wolf", "minecraft:sniffer");   // the T. rex's cousin: the wolf's family and the sniffer's nose
        add("vastatosaurus_rex", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:ravager", "minecraft:hoglin");
        add("giganotosaurus", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:ravager", "minecraft:polar_bear");
        add("carcharodontosaurus", Tier.STAGE_2, "prehistoricreborn:allosaurus", "minecraft:ravager", "minecraft:wolf");   // an allosauroid: the Allosaurus' DNA, the ravager's bulk, the wolf's blood-lust
        add("spinosaurus", Tier.STAGE_2, "prehistoricreborn:baryonyx", "minecraft:ravager", "minecraft:axolotl");
        add("styracosaurus", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:goat", "minecraft:armadillo");
        add("sinoceratops", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:mooshroom", "minecraft:goat");
        add("chasmosaurus", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:sheep", "minecraft:parrot");   // a light, long-frilled ceratopsian; the parrot for the display colours and the beak
        add("elasmotherium", Tier.STAGE_1, "minecraft:goat", "minecraft:horse", "minecraft:polar_bear");   // the Siberian unicorn: the goat's horn and butting, the horse's gallop, the polar bear's cold-proof coat
        add("megatherium", Tier.STAGE_1, "minecraft:panda", "minecraft:polar_bear", "minecraft:armadillo");   // the giant ground sloth (a mammal): the panda's bulk and bamboo browsing, the bear's rearing and claws, the armadillo (its xenarthran cousin) for the ossicle-studded hide
        add("vectipelta", Tier.STAGE_2, "prehistoricreborn:ankylosaurus", "minecraft:pufferfish", "minecraft:rabbit");   // an ankylosaur; the pufferfish's spines that hurt whatever touches it; the rabbit's small body
        add("diplodocus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:llama", "minecraft:sniffer");
        add("chilesaurus", Tier.STAGE_2, "prehistoricreborn:gallimimus", "minecraft:fox", "minecraft:goat");   // a plant-eater on a hunter's frame: the fox's looks, the goat's diet and herds
        add("mussaurus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:rabbit", "minecraft:turtle");   // the sauropods' early cousin; the "mouse lizard" (the rabbit: tiny young); the turtle: hatchlings crawling from a communal nesting beach
        add("therizinosaurus", Tier.STAGE_2, "prehistoricreborn:gallimimus", "minecraft:panda", "minecraft:polar_bear");
        add("apatosaurus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:cow", "minecraft:sniffer");
        add("brontosaurus", Tier.STAGE_2, "prehistoricreborn:apatosaurus", "minecraft:camel", "minecraft:goat");   // the "thunder lizard": the camel's long, high neck, the goat's sparring
        add("camarasaurus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:camel", "minecraft:goat");
        add("corythosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:parrot", "minecraft:sheep");
        add("edmontosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:cow", "minecraft:turtle");
        add("lambeosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:goat", "minecraft:llama");
        add("maiasaura", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:chicken", "minecraft:turtle");   // a duck-bill; the broody hen and the turtle's buried clutch: the good mother of the nesting colonies
        add("suchomimus", Tier.STAGE_2, "prehistoricreborn:baryonyx", "minecraft:cod", "minecraft:frog");
        add("mamenchisaurus", Tier.STAGE_2, "prehistoricreborn:diplodocus", "minecraft:llama", "minecraft:camel");
        add("nigersaurus", Tier.STAGE_2, "prehistoricreborn:diplodocus", "minecraft:sheep", "minecraft:rabbit");
        add("dreadnoughtus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:ravager", "minecraft:camel");
        add("patagotitan", Tier.STAGE_2, "prehistoricreborn:dreadnoughtus", "minecraft:sniffer", "minecraft:panda");   // its titanosaur cousin; the sniffer: an ancient giant hatched from an old egg; the panda: a forest giant whose cubs keep to the trees
        add("metriacanthosaurus", Tier.STAGE_2, "prehistoricreborn:allosaurus", "minecraft:fox", "minecraft:goat");   // the allosauroid, a night stalker's eyes, the head-shoving goat
        add("rugops", Tier.STAGE_2, "prehistoricreborn:carnotaurus", "minecraft:fox", "minecraft:armadillo");   // an abelisaurid; the fox: a thief and scavenger; the armadillo: the armoured, rugose face
        add("ornithomimus", Tier.STAGE_2, "prehistoricreborn:gallimimus", "minecraft:parrot", "minecraft:fox");   // the smaller ostrich-mimic: the parrot's display feathers, the fox's egg-and-chicken thieving
        add("coelurus", Tier.STAGE_2, "prehistoricreborn:compsognathus", "minecraft:rabbit", "minecraft:fox");
        add("segisaurus", Tier.STAGE_2, "prehistoricreborn:dilophosaurus", "minecraft:rabbit", "minecraft:camel");   // its Early Jurassic Arizona cousin; the desert rabbit's speed; the camel: at home in the heat
        add("troodon", Tier.STAGE_2, "prehistoricreborn:velociraptor", "minecraft:fox", "minecraft:cave_spider");   // a paravian; the fox: a cunning night hunter; the cave spider: the venom and eyes that shine in the dark
        add("othnielia", Tier.STAGE_2, "prehistoricreborn:hypsilophodon", "minecraft:rabbit", "minecraft:parrot");   // a smaller, lighter cousin; the rabbit's dash, the parrot's warning calls
        add("tropeognathus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:dolphin", "minecraft:phantom");   // the sea pterosaur; the dolphin: a fish-catcher of the open sea; the phantom: the wings
        add("alvarezsaurus", Tier.STAGE_2, "prehistoricreborn:compsognathus", "minecraft:armadillo", "minecraft:silverfish");   // the small runner; the armadillo: a digger after insects; the silverfish: its prey
        add("moganopterus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:salmon", "minecraft:axolotl");   // a fishing pterodactyloid; the salmon: its prey; the axolotl: the freshwater lakes it lived by
        add("ludodactylus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:axolotl", "minecraft:cod");   // "a Pteranodon toy with teeth": the crest, the axolotl's toothy toy grin, the fish it catches
        add("quetzalcoatlus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:phantom", "minecraft:camel");
        add("zhenyuanopterus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:salmon", "minecraft:frog");   // a pterosaur's frame, a fisher's DNA, a lake's
        add("cearadactylus", Tier.STAGE_2, "prehistoricreborn:dimorphodon", "minecraft:salmon", "minecraft:parrot");   // a toothed pterosaur's DNA, the fish-catcher, bigger wings
        add("achillobator", Tier.STAGE_2, "prehistoricreborn:velociraptor", "minecraft:polar_bear", "minecraft:parrot");   // a giant feathered raptor
        add("utahraptor", Tier.STAGE_2, "prehistoricreborn:velociraptor", "minecraft:horse", "minecraft:wolf");   // the biggest raptor: a family pack (the wolf) you can ride (the horse)
        add("majungasaurus", Tier.STAGE_2, "prehistoricreborn:carnotaurus", "minecraft:goat", "minecraft:hoglin");
        add("indominus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "prehistoricreborn:oviraptor", "minecraft:squid", "minecraft:frog");
        add("indoraptor", Tier.HYBRID, "prehistoricreborn:indominus_rex", "prehistoricreborn:dilophosaurus", "minecraft:wolf");
        add("scorpios_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "minecraft:spider", "minecraft:cave_spider");
        add("distortus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "minecraft:spider", "minecraft:ravager");
        add("mutadon", Tier.HYBRID, "prehistoricreborn:oviraptor", "minecraft:phantom", "minecraft:bat");
        add("spinoraptor", Tier.HYBRID, "prehistoricreborn:spinosaurus", "prehistoricreborn:velociraptor");
        add("ankylodocus", Tier.HYBRID, "prehistoricreborn:ankylosaurus", "prehistoricreborn:diplodocus");
        add("raphus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "prehistoricreborn:dodo");   // the DodoRex: T. rex + dodo DNA (hatch both first)
        // (last of all: its parent, the Mammoth, must be added before it)
        add("deinotherium", Tier.STAGE_2, "prehistoricreborn:mammoth", "minecraft:panda", "minecraft:mooshroom");   // the hoe-tusker: a proboscidean (the mammoth's DNA), the panda for a browser that strips plants with its jaws, the mooshroom for its bulk
        // (last: it needs the Elasmotherium, itself a stage-2 animal - every parent must come earlier in this list)
        add("arsinoitherium", Tier.STAGE_2, "prehistoricreborn:elasmotherium", "minecraft:goat", "minecraft:turtle");   // a horned giant mammal; the goat's horns and clashes, the turtle's mangrove shores and water
        // (last: its parent, the Deinosuchus, is itself a lab animal - every parent must come earlier in this list)
        add("postosuchus", Tier.STAGE_2, "prehistoricreborn:deinosuchus", "minecraft:wolf", "minecraft:horse");   // a croc-line archosaur (the Deinosuchus' DNA); the wolf's hunter, the horse's long, upright legs
        // >>> new-species:formulas (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        add("abelisaurus", Tier.STAGE_2, "prehistoricreborn:majungasaurus", "minecraft:goat", "minecraft:armadillo");   // its abelisaurid cousin; the goat: the head-butt; the armadillo: the armoured, crusted skull
        add("alamosaurus", Tier.STAGE_2, "prehistoricreborn:patagotitan", "minecraft:armadillo", "minecraft:camel");   // its titanosaur cousin; the armadillo: a back of bony scutes; the camel: a giant of the hot, dry badlands
        add("amargasaurus", Tier.STAGE_2, "prehistoricreborn:diplodocus", "minecraft:pufferfish", "minecraft:goat");   // its diplodocoid cousin; the pufferfish: spines raised against a threat; the goat: a small, sure-footed beast of dry hills that rams back
        add("aquilops", Tier.STAGE_2, "prehistoricreborn:protoceratops", "minecraft:parrot", "minecraft:rabbit");   // its ceratopsian cousin; the parrot: the hooked beak; the rabbit: a small, quick burrower
        add("atrociraptor", Tier.STAGE_2, "prehistoricreborn:velociraptor", "minecraft:wolf", "minecraft:ocelot");   // its dromaeosaur cousin; the wolf: a pack animal trained to hunt what its master sends it after; the ocelot: the leaping cat that lies in wait and pounces
        add("becklespinax", Tier.STAGE_2, "prehistoricreborn:metriacanthosaurus", "minecraft:strider", "minecraft:goat");   // its tall-spined allosauroid cousin; the strider: cold and sluggish, warmed and lively; the goat: the standoff between rivals
        add("elaphrosaurus", Tier.STAGE_2, "prehistoricreborn:gallimimus", "minecraft:horse", "minecraft:fox");   // the ostrich-dinosaur's build (a convergent runner); the horse: the long-legged sprinter it outruns; the fox: the sly opportunist that snatches food
        add("ichthyosaurus", Tier.STAGE_2, "prehistoricreborn:mosasaurus", "minecraft:dolphin", "minecraft:glow_squid");   // a marine reptile's DNA; the dolphin's shape, leaps and live young; the glow squid's huge eyes for the dark deep
        add("kentrosaurus", Tier.STAGE_2, "prehistoricreborn:stegosaurus", "minecraft:pufferfish", "minecraft:fox");   // its stegosaur cousin; the pufferfish: spines that punish whatever bites; the fox: small and quick
        add("megalosaurus", Tier.STAGE_2, "prehistoricreborn:allosaurus", "minecraft:polar_bear", "minecraft:salmon");   // an Allosaurus cousin; the polar bear's heavy build and great raking claws; the salmon: a hunter of the rivers
        add("monolophosaurus", Tier.STAGE_2, "prehistoricreborn:dilophosaurus", "minecraft:parrot", "minecraft:salmon");   // a crested cousin; the parrot: the bright crest and its calls; the salmon: the lake fisher
        add("moros", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:horse", "minecraft:fox");   // a tyrant; the horse's long runner's legs; the fox: small, sly, it sneaks in where it shouldn't (the stowaway)
        add("nasutoceratops", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:cow", "minecraft:sniffer");   // its horned cousin; the cow: a longhorn's horns and a bull's temper; the sniffer: the great nose that smells what others can't
        add("ouranosaurus", Tier.STAGE_2, "prehistoricreborn:iguanodon", "minecraft:camel", "minecraft:strider");   // its iguanodont cousin; the camel: the hump and the long desert crossings on little water; the strider: a body that warms in the heat and flushes red
        add("pachyrhinosaurus", Tier.STAGE_2, "prehistoricreborn:styracosaurus", "minecraft:goat", "minecraft:polar_bear");   // its centrosaurine cousin; the goat: a head that rams; the polar bear: a beast of the snowy north
        add("plateosaurus", Tier.STAGE_2, "prehistoricreborn:mussaurus", "minecraft:camel", "minecraft:panda");   // its sauropodomorph cousin; the camel: a herd that treks across the desert to water; the panda: a big plant-eater that sits up and pulls branches down with its hands
        add("plesiosaurus", Tier.STAGE_2, "prehistoricreborn:mosasaurus", "minecraft:turtle", "minecraft:llama");   // a marine reptile's DNA; the turtle's four flippers and the llama's long neck
        add("pterodactylus", Tier.STAGE_2, "prehistoricreborn:dimorphodon", "minecraft:parrot", "minecraft:dolphin");   // its small pterosaur cousin; the parrot: the bird that rides on your shoulder; the dolphin: the friend that brings you fish
        add("pyroraptor", Tier.STAGE_2, "prehistoricreborn:velociraptor", "minecraft:polar_bear", "minecraft:parrot");   // its dromaeosaur cousin; the polar bear: at home in the ice and the cold water, swimming after its prey; the parrot: the bright red feathers
        add("shunosaurus", Tier.STAGE_2, "prehistoricreborn:camarasaurus", "minecraft:armadillo", "minecraft:panda");   // its sauropod cousin; the armadillo: a knob of armour on its tail end; the panda: a bamboo-eater of Sichuan, its home
        add("stenonychosaurus", Tier.STAGE_2, "prehistoricreborn:troodon", "minecraft:parrot", "minecraft:fox");   // its troodontid cousin (the same bones, long lumped together); the parrot: the clever bird that mimics what it hears; the fox: the sly night hunter with sharp eyes
        add("titanosaurus", Tier.STAGE_2, "prehistoricreborn:patagotitan", "minecraft:ravager", "minecraft:sniffer");   // its titanosaur cousin; the ravager: a lumbering beast that tramples crops and that riders sit on; the sniffer: an ancient giant from an old egg
        add("torosaurus", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:goat", "minecraft:turtle");   // its cousin (or its own younger self, the Toroceratops idea); the goat: horns and a head-butting temper; the turtle: a great bony shield
        add("heterodontosaurus", Tier.STAGE_2, "prehistoricreborn:hypsilophodon", "minecraft:fox", "minecraft:armadillo");   // its small ornithischian cousin; the fox: a quick little omnivore that snaps up small things and eggs; the armadillo: a digger that hides in a burrow, its body bristled
        add("lesothosaurus", Tier.STAGE_2, "prehistoricreborn:hypsilophodon", "minecraft:rabbit", "minecraft:parrot");   // its small ornithischian cousin; the rabbit: tiny, very fast and skittish, a digger that lies up in a scrape; the parrot: the sentinel's call that every animal heeds
        add("liopleurodon", Tier.STAGE_2, "prehistoricreborn:plesiosaurus", "minecraft:wolf", "minecraft:polar_bear");   // a pliosaur is a plesiosaur; the wolf's nose (it hunted by smell) and the polar bear: the swimming apex predator
        add("lystrosaurus", Tier.STAGE_2, "prehistoricreborn:dimetrodon", "minecraft:pig", "minecraft:armadillo");   // its fellow synapsid; the pig: a stocky, snuffling, root-grubbing plant-eater; the armadillo: a burrowing digger that is very hard to kill
        add("nothosaurus", Tier.STAGE_2, "prehistoricreborn:plesiosaurus", "minecraft:axolotl", "minecraft:fox");   // the plesiosaurs' Triassic cousin; the axolotl at home in the water and on land, the fox that fetches and brings you things
        // <<< new-species:formulas
    }

    private static void add(String result, Tier tier, String... parents) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String p : parents) list.add(ResourceLocation.parse(p));
        ALL.add(new Formula(ResourceLocation.fromNamespaceAndPath("prehistoricreborn", result), tier, List.copyOf(list)));
    }

    /** The formula whose parents are exactly {@code species} (any order, no extras), or null. */
    public static Formula match(List<ResourceLocation> species) {
        for (Formula f : ALL) {
            if (f.parents.size() != species.size()) continue;
            List<ResourceLocation> left = new ArrayList<>(species);
            boolean ok = true;
            for (ResourceLocation p : f.parents) {
                if (!left.remove(p)) {
                    ok = false;
                    break;
                }
            }
            if (ok) return f;
        }
        return null;
    }

    public static Formula forResult(ResourceLocation result) {
        for (Formula f : ALL) if (f.result.equals(result)) return f;
        return null;
    }

    public static Map<Tier, String> TIER_KEYS = Map.of(Tier.STAGE_1, "stage_1", Tier.STAGE_2, "stage_2", Tier.HYBRID, "hybrid");

    private HybridFormulas() {}
}
