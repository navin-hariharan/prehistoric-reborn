package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ChasmosaurusModel;
import com.prehistoricreborn.client.model.ChasmosaurusPoser;
import com.prehistoricreborn.entity.Chasmosaurus;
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
 * Chasmosaurus: its own model on the shared quadruped rig (the long, low head with short horns and the very long frill
 * pierced by two great openings) with ChasmosaurusPoser on top (the frill tilted broadside and waved in the display,
 * the courting bob, each animal's brow-horn length), the hide in one of four colour schemes (a calf wears its
 * parent's), a faint eye-shine in the dark, and the FRILL FLUSH: when it displays (Chasmosaurus#getDisplay, eased in
 * and out on the client through the shared animation state's frillFlare) the model is drawn again over itself with
 * &lt;variant&gt;_flush.png - transparent everywhere but the frill - at that opacity: blood floods the frill's skin,
 * brightest round the openings and along the edges, and drains away again.
 */
public class ChasmosaurusRenderer extends MobRenderer<Chasmosaurus, ChasmosaurusModel<Chasmosaurus>> {
    private static final float SHADOW = 1.05F;

    public ChasmosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ChasmosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new FrillFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Chasmosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Chasmosaurus entity) {
        return Chasmosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Chasmosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Chasmosaurus entity) {
        return 0.0F;
    }

    /** The generated model plus the Chasmosaurus' own poses (ChasmosaurusPoser) on top of the shared animation. */
    static final class Posed extends ChasmosaurusModel<Chasmosaurus> {
        private final ChasmosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new ChasmosaurusPoser(this);
        }

        @Override
        public void setupAnim(Chasmosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life, entity.courtAnim(pt), Chasmosaurus.browHornScale(entity.getUUID()));
        }
    }

    /** The frill flushing: the flush texture drawn translucent over the hide, its opacity the display's weight. */
    private static final class FrillFlush extends RenderLayer<Chasmosaurus, ChasmosaurusModel<Chasmosaurus>> {
        FrillFlush(RenderLayerParent<Chasmosaurus, ChasmosaurusModel<Chasmosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Chasmosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float flush = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            // a pulse with the heartbeat while it displays; courting, a softer, slower glow
            float rate = entity.isCourting() ? 0.2F : 0.4F;
            flush *= (entity.isCourting() ? 0.8F : 0.92F) + 0.08F * Mth.sin(ageInTicks * rate);
            int alpha = Mth.clamp((int) (flush * 240.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Chasmosaurus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Chasmosaurus, ChasmosaurusModel<Chasmosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Chasmosaurus, ChasmosaurusModel<Chasmosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Chasmosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Chasmosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
