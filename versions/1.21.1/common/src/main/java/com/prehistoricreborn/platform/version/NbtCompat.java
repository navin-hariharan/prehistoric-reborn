//#if MC >= 12106
//$$ package com.prehistoricreborn.platform.version;
//$$
//$$ import com.mojang.serialization.DataResult;
//$$ import com.mojang.serialization.DynamicOps;
//$$ import com.mojang.serialization.MapCodec;
//$$ import com.mojang.serialization.MapLike;
//$$ import com.mojang.serialization.RecordBuilder;
//$$ import java.util.stream.Stream;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.nbt.NbtOps;
//$$ import net.minecraft.world.level.storage.ValueInput;
//$$ import net.minecraft.world.level.storage.ValueOutput;
//$$
//$$ /**
//$$  * Minecraft 1.21.6+ saves entities and block entities through ValueOutput / ValueInput. The mod's own saving code keeps
//$$  * 1.21.1's form (a CompoundTag it writes its keys into); FLAT writes those keys at the top level of the entity's data and
//$$  * reads them back, so worlds saved by older versions of the mod load unchanged.
//$$  */
//$$ public final class NbtCompat {
//$$     private NbtCompat() {}
//$$
//$$     /** A compound's entries as the fields of the map it is stored in (not nested under a key). */
//$$     public static final MapCodec<CompoundTag> FLAT = new MapCodec<>() {
//$$         @Override
//$$         public <T> Stream<T> keys(DynamicOps<T> ops) {
//$$             return Stream.empty();
//$$         }
//$$
//$$         @Override
//$$         public <T> DataResult<CompoundTag> decode(DynamicOps<T> ops, MapLike<T> input) {
//$$             CompoundTag tag = new CompoundTag();
//$$             input.entries().forEach(e -> ops.getStringValue(e.getFirst()).result()
//$$                     .ifPresent(key -> tag.put(key, ops.convertTo(NbtOps.INSTANCE, e.getSecond()))));
//$$             return DataResult.success(tag);
//$$         }
//$$
//$$         @Override
//$$         public <T> RecordBuilder<T> encode(CompoundTag tag, DynamicOps<T> ops, RecordBuilder<T> prefix) {
//$$             for (String key : tag.keySet()) prefix.add(key, NbtOps.INSTANCE.convertTo(ops, tag.get(key)));
//$$             return prefix;
//$$         }
//$$     };
//$$
//$$     /** Writes the tag's keys into the output. */
//$$     public static void store(ValueOutput output, CompoundTag tag) {
//$$         output.store(FLAT, tag);
//$$     }
//$$
//$$     /** Everything in the input, as a tag (the mod's keys among the vanilla ones). */
//$$     public static CompoundTag read(ValueInput input) {
//$$         return input.read(FLAT).orElseGet(CompoundTag::new);
//$$     }
//$$ }
//#endif
