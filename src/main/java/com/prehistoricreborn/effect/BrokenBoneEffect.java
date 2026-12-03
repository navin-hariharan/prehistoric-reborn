package com.prehistoricreborn.effect;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Broken Bone: what a blow of the Ankylosaurus' tail club does to a leg. The club - a mass of fused bony osteoderms
 * on a stiffened tail "handle" - was swung low and sideways, at about the height of a big theropod's ankle, and
 * biomechanical studies (Arbour 2009) found its largest blows strong enough to break bone. The victim limps: slower
 * (15 % per level) and unable to jump as high; every further hit deepens it (to level III). It heals with time; milk
 * sets nothing right, but drinking it clears it as it clears every effect.
 */
public class BrokenBoneEffect extends MobEffect {
    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "broken_bone_speed");
    private static final ResourceLocation JUMP_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "broken_bone_jump");

    public BrokenBoneEffect() {
        super(MobEffectCategory.HARMFUL, 0xD8CFB8);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_ID, -0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, JUMP_ID, -0.12D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
