package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PachyrhinosaurusModel;
import com.prehistoricreborn.entity.Pachyrhinosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Pachyrhinosaurus: its own model on the shared quadruped rig (the Styracosaurus' frame: the beak, the great flat boss over
 * the nose and the pads over the eyes, the frill with its two big curved spikes and the midline "unicorn" spike, flared in
 * its display), the hide in one of five colour schemes (a calf wears its parent's), and a faint eye-shine in the dark.
 */
public class PachyrhinosaurusRenderer extends MobRenderer<Pachyrhinosaurus, PachyrhinosaurusModel<Pachyrhinosaurus>> {
    private static final float SHADOW = 1.3F;

    public PachyrhinosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new PachyrhinosaurusModel<>(context.bakeLayer(PachyrhinosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Pachyrhinosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Pachyrhinosaurus entity) {
        return Pachyrhinosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Pachyrhinosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Pachyrhinosaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Pachyrhinosaurus, PachyrhinosaurusModel<Pachyrhinosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Pachyrhinosaurus, PachyrhinosaurusModel<Pachyrhinosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pachyrhinosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Pachyrhinosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
