package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.SuchomimusModel;
import com.prehistoricreborn.entity.Suchomimus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Suchomimus: its own model on the shared rig (the very long crocodile snout with its hooked teeth, the sickle thumb
 * claws, the low ridge along the back), the hide in one of four colour schemes (Chaos Theory, Tenere, Delta, Slate) and
 * a faint eye-shine in the dark. No camouflage, no feathers. A fish it has caught is held in its jaws (the jaw-hold pose).
 */
public class SuchomimusRenderer extends MobRenderer<Suchomimus, SuchomimusModel<Suchomimus>> {

    public SuchomimusRenderer(EntityRendererProvider.Context context) {
        super(context, new SuchomimusModel<>(context.bakeLayer(SuchomimusModel.LAYER_LOCATION)), 1.2F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Suchomimus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.38F : 1.2F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Suchomimus entity) {
        return Suchomimus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Suchomimus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Suchomimus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Suchomimus, SuchomimusModel<Suchomimus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Suchomimus, SuchomimusModel<Suchomimus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Suchomimus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Suchomimus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
