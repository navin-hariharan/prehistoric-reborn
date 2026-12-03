package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

/** The 8 colour variants from the concept sheet. Ids are saved to NBT ("Variant") - never reorder. */
public enum IndominusVariant {
    CLASSIC_WHITE(0, "classic_white", 30),
    ALBINO(1, "albino", 8),
    BLACK_EDITION(2, "black_edition", 10),
    JURASSIC_CAMO(3, "jurassic_camo", 12),
    SNOW(4, "snow", 10),
    DESERT(5, "desert", 10),
    JUNGLE(6, "jungle", 12),
    RAVEN(7, "raven", 8);

    private static final IndominusVariant[] VALUES = values();

    private final int id;
    private final String name;
    private final int weight;
    private final ResourceLocation texture;
    private final ResourceLocation glowTexture;

    IndominusVariant(int id, String name, int weight) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.texture = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/indominus_rex/" + name + ".png");
        this.glowTexture = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/indominus_rex/" + name + "_glow.png");
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public ResourceLocation getGlowTexture() {
        return this.glowTexture;
    }

    public static IndominusVariant byId(int id) {
        for (IndominusVariant v : VALUES) {
            if (v.id == id) return v;
        }
        return CLASSIC_WHITE;
    }

    // biome tags deciding the colour (data/prehistoricreborn/tags/worldgen/biome/indominus_variant/*.json - datapack editable)
    private static final TagKey<Biome> SNOWY = biomeTag("snow");
    private static final TagKey<Biome> DESERT_LIKE = biomeTag("desert");
    private static final TagKey<Biome> DARK = biomeTag("dark");
    private static final TagKey<Biome> JUNGLE_LIKE = biomeTag("jungle");
    private static final TagKey<Biome> FOREST_LIKE = biomeTag("forest");

    private static TagKey<Biome> biomeTag(String name) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "indominus_variant/" + name));
    }

    /**
     * Colour for an Indominus appearing in this biome (natural spawn, spawn egg, hatching egg): camouflage that fits
     * where it lives, with a little variety, and a rare albino anywhere.
     */
    public static IndominusVariant forBiome(Holder<Biome> biome, RandomSource random) {
        if (random.nextInt(100) < 3) return ALBINO;
        int r = random.nextInt(100);
        if (biome.is(SNOWY)) return r < 85 ? SNOW : CLASSIC_WHITE;
        if (biome.is(DESERT_LIKE)) return r < 85 ? DESERT : CLASSIC_WHITE;
        if (biome.is(DARK)) return r < 50 ? BLACK_EDITION : RAVEN;
        if (biome.is(JUNGLE_LIKE)) return r < 60 ? JUNGLE : r < 85 ? JURASSIC_CAMO : CLASSIC_WHITE;
        if (biome.is(FOREST_LIKE)) return r < 55 ? JURASSIC_CAMO : r < 85 ? CLASSIC_WHITE : RAVEN;
        return r < 60 ? CLASSIC_WHITE : r < 85 ? JURASSIC_CAMO : BLACK_EDITION;
    }

    public static IndominusVariant random(RandomSource random) {
        int total = 0;
        for (IndominusVariant v : VALUES) total += v.weight;
        int roll = random.nextInt(total);
        for (IndominusVariant v : VALUES) {
            roll -= v.weight;
            if (roll < 0) return v;
        }
        return CLASSIC_WHITE;
    }
}
