package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MegalosaurusModel;
import com.prehistoricreborn.entity.Megalosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Megalosaurus: its own model on the shared rig (the Allosaurus' frame made heavier: the long, low, hornless skull, the broad chest, the short, robust arms with their huge thumb claws), the hide in one of five colour schemes (a hatchling wears its parent's) and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class MegalosaurusRenderer extends MobRenderer<Megalosaurus, MegalosaurusModel<Megalosaurus>> {

    public MegalosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new MegalosaurusModel<>(context.bakeLayer(MegalosaurusModel.LAYER_LOCATION)), 1.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Megalosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.5F : 1.5F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Megalosaurus entity) {
        return Megalosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Megalosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Megalosaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Megalosaurus, MegalosaurusModel<Megalosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Megalosaurus, MegalosaurusModel<Megalosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Megalosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Megalosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
