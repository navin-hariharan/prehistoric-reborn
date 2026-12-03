package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ScorpiosRexModel;
import com.prehistoricreborn.entity.ScorpiosRex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Scorpios rex: its own model on the shared rig, the E750 / offspring hide and glowing red eyes (night hunter). */
public class ScorpiosRexRenderer extends MobRenderer<ScorpiosRex, ScorpiosRexModel<ScorpiosRex>> {

    public ScorpiosRexRenderer(EntityRendererProvider.Context context) {
        super(context, new ScorpiosRexModel<>(context.bakeLayer(ScorpiosRexModel.LAYER_LOCATION)), 1.4F);
        this.addLayer(new Eyes(this));
    }

    @Override
    public void render(ScorpiosRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = entity.isBaby() ? 0.5F : 1.4F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ScorpiosRex entity) {
        return entity.getScorpiosVariant().getTexture();
    }

    @Override
    protected void scale(ScorpiosRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    @Override
    protected float getFlipDegrees(ScorpiosRex entity) {
        return 0.0F;
    }

    /** Glowing red slit-pupil eyes. */
    private static final class Eyes extends RenderLayer<ScorpiosRex, ScorpiosRexModel<ScorpiosRex>> {
        private static final int FULL_BRIGHT = 15728640;

        Eyes(RenderLayerParent<ScorpiosRex, ScorpiosRexModel<ScorpiosRex>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ScorpiosRex entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(entity.getScorpiosVariant().getGlowTexture()));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
