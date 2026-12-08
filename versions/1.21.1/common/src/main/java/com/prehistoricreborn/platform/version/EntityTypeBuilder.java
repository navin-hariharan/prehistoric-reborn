//#if MC < 12005
//$$ package com.prehistoricreborn.platform.version;
//$$
//$$ import java.util.Map;
//$$ import java.util.concurrent.ConcurrentHashMap;
//$$ import net.minecraft.world.entity.Entity;
//$$ import net.minecraft.world.entity.EntityType;
//$$ import net.minecraft.world.entity.MobCategory;
//$$
//$$ /**
//$$  * EntityType.Builder for Minecraft before 1.20.5, which has no Builder#eyeHeight: this one keeps the eye height and
//$$  * IndominusRex#getStandingEyeHeight reads it back ({@link #eyeHeight(EntityType)}). ModEntities uses it through
//$$  * tools/multiversion/renames.json.
//$$  */
//$$ public final class EntityTypeBuilder<T extends Entity> {
//$$     private static final Map<String, Float> EYE_HEIGHTS = new ConcurrentHashMap<>();
//$$     private static final Map<EntityType<?>, Float> BY_TYPE = new ConcurrentHashMap<>();
//$$
//$$     private final EntityType.Builder<T> builder;
//$$     private float eyeHeight = -1.0F;
//$$
//$$     private EntityTypeBuilder(EntityType.Builder<T> builder) {
//$$         this.builder = builder;
//$$     }
//$$
//$$     public static <T extends Entity> EntityTypeBuilder<T> of(EntityType.EntityFactory<T> factory, MobCategory category) {
//$$         return new EntityTypeBuilder<>(EntityType.Builder.of(factory, category));
//$$     }
//$$
//$$     public EntityTypeBuilder<T> sized(float width, float height) {
//$$         this.builder.sized(width, height);
//$$         return this;
//$$     }
//$$
//$$     public EntityTypeBuilder<T> eyeHeight(float eyeHeight) {
//$$         this.eyeHeight = eyeHeight;
//$$         return this;
//$$     }
//$$
//$$     public EntityTypeBuilder<T> clientTrackingRange(int range) {
//$$         this.builder.clientTrackingRange(range);
//$$         return this;
//$$     }
//$$
//$$     public EntityTypeBuilder<T> updateInterval(int interval) {
//$$         this.builder.updateInterval(interval);
//$$         return this;
//$$     }
//$$
//$$     public EntityTypeBuilder<T> fireImmune() {
//$$         this.builder.fireImmune();
//$$         return this;
//$$     }
//$$
//$$     public EntityType<T> build(String id) {
//$$         EntityType<T> type = this.builder.build(id);
//$$         if (this.eyeHeight >= 0.0F) BY_TYPE.put(type, this.eyeHeight);
//$$         return type;
//$$     }
//$$
//$$     /** The eye height given to the type's builder (at its standard size), or -1 for none. */
//$$     public static float eyeHeight(EntityType<?> type) {
//$$         Float h = BY_TYPE.get(type);
//$$         return h != null ? h : -1.0F;
//$$     }
//$$ }
//#endif
