//#if MC >= 12104
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//$$ import net.minecraft.client.renderer.entity.EntityRendererProvider;
//$$ import net.minecraft.client.renderer.item.ItemModelResolver;
//$$ import net.minecraft.client.renderer.item.ItemStackRenderState;
//$$ import net.minecraft.world.entity.LivingEntity;
//$$ import net.minecraft.world.item.ItemDisplayContext;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.level.Level;
//#if MC < 12109
//$$ import net.minecraft.client.renderer.MultiBufferSource;
//#endif
//$$
//$$ /**
//$$  * Minecraft 1.21.4 replaced ItemRenderer#renderStatic by item model resolution into an ItemStackRenderState (drawn, from
//$$  * 1.21.9 submitted): the mod's held-item layers keep calling renderStatic (renames.json points ItemRenderer here).
//$$  */
//$$ public final class HeldItemRenderer {
//$$     private final ItemModelResolver resolver;
//$$     private final ItemStackRenderState state = new ItemStackRenderState();
//$$
//$$     public HeldItemRenderer(EntityRendererProvider.Context context) {
//$$         this.resolver = context.getItemModelResolver();
//$$     }
//$$
//$$     public void renderStatic(LivingEntity entity, ItemStack stack, ItemDisplayContext display, boolean leftHand, PoseStack poseStack,
//#if MC >= 12109
//$$                              Buffers buffer,
//#else
//$$                              MultiBufferSource buffer,
//#endif
//$$                              Level level, int light, int overlay, int seed) {
//$$         this.resolver.updateForLiving(this.state, stack, display, entity);
//#if MC >= 12109
//$$         this.state.submit(poseStack, buffer.collector(), light, overlay, 0);
//#else
//$$         this.state.render(poseStack, buffer, light, overlay);
//#endif
//$$     }
//$$ }
//#endif
