package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MonolophosaurusModel;
import com.prehistoricreborn.entity.Monolophosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Monolophosaurus: its own model on the shared rig (the Allosaurus' frame made lighter, the long, low head with its single tall crest painted in the scheme's colours), the hide in one of five colour schemes (a hatchling wears its parent's) and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class MonolophosaurusRenderer extends MobRenderer<Monolophosaurus, MonolophosaurusModel<Monolophosaurus>> {

    public MonolophosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new MonolophosaurusModel<>(context.bakeLayer(MonolophosaurusModel.LAYER_LOCATION)), 1.3F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Monolophosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.5F : 1.3F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Monolophosaurus entity) {
        return Monolophosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Monolophosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Monolophosaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Monolophosaurus, MonolophosaurusModel<Monolophosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Monolophosaurus, MonolophosaurusModel<Monolophosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Monolophosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Monolophosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
