import com.prehistoricreborn.entity.ecology.FoodChainRules;
import com.prehistoricreborn.entity.ecology.FoodChainRules.PreyTier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Something to eat for every animal (FoodChainCheck, second part): every animal registered in registry/ModEntities has
 * an entry below, and each entry names at least one VANILLA food source it really gets in a normal world - a vanilla
 * prey mob its size rule allows (the real FoodChainRules on its registry hitbox), plants it grazes through the shared
 * HerbivoreGrazeGoal / PlantFood (and its feeding envelope reaches the ground), or a token in its own code (its fishing,
 * foraging, digging, its own prey list) - each one checked against the source. Its hand-fed foods are read from its
 * isFood / PetDiet code (following super.isFood and the helpers it calls), and a meat- or fish-eater must be able to eat
 * the meat or fish its own prey drops (what its hatchlings, which can't hunt, eat besides the share of their parents'
 * kills). Prints the table (README: "What every animal eats").
 */
class FoodSources {
    FoodSources() {
    }

    // =========================================================================== the evidence

    sealed interface Ev permits Size, Code, Graze, Fits {
    }

    /** Taken through IndominusRex#isPrey's size rule (FoodChainRules.preyFits on its registry hitbox). */
    record Size(String... mobs) implements Ev {
    }

    /** Its own code (a file under entity/) names it: its fishing, foraging, its own prey list... */
    record Code(String file, String token, String what) implements Ev {
    }

    /** Grazes and browses with the shared HerbivoreGrazeGoal on PlantFood (grass, ferns, flowers, crops, leaves...). */
    record Graze() implements Ev {
    }

    /** A swimmer's own size rule (the token in its isPrey): narrower than maxWidth and under frac of its own size. */
    record Fits(String file, String token, float maxWidth, float frac, String... mobs) implements Ev {
    }

    record Entry(String id, String diet, String wild, String[] prey, Ev[] ev) {
    }

    static final Map<String, Entry> FOOD = new LinkedHashMap<>();

    static void a(String id, String diet, String wild, String prey, Ev... ev) {
        FOOD.put(id, new Entry(id, diet, wild, prey.isEmpty() ? new String[0] : prey.split(","), ev));
    }

    static Size size(String mobs) {
        return new Size(mobs.split(","));
    }

    static Code code(String file, String token, String what) {
        return new Code(file, token, what);
    }

    static final Graze GRAZE = new Graze();

