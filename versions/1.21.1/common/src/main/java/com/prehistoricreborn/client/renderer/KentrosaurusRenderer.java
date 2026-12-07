package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.KentrosaurusModel;
import com.prehistoricreborn.entity.Kentrosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Kentrosaurus: its own model on the shared quadruped rig (the Stegosaurus' frame at half its size: the tiny head, pairs of
 * narrow plates on the neck and shoulders turning into pairs of tall spikes over the hips and down the long tail, a long
 * spike from each shoulder), the hide in one of five colour schemes (a calf wears its parent's), a faint eye-shine in the
 * dark, and
 * the PLATE FLUSH: when it is alarmed (Kentrosaurus#isPlatesFlushed, eased in and out on the client through the shared
 * animation state's frillFlare), the model is drawn again over itself with &lt;variant&gt;_flush.png - transparent
 * everywhere but the plates - at that opacity, so blood floods the plates crimson and drains away again.
 */
public class KentrosaurusRenderer extends MobRenderer<Kentrosaurus, KentrosaurusModel<Kentrosaurus>> {
    private static final float SHADOW = 0.85F;

    public KentrosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new KentrosaurusModel<>(context.bakeLayer(KentrosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new PlateFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Kentrosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Kentrosaurus entity) {
        return Kentrosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Kentrosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Kentrosaurus entity) {
        return 0.0F;
    }

    /** The plates flushing red: the flush texture drawn translucent over the hide, its opacity the flush amount. */
    private static final class PlateFlush extends RenderLayer<Kentrosaurus, KentrosaurusModel<Kentrosaurus>> {
        PlateFlush(RenderLayerParent<Kentrosaurus, KentrosaurusModel<Kentrosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Kentrosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float flush = IndominusAnimState.smooth(a.frillFlare.get(partialTick));
            if (flush <= 0.02F) return;
            // a slow pulse with the heartbeat while it is flushed
            flush *= 0.9F + 0.1F * Mth.sin(ageInTicks * 0.35F);
            int alpha = Mth.clamp((int) (flush * 235.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Kentrosaurus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Kentrosaurus, KentrosaurusModel<Kentrosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Kentrosaurus, KentrosaurusModel<Kentrosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Kentrosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Kentrosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
