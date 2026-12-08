//#if MC >= 12102
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//$$ import net.minecraft.client.model.EntityModel;
//$$ import net.minecraft.client.renderer.entity.RenderLayerParent;
//$$ import net.minecraft.client.renderer.entity.layers.RenderLayer;
//$$ import net.minecraft.world.entity.LivingEntity;
//#if MC >= 12109
//$$ import net.minecraft.client.renderer.SubmitNodeCollector;
//#else
//$$ import net.minecraft.client.renderer.MultiBufferSource;
//#endif
//$$
//$$ /**
//$$  * Base class of the mod's render layers from Minecraft 1.21.2 (renames.json makes them extend it instead of
//$$  * RenderLayer): calls the layer's 1.21.1-style render() with the entity from the render state. From 1.21.9 layers
//$$  * submit instead of drawing; Buffers gives the old code its getBuffer(RenderType) (see there).
//$$  */
//$$ public abstract class PrRenderLayer<T extends LivingEntity, M extends EntityModel<? super PrRenderState>> extends RenderLayer<PrRenderState, M> {
//$$     protected PrRenderLayer(RenderLayerParent<PrRenderState, M> parent) {
//$$         super(parent);
//$$     }
//$$
//$$     //#if MC >= 12109
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, PrRenderState state, float yRot, float xRot) {
//$$         if (state.entity == null) return;
//$$         this.render(poseStack, new Buffers(collector), packedLight, (T) state.entity, state.limbSwing, state.limbSwingAmount,
//$$                 state.partialTick, state.ageInTicks, state.netHeadYaw, state.headPitch);
//$$     }
//$$
//$$     public abstract void render(PoseStack poseStack, Buffers buffer, int packedLight, T entity, float limbSwing,
//$$                                 float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch);
//$$     //#else
//$$     //$$ @Override
//$$     //$$ @SuppressWarnings("unchecked")
//$$     //$$ public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, PrRenderState state, float yRot, float xRot) {
//$$     //$$     if (state.entity == null) return;
//$$     //$$     this.render(poseStack, buffer, packedLight, (T) state.entity, state.limbSwing, state.limbSwingAmount,
//$$     //$$             state.partialTick, state.ageInTicks, state.netHeadYaw, state.headPitch);
//$$     //$$ }
//$$     //$$
//$$     //$$ public abstract void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
//$$     //$$                             float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch);
//$$     //#endif
//$$ }
//#endif
