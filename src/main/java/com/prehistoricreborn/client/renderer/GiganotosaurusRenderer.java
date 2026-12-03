package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.GiganotosaurusModel;
import com.prehistoricreborn.entity.Giganotosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Giganotosaurus: its own model on the shared rig (the long, low skull with its blade-like teeth, the rows of bony
 * spikes), the hide in one of four colour schemes (a hatchling wears its parent's) and a faint eye-shine in the dark.
 * No camouflage, no feathers.
 */
public class GiganotosaurusRenderer extends MobRenderer<Giganotosaurus, GiganotosaurusModel<Giganotosaurus>> {

    public GiganotosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new GiganotosaurusModel<>(context.bakeLayer(GiganotosaurusModel.LAYER_LOCATION)), 2.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Giganotosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.8F : 2.5F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Giganotosaurus entity) {
        return Giganotosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Giganotosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Giganotosaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Giganotosaurus, GiganotosaurusModel<Giganotosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Giganotosaurus, GiganotosaurusModel<Giganotosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Giganotosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Giganotosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
