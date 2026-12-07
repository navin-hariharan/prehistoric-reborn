package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.OuranosaurusModel;
import com.prehistoricreborn.entity.Ouranosaurus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
 * Ouranosaurus: its own model on the shared hadrosaur rig (the Iguanodon's frame with the tall SAIL over the back, hips
 * and tail, a long low head and a broad duck-like bill; on four legs to graze, on two to run and call), the hide in one
 * of five colour schemes (a calf wears its parent's), a faint eye-shine, and the sail's flush: in the display the hide
 * is drawn over itself with &lt;variant&gt;_flush.png (transparent everywhere but the sail), so the sail flushes red;
 * basking in the sun it flushes a little too (the blood warming in it).
 */
public class OuranosaurusRenderer extends MobRenderer<Ouranosaurus, OuranosaurusModel<Ouranosaurus>> {
    private static final float SHADOW = 1.1F;

    public OuranosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new OuranosaurusModel<>(context.bakeLayer(OuranosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new SailFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Ouranosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.45F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Ouranosaurus entity) {
        return Ouranosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Ouranosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Ouranosaurus entity) {
        return 0.0F;
    }

    /** The sail flushing in display: the flush texture drawn translucent over the hide, its opacity the display. */
    private static final class SailFlush extends RenderLayer<Ouranosaurus, OuranosaurusModel<Ouranosaurus>> {
        SailFlush(RenderLayerParent<Ouranosaurus, OuranosaurusModel<Ouranosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ouranosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? (entity.isFrillFlared() ? 1.0F : 0.0F)
                    : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (entity.isBasking()) flush = Math.max(flush, 0.4F);
            if (flush <= 0.02F) return;
            flush *= 0.85F + 0.15F * Mth.sin(ageInTicks * 0.25F);          // the blood pulsing through it
            int alpha = Mth.clamp((int) (flush * 220.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Ouranosaurus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Ouranosaurus, OuranosaurusModel<Ouranosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Ouranosaurus, OuranosaurusModel<Ouranosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ouranosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Ouranosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
