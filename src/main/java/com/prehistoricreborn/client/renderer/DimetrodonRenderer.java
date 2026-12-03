package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DimetrodonModel;
import com.prehistoricreborn.client.model.DimetrodonPoser;
import com.prehistoricreborn.entity.Dimetrodon;
import com.prehistoricreborn.entity.IndominusRex;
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
 * Dimetrodon: its own model on the shared quadruped rig, laid out sprawling, with DimetrodonPoser on top (the swing of
 * the out-turned legs, the side-to-side spine, cold and warm carriage, basking, the sail display, a hatchling's low
 * sail); the hide in one of four colour schemes (a hatchling wears its parent's); a faint eye-shine in the dark; and the
 * SAIL FLUSH: as it warms up - most of all basking in the sun, and in its display - the model is drawn again over
 * itself with &lt;variant&gt;_flush.png (transparent everywhere but the sail) at that strength, so the sail glows a
 * warm orange-red as the blood in it heats, and fades as it cools.
 */
public class DimetrodonRenderer extends MobRenderer<Dimetrodon, DimetrodonModel<Dimetrodon>> {
    private static final float SHADOW = 0.75F;

    public DimetrodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DimetrodonModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new SailFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Dimetrodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Dimetrodon entity) {
        return Dimetrodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Dimetrodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Dimetrodon entity) {
        return 0.0F;
    }

    /** The generated model, plus the Dimetrodon's own layer (DimetrodonPoser) on top of the shared animation. */
    static final class Posed extends DimetrodonModel<Dimetrodon> {
        private final DimetrodonPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new DimetrodonPoser(this);
        }

        @Override
        public void setupAnim(Dimetrodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dying = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(a, pt, ageInTicks, entity.isBaby(), dying, Mth.lerp(pt, entity.warmthAnimO, entity.warmthAnim),
                    Mth.lerp(pt, entity.baskAnimO, entity.baskAnim));
        }
    }

    /** The sail flushing warm: the flush texture drawn translucent over the hide, its opacity the warmth (and the display). */
    private static final class SailFlush extends RenderLayer<Dimetrodon, DimetrodonModel<Dimetrodon>> {
        SailFlush(RenderLayerParent<Dimetrodon, DimetrodonModel<Dimetrodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Dimetrodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            float warmth = Mth.lerp(partialTick, entity.warmthAnimO, entity.warmthAnim);
            float bask = Mth.lerp(partialTick, entity.baskAnimO, entity.baskAnim);
            IndominusAnimState a = entity.getAnimState();
            float display = a == null ? 0.0F : IndominusAnimState.smooth(a.frillFlare.get(partialTick));
            float flush = IndominusAnimState.sstep(0.45F, 1.0F, warmth) * 0.55F + 0.25F * bask * warmth + 0.3F * display;
            if (flush <= 0.02F) return;
            flush *= 0.92F + 0.08F * Mth.sin(ageInTicks * 0.12F);         // a slow pulse of blood through it
            int alpha = Mth.clamp((int) (Math.min(1.0F, flush) * 230.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Dimetrodon.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Dimetrodon, DimetrodonModel<Dimetrodon>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Dimetrodon, DimetrodonModel<Dimetrodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Dimetrodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Dimetrodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
