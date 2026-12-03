package com.prehistoricreborn.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Vanilla sounds looked up by id from the sound registry. Some SoundEvents constants are declared as
 * SoundEvent and others as Holder.Reference depending on the exact 1.21.x build, so looking them up by id
 * keeps this mod compiling and working regardless.
 */
public final class VanillaSounds {
    public static final String RAVAGER_STEP = "entity.ravager.step";
    public static final String SNIFFER_SNIFFING = "entity.sniffer.sniffing";
    public static final String WOLF_SHAKE = "entity.wolf.shake";
    public static final String EAT = "entity.generic.eat";
    public static final String DRINK = "entity.generic.drink";
    public static final String BURP = "entity.player.burp";
    public static final String TURTLE_LAY_EGG = "entity.turtle.lay_egg";
    public static final String TURTLE_EGG_CRACK = "entity.turtle.egg_crack";
    public static final String TURTLE_EGG_HATCH = "entity.turtle.egg_hatch";
    public static final String TURTLE_EGG_BREAK = "entity.turtle.egg_break";
    public static final String CHICKEN_EGG = "entity.chicken.egg";
    public static final String CHICKEN_HURT = "entity.chicken.hurt";

    @Nullable
    public static SoundEvent get(String path) {
        return BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace(path));
    }

    private VanillaSounds() {}
}
