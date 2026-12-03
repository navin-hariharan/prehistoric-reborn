package com.prehistoricreborn.genetics;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * The inherited traits of one animal (ported from the original DinosaurAttributes, with its bugs fixed): a size,
 * damage, health and speed multiplier, the 30-letter genetic code and the DNA quality it was made from.
 *
 * <ul>
 *   <li>A new animal (natural spawn, spawn egg, lab hatchling) rolls each multiplier in its range (a lab hatchling's
 *       reach depends on its DNA quality): size 0.8-1.2,
 *       damage and health 0.8-1.2 scaled with size, speed 0.8-1.0 divided by size (big ones are a little slower).</li>
 *   <li>A hatchling of two parents gets each trait somewhere between the parents' values, but each trait has a
 *       1-in-3 chance to mutate into a fresh roll instead. Its genetic code takes each letter from one parent or the
 *       other. (The original copied the same letter 30 times and capped health mutations at the speed limit.)</li>
 * </ul>
 * The multipliers act as attribute modifiers on top of the species' (configurable) base values.
 */
public record DinosaurGenes(float scale, float damage, float health, float speed, String code, int quality) {
    private static final float MIN_SCALE = 0.8F, MAX_SCALE = 1.2F;
    private static final float MIN_DAMAGE = 0.8F, MAX_DAMAGE = 1.2F;
    private static final float MIN_HEALTH = 0.8F, MAX_HEALTH = 1.2F;
    private static final float MIN_SPEED = 0.8F, MAX_SPEED = 1.0F;

    private static final ResourceLocation SCALE_ID = id("genes_scale");
    private static final ResourceLocation DAMAGE_ID = id("genes_damage");
    private static final ResourceLocation HEALTH_ID = id("genes_health");
    private static final ResourceLocation SPEED_ID = id("genes_speed");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("prehistoricreborn", path);
    }

    /**
     * Fresh genes (the original DinosaurAttributes.create). Better DNA makes better animals: at 100 % quality each value
     * can come out anywhere in its range; at lower quality the top of the range is out of reach (at 50 % only the
     * lower three quarters of it, at 0 % the lower half).
     */
    public static DinosaurGenes create(RandomSource random, String code, int quality) {
        float reach = 0.5F + 0.5F * Math.max(0, Math.min(100, quality)) / 100.0F;
        float scale = upTo(random, MIN_SCALE, MAX_SCALE, reach);
        float stat = (2.0F + scale) / 3.0F;
        return new DinosaurGenes(scale,
                upTo(random, MIN_DAMAGE, MAX_DAMAGE, reach) * stat,
                upTo(random, MIN_HEALTH, MAX_HEALTH, reach) * stat,
                upTo(random, MIN_SPEED, MAX_SPEED, reach) / stat,
                code.isEmpty() ? DinoDNA.randomCode(random) : code, quality);
    }

    private static float upTo(RandomSource random, float lo, float hi, float reach) {
        return lo + random.nextFloat() * (hi - lo) * reach;
    }

    public static DinosaurGenes create(RandomSource random) {
        return create(random, "", 100);
    }

    /** A hatchling of two parents (the original DinosaurAttributes.combine, fixed). */
    public static DinosaurGenes combine(RandomSource random, DinosaurGenes a, DinosaurGenes b) {
        float scale = random.nextInt(3) == 0 ? between(random, MIN_SCALE, MAX_SCALE) : between(random, a.scale, b.scale);
        float stat = (2.0F + scale) / 3.0F;
        float damage = random.nextInt(3) == 0 ? between(random, MIN_DAMAGE, MAX_DAMAGE) * stat : between(random, a.damage, b.damage);
        float health = random.nextInt(3) == 0 ? between(random, MIN_HEALTH, MAX_HEALTH) * stat : between(random, a.health, b.health);
        float speed = random.nextInt(3) == 0 ? between(random, MIN_SPEED, MAX_SPEED) / stat : between(random, a.speed, b.speed);
        StringBuilder code = new StringBuilder(DinoDNA.CODE_LENGTH);
        for (int c = 0; c < DinoDNA.CODE_LENGTH; c++) {
            String from = random.nextBoolean() ? a.code : b.code;
            code.append(c < from.length() ? from.charAt(c) : "ACGT".charAt(random.nextInt(4)));
        }
        return new DinosaurGenes(scale, damage, health, speed, code.toString(), 100);
    }

    private static float between(RandomSource random, float v1, float v2) {
        float lo = Math.min(v1, v2), hi = Math.max(v1, v2);
        return lo + random.nextFloat() * (hi - lo);
    }

    // ------------------------------------------------------------------------------------------------ applying

    /** Puts the multipliers on the animal's attributes (replacing earlier ones); keeps its health fraction. */
    public void apply(LivingEntity entity) {
        float fraction = entity.getHealth() / Math.max(1.0F, entity.getMaxHealth());
        set(entity, Attributes.SCALE, SCALE_ID, this.scale - 1.0F, AttributeModifier.Operation.ADD_VALUE);
        set(entity, Attributes.ATTACK_DAMAGE, DAMAGE_ID, this.damage - 1.0F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(entity, Attributes.MAX_HEALTH, HEALTH_ID, this.health - 1.0F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, this.speed - 1.0F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (!entity.isDeadOrDying()) entity.setHealth(Math.max(1.0F, fraction * entity.getMaxHealth()));
        entity.refreshDimensions();
    }

    private static void set(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation op) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (Math.abs(amount) > 1.0E-4) instance.addPermanentModifier(new AttributeModifier(id, amount, op));
    }

    // ------------------------------------------------------------------------------------------------ saving

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putFloat("Scale", this.scale);
        t.putFloat("Damage", this.damage);
        t.putFloat("Health", this.health);
        t.putFloat("Speed", this.speed);
        t.putString("Code", this.code);
        t.putInt("Quality", this.quality);
        return t;
    }

    public static DinosaurGenes load(CompoundTag t) {
        return new DinosaurGenes(t.getFloat("Scale"), t.getFloat("Damage"), t.getFloat("Health"), t.getFloat("Speed"),
                t.getString("Code"), t.contains("Quality") ? t.getInt("Quality") : 100);
    }
}
