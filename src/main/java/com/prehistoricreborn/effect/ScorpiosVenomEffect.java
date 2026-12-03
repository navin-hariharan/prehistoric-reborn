package com.prehistoricreborn.effect;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Scorpios venom (scorpionfish neurotoxin): every quill raises the level. Lethargy and weakness (slower, weaker
 * blows) and a burning pain that ticks faster with every quill. One or two quills can't kill (like poison, it
 * stops at half a heart); from three quills on it can - "Sammy was hit by three quills and nearly died". The cure:
 * drinking milk.
 */
public class ScorpiosVenomEffect extends MobEffect {

    public ScorpiosVenomEffect() {
        super(MobEffectCategory.HARMFUL, 0x5E2A46);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "effect.scorpios_venom.slow"), -0.1D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "effect.scorpios_venom.weak"), -1.5D,
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (amplifier >= 2 || entity.getHealth() > 1.0F) {
            entity.hurt(entity.damageSources().magic(), 1.0F);
        }
        return true;
    }

    /** One quill: every 2.5 s; each further quill halves the interval (down to every half second). */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = Math.max(10, 50 >> amplifier);
        return duration % interval == 0;
    }
}