    // The vanilla prey named in "prey" (the second column) is what the scraps check uses: what it kills drops meat it eats.
    static {
        // ---- the lab hybrids: they attack everything they see, and eat what is food
        String big = "chicken,rabbit,pig,sheep,goat,cow,horse,llama,camel";
        a("indominus_rex", "carnivore (hybrid)", "any vanilla animal up to camels; fish and squid at the water", big, size(big));
        a("tyrannosaurus_rex", "carnivore", "any vanilla animal up to camels, sniffers, hoglins", big, size(big + ",sniffer,hoglin"));
        a("tarbosaurus", "carnivore", "any vanilla animal up to camels, sniffers, hoglins; the wounded, by their blood trail", big, size(big + ",sniffer,hoglin"));
        a("scorpios_rex", "carnivore (hybrid)", "any vanilla animal up to horses and camels", big, size(big));
        a("distortus_rex", "carnivore (hybrid)", "any vanilla animal up to camels", big, size(big));
        a("raphus_rex", "omnivore (hybrid)", "any vanilla animal up to camels; fruit and seeds lying about", big, size(big),
                code("RaphusRex.java", "isFruit(stack)", "apples, berries, melon (hand / dropped)"));
        a("vastatosaurus_rex", "carnivore (hybrid)", "vanilla animals up to horses and camels; scavenges every kill nearby",
                "chicken,pig,sheep,cow,horse", code("VastatosaurusRex.java", "entity.getBbWidth() < 2.5F", "anything under 2.5 blocks wide"),
                code("VastatosaurusRex.java", "this.scavengeAt(victim.position())", "carcasses"));
        a("indoraptor", "carnivore (hybrid)", "chickens, rabbits, foxes, pigs, sheep, goats, wolves, turtles, fish", "chicken,rabbit,pig,sheep",
                size("chicken,rabbit,pig,sheep,goat"));
        a("mutadon", "carnivore (hybrid flier)", "vanilla animals up to cows and llamas, snatched or on the ground", "chicken,rabbit,pig,sheep,cow",
                size("chicken,rabbit,pig,sheep,cow"));
        a("spinoraptor", "carnivore (hybrid)", "chickens to cows, llamas and pandas; fish from the water", "chicken,rabbit,pig,sheep,cow,cod",
                size("chicken,rabbit,pig,sheep,cow,llama"), code("Spinoraptor.java", "RiverFishing", "fish (river fishing)"));
        // ---- the carnivores
        a("dilophosaurus", "carnivore", "chickens, rabbits, foxes, pigs, sheep, goats, wolves, turtles", "chicken,rabbit,pig,sheep",
                size("chicken,rabbit,pig,sheep,goat"));
        a("velociraptor", "carnivore", "chickens, rabbits, foxes, pigs, sheep, goats, wolves, turtles", "chicken,rabbit,pig,sheep",
                size("chicken,rabbit,pig,sheep,goat"));
        a("baryonyx", "piscivore / carnivore", "fish (river fishing); vanilla animals up to horses", "cod,salmon,pig,sheep,cow",
                code("Baryonyx.java", "RiverFishing", "fish (river fishing)"), size("pig,sheep,cow,horse"));
        a("giganotosaurus", "carnivore", "any vanilla animal up to camels", big, size(big));
        a("rugops", "scavenger / carnivore", "carcasses it smells (anything that dies within ~64 blocks), other hunters' kills; vanilla animals up to cows, wounded ones first",
                "chicken,pig,sheep,cow", size("chicken,pig,sheep,cow"), code("Rugops.java", "this.scavengeAt(", "carcasses"));
        a("carcharodontosaurus", "carnivore", "any vanilla animal up to camels; steals other hunters' kills", big, size(big));
        a("carnotaurus", "carnivore", "any vanilla animal up to camels", big, size(big));
        a("allosaurus", "carnivore", "vanilla animals up to horses (the biggest in a group or bleeding)", "chicken,pig,sheep,cow,horse",
                size("chicken,pig,sheep,cow,horse"));
        a("metriacanthosaurus", "carnivore", "any vanilla animal up to camels", big, size(big));
        a("ceratosaurus", "carnivore", "vanilla animals up to horses; fish at the water's edge", "chicken,pig,sheep,cow,horse",
                size("chicken,pig,sheep,cow,horse"));
        a("herrerasaurus", "carnivore", "chickens to cows, llamas, pandas; small plant-eaters", "chicken,rabbit,pig,sheep,cow",
                size("chicken,rabbit,pig,sheep,cow"));
        a("proceratosaurus", "carnivore", "chickens, rabbits, frogs, foxes, cats", "chicken,rabbit", size("chicken,rabbit,frog"));
        a("majungasaurus", "carnivore", "vanilla animals up to horses and llamas; sauropods", "chicken,pig,sheep,cow,horse",
                size("chicken,pig,sheep,cow,horse"));
        a("smilodon", "carnivore", "chickens to cows (a pride: horses, camels)", "chicken,rabbit,pig,sheep,cow", size("chicken,rabbit,pig,sheep,cow"));
        a("hyaenodon", "carnivore / scavenger", "chickens to sheep (a pack: cows, horses, camels); bones; others' kills",
                "chicken,rabbit,pig,sheep", size("chicken,rabbit,pig,sheep"), code("Hyaenodon.java", "Items.BONE", "bones"));
        a("suchomimus", "piscivore / carnivore", "fish (river fishing); vanilla animals up to horses", "cod,salmon,pig,sheep,cow",
                code("Suchomimus.java", "RiverFishing", "fish (river fishing)"), size("pig,sheep,cow,horse"));
        a("compsognathus", "carnivore (small)", "rabbits, chicks, silverfish, endermites; insects in the grass; scavenges kills",
                "rabbit", code("Compsognathus.java", "e instanceof Rabbit", "rabbits"),
                code("Compsognathus.java", "e instanceof Silverfish", "silverfish"), code("Compsognathus.java", "insects", "insects in the grass"));
        a("segisaurus", "carnivore / insectivore (small)", "rabbits, frogs, tadpoles, chicks, silverfish, endermites; beetles out of the sand",
                "rabbit", code("Segisaurus.java", "e instanceof Rabbit", "rabbits"), code("Segisaurus.java", "beetle", "beetles in sand"));
        a("coelurus", "carnivore (small)", "chickens, rabbits, frogs, silverfish; insects in grass and leaf litter; scavenges",
                "chicken,rabbit", size("chicken,rabbit,frog"), code("Coelurus.java", "snaps up insects", "insects in the grass"));
        a("chilesaurus", "herbivore", "grass, ferns, shrubs, leaves (low browse)", "", GRAZE);
        a("mussaurus", "herbivore", "leaves and tall plants (high browse), grass and ferns", "", GRAZE);
        a("troodon", "carnivore (omnivore by hand)", "chickens, rabbits, frogs, silverfish, endermites", "chicken,rabbit",
                size("chicken,rabbit,frog"), code("Troodon.java", "e instanceof Silverfish", "silverfish"));
        a("tropeognathus", "piscivore (pterosaur)", "fish and squid at the surface (skim-fishing); chickens, rabbits, frogs", "cod,salmon,chicken,rabbit",
                code("Tropeognathus.java", "entity instanceof AbstractFish", "fish"),
                code("Tropeognathus.java", "FoodChain.preyTier(entity) == FoodChainRules.PreyTier.SMALL", "small prey: chickens, rabbits, frogs"));
        a("alvarezsaurus", "insectivore", "termites, ants and grubs it digs out of the ground; silverfish, endermites, tadpoles", "",
                code("Alvarezsaurus.java", "termites, ants, grubs", "insect nests dug out of the ground"));
        a("microraptor", "carnivore / piscivore (small)", "fish in the shallows, frogs, rabbits, chicks, bats, silverfish", "cod,salmon,rabbit",
                code("Microraptor.java", "e instanceof AbstractFish", "fish"), code("Microraptor.java", "e instanceof Rabbit", "rabbits"));
        a("protoceratops", "herbivore", "dead bushes, cactus tops, ferns, grass, flowers (desert-friendly)", "",
                code("ai/ProtoceratopsGoals.java", "Blocks.DEAD_BUSH", "dead bushes"), code("ai/ProtoceratopsGoals.java", "Blocks.SHORT_GRASS", "grass"));
        a("hypsilophodon", "herbivore", "ferns, roots (rooted dirt, crops' roots), grass, moss, flowers", "",
                code("ai/HypsilophodonGoals.java", "Blocks.FERN", "ferns"), code("ai/HypsilophodonGoals.java", "Blocks.GRASS_BLOCK", "the roots under the turf"));
        a("othnielia", "herbivore", "ferns, grass, roots, moss, azalea, flowers", "",
                code("ai/OthnieliaGoals.java", "Blocks.FERN", "ferns"), code("ai/OthnieliaGoals.java", "Blocks.GRASS_BLOCK", "grass"));
        a("leptictidium", "insectivore (mammal)", "beetles and grubs snuffled out of leaf litter and soil; silverfish, endermites, tadpoles; dropped seeds and spider eyes",
                "", code("Leptictidium.java", "tickForage", "grubs in soil, grass, moss, leaves"));
        a("dodo", "herbivore (fruit)", "berry bushes, melons, grass, ferns; fallen fruit and seeds", "",
                code("ai/DodoGoals.java", "Blocks.SWEET_BERRY_BUSH", "berry bushes"), code("ai/DodoGoals.java", "Blocks.SHORT_GRASS", "grass"));
        a("leaellynasaura", "herbivore", "ferns, grass, moss, flowers; grass under thin snow", "",
                code("ai/LeaellynasauraGoals.java", "Blocks.FERN", "ferns"), code("ai/LeaellynasauraGoals.java", "Blocks.SNOW", "grass under snow"));
        a("microceratus", "herbivore", "ferns, grass, flowers, berries", "",
                code("ai/MicroceratusGoals.java", "Blocks.FERN", "ferns"), code("ai/MicroceratusGoals.java", "Blocks.SHORT_GRASS", "grass"));
        a("pteranodon", "piscivore (pterosaur)", "fish (fishing dives); small animals on the ground; what it snatches", "cod,salmon",
                code("Pteranodon.java", "entity instanceof AbstractFish", "fish"));
        a("quetzalcoatlus", "carnivore (pterosaur)", "stalks vanilla animals on the ground up to horses; snatches", "chicken,rabbit,pig,sheep,cow",
                size("chicken,rabbit,pig,sheep,cow"));
        a("dimorphodon", "insectivore / piscivore (pterosaur)", "fish at the surface, bees, silverfish, frogs, rabbits, chicks", "cod,salmon,rabbit",
                code("Dimorphodon.java", "e instanceof AbstractFish", "fish"), code("Dimorphodon.java", "e instanceof Bee", "bees"),
                code("Dimorphodon.java", "e instanceof Rabbit", "rabbits"));
        a("zhenyuanopterus", "piscivore (pterosaur)", "fish and tadpoles swept up from the water; frogs", "cod,salmon",
                code("ai/ZhenyuanopterusFishGoal.java", "e instanceof AbstractFish", "fish"), code("Zhenyuanopterus.java", "e instanceof Frog", "frogs"));
        a("moganopterus", "piscivore (pterosaur)", "fish (wading and skim-fishing); chickens, rabbits, frogs, tadpoles", "cod,salmon,chicken,rabbit",
                code("Moganopterus.java", "RiverFishing", "fish"), size("chicken,rabbit,frog"));
        a("ludodactylus", "piscivore (pterosaur)", "fish (fishing dives), frogs, tadpoles, rabbits, chickens", "cod,salmon,chicken,rabbit",
                code("Ludodactylus.java", "e instanceof AbstractFish", "fish"), code("Ludodactylus.java", "e instanceof Rabbit", "rabbits"));
        a("cearadactylus", "piscivore (pterosaur)", "fish (skimming passes), frogs, tadpoles, rabbits, chicks", "cod,salmon,rabbit",
                code("Cearadactylus.java", "e instanceof AbstractFish", "fish"), code("Cearadactylus.java", "e instanceof Rabbit", "rabbits"));
        // ---- the plant-eaters (HerbivoreGrazeGoal on PlantFood, by feeding height)
        String[][] grazers = {
                {"triceratops", "herbivore", "grass, ferns, flowers, crops, berries, low leaves"},
                {"styracosaurus", "herbivore", "shrubs, low leaves, ferns, grass, crops, berries"},
                {"sinoceratops", "herbivore", "shrubs, low leaves, ferns, grass, crops, berries"},
                {"chasmosaurus", "herbivore", "shrubs, low leaves, ferns, grass, crops, berries"},
                {"deinotherium", "herbivore", "leaves (it pulls branches down), tall plants, bamboo, cane, shrubs, grass"},
                {"elasmotherium", "herbivore", "grass, ferns, flowers, crops, berries; grass under thin snow"},
                {"arsinoitherium", "herbivore", "shrubs, low leaves, ferns, grass, water plants"},
                {"megatherium", "herbivore", "leaves (it rears to pull branches), fruit, berries, cactus, grass"},
                {"gallimimus", "omnivore", "shrubs, low leaves, grass, berries; silverfish and endermites it snaps up"},
                {"ornithomimus", "omnivore", "grass, ferns, berries, crops; chicks, rabbits, frogs, tadpoles, silverfish it pecks up"},
                {"kairuku", "piscivore (penguin)", "fish and squid it dives for"},
                {"pachycephalosaurus", "herbivore", "shrubs, low leaves, ferns, grass, berries"},
                {"stygimoloch", "herbivore", "shrubs, low leaves, ferns, grass, berries"},
                {"stegosaurus", "herbivore", "shrubs, low leaves, ferns, grass, crops"},
                {"ankylosaurus", "herbivore", "grass, ferns, flowers, crops, berries, moss"},
                {"vectipelta", "herbivore", "shrubs, low leaves, ferns, grass"},
                {"paraceratherium", "herbivore", "the tree tops (high browse), tall plants, shrubs, grass"},
                {"parasaurolophus", "herbivore", "shrubs, leaves on its hind legs, ferns, grass, crops"},
                {"iguanodon", "herbivore", "shrubs, leaves on its hind legs, ferns, grass, crops; fruit and berries"},
                {"corythosaurus", "herbivore", "shrubs, leaves on its hind legs, conifer needles, ferns, grass"},
                {"edmontosaurus", "herbivore", "shrubs, leaves on its hind legs, ferns, grass, crops"},
                {"maiasaura", "herbivore", "shrubs, leaves, ferns, grass, crops (nestlings are fed by the adults)"},
                {"lambeosaurus", "herbivore", "berries and flowers first, shrubs, leaves on its hind legs, grass"},
                {"brachiosaurus", "herbivore", "the tree tops (it rears up), tall plants, grass and ferns below"},
                {"diplodocus", "herbivore", "the tree tops, tall plants, grass and ferns (neck sweep)"},
                {"ankylodocus", "herbivore (hybrid)", "the tree tops, tall plants, grass and ferns"},
                {"mamenchisaurus", "herbivore", "leaves out of reach of others (its long neck), tall plants, grass"},
                {"apatosaurus", "herbivore", "the tree tops, tall plants, grass and ferns"},
                {"brontosaurus", "herbivore", "the tree tops, tall plants, grass and ferns"},
                {"nigersaurus", "herbivore", "grass, ferns and water plants at the ground (a mower), moss"},
                {"camarasaurus", "herbivore", "the tree tops, and tough fare: dead bushes, cacti, bamboo, cane, vines"},
                {"dreadnoughtus", "herbivore", "the tree tops, tall plants, grass and ferns"},
                {"patagotitan", "herbivore", "the tree tops, tall plants, grass and ferns"},
                {"therizinosaurus", "herbivore", "the tree tops (high browse) with its claws, tall plants, grass"},
                {"mammoth", "herbivore", "grass, hay, crops, berries and low plants with its trunk; grass under thin snow"},
        };
        for (String[] g : grazers) {
            if (g[0].equals("kairuku")) {
                a(g[0], g[1], g[2], "cod,salmon", code("ai/KairukuGoals.java", "e instanceof AbstractFish", "fish"),
                        code("ai/KairukuGoals.java", "e instanceof Squid", "squid"));
            } else if (g[0].equals("gallimimus")) {
                a(g[0], g[1], g[2], "", GRAZE, code("ai/GallimimusSnapGoal.java", "e instanceof Silverfish", "silverfish"));
            } else if (g[0].equals("ornithomimus")) {
                a(g[0], g[1], g[2], "", GRAZE, code("ai/OrnithomimusForageGoal.java", "isMorsel(e)", "chicks, rabbits, frogs, silverfish"));
            } else {
                a(g[0], g[1], g[2], "", GRAZE);
            }
        }
        GenFood.food();   // the animals added from tools/new_species/specs (generated)
        // ---- the rest
        a("dimetrodon", "carnivore (synapsid)", "fish (river fishing); chickens to cows, llamas, pandas - when it is warm enough",
                "cod,salmon,chicken,pig,sheep,cow", code("Dimetrodon.java", "RiverFishing", "fish"), size("chicken,rabbit,pig,sheep,cow"));
        a("deinosuchus", "carnivore (crocodilian)", "fish (river fishing); whatever comes to drink up to horses; turtles; dolphins and squid",
                "cod,salmon,pig,sheep,cow", code("Deinosuchus.java", "RiverFishing", "fish"), size("turtle,pig,sheep,cow,horse"));
        a("postosuchus", "carnivore (rauisuchian)", "pigs, sheep, goats, cows - the herd's straggler", "pig,sheep,cow", size("pig,sheep,goat,cow"));
        a("beelzebufo", "carnivore (frog)", "whatever it can swallow: chickens, rabbits, frogs, insects (bees, silverfish, cave spiders), small slimes",
                "chicken,rabbit", size("chicken,rabbit,frog"), code("Beelzebufo.java", "\"bee\"", "insects"));
        a("mosasaurus", "carnivore (marine)", "anything smaller in the water: fish, squid, dolphins, turtles", "cod,salmon",
                new Fits("Mosasaurus.java", "e.getBbWidth() < 3.0F", 3.0F, 0.8F, "cod,salmon,squid,dolphin,turtle".split(",")));
        a("dunkleosteus", "carnivore (marine fish)", "anything smaller in the water: fish, squid, dolphins, turtles", "cod,salmon",
                new Fits("Dunkleosteus.java", "e.getBbWidth() < 2.0F", 2.0F, 0.8F, "cod,salmon,squid,dolphin".split(",")));
        a("livyatan", "carnivore (marine mammal)", "anything smaller in the water: fish, squid, dolphins, turtles", "cod,salmon",
                new Fits("Livyatan.java", "e.getBbWidth() < 3.5F", 3.5F, 0.8F, "cod,salmon,squid,dolphin,turtle".split(",")));
        a("oviraptor", "omnivore (egg thief)", "eggs (from chickens it scares, turtle nests, other dinosaurs' nests); seeds, shoots and insects pecked from the ground",
                "", code("ai/OviraptorEggGoal.java", "Items.EGG", "chicken eggs"), code("Oviraptor.java", "BlockTags.DIRT", "seeds and insects on dirt / grass"));
        a("achillobator", "carnivore", "chickens, rabbits, pigs, sheep, goats, cows", "chicken,rabbit,pig,sheep,cow", size("chicken,rabbit,pig,sheep,goat,cow"));
        a("utahraptor", "carnivore", "chickens, rabbits, pigs, sheep, goats, cows, horses; trapped animals", "chicken,rabbit,pig,sheep,cow", size("chicken,rabbit,pig,sheep,goat,cow,horse"));
        a("titanis", "carnivore (terror bird)", "chickens, rabbits, foxes, pigs, sheep, goats; others' kills", "chicken,rabbit,pig,sheep",
                size("chicken,rabbit,pig,sheep,goat"));
        a("guanlong", "carnivore (small)", "chickens, rabbits, frogs, foxes, cats, pigs", "chicken,rabbit,pig", size("chicken,rabbit,frog,pig"));
        a("spinosaurus", "piscivore / carnivore", "fish and squid (fishing in rivers and the sea); vanilla animals up to camels",
                "cod,salmon,pig,sheep,cow", code("Spinosaurus.java", "isFish(entity)", "fish"), size("pig,sheep,cow,horse,camel"));
    }

