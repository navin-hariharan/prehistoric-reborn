package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DistortusRexModel;
import com.prehistoricreborn.entity.DistortusRex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Distortus rex: its own six-limbed model on the shared rig (the small chest arms always shown), beady eye-glint. */
public class DistortusRexRenderer extends MobRenderer<DistortusRex, DistortusRexModel<DistortusRex>> {

    public DistortusRexRenderer(EntityRendererProvider.Context context) {
        super(context, new DistortusRexModel<>(context.bakeLayer(DistortusRexModel.LAYER_LOCATION)), 3.0F);
        this.addLayer(new Eyes(this));
    }

    @Override
    public void render(DistortusRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);                       // (the "feather" group holds the small chest arms)
        this.shadowRadius = entity.isBaby() ? 0.9F : 3.0F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(DistortusRex entity) {
        return DistortusRex.TEXTURE;
    }

    @Override
    protected void scale(DistortusRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    @Override
    protected float getFlipDegrees(DistortusRex entity) {
        return 0.0F;
    }

    private static final class Eyes extends RenderLayer<DistortusRex, DistortusRexModel<DistortusRex>> {
        private static final int FULL_BRIGHT = 15728640;

        Eyes(RenderLayerParent<DistortusRex, DistortusRexModel<DistortusRex>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, DistortusRex entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(DistortusRex.GLOW_TEXTURE));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
