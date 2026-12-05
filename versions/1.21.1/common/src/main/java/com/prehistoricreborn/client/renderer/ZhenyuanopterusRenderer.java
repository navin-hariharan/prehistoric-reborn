package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ZhenyuanopterusModel;
import com.prehistoricreborn.client.model.ZhenyuanopterusPoser;
import com.prehistoricreborn.entity.Zhenyuanopterus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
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
 * Zhenyuanopterus: its own model on the shared pterosaur rig (the Pteranodon's recipe: the long needle-toothed snout,
 * the snout crest, the membrane wings it walks on) with its own touches on top (ZhenyuanopterusPoser: the fishing
 * stance, the sideways sweep of the jaws, floating on the water, the snatch), one of four colour schemes (a hatchling
 * wears its parent's), the snout crest by sex (a female's is a low ridge) and a faint eye-shine in the dark.
 */
public class ZhenyuanopterusRenderer extends MobRenderer<Zhenyuanopterus, ZhenyuanopterusRenderer.Model> {

    /** The generated model, plus the poser and what depends on the animal itself: the crest's size. */
    public static final class Model extends ZhenyuanopterusModel<Zhenyuanopterus> {
        private final ZhenyuanopterusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new ZhenyuanopterusPoser(this);
        }

        @Override
        public void setupAnim(Zhenyuanopterus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                float sweep = entity.isSweeping() ? Mth.clamp(Mth.lerp(pt, entity.sweepAnimO, entity.sweepAnim), 0.0F, 1.0F) : 0.0F;
                this.poser.pose(a, pt, Mth.lerp(pt, entity.wadeAnimO, entity.wadeAnim), sweep, entity.sweepsLeft(), ageInTicks,
                        entity.snatch().pose());
            }
            // the snout crest: taller on a male, a low ridge on a female, a bump on a hatchling
            float size = entity.isBaby() ? 0.35F : entity.crestScale();
            this.crestBone.xScale = 1.0F;
            this.crestBone.yScale = size;
            this.crestBone.zScale = entity.isBaby() ? 0.7F : 0.85F + 0.15F * size;
        }
    }

    public ZhenyuanopterusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(ZhenyuanopterusModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Zhenyuanopterus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.15F : entity.isFlying() ? 0.7F : 0.5F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Zhenyuanopterus entity) {
        return Zhenyuanopterus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Zhenyuanopterus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Zhenyuanopterus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Zhenyuanopterus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Zhenyuanopterus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Zhenyuanopterus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Zhenyuanopterus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
