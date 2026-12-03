package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MutadonModel;
import com.prehistoricreborn.client.model.MutadonPoser;
import com.prehistoricreborn.entity.Mutadon;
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
 * Mutadon: its own model on the shared rig (the membrane wings, the spined head), the digital-camo hide, a faint
 * amber eye-shine in the dark. No camouflage.
 */
public class MutadonRenderer extends MobRenderer<Mutadon, MutadonRenderer.Model> {

    /** The generated model, plus the Mutadon's own touches on top: the snatch (MutadonPoser). */
    public static final class Model extends MutadonModel<Mutadon> {
        private final MutadonPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new MutadonPoser(this);
        }

        @Override
        public void setupAnim(Mutadon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, entity.snatch().pose(), ageInTicks);
            }
        }
    }

    public MutadonRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(MutadonModel.LAYER_LOCATION)), 0.8F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Mutadon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.3F : 0.8F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Mutadon entity) {
        return Mutadon.TEXTURE;
    }

    @Override
    protected void scale(Mutadon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Mutadon entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Mutadon, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Mutadon, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Mutadon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Mutadon.GLOW_TEXTURE));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
