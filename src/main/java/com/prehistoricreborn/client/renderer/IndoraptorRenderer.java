package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.IndoraptorModel;
import com.prehistoricreborn.entity.Indoraptor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Indoraptor: its own model on the shared rig, the black-and-gold prototype hide, and amber eye-shine in the dark
 * (it fades while it plays dead: the eyes are shut). No camouflage, no feathers.
 */
public class IndoraptorRenderer extends MobRenderer<Indoraptor, IndoraptorModel<Indoraptor>> {

    public IndoraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new IndoraptorModel<>(context.bakeLayer(IndoraptorModel.LAYER_LOCATION)), 0.9F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Indoraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.3F : 0.9F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Indoraptor entity) {
        return Indoraptor.TEXTURE;
    }

    @Override
    protected void scale(Indoraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Indoraptor entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Indoraptor, IndoraptorModel<Indoraptor>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Indoraptor, IndoraptorModel<Indoraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Indoraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isFeigning()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Indoraptor.GLOW_TEXTURE));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