    /** What a vanilla prey drops that a meat- or fish-eater could eat (vanilla 1.21.1 loot tables). */
    static final Map<String, String> DROP = Map.of("chicken", "CHICKEN", "rabbit", "RABBIT", "pig", "PORKCHOP", "sheep", "MUTTON",
            "cow", "BEEF", "mooshroom", "BEEF", "cod", "COD", "salmon", "SALMON", "tropical_fish", "TROPICAL_FISH");

    static final Set<String> FISH = Set.of("COD", "SALMON", "TROPICAL_FISH");
    static final Set<String> MEAT = Set.of("BEEF", "PORKCHOP", "MUTTON", "CHICKEN", "RABBIT");

    /** Not animals (projectiles). */
    static final Set<String> NOT_ANIMALS = Set.of("scorpios_quill", "venom_spit");

    // =========================================================================== the source

    static Path root;
    static final Map<String, String> SRC = new HashMap<>();       // simple class name -> source
    static final Map<String, String> SUPER = new HashMap<>();

    static void check(Path srcRoot, Map<String, Set<String>> tags) throws IOException {
        root = srcRoot;
        try (Stream<Path> files = Files.walk(srcRoot.resolve("entity"))) {
            for (Path p : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                String s = Files.readString(p);
                String name = p.getFileName().toString().replace(".java", "");
                SRC.put(name, s);
                Matcher m = Pattern.compile("class\\s+" + name + "\\b[^{]*?extends\\s+([\\w.]+)").matcher(s);
                if (m.find()) SUPER.put(name, m.group(1).substring(m.group(1).lastIndexOf('.') + 1));
            }
        }
        // ---- every registered animal, with its class and hitbox
        String reg = Files.readString(srcRoot.resolve("registry/ModEntities.java"));
        Map<String, String> classOf = new LinkedHashMap<>();
        Map<String, float[]> sizeOf = new HashMap<>();
        String[] parts = reg.split("ENTITY_TYPES\\.register\\(\"");
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            String id = part.substring(0, part.indexOf('"'));
            Matcher c = Pattern.compile("([\\w]+)::new").matcher(part);
            Matcher z = Pattern.compile("\\.sized\\(([\\d.]+)F,\\s*([\\d.]+)F\\)").matcher(part);
            if (!c.find() || !z.find()) {
                FoodChainCheck.check(false, "ModEntities: can't read the class / size of " + id);
                continue;
            }
            if (NOT_ANIMALS.contains(id)) continue;
            classOf.put(id, c.group(1));
            sizeOf.put(id, new float[]{Float.parseFloat(z.group(1)), Float.parseFloat(z.group(2))});
        }
        FoodChainCheck.check(classOf.size() == 97 + GenFood.COUNT, "expected " + (97 + GenFood.COUNT) + " animals in ModEntities (97 + the "
                + GenFood.COUNT + " from tools/new_species), found " + classOf.size());
        for (String id : classOf.keySet()) FoodChainCheck.check(FOOD.containsKey(id), "no food entry for the animal " + id);
        for (String id : FOOD.keySet()) FoodChainCheck.check(classOf.containsKey(id), "food entry for an unknown animal " + id);

