package com.prehistoricreborn.fabric.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
//#if MC < 12004
//$$ import com.prehistoricreborn.fabric.FabricAttachments;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

/**
 * Before Fabric API's data attachments (Minecraft 1.20.4): every entity's extra saved data (NeoForge / Forge
 * getPersistentData) - a tag kept in the entity and saved with it. From 1.20.4 this mixin is empty (FabricAttachments).
 */
@Mixin(Entity.class)
//#if MC < 12004
//$$ public abstract class EntityDataMixin implements FabricAttachments.LegacyDataHolder {
//$$     @Unique
//$$     private CompoundTag prehistoricreborn$data;
//$$
//$$     @Override
//$$     public CompoundTag prehistoricreborn$persistentData() {
//$$         if (this.prehistoricreborn$data == null) this.prehistoricreborn$data = new CompoundTag();
//$$         return this.prehistoricreborn$data;
//$$     }
//$$
//$$     @Inject(method = "saveWithoutId", at = @At("HEAD"))
//$$     private void prehistoricreborn$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
//$$         if (this.prehistoricreborn$data != null && !this.prehistoricreborn$data.isEmpty()) tag.put("prehistoricreborn:data", this.prehistoricreborn$data);
//$$     }
//$$
//$$     @Inject(method = "load", at = @At("HEAD"))
//$$     private void prehistoricreborn$load(CompoundTag tag, CallbackInfo ci) {
//$$         if (tag.contains("prehistoricreborn:data", 10)) this.prehistoricreborn$data = tag.getCompound("prehistoricreborn:data");
//$$     }
//$$ }
//#else
public abstract class EntityDataMixin {
}
//#endif
