package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.HerrerasaurusModel;
import com.prehistoricreborn.entity.Herrerasaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Herrerasaurus: its own model on the shared rig (the long, low, hornless skull with the flexible lower jaw, the slim
 * S-neck, the long grasping arms with three hooked claws, the runner's legs and long stiff tail), the hide in one of four
 * colour schemes (a hatchling wears its parent's) and a strong eye-shine in the dark - a night hunter. No camouflage, no feathers.
 */
public class HerrerasaurusRenderer extends MobRenderer<Herrerasaurus, HerrerasaurusModel<Herrerasaurus>> {

    public HerrerasaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new HerrerasaurusModel<>(context.bakeLayer(HerrerasaurusModel.LAYER_LOCATION)), 1.0F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Herrerasaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.4F : 1.0F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Herrerasaurus entity) {
        return Herrerasaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Herrerasaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Herrerasaurus entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Herrerasaurus, HerrerasaurusModel<Herrerasaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Herrerasaurus, HerrerasaurusModel<Herrerasaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Herrerasaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Herrerasaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
