package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.CarcharodontosaurusModel;
import com.prehistoricreborn.client.model.CarcharodontosaurusPoser;
import com.prehistoricreborn.entity.Carcharodontosaurus;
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
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Carcharodontosaurus: its own model on the shared rig (the very long, low skull with its rough nasal ridge and big
 * serrated blade teeth, the low row of scutes down its back) with CarcharodontosaurusPoser on top (the killing frenzy);
 * the hide in one of four colour schemes (a hatchling wears its parent's); a faint eye-shine in the dark that BLAZES
 * while it is in its killing frenzy. No camouflage, no feathers.
 */
public class CarcharodontosaurusRenderer extends MobRenderer<Carcharodontosaurus, CarcharodontosaurusModel<Carcharodontosaurus>> {
    private static final float SHADOW = 2.3F;

    public CarcharodontosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(CarcharodontosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Carcharodontosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.75F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Carcharodontosaurus entity) {
        return Carcharodontosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Carcharodontosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Carcharodontosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Carcharodontosaurus' own layer (CarcharodontosaurusPoser) on top of the shared animation. */
    static final class Posed extends CarcharodontosaurusModel<Carcharodontosaurus> {
        private final CarcharodontosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new CarcharodontosaurusPoser(this);
        }

        @Override
        public void setupAnim(Carcharodontosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(entity.frenzyAmount(pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine - drawn a second time over itself while it is in a frenzy, so its eyes blaze. */
    private static final class EyeShine extends RenderLayer<Carcharodontosaurus, CarcharodontosaurusModel<Carcharodontosaurus>> {
        EyeShine(RenderLayerParent<Carcharodontosaurus, CarcharodontosaurusModel<Carcharodontosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Carcharodontosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Carcharodontosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            float f = entity.frenzyAmount(partialTick);
            if (f > 0.05F) {
                int v = Mth.clamp((int) (f * (215.0F + 40.0F * Mth.sin(ageInTicks * 0.5F))), 0, 255);
                this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        FastColor.ARGB32.color(255, v, v / 3, v / 4));
            }
            this.getParentModel().setGlowPass(false);
        }
    }
}
