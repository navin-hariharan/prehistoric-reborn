package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TorosaurusModel;
import com.prehistoricreborn.client.model.TorosaurusPoser;
import com.prehistoricreborn.entity.Torosaurus;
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
 * Torosaurus: its own model on the shared quadruped rig (the Triceratops' body, the huge head with its long brow horns and
 * the longest frill of any ceratopsian, pierced by two big oval openings) with TorosaurusPoser on top (the frill stood up
 * broadside and swung in the display, the frill flash), the hide in one of five colour schemes (a calf wears its
 * parent's), a faint eye-shine in the dark, and the FRILL FLUSH: while the frill is flared (Torosaurus#isFrillFlared,
 * eased in and out on the client through the shared animation state's frillFlare) the model is drawn again over itself
 * with &lt;variant&gt;_flush.png - transparent everywhere but the frill - at that opacity: blood floods the great frill,
 * brightest round the openings and along the edges, and drains away again.
 */
public class TorosaurusRenderer extends MobRenderer<Torosaurus, TorosaurusModel<Torosaurus>> {
    private static final float SHADOW = 1.7F;

    public TorosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(TorosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new FrillFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Torosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Torosaurus entity) {
        return Torosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Torosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Torosaurus entity) {
        return 0.0F;
    }

    /** The generated model plus the Torosaurus' own poses (TorosaurusPoser: the frill display and flash) on top of the shared animation. */
    static final class Posed extends TorosaurusModel<Torosaurus> {
        private final TorosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new TorosaurusPoser(this);
        }

        @Override
        public void setupAnim(Torosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life);
        }
    }

    /** The frill flushing: the flush texture drawn translucent over the hide, its opacity the display's weight. */
    private static final class FrillFlush extends RenderLayer<Torosaurus, TorosaurusModel<Torosaurus>> {
        FrillFlush(RenderLayerParent<Torosaurus, TorosaurusModel<Torosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Torosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float flush = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            // a pulse with the heartbeat while it displays
            flush *= 0.92F + 0.08F * Mth.sin(ageInTicks * 0.35F);
            int alpha = Mth.clamp((int) (flush * 240.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Torosaurus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Torosaurus, TorosaurusModel<Torosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Torosaurus, TorosaurusModel<Torosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Torosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Torosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
