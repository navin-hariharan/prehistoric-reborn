package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DeinotheriumModel;
import com.prehistoricreborn.client.model.DeinotheriumPoser;
import com.prehistoricreborn.entity.Deinotherium;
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
 * Deinotherium: its own model on the shared quadruped rig (the long pillar legs, the low flat head, the short thick trunk,
 * the downturned lower jaw with its hooked tusks, the ears) with DeinotheriumPoser on top (the living trunk - feeding
 * with it, drinking with it - the ears fanning and spread in the warning, the head-shake, the trumpet, the tusk strike,
 * stripping bark, pulling down branches, the mud bath, the musth carriage), one of four hides (a calf wears its parent's),
 * a faint eye-shine in the dark, and the MUSTH STREAK: a bull in musth (Deinotherium#musthAnim, eased on the client) is
 * drawn again over itself with &lt;variant&gt;_musth.png - transparent everywhere but the dark, wet streak running down from
 * the temporal gland on each side of its head.
 */
public class DeinotheriumRenderer extends MobRenderer<Deinotherium, DeinotheriumModel<Deinotherium>> {
    private static final float SHADOW = 1.8F;

    public DeinotheriumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DeinotheriumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new MusthStreak(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Deinotherium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.7F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Deinotherium entity) {
        return Deinotherium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Deinotherium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Deinotherium entity) {
        return 0.0F;
    }

    /** The generated model plus the Deinotherium's own poses (DeinotheriumPoser) on top of the shared animation. */
    static final class Posed extends DeinotheriumModel<Deinotherium> {
        private final DeinotheriumPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new DeinotheriumPoser(this);
        }

        @Override
        public void setupAnim(Deinotherium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life, entity.stripAnim(pt), entity.pullAnim(pt), entity.batheAnim(pt), entity.musthAnim(pt), entity);
        }
    }

    /** The musth streak: the overlay drawn translucent over the hide, its opacity how far into musth it is. */
    private static final class MusthStreak extends RenderLayer<Deinotherium, DeinotheriumModel<Deinotherium>> {
        MusthStreak(RenderLayerParent<Deinotherium, DeinotheriumModel<Deinotherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Deinotherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            float m = entity.musthAnim(partialTick);
            if (m <= 0.02F) return;
            int alpha = Mth.clamp((int) (m * 230.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Deinotherium.musthFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Deinotherium, DeinotheriumModel<Deinotherium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Deinotherium, DeinotheriumModel<Deinotherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Deinotherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Deinotherium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
