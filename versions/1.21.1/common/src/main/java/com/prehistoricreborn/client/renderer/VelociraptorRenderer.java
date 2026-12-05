package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.VelociraptorModel;
import com.prehistoricreborn.entity.Velociraptor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Velociraptor: its own model on the shared rig (the low quill crest and neck ruff, the sickle claws), the banded
 * hide in one of four colour schemes and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class VelociraptorRenderer extends MobRenderer<Velociraptor, VelociraptorModel<Velociraptor>> {

    public VelociraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new VelociraptorModel<>(context.bakeLayer(VelociraptorModel.LAYER_LOCATION)), 0.6F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Velociraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.22F : 0.6F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Velociraptor entity) {
        return Velociraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Velociraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Velociraptor entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Velociraptor, VelociraptorModel<Velociraptor>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Velociraptor, VelociraptorModel<Velociraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Velociraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Velociraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
