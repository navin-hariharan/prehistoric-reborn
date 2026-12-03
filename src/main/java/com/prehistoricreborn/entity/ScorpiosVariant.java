package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.resources.ResourceLocation;

/**
 * Scorpios rex hides. Ids are saved to NBT ("Variant") and to eggs - never reorder.
 * <ul>
 *   <li>E750: Dr. Wu's original - charcoal black with rust-banded quills</li>
 *   <li>Offspring: born by parthenogenesis - a little lighter and browner, paler quills</li>
 * </ul>
 */
public enum ScorpiosVariant {
    E750(0, "e750"),
    OFFSPRING(1, "offspring");

    private final int id;
    private final String name;
    private final ResourceLocation texture;
    private final ResourceLocation glowTexture;

    ScorpiosVariant(int id, String name) {
        this.id = id;
        this.name = name;
        this.texture = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/scorpios_rex/" + name + ".png");
        this.glowTexture = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/scorpios_rex/" + name + "_glow.png");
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

    public static ScorpiosVariant byId(int id) {
        for (ScorpiosVariant v : values()) {
            if (v.id == id) return v;
        }
        return E750;
    }

    public static boolean isValidId(int id) {
        return id == 0 || id == 1;
    }
}