        String plantFood = SRC.get("PlantFood");
        String envelopes = SRC.getOrDefault("FeedingEnvelopeData", "");
        System.out.println("== what every animal eats (wild: vanilla food sources; hand: its isFood / PetDiet) ==");
        System.out.println("| Animal | Diet | Wild food (vanilla) | Hand-fed (also tamed / breeding) |");
        System.out.println("|---|---|---|---|");
        int sources = 0;
        for (Map.Entry<String, String> e : classOf.entrySet()) {
            String id = e.getKey(), cls = e.getValue();
            Entry f = FOOD.get(id);
            if (f == null) continue;
            FoodChainCheck.check(SRC.containsKey(cls), id + ": no source for " + cls);
            if (!SRC.containsKey(cls)) continue;
            List<String> chain = chain(cls);
            FoodChainCheck.check(chain.contains("IndominusRex"), id + ": not on the shared base (no hunger / feeding loop)");
            int ok = 0;
            for (Ev ev : f.ev()) {
                if (ev instanceof Size s) {
                    FoodChainCheck.check(usesSizeRule(chain), id + ": size evidence, but its isPrey never asks the size rule (super.isPrey)");
                    for (String mob : s.mobs()) {
                        PreyTier t = FoodChainCheck.tier(tags, mob);
                        float[] p = sizeOf.get(id), m = FoodChainCheck.VANILLA.get(mob);
                        boolean fits = m != null && t != PreyTier.NONE && !tags.get("inedible").contains(mob)
                                && FoodChainRules.preyFits(t, p[0], p[1], m[0], m[1]);
                        FoodChainCheck.check(fits, id + ": the size rule doesn't give it a " + mob);
                        if (fits) ok++;
                    }
                } else if (ev instanceof Code c) {
                    String s = source(c.file());
                    boolean has = s != null && s.contains(c.token());
                    FoodChainCheck.check(has, id + ": " + c.file() + " no longer has '" + c.token() + "' (" + c.what() + ")");
                    if (has) ok++;
                } else if (ev instanceof Graze) {
                    boolean herb = chain.contains("HerbivoreDinosaur");
                    boolean kept = !SRC.get(cls).contains("instanceof HerbivoreGrazeGoal") || SRC.get(cls).contains("new HerbivoreGrazeGoal(");
                    boolean plants = plantFood != null && plantFood.contains("Blocks.SHORT_GRASS") && plantFood.contains("Blocks.GRASS_BLOCK")
                            && plantFood.contains("BlockTags.LEAVES");
                    boolean ground = chain.contains("SauropodDinosaur") || groundReach(envelopes, id);
                    FoodChainCheck.check(herb && kept, id + ": doesn't graze with the shared HerbivoreGrazeGoal");
                    FoodChainCheck.check(plants, "PlantFood no longer knows grass / leaves");
                    FoodChainCheck.check(ground, id + ": its feeding envelope doesn't reach the ground (grass)");
                    if (herb && kept && plants && ground) ok++;
                } else if (ev instanceof Fits w) {
                    String s = source(w.file());
                    FoodChainCheck.check(s != null && s.contains(w.token()), id + ": " + w.file() + " no longer has '" + w.token() + "'");
                    float[] p = sizeOf.get(id);
                    for (String mob : w.mobs()) {
                        float[] m = FoodChainCheck.VANILLA.get(mob);
                        boolean fits = m[0] < w.maxWidth() && m[0] * m[1] < p[0] * p[1] * w.frac()
                                && (tags.get("fish_prey").contains(mob) || tags.get("marine_prey").contains(mob));
                        FoodChainCheck.check(fits, id + ": its size rule doesn't give it a " + mob);
                        if (fits) ok++;
                    }
                }
            }
            sources += ok;
            FoodChainCheck.check(ok > 0, id + ": NO vanilla food source");
            // hand-fed foods, and the scraps of its prey (what its hatchlings eat)
            Set<String> hand = new LinkedHashSet<>();
            foods(cls, cls, hand, new TreeSet<>());
            FoodChainCheck.check(!hand.isEmpty(), id + ": nothing can be hand-fed to it (isFood / PetDiet)");
            // (a fish-eater must take fish, a meat-eater meat: each kind of prey it lives on, one of its drops at least)
            for (Set<String> kind : List.of(FISH, MEAT)) {
                boolean lives = false, scraps = false;
                for (String mob : f.prey()) {
                    FoodChainCheck.check(FoodChainCheck.VANILLA.containsKey(mob), id + ": unknown prey " + mob);
                    String drop = DROP.get(mob);
                    if (drop == null || !kind.contains(drop)) continue;
                    lives = true;
                    if (hand.contains(drop)) scraps = true;
                }
                FoodChainCheck.check(!lives || scraps, id + ": it can't eat the " + (kind == FISH ? "fish" : "meat") + " its own prey drops ("
                        + String.join(",", f.prey()) + "; isFood: " + hand + ")");
            }
            System.out.printf("| %s | %s | %s | %s |%n", label(id), f.diet(), f.wild(), pretty(hand));
        }
        System.out.println("food sources: " + FOOD.size() + " animals, " + sources + " vanilla food sources checked against the code");
    }

    static String label(String id) {
        String s = id.replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** The class and its ancestors (within the mod). */
    static List<String> chain(String cls) {
        List<String> out = new ArrayList<>();
        for (String c = cls; c != null && out.size() < 12; c = SUPER.get(c)) out.add(c);
        return out;
    }

    /** Its isPrey reaches IndominusRex#isPrey (the size rule): no override, or every override down the chain calls super. */
    static boolean usesSizeRule(List<String> chain) {
        for (String c : chain) {
            if (c.equals("IndominusRex")) return true;
            String body = method(SRC.get(c), "boolean isPrey(");
            if (body != null && !body.contains("super.isPrey(")) return false;
        }
        return false;
    }

    static boolean groundReach(String envelopes, String id) {
        Matcher m = Pattern.compile("m\\.put\\(\"" + id + "\",\\s*new FeedingEnvelope\\(\\s*new float\\[\\] \\{[^}]*\\},\\s*new float\\[\\] \\{\\s*([^,}]+)")
                .matcher(envelopes);
        if (!m.find()) return true;                          // (no envelope measured: the rough one from its size starts at the ground)
        return !m.group(1).contains("NaN");
    }

    static String source(String file) {
        try {
            return Files.readString(root.resolve("entity").resolve(file));
        } catch (IOException e) {
            return null;
        }
    }

    /** A method's body (from its signature to its closing brace), or null. */
    static String method(String src, String signature) {
        if (src == null) return null;
        int i = src.indexOf(signature);
        if (i < 0) return null;
        int b = src.indexOf('{', i);
        int semi = src.indexOf(';', i);
        if (b < 0 || semi >= 0 && semi < b) return null;      // (abstract)
        int d = 0;
        for (int j = b; j < src.length(); j++) {
            if (src.charAt(j) == '{') d++;
            else if (src.charAt(j) == '}' && --d == 0) return src.substring(b, j + 1);
        }
        return null;
    }

    static final Pattern ITEM = Pattern.compile("(Items|ItemTags)\\.([A-Z_]+)");
    static final Pattern CALL = Pattern.compile("(?<![\\w.])(?:(\\w+)\\.)?(is\\w+)\\(stack\\)");

    /** The items {@code cls} (seen as {@code concrete}) takes as food: its isFood, its PetDiet, the helpers they call. */
    static void foods(String concrete, String cls, Set<String> out, Set<String> seen) {
        if (cls == null || !seen.add(cls + "#isFood")) return;
        String body = method(SRC.get(cls), "boolean isFood(");
        if (body == null) {
            foods(concrete, SUPER.get(cls), out, seen);
            return;
        }
        items(body, out);
        if (body.contains("super.isFood(")) foods(concrete, SUPER.get(cls), out, seen);
        if (body.contains("diet()")) {
            Matcher d = Pattern.compile("PetDiet\\s+DIET\\s*=\\s*PetDiet\\.builder\\(\\)[^;]*;").matcher(SRC.getOrDefault(concrete, ""));
            if (d.find()) items(d.group(), out);
        }
        Matcher c = CALL.matcher(body);
        while (c.find()) {
            if (c.group(2).equals("isFood") || c.group(2).equals("isEmpty")) continue;
            String owner = c.group(1) != null && SRC.containsKey(c.group(1)) ? c.group(1) : cls;
            if (!seen.add(owner + "#" + c.group(2))) continue;
            String helper = null;
            for (String k : chain(owner)) {
                helper = method(SRC.get(k), "boolean " + c.group(2) + "(ItemStack");
                if (helper != null) break;
            }
            if (helper != null) items(helper, out);
        }
    }

    static void items(String code, Set<String> out) {
        Matcher m = ITEM.matcher(code);
        while (m.find()) out.add(m.group(1).equals("ItemTags") ? "#" + m.group(2) : m.group(2));
    }

    /** The hand foods, grouped for the table. */
    static String pretty(Set<String> items) {
        Set<String> raw = MEAT, fish = FISH;
        List<String> out = new ArrayList<>();
        Set<String> rest = new LinkedHashSet<>(items);
        if (items.containsAll(raw)) {
            out.add("raw meat");
            rest.removeAll(raw);
        }
        if (items.containsAll(fish)) {
            out.add("raw fish");
            rest.removeAll(fish);
        }
        boolean cookedMeat = rest.removeIf(i -> i.startsWith("COOKED_") && !i.equals("COOKED_COD") && !i.equals("COOKED_SALMON"));
        boolean cookedFish = rest.removeIf(i -> i.equals("COOKED_COD") || i.equals("COOKED_SALMON"));
        if (cookedMeat || cookedFish) out.add(cookedMeat && cookedFish ? "cooked meat / fish" : cookedMeat ? "cooked meat" : "cooked fish");
        if (rest.removeIf(i -> i.endsWith("_SEEDS"))) out.add("seeds");
        if (rest.removeIf(i -> i.endsWith("_SAPLING"))) out.add("saplings");
        for (String i : rest) out.add(i.startsWith("#") ? i.substring(1).toLowerCase().replace('_', ' ') + " (any)" : i.toLowerCase().replace('_', ' '));
        return String.join(", ", out);
    }
}
