package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.effect.BrokenBoneEffect;
import com.prehistoricreborn.effect.DilophosaurusVenomEffect;
import com.prehistoricreborn.effect.LacerationEffect;
import com.prehistoricreborn.effect.ScorpiosVenomEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, PrehistoricReborn.MODID);

    public static final DeferredHolder<MobEffect, ScorpiosVenomEffect> SCORPIOS_VENOM = MOB_EFFECTS.register("scorpios_venom",
            ScorpiosVenomEffect::new);
    /** The Dilophosaurus' black venom on the face (the screen splatter; the spit brings blindness, nausea, slowness, weakness). */
    public static final DeferredHolder<MobEffect, DilophosaurusVenomEffect> DILOPHOSAURUS_VENOM = MOB_EFFECTS.register("dilophosaurus_venom",
            DilophosaurusVenomEffect::new);
    /** The Giganotosaurus' slashing bite: a bleeding wound that deepens with every bite (milk cures it). */
    public static final DeferredHolder<MobEffect, LacerationEffect> LACERATION = MOB_EFFECTS.register("laceration",
            LacerationEffect::new);
    /** The Ankylosaurus' tail club: a broken leg bone - slower, weaker jumps; each blow deepens it. */
    public static final DeferredHolder<MobEffect, BrokenBoneEffect> BROKEN_BONE = MOB_EFFECTS.register("broken_bone",
            BrokenBoneEffect::new);

    private ModEffects() {}
}
