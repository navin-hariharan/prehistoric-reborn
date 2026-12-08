//#if MC < 12005
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//$$ import net.minecraft.client.model.EntityModel;
//$$ import net.minecraft.client.renderer.entity.EntityRendererProvider;
//$$ import net.minecraft.client.renderer.entity.MobRenderer;
//$$ import net.minecraft.world.entity.Mob;
//$$
//$$ /**
//$$  * The mod's renderers before Minecraft 1.20.5 (tools/multiversion/renames.json makes them extend this instead of
//$$  * MobRenderer): 1.20.5+ LivingEntityRenderer scales every entity by its SCALE attribute (the genes' size) before
//$$  * setupRotations; older ones don't, so this does (IndominusRex#getScale is that attribute there too).
//$$  */
//$$ public abstract class LegacyMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
//$$     protected LegacyMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
//$$         super(context, model, shadowRadius);
//$$     }
//$$
//$$     @Override
//$$     protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick) {
//$$         float s = entity.getScale();
//$$         if (s != 1.0F) poseStack.scale(s, s, s);
//$$         super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick);
//$$     }
//$$ }
//#endif
