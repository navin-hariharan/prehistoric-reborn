package com.prehistoricreborn.effect;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

/**
 * Laceration: the wound the Giganotosaurus' blade-like teeth leave. Its ziphodont teeth sliced flesh rather than
 * crushing bone (as palaeontologists think carcharodontosaurids hunted: slashing bites, then waiting for the prey to
 * weaken), so a bite keeps bleeding afterwards. Every bite deepens the wound (the level goes up, to III); the bleeding
 * ticks faster with each level and, unlike poison, can kill. Blood drips from the wound. The cure: drinking milk
 * (or waiting it out). A bleeding creature is smelled from twice as far by the Giganotosaurus.
 */
public class LacerationEffect extends MobEffect {

    public LacerationEffect() {
        super(MobEffectCategory.HARMFUL, 0x8A1414);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.hurt(entity.damageSources().generic(), 1.0F);
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 4 + 3 * amplifier,
                    entity.getBbWidth() * 0.3D, entity.getBbHeight() * 0.25D, entity.getBbWidth() * 0.3D, 0.0D);
        }
        return true;
    }

    /** Level I: every 2 s; each deeper cut halves the interval (level III: every half second). */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = Math.max(10, 40 >> amplifier);
        return duration % interval == 0;
    }
}
