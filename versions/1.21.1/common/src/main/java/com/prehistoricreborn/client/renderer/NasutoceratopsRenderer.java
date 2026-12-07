package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.NasutoceratopsModel;
import com.prehistoricreborn.entity.Nasutoceratops;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Nasutoceratops: its own model on the shared quadruped rig (the Styracosaurus' frame: the big swollen nose, the long brow
 * horns sweeping out and forward like a longhorn steer's, the simple rounded frill that flares in its display), the hide
 * in one of five colour schemes (a calf wears its parent's), and a faint eye-shine in the dark.
 */
public class NasutoceratopsRenderer extends MobRenderer<Nasutoceratops, NasutoceratopsModel<Nasutoceratops>> {
    private static final float SHADOW = 1.0F;

    public NasutoceratopsRenderer(EntityRendererProvider.Context context) {
        super(context, new NasutoceratopsModel<>(context.bakeLayer(NasutoceratopsModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Nasutoceratops entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Nasutoceratops entity) {
        return Nasutoceratops.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Nasutoceratops entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Nasutoceratops entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Nasutoceratops, NasutoceratopsModel<Nasutoceratops>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Nasutoceratops, NasutoceratopsModel<Nasutoceratops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Nasutoceratops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Nasutoceratops.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
