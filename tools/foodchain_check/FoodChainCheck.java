import com.prehistoricreborn.entity.ecology.FoodChainRules;
import com.prehistoricreborn.entity.ecology.FoodChainRules.PreyTier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** See run.sh. Pure Java: the tags are read as text, the sizes are the vanilla 1.21.1 EntityType hitboxes. */
public final class FoodChainCheck {
    /** Every living entity type of Minecraft 1.21.1 (EntityType) -> its hitbox {width, height} (slimes: size 1). */
    static final Map<String, float[]> VANILLA = new LinkedHashMap<>();
    static void v(String id, float w, float h) {
        VANILLA.put(id, new float[]{w, h});
    }
    static {
        v("allay", 0.35F, 0.6F); v("armadillo", 0.7F, 0.65F); v("armor_stand", 0.5F, 1.975F); v("axolotl", 0.75F, 0.42F);
        v("bat", 0.5F, 0.9F); v("bee", 0.7F, 0.6F); v("blaze", 0.6F, 1.8F); v("bogged", 0.6F, 1.99F); v("breeze", 0.6F, 1.77F);
        v("camel", 1.7F, 2.375F); v("cat", 0.6F, 0.7F); v("cave_spider", 0.7F, 0.5F); v("chicken", 0.4F, 0.7F); v("cod", 0.5F, 0.3F);
        v("cow", 0.9F, 1.4F); v("creeper", 0.6F, 1.7F); v("dolphin", 0.9F, 0.6F); v("donkey", 1.3964844F, 1.5F); v("drowned", 0.6F, 1.95F);
        v("elder_guardian", 1.9975F, 1.9975F); v("ender_dragon", 16.0F, 8.0F); v("enderman", 0.6F, 2.9F); v("endermite", 0.4F, 0.3F);
        v("evoker", 0.6F, 1.95F); v("fox", 0.6F, 0.7F); v("frog", 0.5F, 0.5F); v("ghast", 4.0F, 4.0F); v("giant", 3.6F, 12.0F);
        v("glow_squid", 0.8F, 0.8F); v("goat", 0.9F, 1.3F); v("guardian", 0.85F, 0.85F); v("hoglin", 1.3964844F, 1.4F);
        v("horse", 1.3964844F, 1.6F); v("husk", 0.6F, 1.95F); v("illusioner", 0.6F, 1.95F); v("iron_golem", 1.4F, 2.7F);
        v("llama", 0.9F, 1.87F); v("magma_cube", 0.52F, 0.52F); v("mooshroom", 0.9F, 1.4F); v("mule", 1.3964844F, 1.6F);
        v("ocelot", 0.6F, 0.7F); v("panda", 1.3F, 1.25F); v("parrot", 0.5F, 0.9F); v("phantom", 0.9F, 0.5F); v("pig", 0.9F, 0.9F);
        v("piglin", 0.6F, 1.95F); v("piglin_brute", 0.6F, 1.95F); v("pillager", 0.6F, 1.95F); v("player", 0.6F, 1.8F);
        v("polar_bear", 1.4F, 1.4F); v("pufferfish", 0.7F, 0.7F); v("rabbit", 0.4F, 0.5F); v("ravager", 1.95F, 2.2F);
        v("salmon", 0.7F, 0.4F); v("sheep", 0.9F, 1.3F); v("shulker", 1.0F, 1.0F); v("silverfish", 0.4F, 0.3F);
        v("skeleton", 0.6F, 1.99F); v("skeleton_horse", 1.3964844F, 1.6F); v("slime", 0.52F, 0.52F); v("sniffer", 1.9F, 1.75F);
        v("snow_golem", 0.7F, 1.9F); v("spider", 1.4F, 0.9F); v("squid", 0.8F, 0.8F); v("stray", 0.6F, 1.99F); v("strider", 0.9F, 1.7F);
        v("tadpole", 0.4F, 0.3F); v("trader_llama", 0.9F, 1.87F); v("tropical_fish", 0.5F, 0.4F); v("turtle", 1.2F, 0.4F);
        v("vex", 0.4F, 0.8F); v("villager", 0.6F, 1.95F); v("vindicator", 0.6F, 1.95F); v("wandering_trader", 0.6F, 1.95F);
        v("warden", 0.9F, 2.9F); v("witch", 0.6F, 1.95F); v("wither", 0.9F, 3.5F); v("wither_skeleton", 0.7F, 2.4F);
        v("wolf", 0.6F, 0.85F); v("zoglin", 1.3964844F, 1.4F); v("zombie", 0.6F, 1.95F); v("zombie_horse", 1.3964844F, 1.6F);
        v("zombie_villager", 0.6F, 1.95F); v("zombified_piglin", 0.6F, 1.95F);
    }
    /** Not in the tags on purpose: people are handled in code (players, villagers, traders). */
    static final Set<String> PEOPLE = Set.of("player", "villager", "wandering_trader");

