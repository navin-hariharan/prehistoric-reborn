package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BecklespinaxModel;
import com.prehistoricreborn.client.model.BecklespinaxPoser;
import com.prehistoricreborn.entity.Becklespinax;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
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
 * Becklespinax: its own model on the shared rig (the Metriacanthosaurus' allosauroid frame with the tall sail over the
 * middle of the back), the hide in one of five colour schemes (a hatchling wears its parent's), a faint eye-shine in
 * the dark, and the sail raised in display (BecklespinaxPoser). While the sail is up the model is drawn again over
 * itself with &lt;variant&gt;_flush.png (transparent everywhere but the sail), so the sail flushes red; basking in the
 * sun it flushes a little too (the blood warming in it).
 */
public class BecklespinaxRenderer extends MobRenderer<Becklespinax, BecklespinaxRenderer.Posed> {
    private static final float SHADOW = 1.5F;

    public BecklespinaxRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(BecklespinaxModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new RidgeFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Becklespinax entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Becklespinax entity) {
        return Becklespinax.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Becklespinax entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();          // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Becklespinax entity) {
        return 0.0F;
    }

    /** The generated model, plus the Becklespinax' own touches on top (BecklespinaxPoser). */
    public static final class Posed extends BecklespinaxModel<Becklespinax> {
        private final BecklespinaxPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new BecklespinaxPoser(this);
        }

        @Override
        public void setupAnim(Becklespinax entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                              float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.poser.pose(entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), entity.deathTime > 0);
        }
    }

    /** The ridge flushing in display: the flush texture drawn translucent over the hide, its opacity the display. */
    private static final class RidgeFlush extends RenderLayer<Becklespinax, Posed> {
        RidgeFlush(RenderLayerParent<Becklespinax, Posed> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Becklespinax entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? 0.0F : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (entity.isBasking()) flush = Math.max(flush, 0.35F);
            if (flush <= 0.02F) return;
            flush *= 0.85F + 0.15F * Mth.sin(ageInTicks * 0.3F);           // the blood pulsing through it
            int alpha = Mth.clamp((int) (flush * 230.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Becklespinax.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Becklespinax, Posed> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Becklespinax, Posed> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Becklespinax entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Becklespinax.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
