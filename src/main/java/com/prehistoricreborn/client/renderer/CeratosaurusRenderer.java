package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.CeratosaurusModel;
import com.prehistoricreborn.entity.Ceratosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Ceratosaurus: its own model on the shared rig (the deep skull with its blade-like nasal horn, the brow hornlets and the
 * huge upper teeth, the stubby four-fingered arms, the row of osteoderms, the deep swimmer's tail), the hide in one of four colour schemes (a hatchling wears its
 * parent's) and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class CeratosaurusRenderer extends MobRenderer<Ceratosaurus, CeratosaurusModel<Ceratosaurus>> {

    public CeratosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new CeratosaurusModel<>(context.bakeLayer(CeratosaurusModel.LAYER_LOCATION)), 1.4F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Ceratosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.5F : 1.4F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Ceratosaurus entity) {
        return Ceratosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Ceratosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Ceratosaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Ceratosaurus, CeratosaurusModel<Ceratosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Ceratosaurus, CeratosaurusModel<Ceratosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ceratosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Ceratosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
