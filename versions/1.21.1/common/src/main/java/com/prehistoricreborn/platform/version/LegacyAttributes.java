//#if MC < 12005
//$$ package com.prehistoricreborn.platform.version;
//$$
//$$ import com.prehistoricreborn.PrehistoricReborn;
//$$ import com.prehistoricreborn.platform.registry.DeferredRegister;
//$$ import net.minecraft.core.registries.Registries;
//$$ import net.minecraft.world.entity.LivingEntity;
//$$ import net.minecraft.world.entity.ai.attributes.Attribute;
//$$ import net.minecraft.world.entity.ai.attributes.AttributeInstance;
//$$ import net.minecraft.world.entity.ai.attributes.RangedAttribute;
//$$
//$$ /**
//$$  * Minecraft before 1.20.5 has none of the attributes below; the mod registers its own copies (same names, ranges and
//$$  * defaults as vanilla's later ones; tools/multiversion/renames.json points Attributes.X at them) and applies the ones its
//$$  * animals use itself, in IndominusRex: STEP_HEIGHT (maxUpStep), SAFE_FALL_DISTANCE and FALL_DAMAGE_MULTIPLIER (fall
//$$  * damage), SCALE (getScale). The others are only read by the mod's own code. They exist only on the mod's animals:
//$$  * read them on another entity with {@link #value}.
//$$  */
//$$ public final class LegacyAttributes {
//$$     public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, PrehistoricReborn.MODID);
//$$
//$$     public static final Attribute STEP_HEIGHT = make("step_height", 0.6D, 0.0D, 10.0D);
//$$     public static final Attribute SAFE_FALL_DISTANCE = make("safe_fall_distance", 3.0D, -1024.0D, 1024.0D);
//$$     public static final Attribute FALL_DAMAGE_MULTIPLIER = make("fall_damage_multiplier", 1.0D, 0.0D, 100.0D);
//$$     public static final Attribute WATER_MOVEMENT_EFFICIENCY = make("water_movement_efficiency", 0.0D, 0.0D, 1.0D);
//$$     public static final Attribute OXYGEN_BONUS = make("oxygen_bonus", 0.0D, 0.0D, 1024.0D);
//$$     public static final Attribute SCALE = make("scale", 1.0D, 0.0625D, 16.0D);
//$$     public static final Attribute GRAVITY = make("gravity", 0.08D, -1.0D, 1.0D);
//$$     public static final Attribute BURNING_TIME = make("burning_time", 1.0D, 0.0D, 1024.0D);
//$$     public static final Attribute MOVEMENT_EFFICIENCY = make("movement_efficiency", 0.0D, 0.0D, 1.0D);
//$$     public static final Attribute SUBMERGED_MINING_SPEED = make("submerged_mining_speed", 0.2D, 0.0D, 20.0D);
//$$     public static final Attribute SNEAKING_SPEED = make("sneaking_speed", 0.3D, 0.0D, 1.0D);
//$$     public static final Attribute EXPLOSION_KNOCKBACK_RESISTANCE = make("explosion_knockback_resistance", 0.0D, 0.0D, 1.0D);
//$$
//$$     private LegacyAttributes() {}
//$$
//$$     private static Attribute make(String name, double def, double min, double max) {
//$$         Attribute a = new RangedAttribute("attribute.name.generic." + name, def, min, max).setSyncable(true);
//$$         ATTRIBUTES.register(name, () -> a);
//$$         return a;
//$$     }
//$$
//$$     /** Every attribute above, at its default (what 1.20.5+ gives every living entity): the mod's animals all have them. */
//$$     public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder addAll(
//$$             net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder) {
//$$         for (Attribute a : new Attribute[]{STEP_HEIGHT, SAFE_FALL_DISTANCE, FALL_DAMAGE_MULTIPLIER, WATER_MOVEMENT_EFFICIENCY,
//$$                 OXYGEN_BONUS, SCALE, GRAVITY, BURNING_TIME, MOVEMENT_EFFICIENCY, SUBMERGED_MINING_SPEED, SNEAKING_SPEED,
//$$                 EXPLOSION_KNOCKBACK_RESISTANCE}) {
//$$             builder.add(a);
//$$         }
//$$         return builder;
//$$     }
//$$
//$$     /** The attribute's value on the entity, or its default where the entity doesn't have it (vanilla mobs). */
//$$     public static double value(LivingEntity entity, Attribute attribute) {
//$$         AttributeInstance inst = entity.getAttribute(attribute);
//$$         return inst != null ? inst.getValue() : attribute.getDefaultValue();
//$$     }
//$$ }
//#endif
