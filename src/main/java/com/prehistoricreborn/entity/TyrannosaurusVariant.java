package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

/**
 * T. rex coats from the reference sheet. Ids are saved to NBT ("Variant") and to eggs - never reorder.
 * <ul>
 *   <li>Classic, Bite Marked (old scars) and Feathered (a shaggy proto-feather coat) - males and females</li>
 *   <li>Adult Male (dark, bold stripes) - males only; Adult Female (lighter, sandy) - females only</li>
 * </ul>
 * Hatchlings of every variant wear the spotted Juvenile coat ({@link #JUVENILE_TEXTURE}) until they grow up.
 */
public enum TyrannosaurusVariant {
    CLASSIC(0, "classic", 30, Sex.ANY),
    BITE_MARKED(1, "bite_marked", 12, Sex.ANY),
    FEATHERED(2, "feathered", 14, Sex.ANY),
    ADULT_MALE(3, "adult_male", 22, Sex.MALE),
    ADULT_FEMALE(4, "adult_female", 22, Sex.FEMALE);

    public enum Sex { ANY, MALE, FEMALE }

    public static final ResourceLocation JUVENILE_TEXTURE = texture("juvenile");
    public static final ResourceLocation JUVENILE_GLOW = texture("juvenile_glow");

    private static final TyrannosaurusVariant[] VALUES = values();

    private final int id;
    private final String name;
    private final int weight;
    private final Sex sex;
    private final ResourceLocation texture;
    private final ResourceLocation glowTexture;

    TyrannosaurusVariant(int id, String name, int weight, Sex sex) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.sex = sex;
        this.texture = texture(name);
        this.glowTexture = texture(name + "_glow");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/tyrannosaurus_rex/" + name + ".png");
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

    public boolean hasFeathers() {
        return this == FEATHERED;
    }

    public boolean allows(boolean female) {
        return this.sex == Sex.ANY || this.sex == (female ? Sex.FEMALE : Sex.MALE);
    }

    /** The same coat made right for this sex (Adult Male <-> Adult Female); other coats are kept. */
    public TyrannosaurusVariant forSex(boolean female) {
        if (this.allows(female)) return this;
        return female ? ADULT_FEMALE : ADULT_MALE;
    }

    public static TyrannosaurusVariant byId(int id) {
        for (TyrannosaurusVariant v : VALUES) {
            if (v.id == id) return v;
        }
        return CLASSIC;
    }

    public static boolean isValidId(int id) {
        for (TyrannosaurusVariant v : VALUES) {
            if (v.id == id) return true;
        }
        return false;
    }

    // biome tag for the feathered coat (data/prehistoricreborn/tags/worldgen/biome/tyrannosaurus_variant/feathered.json)
    private static final TagKey<Biome> COLD = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "tyrannosaurus_variant/feathered"));

    /** Coat for a T. rex appearing in this biome: the feathered coat is common where it is cold, rare elsewhere. */
    public static TyrannosaurusVariant forBiome(Holder<Biome> biome, RandomSource random, boolean female) {
        if (biome.is(COLD) && random.nextInt(100) < 70) return FEATHERED;
        return random(random, female);
    }

    /** Weighted random coat allowed for this sex. */
    public static TyrannosaurusVariant random(RandomSource random, boolean female) {
        int total = 0;
        for (TyrannosaurusVariant v : VALUES) if (v.allows(female)) total += v.weight;
        int roll = random.nextInt(total);
        for (TyrannosaurusVariant v : VALUES) {
            if (!v.allows(female)) continue;
            roll -= v.weight;
            if (roll < 0) return v;
        }
        return CLASSIC;
    }
}
