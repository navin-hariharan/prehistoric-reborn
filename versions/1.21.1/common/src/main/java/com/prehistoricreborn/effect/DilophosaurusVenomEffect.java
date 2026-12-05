package com.prehistoricreborn.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Dilophosaurus venom in the eyes: the marker that the black venom is on your face. It does nothing on its own - the
 * spit applies blindness, nausea, slowness and weakness with it (see VenomSpit) - but while you have it, the venom is
 * drawn splattered over your screen and dripping down it (client: DilophosaurusVenomOverlay). Milk washes it off.
 */
public class DilophosaurusVenomEffect extends MobEffect {
    /** How long the venom stays on the face (ticks). */
    public static final int DURATION = 200;

    public DilophosaurusVenomEffect() {
        super(MobEffectCategory.HARMFUL, 0x141414);
    }
}
