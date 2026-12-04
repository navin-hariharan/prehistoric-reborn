package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.RugopsModel;
import com.prehistoricreborn.client.model.RugopsPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Rugops;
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
 * Rugops: its own model on the shared rig (the short, tall wrinkled face, the nasal pits and crest, tiny arms) with
 * RugopsPoser on top (the face display, sniffing the wind); the hide in one of four colour schemes (a hatchling wears
 * its parent's);
 * <ul>
 *   <li>the FACE FLUSH: while it shows its face (the display, the threat display) the model is drawn again over itself
 *       with &lt;variant&gt;_flush.png (transparent everywhere but the crest, the nasal platform and the face), so the crest
 *       and the wrinkled face flush - scarlet, crimson, orange or electric blue by scheme - pulsing with the blood;</li>
 *   <li>a faint eye-shine in the dark (the glow pass).</li>
 * </ul>
 */
public class RugopsRenderer extends MobRenderer<Rugops, RugopsModel<Rugops>> {
    private static final float SHADOW = 0.8F;

    public RugopsRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(RugopsModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new FaceFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Rugops entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Rugops entity) {
        return Rugops.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Rugops entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Rugops entity) {
        return 0.0F;
    }

    /** The generated model, plus the Rugops' own layer (RugopsPoser) on top of the shared animation. */
    static final class Posed extends RugopsModel<Rugops> {
        private final RugopsPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new RugopsPoser(this);
        }

        @Override
        public void setupAnim(Rugops entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null || entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.getTarget() != null) roused = Math.max(roused, 0.6F);
            float still = 1.0F - Mth.clamp(a.move.get(pt) * 3.0F, 0.0F, 1.0F);
            float sniff = a.alert.get(pt) * still;
            this.poser.pose(a.frillFlare.get(pt), roused, sniff, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** The crest and the face flushing in the display: the flush texture drawn translucent over the hide. */
    private static final class FaceFlush extends RenderLayer<Rugops, RugopsModel<Rugops>> {
        FaceFlush(RenderLayerParent<Rugops, RugopsModel<Rugops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Rugops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? 0.0F : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            flush *= 0.85F + 0.15F * Mth.sin(ageInTicks * 0.4F);            // the blood pulsing through it
            int alpha = Mth.clamp((int) (flush * 235.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Rugops.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Rugops, RugopsModel<Rugops>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Rugops, RugopsModel<Rugops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Rugops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Rugops.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