    /** This mod's animals (registry hitboxes, adult). */
    static final Map<String, float[]> DINOS = new LinkedHashMap<>();
    static void d(String id, float w, float h) {
        DINOS.put(id, new float[]{w, h});
    }
    static {
        d("compsognathus", 0.35F, 0.5F); d("microraptor", 0.3F, 0.4F); d("microceratus", 0.3F, 0.32F);
        d("dimorphodon", 0.4F, 0.45F); d("oviraptor", 0.55F, 1.0F); d("hypsilophodon", 0.55F, 0.85F);
        d("protoceratops", 0.8F, 0.9F); d("velociraptor", 0.7F, 1.4F); d("dilophosaurus", 0.8F, 1.5F);
        d("smilodon", 1.1F, 1.5F); d("herrerasaurus", 1.1F, 2.0F); d("dimetrodon", 1.3F, 1.5F); d("indoraptor", 0.9F, 1.9F);
        d("pteranodon", 1.2F, 1.5F); d("mutadon", 1.1F, 1.9F); d("quetzalcoatlus", 1.6F, 2.6F);
        d("ceratosaurus", 1.5F, 2.9F); d("carnotaurus", 1.6F, 3.0F); d("baryonyx", 1.7F, 3.2F); d("allosaurus", 1.8F, 3.4F);
        d("suchomimus", 1.9F, 3.5F); d("spinosaurus", 2.4F, 4.6F); d("tyrannosaurus_rex", 2.6F, 4.5F); d("tarbosaurus", 2.2F, 3.8F);
        d("giganotosaurus", 2.7F, 5.0F); d("triceratops", 2.6F, 3.4F);
        d("spinoraptor", 1.1F, 2.2F); d("raphus_rex", 2.6F, 4.5F);
        d("metriacanthosaurus", 1.7F, 3.2F);
        d("proceratosaurus", 0.6F, 1.05F);
        d("rugops", 1.2F, 2.2F);
        d("carcharodontosaurus", 2.5F, 4.6F);
        d("achillobator", 1.0F, 1.8F);
        d("utahraptor", 1.3F, 2.2F);
        d("coelurus", 0.5F, 1.05F);
        d("guanlong", 0.7F, 1.25F);
        d("majungasaurus", 1.5F, 2.6F);
        d("cearadactylus", 0.85F, 1.05F);
        d("segisaurus", 0.4F, 0.6F);
        d("troodon", 0.55F, 1.15F);
        d("othnielia", 0.5F, 0.75F);
        d("alvarezsaurus", 0.35F, 0.65F);
        d("leaellynasaura", 0.45F, 0.65F);
        d("leptictidium", 0.3F, 0.3F);
        d("dodo", 0.5F, 0.7F);
        d("kairuku", 0.7F, 1.3F);
        d("zhenyuanopterus", 0.8F, 1.0F);
        d("moganopterus", 1.1F, 1.6F);
        d("tropeognathus", 1.35F, 1.75F);
        d("ludodactylus", 0.75F, 0.9F);
        d("hyaenodon", 0.95F, 1.25F);
        d("titanis", 0.85F, 1.9F);
        d("deinosuchus", 2.2F, 1.7F);
        d("postosuchus", 1.35F, 1.55F);
        d("beelzebufo", 0.8F, 0.55F);
        d("paraceratherium", 2.8F, 5.0F);
        GenFood.dims();   // the animals added from tools/new_species/specs (generated)
    }
    static final float BABY = 0.3F;

