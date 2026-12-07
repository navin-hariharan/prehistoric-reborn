package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AtrociraptorModel;
import com.prehistoricreborn.entity.Atrociraptor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Atrociraptor: its own model on the Velociraptor's rig (the short, deep snout and procumbent teeth, the short quill
 * crest, the sickle claws), one of five colour schemes and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class AtrociraptorRenderer extends MobRenderer<Atrociraptor, AtrociraptorModel<Atrociraptor>> {

    public AtrociraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new AtrociraptorModel<>(context.bakeLayer(AtrociraptorModel.LAYER_LOCATION)), 0.6F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Atrociraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.24F : 0.65F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Atrociraptor entity) {
        return Atrociraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Atrociraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Atrociraptor entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Atrociraptor, AtrociraptorModel<Atrociraptor>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Atrociraptor, AtrociraptorModel<Atrociraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Atrociraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Atrociraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
