package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.SinoceratopsModel;
import com.prehistoricreborn.entity.Sinoceratops;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Sinoceratops: its own model on the shared quadruped rig (the beak, the short stout nasal horn, the frill pierced by its
 * two openings and crowned with ten forward-curling hornlets, which flares in its display), the hide in one of four
 * colour schemes (a calf wears its parent's), and a faint eye-shine in the dark.
 */
public class SinoceratopsRenderer extends MobRenderer<Sinoceratops, SinoceratopsModel<Sinoceratops>> {
    private static final float SHADOW = 1.3F;

    public SinoceratopsRenderer(EntityRendererProvider.Context context) {
        super(context, new SinoceratopsModel<>(context.bakeLayer(SinoceratopsModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Sinoceratops entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.55F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Sinoceratops entity) {
        return Sinoceratops.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Sinoceratops entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Sinoceratops entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Sinoceratops, SinoceratopsModel<Sinoceratops>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Sinoceratops, SinoceratopsModel<Sinoceratops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Sinoceratops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Sinoceratops.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
