package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TitanisModel;
import com.prehistoricreborn.client.model.TitanisPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Titanis;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Titanis: its own model on the shared rig built as a bird (the huge hooked beak, the nuchal crest, the long S-curved
 * neck, the short deep body under a coat of contour feathers, the small clawed wings, the fan of tail plumes, the long
 * scaly legs with the raised toe claw) with TitanisPoser on top (the folded wings, the hatchet strike, the sprint, low in
 * the grass, the display); the coat in one of four colour schemes (a chick wears its parent's) - always feathered; a
 * faint catch-light in the eyes at night.
 */
public class TitanisRenderer extends MobRenderer<Titanis, TitanisModel<Titanis>> {
    private static final float SHADOW = 0.5F;

    public TitanisRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(TitanisModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Titanis entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.16F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Titanis entity) {
        return Titanis.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Titanis entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Titanis entity) {
        return 0.0F;
    }

    /** The generated model, plus the Titanis' own layer (TitanisPoser) on top of the shared animation. */
    static final class Posed extends TitanisModel<Titanis> {
        private final TitanisPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new TitanisPoser(this);
        }

        @Override
        public void setupAnim(Titanis entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float flare = Math.max(a.frillFlare.get(pt), a.stateWeight(IndominusState.THREAT, pt));
            float strike = entity.isHoldingPrey() ? -1.0F : entity.keyframeProgress(IndominusAction.BITE, pt);
            this.poser.pose(a.run.get(pt), a.turn.get(pt), flare, a.stalk.get(pt), strike, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint catch-light in the eyes. */
    private static final class EyeShine extends RenderLayer<Titanis, TitanisModel<Titanis>> {
        EyeShine(RenderLayerParent<Titanis, TitanisModel<Titanis>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Titanis entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Titanis.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
