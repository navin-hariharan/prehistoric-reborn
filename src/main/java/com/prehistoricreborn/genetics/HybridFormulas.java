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
        add("compsognathus", Tier.STAGE_1, "minecraft:chicken", "minecraft:rabbit", "minecraft:silverfish");
        add("hypsilophodon", Tier.STAGE_1, "minecraft:chicken", "minecraft:rabbit", "minecraft:goat");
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
        add("parasaurolophus", Tier.STAGE_1, "minecraft:chicken", "minecraft:cow", "minecraft:horse");
        add("brachiosaurus", Tier.STAGE_1, "minecraft:chicken", "minecraft:camel", "minecraft:sniffer");
        add("mosasaurus", Tier.STAGE_1, "minecraft:dolphin", "minecraft:guardian", "minecraft:turtle");
        add("dunkleosteus", Tier.STAGE_1, "minecraft:cod", "minecraft:guardian", "minecraft:pufferfish");
        add("smilodon", Tier.STAGE_1, "minecraft:ocelot", "minecraft:wolf", "minecraft:polar_bear");
        add("dimetrodon", Tier.STAGE_1, "minecraft:frog", "minecraft:armadillo", "minecraft:hoglin");
        add("tyrannosaurus_rex", Tier.STAGE_2, "prehistoricreborn:dilophosaurus", "minecraft:ravager", "minecraft:chicken");
        add("vastatosaurus_rex", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:ravager", "minecraft:hoglin");
        add("giganotosaurus", Tier.STAGE_2, "prehistoricreborn:tyrannosaurus_rex", "minecraft:ravager", "minecraft:polar_bear");
        add("spinosaurus", Tier.STAGE_2, "prehistoricreborn:baryonyx", "minecraft:ravager", "minecraft:axolotl");
        add("styracosaurus", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:goat", "minecraft:armadillo");
        add("sinoceratops", Tier.STAGE_2, "prehistoricreborn:triceratops", "minecraft:mooshroom", "minecraft:goat");
        add("diplodocus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:llama", "minecraft:sniffer");
        add("therizinosaurus", Tier.STAGE_2, "prehistoricreborn:gallimimus", "minecraft:panda", "minecraft:polar_bear");
        add("apatosaurus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:cow", "minecraft:sniffer");
        add("camarasaurus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:camel", "minecraft:goat");
        add("corythosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:parrot", "minecraft:sheep");
        add("edmontosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:cow", "minecraft:turtle");
        add("lambeosaurus", Tier.STAGE_2, "prehistoricreborn:parasaurolophus", "minecraft:goat", "minecraft:llama");
        add("suchomimus", Tier.STAGE_2, "prehistoricreborn:baryonyx", "minecraft:cod", "minecraft:frog");
        add("mamenchisaurus", Tier.STAGE_2, "prehistoricreborn:diplodocus", "minecraft:llama", "minecraft:camel");
        add("nigersaurus", Tier.STAGE_2, "prehistoricreborn:diplodocus", "minecraft:sheep", "minecraft:rabbit");
        add("dreadnoughtus", Tier.STAGE_2, "prehistoricreborn:brachiosaurus", "minecraft:ravager", "minecraft:camel");
        add("quetzalcoatlus", Tier.STAGE_2, "prehistoricreborn:pteranodon", "minecraft:phantom", "minecraft:camel");
        add("indominus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "prehistoricreborn:oviraptor", "minecraft:squid", "minecraft:frog");
        add("indoraptor", Tier.HYBRID, "prehistoricreborn:indominus_rex", "prehistoricreborn:dilophosaurus", "minecraft:wolf");
        add("scorpios_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "minecraft:spider", "minecraft:cave_spider");
        add("distortus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "minecraft:spider", "minecraft:ravager");
        add("mutadon", Tier.HYBRID, "prehistoricreborn:oviraptor", "minecraft:phantom", "minecraft:bat");
        add("spinoraptor", Tier.HYBRID, "prehistoricreborn:spinosaurus", "prehistoricreborn:velociraptor");
        add("ankylodocus", Tier.HYBRID, "prehistoricreborn:ankylosaurus", "prehistoricreborn:diplodocus");
        add("raphus_rex", Tier.HYBRID, "prehistoricreborn:tyrannosaurus_rex", "minecraft:chicken");   // the DodoRex: the chicken stands in for the dodo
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
