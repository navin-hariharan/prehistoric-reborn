package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.SpinosaurusModel;
import com.prehistoricreborn.entity.Spinosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Spinosaurus: its own model on the shared rig (the long crocodile snout, the great sail, the big clawed arms and the
 * paddle tail), its hide in one of four colour schemes (a hatchling wears a parent's) and a faint eye-shine in the
 * dark. No camouflage, no feathers.
 */
public class SpinosaurusRenderer extends MobRenderer<Spinosaurus, SpinosaurusModel<Spinosaurus>> {

    public SpinosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new SpinosaurusModel<>(context.bakeLayer(SpinosaurusModel.LAYER_LOCATION)), 2.2F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Spinosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.7F : 2.2F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Spinosaurus entity) {
        return Spinosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Spinosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Spinosaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Spinosaurus, SpinosaurusModel<Spinosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Spinosaurus, SpinosaurusModel<Spinosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Spinosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Spinosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
