package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.CorythosaurusModel;
import com.prehistoricreborn.entity.Corythosaurus;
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
 * Corythosaurus: its own model on the shared hadrosaur rig (the short duck bill under the tall rounded helmet; on four
 * legs to graze, on two to run and call), the hide in one of four colour schemes (a calf wears its parent's), a faint
 * eye-shine, and the BREEDING COLOURS: while a grown male is in them (Corythosaurus#inBreedingColours, eased in and out
 * on the client through the shared animation state's frillFlare) the model is drawn again over itself with
 * &lt;variant&gt;_display.png - transparent everywhere but the crest - so the helmet glows in its display colour.
 */
public class CorythosaurusRenderer extends MobRenderer<Corythosaurus, CorythosaurusModel<Corythosaurus>> {
    private static final float SHADOW = 1.35F;

    public CorythosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new CorythosaurusModel<>(context.bakeLayer(CorythosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new CrestColours(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Corythosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Corythosaurus entity) {
        return Corythosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Corythosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Corythosaurus entity) {
        return 0.0F;
    }

    /** The breeding colours: the display texture drawn translucent over the hide, its opacity the flush amount. */
    private static final class CrestColours extends RenderLayer<Corythosaurus, CorythosaurusModel<Corythosaurus>> {
        CrestColours(RenderLayerParent<Corythosaurus, CorythosaurusModel<Corythosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Corythosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float flush = IndominusAnimState.smooth(a.frillFlare.get(partialTick));
            if (flush <= 0.02F) return;
            // a slow shimmer, as the light catches the crest
            flush *= 0.88F + 0.12F * Mth.sin(ageInTicks * 0.12F);
            int alpha = Mth.clamp((int) (flush * 220.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Corythosaurus.displayFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Corythosaurus, CorythosaurusModel<Corythosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Corythosaurus, CorythosaurusModel<Corythosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Corythosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Corythosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