    static int failures;

    static void check(boolean ok, String what) {
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + what);
        }
    }

    public static void main(String[] args) throws IOException {
        Path dir = Path.of(args.length > 0 ? args[0] : "../../shared/resources/data/prehistoricreborn/tags/entity_type");
        Map<String, Set<String>> tags = new LinkedHashMap<>();
        Pattern id = Pattern.compile("\"(#?[a-z0-9_.-]+:[a-z0-9_/.-]+)\"");
        try (var files = Files.list(dir)) {
            for (Path p : files.sorted().toList()) {
                if (Files.isDirectory(p)) continue;   // (advancement/: the advancements' own tags)
                String name = p.getFileName().toString().replace(".json", "");
                Set<String> ids = new TreeSet<>();
                Matcher m = id.matcher(Files.readString(p));
                while (m.find()) {
                    String s = m.group(1);
                    if (s.startsWith("#")) {
                        check(s.equals("#c:bosses"), name + ": unexpected tag reference " + s);
                        continue;
                    }
                    check(s.startsWith("minecraft:") && VANILLA.containsKey(s.substring(10)), name + ": not a 1.21.1 living entity: " + s);
                    ids.add(s.substring(s.indexOf(':') + 1));
                }
                tags.put(name, ids);
            }
        }
        String[] needed = {"small_prey", "medium_prey", "large_prey", "fish_prey", "marine_prey", "inedible", "hostile_foes", "apex_foes",
                "neutral_mobs", "avoid", "dangerous", "never_target", "dino_hunters", "flier_snatchable", "flier_unsnatchable"};
        for (String n : needed) check(tags.containsKey(n), "missing tag " + n);
        if (failures > 0) {
            System.out.println(failures + " failure(s)");
            System.exit(1);
        }

        // ---- every vanilla mob classified
        String[] classes = {"small_prey", "medium_prey", "large_prey", "fish_prey", "marine_prey", "inedible", "hostile_foes", "apex_foes",
                "neutral_mobs", "avoid", "dangerous", "never_target"};
        for (String mob : VANILLA.keySet()) {
            if (PEOPLE.contains(mob)) continue;
            boolean in = false;
            for (String c : classes) in |= tags.get(c).contains(mob);
            check(in, "vanilla mob not in any food-chain tag: " + mob);
            check(tags.get("flier_snatchable").contains(mob) || tags.get("flier_unsnatchable").contains(mob)
                    || tags.get("fish_prey").contains(mob) || tags.get("marine_prey").contains(mob) || tags.get("small_prey").contains(mob)
                    || tags.get("dangerous").contains(mob) || tags.get("never_target").contains(mob),
                    "vanilla mob with no carry decision: " + mob);
        }
        // ---- no contradictions
        disjoint(tags, "small_prey", "medium_prey");
        disjoint(tags, "small_prey", "large_prey");
        disjoint(tags, "medium_prey", "large_prey");
        disjoint(tags, "hostile_foes", "neutral_mobs");
        disjoint(tags, "hostile_foes", "apex_foes");
        disjoint(tags, "flier_snatchable", "flier_unsnatchable");
        for (String c : new String[]{"small_prey", "medium_prey", "large_prey", "hostile_foes", "apex_foes", "flier_snatchable"}) {
            disjoint(tags, c, "avoid");
            disjoint(tags, c, "dangerous");
            disjoint(tags, c, "never_target");
        }
        for (String s : tags.get("flier_snatchable")) {
            check(!PEOPLE.contains(s) || s.equals("villager") || s.equals("wandering_trader"), "players are not tag-snatchable: " + s);
        }

        // ---- the fliers' carry rule (adult, at their reference scale: capacity x1)
        Object[][] fliers = {{"dimorphodon", 0.27F}, {"pteranodon", 1.1F}, {"mutadon", 1.2F}, {"quetzalcoatlus", 1.6F}, {"moganopterus", 0.3F}, {"ludodactylus", 0.27F}};
        System.out.println("== what each flier can carry (strictly smaller than itself, within its lift) ==");
        for (Object[] f : fliers) {
            String flier = (String) f[0];
            float cap = (Float) f[1];
            float[] fs = DINOS.get(flier);
            List<String> can = new ArrayList<>();
            for (Map.Entry<String, float[]> e : VANILLA.entrySet()) {
                boolean kind = tags.get("flier_snatchable").contains(e.getKey()) || e.getKey().equals("player");
                if (kind && FoodChainRules.flierCanCarry(fs[0], fs[1], cap, e.getValue()[0], e.getValue()[1])) can.add(e.getKey());
            }
            for (Map.Entry<String, float[]> e : DINOS.entrySet()) {
                float[] s = e.getValue();
                if (FoodChainRules.flierCanCarry(fs[0], fs[1], cap, s[0], s[1])) can.add(e.getKey());
            }
            System.out.printf("%-15s (own volume %.3f, lift %.2f): %s%n", flier, FoodChainRules.weight(fs[0], fs[1]), cap, can);
        }
        float[] dm = DINOS.get("dimorphodon");
        for (String big : new String[]{"chicken", "rabbit", "frog", "cat", "fox", "ocelot", "player", "parrot", "axolotl", "cod"}) {
            float[] s = VANILLA.get(big);
            check(!FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, s[0], s[1]), "Dimorphodon must not carry a " + big);
        }
        float[] cs = DINOS.get("compsognathus");
        check(!FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, cs[0], cs[1]), "Dimorphodon must not carry a Compsognathus");
        for (String small : new String[]{"silverfish", "endermite", "tadpole"}) {
            float[] s = VANILLA.get(small);
            check(FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, s[0], s[1]), "Dimorphodon should carry a " + small);
        }
        for (String baby : new String[]{"chicken", "rabbit", "cat", "fox"}) {
            float[] s = VANILLA.get(baby);
            check(FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, s[0] * 0.5F, s[1] * 0.5F), "Dimorphodon should carry a young " + baby);
        }
        for (String tiny : new String[]{"microraptor", "microceratus"}) {
            float[] s = DINOS.get(tiny);
            check(FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, s[0], s[1]), "Dimorphodon should carry a " + tiny);
        }
        // a hatchling dinosaur, and a baby Dimorphodon carries (next to) nothing
        float[] trike = DINOS.get("triceratops");
        check(FoodChainRules.flierCanCarry(dm[0], dm[1], 0.27F, trike[0] * BABY, trike[1] * BABY) == false,
                "a Triceratops hatchling (0.78 x 1.02) is bigger than a Dimorphodon");
        float[] ptero = DINOS.get("pteranodon");
        check(FoodChainRules.flierCanCarry(ptero[0], ptero[1], 1.1F, trike[0] * BABY, trike[1] * BABY), "Pteranodon carries a Triceratops hatchling");
        check(!FoodChainRules.flierCanCarry(ptero[0], ptero[1], 1.1F, trike[0], trike[1]), "Pteranodon never carries an adult Triceratops");
        check(!FoodChainRules.flierCanCarry(dm[0] * BABY, dm[1] * BABY, 0.27F * 0.5F, 0.4F * 0.5F, 0.7F * 0.5F), "a baby Dimorphodon carries no chick");
        expectCarry(ptero, 1.1F, true, "player", "chicken", "sheep", "pig", "goat", "villager", "zombie", "skeleton", "wolf", "turtle");
        expectCarry(ptero, 1.1F, false, "cow", "horse", "camel", "llama", "spider");
        float[] quetz = DINOS.get("quetzalcoatlus");
        expectCarry(quetz, 1.6F, true, "cow", "mooshroom", "llama", "player", "sheep");
        expectCarry(quetz, 1.6F, false, "horse", "camel", "spider", "panda", "polar_bear", "iron_golem");
        // the Moganopterus: a fish specialist - small prey only, in the tips of its jaws (smallOnly, lift 0.3; never players:
        // Moganopterus#snatchesPlayers)
        float[] moga = DINOS.get("moganopterus");
        expectCarry(moga, 0.3F, true, "chicken", "rabbit", "frog", "tadpole", "axolotl");
        expectCarry(moga, 0.3F, false, "sheep", "pig", "goat", "cow", "wolf", "turtle");
        // the Ludodactylus (lift 0.27 at its scale): chickens, rabbits, cats, foxes - nothing bigger, no player
        float[] ludo = DINOS.get("ludodactylus");
        expectCarry(ludo, 0.27F, true, "chicken", "rabbit", "cat", "fox", "frog");
        expectCarry(ludo, 0.27F, false, "player", "sheep", "pig", "goat", "cow", "wolf");
        float[] muta = DINOS.get("mutadon");
        expectCarry(muta, 1.2F, true, "player", "sheep", "pig", "goat", "cow");
        expectCarry(muta, 1.2F, false, "horse", "llama", "camel");
        // the Zhenyuanopterus (lift 0.25 at its own scale): a fish, a frog, a tadpole fit (Zhenyuanopterus#prefersToSnatch takes
        // nothing else), a cat, a fox, a player or a sheep never
        float[] zhen = DINOS.get("zhenyuanopterus");
        expectCarry(zhen, 0.25F, true, "cod", "salmon", "tropical_fish", "frog", "tadpole");
        expectCarry(zhen, 0.25F, false, "player", "sheep", "pig", "cat", "fox", "goat");
        // the Cearadactylus: a 15 kg fish-grabber - only small prey, in its jaws (lift 0.13: a chicken, a rabbit, a frog)
        float[] ceara = DINOS.get("cearadactylus");
        expectCarry(ceara, 0.13F, true, "chicken", "rabbit", "frog", "tadpole", "cod");
        expectCarry(ceara, 0.13F, false, "cat", "fox", "ocelot", "player", "pig", "sheep", "villager", "wolf");
        check(FoodChainRules.flierCanCarry(ceara[0], ceara[1], 0.13F, DINOS.get("compsognathus")[0], DINOS.get("compsognathus")[1]),
                "Cearadactylus can carry a (wild) Compsognathus");
        check(!FoodChainRules.flierCanCarry(ceara[0], ceara[1], 0.13F, DINOS.get("oviraptor")[0], DINOS.get("oviraptor")[1]),
                "Cearadactylus must not carry an Oviraptor");

        // ---- predators and prey (adults; prey by its tag's size class)
        System.out.println("== vanilla prey each predator's size allows (when hungry; hybrids also attack everything else) ==");
        for (Map.Entry<String, float[]> p : DINOS.entrySet()) {
            if (p.getKey().equals("triceratops")) continue;
            List<String> eats = new ArrayList<>();
            for (Map.Entry<String, float[]> e : VANILLA.entrySet()) {
                PreyTier t = tier(tags, e.getKey());
                if (t == PreyTier.NONE || tags.get("inedible").contains(e.getKey())) continue;
                if (FoodChainRules.preyFits(t, p.getValue()[0], p.getValue()[1], e.getValue()[0], e.getValue()[1])) eats.add(e.getKey());
            }
            System.out.printf("%-18s %s%n", p.getKey(), eats);
        }
        expectPrey(tags, "velociraptor", true, "chicken", "rabbit", "fox", "pig", "sheep", "goat", "wolf");
        expectPrey(tags, "velociraptor", false, "cow", "horse", "camel");
        expectPrey(tags, "dilophosaurus", false, "cow", "horse");
        expectPrey(tags, "carnotaurus", true, "cow", "horse", "llama", "camel", "panda");
        expectPrey(tags, "majungasaurus", true, "sheep", "pig", "cow", "horse", "llama");   // stocky: the big game too
        expectPrey(tags, "postosuchus", true, "pig", "sheep", "goat", "cow");   // the Placerias-sized plant-eaters (dicynodonts) are its game
        expectPrey(tags, "majungasaurus", false, "camel");
        expectPrey(tags, "tyrannosaurus_rex", true, "cow", "horse", "camel", "sniffer", "polar_bear", "hoglin");
        // the Deinosuchus (~12.5 blocks long, but its hitbox is low): the big game that comes to drink, and turtles
        expectPrey(tags, "deinosuchus", true, "turtle", "sheep", "pig", "cow", "horse", "llama", "hoglin");
        expectPrey(tags, "deinosuchus", false, "camel");     // (too tall for its low frame)
        expectPrey(tags, "compsognathus", true, "silverfish", "endermite", "tadpole");
        expectPrey(tags, "compsognathus", false, "pig", "sheep", "cow");
        expectPrey(tags, "coelurus", true, "chicken", "rabbit", "frog", "silverfish", "endermite");
        expectPrey(tags, "coelurus", false, "pig", "sheep", "goat", "cow");
        expectPrey(tags, "guanlong", true, "chicken", "rabbit", "frog");          // a small hunter: small game
        expectPrey(tags, "guanlong", false, "cow", "horse", "camel");
        expectPrey(tags, "segisaurus", true, "rabbit", "silverfish", "endermite", "tadpole");
        expectPrey(tags, "segisaurus", false, "pig", "sheep", "goat", "cow");
        expectPrey(tags, "troodon", true, "chicken", "rabbit", "frog", "silverfish", "endermite");
        expectPrey(tags, "troodon", false, "pig", "sheep", "goat", "cow");
        expectPrey(tags, "titanis", true, "chicken", "rabbit", "fox", "sheep", "pig", "goat");   // the terror bird: small and mid-sized game
        expectPrey(tags, "titanis", false, "cow", "horse", "camel");
        expectPrey(tags, "alvarezsaurus", true, "silverfish", "endermite", "tadpole");
        expectPrey(tags, "alvarezsaurus", false, "pig", "sheep", "cow");
        // (the Leptictidium is smaller than a silverfish by the size rule: its own Leptictidium#isPrey / isMorsel decides -
        //  silverfish, endermites and tadpoles, nothing else; it takes on a silverfish that comes close, below)
        expectPrey(tags, "leptictidium", false, "pig", "sheep", "cow", "goat");
        expectPrey(tags, "moganopterus", true, "chicken", "rabbit", "frog", "tadpole");
        expectPrey(tags, "moganopterus", false, "horse", "camel");   // (Moganopterus#isPrey narrows it further: nothing bigger than a chicken)   // (Alvarezsaurus#isPrey narrows it further: nothing as big as a chicken or a rabbit)
        // the Tropeognathus: lift 0.4 at its reference scale, small prey only (SnatchProfile smallOnly; FlightSnatch narrows the kind)
        float[] tropeo = DINOS.get("tropeognathus");
        expectCarry(tropeo, 0.4F, true, "chicken", "rabbit", "frog", "silverfish");
        expectCarry(tropeo, 0.4F, false, "player", "sheep", "pig", "goat", "cow", "villager");   // (a wolf passes the size rule: smallOnly keeps it out)
        expectPrey(tags, "tropeognathus", true, "chicken", "rabbit");
        expectPrey(tags, "tropeognathus", false, "horse", "camel");   // (Tropeognathus#isPrey narrows it further: small prey and fish only)

        // ---- foes
        System.out.println("== monsters each predator takes on when they come close (C) / only when they go for it (A) ==");
        for (Map.Entry<String, float[]> p : DINOS.entrySet()) {
            List<String> close = new ArrayList<>(), attacked = new ArrayList<>();
            for (String foe : union(tags.get("hostile_foes"), tags.get("apex_foes"))) {
                boolean apex = tags.get("apex_foes").contains(foe);
                float[] s = VANILLA.get(foe);
                if (FoodChainRules.takesOnFoe(apex, false, true, p.getValue()[0], p.getValue()[1], s[0], s[1])) close.add(foe);
                else if (FoodChainRules.takesOnFoe(apex, true, false, p.getValue()[0], p.getValue()[1], s[0], s[1])) attacked.add(foe);
            }
            System.out.printf("%-18s C%s A%s%n", p.getKey(), close, attacked);
        }
        expectFoe("velociraptor", "zombie", false, true);
        expectFoe("compsognathus", "zombie", false, false);
        expectFoe("compsognathus", "silverfish", false, true);
        expectFoe("coelurus", "zombie", false, false);
        expectFoe("coelurus", "silverfish", false, true);
        expectFoe("segisaurus", "zombie", false, false);
        expectFoe("segisaurus", "silverfish", false, true);
        expectFoe("troodon", "zombie", false, false);
        expectFoe("troodon", "silverfish", false, true);
        expectFoe("titanis", "zombie", false, true);
        expectFoe("titanis", "silverfish", false, true);
        // the Ornithomimus' beak (OrnithomimusForageGoal.isMorsel: small_prey no bigger than a chicken, 0.3 block^2 of hitbox)
        Set<String> morsels = new TreeSet<>();
        for (String m : tags.get("small_prey")) {
            float[] s = VANILLA.get(m);
            if (s != null && s[0] * s[1] <= 0.3F + 1.0E-3F) morsels.add(m);
        }
        check(morsels.equals(new TreeSet<>(List.of("chicken", "endermite", "frog", "rabbit", "silverfish", "tadpole"))),
                "ornithomimus pecks up exactly chickens, rabbits, frogs, tadpoles, silverfish and endermites, not " + morsels);
        System.out.println("ornithomimus pecks up: " + morsels);
        expectFoe("alvarezsaurus", "zombie", false, false);
        expectFoe("leptictidium", "zombie", false, false);
        expectFoe("leptictidium", "silverfish", false, true);
        expectFoe("velociraptor", "iron_golem", true, false);
        expectFoe("tyrannosaurus_rex", "iron_golem", true, true);
        expectFoe("tyrannosaurus_rex", "ravager", true, true);
        expectFoe("deinosuchus", "zombie", false, true);

        // ---- vanilla hunters of small dinosaurs
        System.out.println("== dinosaurs each vanilla hunter goes for (wild, adult; any hatchling too) ==");
        for (String h : tags.get("dino_hunters")) {
            float[] hs = VANILLA.get(h);
            List<String> takes = new ArrayList<>();
            for (Map.Entry<String, float[]> e : DINOS.entrySet()) {
                if (FoodChainRules.hunterTakes(hs[0], hs[1], e.getValue()[0], e.getValue()[1])) takes.add(e.getKey());
            }
            System.out.printf("%-12s %s%n", h, takes);
        }
        float[] wolf = VANILLA.get("wolf");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.35F, 0.5F), "a wolf goes for a Compsognathus");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.7F, 1.4F), "a wolf leaves a Velociraptor alone");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.55F, 0.85F), "a wolf leaves a Hypsilophodon alone");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.8F, 1.4F), "a wolf leaves an adult Chilesaurus alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.8F * BABY, 1.4F * BABY), "a wolf goes for a Chilesaurus chick");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.4F, 2.1F), "a wolf leaves an adult Mussaurus alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.4F * 0.16F, 2.1F * 0.16F), "a wolf goes for a Mussaurus hatchling (0.16 of an adult)");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.4F, 1.3F), "a wolf leaves an adult Vectipelta alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.4F * BABY, 1.3F * BABY), "a wolf goes for a Vectipelta hatchling");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.95F, 1.25F), "a wolf leaves an adult Hyaenodon alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.95F * BABY, 1.25F * BABY), "a wolf goes for a Hyaenodon pup");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 2.2F, 1.7F), "a wolf leaves an adult Deinosuchus alone");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.35F, 1.55F), "a wolf leaves an adult Postosuchus alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 1.35F * BABY, 1.55F * BABY), "a wolf goes for a Postosuchus hatchling");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.8F, 0.55F), "a wolf leaves an adult Beelzebufo alone (it puffs up and bites)");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], 0.8F * BABY, 0.55F * BABY), "a wolf goes for a Beelzebufo froglet");
        check(FoodChainRules.hunterTakes(VANILLA.get("fox")[0], VANILLA.get("fox")[1], 0.8F * BABY, 0.55F * BABY), "a fox goes for a Beelzebufo froglet");
        check(FoodChainRules.hunterTakes(VANILLA.get("polar_bear")[0], VANILLA.get("polar_bear")[1], 0.5F, 0.75F), "a polar bear goes for an Othnielia");
        float[] lepti = DINOS.get("leptictidium");   // the little Messel mammal: prey for the fox, the wolf and the cat
        for (String h : new String[]{"fox", "wolf", "cat", "ocelot"}) {
            float[] hs = VANILLA.get(h);
            check(FoodChainRules.hunterTakes(hs[0], hs[1], lepti[0], lepti[1]), "a " + h + " goes for a Leptictidium");
        }
        // the dodo (a plant-eating pet: it hunts nothing - Dodo#isPrey - whatever the size rule would let it take): a
        // plump bird the size of a goose; a polar bear goes for it, a wolf leaves an adult alone but takes a chick
        float[] dodo = DINOS.get("dodo");
        check(FoodChainRules.hunterTakes(VANILLA.get("polar_bear")[0], VANILLA.get("polar_bear")[1], dodo[0], dodo[1]), "a polar bear goes for a Dodo");
        check(!FoodChainRules.hunterTakes(wolf[0], wolf[1], dodo[0], dodo[1]), "a wolf leaves an adult Dodo alone");
        check(FoodChainRules.hunterTakes(wolf[0], wolf[1], dodo[0] * BABY, dodo[1] * BABY), "a wolf goes for a Dodo chick");
        float[] kairu = DINOS.get("kairuku");   // the giant penguin: its chicks are prey for the fox and the wolf, an adult is not
        for (String h : new String[]{"fox", "wolf"}) {
            float[] hs = VANILLA.get(h);
            check(FoodChainRules.hunterTakes(hs[0], hs[1], kairu[0] * BABY, kairu[1] * BABY), "a " + h + " goes for a Kairuku chick");
            check(!FoodChainRules.hunterTakes(hs[0], hs[1], kairu[0], kairu[1]), "a " + h + " leaves an adult Kairuku alone");
        }
        float[] bear = VANILLA.get("polar_bear");
        check(!FoodChainRules.hunterTakes(bear[0], bear[1], 0.7F, 1.4F), "a polar bear leaves a Velociraptor alone");

        if (args.length > 1) FoodSources.check(Path.of(args[1]), tags);

        System.out.println(failures == 0 ? "food chain check: 0 problems" : failures + " problem(s)");
        System.exit(failures == 0 ? 0 : 1);
    }

    static PreyTier tier(Map<String, Set<String>> tags, String mob) {
        if (tags.get("small_prey").contains(mob)) return PreyTier.SMALL;
        if (tags.get("medium_prey").contains(mob)) return PreyTier.MEDIUM;
        if (tags.get("large_prey").contains(mob)) return PreyTier.LARGE;
        if (tags.get("fish_prey").contains(mob) || tags.get("marine_prey").contains(mob)) return PreyTier.FISH;
        return PreyTier.NONE;
    }

    static Set<String> union(Set<String> a, Set<String> b) {
        Set<String> s = new TreeSet<>(a);
        s.addAll(b);
        return s;
    }

    static void disjoint(Map<String, Set<String>> tags, String a, String b) {
        Set<String> both = new TreeSet<>(tags.get(a));
        both.retainAll(tags.get(b));
        check(both.isEmpty(), a + " and " + b + " overlap: " + both);
    }

    static void expectCarry(float[] flier, float cap, boolean can, String... mobs) {
        for (String m : mobs) {
            float[] s = VANILLA.get(m);
            check(FoodChainRules.flierCanCarry(flier[0], flier[1], cap, s[0], s[1]) == can,
                    "flier " + flier[0] + "x" + flier[1] + (can ? " should" : " should not") + " carry " + m);
        }
    }

    static void expectPrey(Map<String, Set<String>> tags, String pred, boolean eats, String... mobs) {
        float[] p = DINOS.get(pred);
        for (String m : mobs) {
            float[] s = VANILLA.get(m);
            check(FoodChainRules.preyFits(tier(tags, m), p[0], p[1], s[0], s[1]) == eats, pred + (eats ? " should" : " should not") + " take " + m);
        }
    }

    static void expectFoe(String pred, String foe, boolean apex, boolean fights) {
        float[] p = DINOS.get(pred), s = VANILLA.get(foe);
        check(FoodChainRules.takesOnFoe(apex, false, true, p[0], p[1], s[0], s[1]) == fights,
                pred + (fights ? " should" : " should not") + " take on a " + foe + " that comes close");
    }
}
