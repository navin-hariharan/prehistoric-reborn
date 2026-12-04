package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.GuanlongModel;
import com.prehistoricreborn.client.model.GuanlongPoser;
import com.prehistoricreborn.entity.Guanlong;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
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
 * Guanlong: its own model on the shared rig (the long, low skull with the tall, thin crest pierced by real openings, the
 * three-fingered hands, the long runner's legs, the coat of filament tufts - always shown) with GuanlongPoser on top
 * (the head-bobbing crest display, the hatchling's low crest, a cracked crest knocked askew); the hide in one of four
 * colour schemes (a hatchling wears its parent's);
 * <ul>
 *   <li>the CREST FLUSH: while it shows its crest the model is drawn again over itself with &lt;variant&gt;_flush.png
 *       (transparent everywhere but the crest and the bare skin round the eye), so the crest flushes bright as the blood
 *       rushes into it, pulsing with the head bob; a cracked crest hardly flushes;</li>
 *   <li>a faint eye-shine in the dark (the glow pass).</li>
 * </ul>
 */
public class GuanlongRenderer extends MobRenderer<Guanlong, GuanlongModel<Guanlong>> {
    private static final float SHADOW = 0.4F;

    public GuanlongRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(GuanlongModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new CrestFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Guanlong entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Guanlong entity) {
        return Guanlong.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Guanlong entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Guanlong entity) {
        return 0.0F;
    }

    /** The generated model, plus the Guanlong's own layer (GuanlongPoser) on top of the shared animation. */
    static final class Posed extends GuanlongModel<Guanlong> {
        private final GuanlongPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new GuanlongPoser(this);
        }

        @Override
        public void setupAnim(Guanlong entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(a == null ? 0.0F : a.frillFlare.get(pt), entity.isBaby(), entity.isCrestCracked(), ageInTicks);
        }
    }

    /** The crest flushing in the display: the flush texture drawn translucent over the hide, its opacity the display. */
    private static final class CrestFlush extends RenderLayer<Guanlong, GuanlongModel<Guanlong>> {
        CrestFlush(RenderLayerParent<Guanlong, GuanlongModel<Guanlong>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Guanlong entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? 0.0F : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            flush *= 0.82F + 0.18F * Mth.sin(ageInTicks * GuanlongPoser.BOB_RATE);   // the blood pulsing with the bob
            if (entity.isCrestCracked()) flush *= 0.35F;
            int alpha = Mth.clamp((int) (flush * 240.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Guanlong.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Guanlong, GuanlongModel<Guanlong>> {
        EyeShine(RenderLayerParent<Guanlong, GuanlongModel<Guanlong>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Guanlong entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Guanlong.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
