package com.prehistoricreborn.effect;

import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/** Injecting the venom: quills stack, heavy armour can turn them aside, it disorients (nausea, flickering dark). */
public final class ScorpiosVenom {
    public static final int MAX_LEVEL = 4;

    private ScorpiosVenom() {}

    /**
     * @param quills how many quills went in (each raises the venom level by one)
     * @return whether any venom got in
     */
    public static boolean inject(LivingEntity target, @Nullable Entity source, int quills) {
        if (target.level().isClientSide() || !target.isAlive() || quills <= 0) return false;
        // armour thick enough turns the quills aside (the ankylosaurs' armour was too thick for them)
        double deflect = Math.min(0.66D, target.getArmorValue() / 30.0D);
        if (target.getRandom().nextDouble() < deflect) {
            ModLog.debug("Venom quill turned aside by {}'s armour", ModLog.who(target));
            return false;
        }
        MobEffectInstance old = target.getEffect(ModEffects.SCORPIOS_VENOM.delegate());
        int level = Math.min(MAX_LEVEL, (old == null ? -1 : old.getAmplifier()) + quills);
        int duration = 300 + 120 * level;
        if (!target.addEffect(new MobEffectInstance(ModEffects.SCORPIOS_VENOM.delegate(), duration, level), source)) return false;
        // disorientation: the world swims (nausea) and, with more venom, goes dark in waves
        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140 + 60 * level, 0), source);
        if (level >= 1) target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60 + 40 * level, 0), source);
        ModLog.info("VENOM -> {} ({} quill{}, venom level {}{})", ModLog.who(target), quills, quills == 1 ? "" : "s", level + 1,
                level >= 2 ? " - LETHAL unless cured (milk)" : "");
        return true;
    }

}
