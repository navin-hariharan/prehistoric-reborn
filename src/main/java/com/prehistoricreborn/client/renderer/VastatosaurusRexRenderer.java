package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.VastatosaurusRexModel;
import com.prehistoricreborn.entity.VastatosaurusRex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Vastatosaurus rex: its own model on the shared rig, the coat of the male, the female or the juvenile (hatchlings wear
 * the juvenile's banded coat), and a faint orange eye-shine. No camouflage, no feathers.
 */
public class VastatosaurusRexRenderer extends MobRenderer<VastatosaurusRex, VastatosaurusRexModel<VastatosaurusRex>> {

    public VastatosaurusRexRenderer(EntityRendererProvider.Context context) {
        super(context, new VastatosaurusRexModel<>(context.bakeLayer(VastatosaurusRexModel.LAYER_LOCATION)), 2.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(VastatosaurusRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.8F : 2.5F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static int coat(VastatosaurusRex entity) {
        return entity.isBaby() ? VastatosaurusRex.JUVENILE : entity.getVariantId();
    }

    @Override
    public ResourceLocation getTextureLocation(VastatosaurusRex entity) {
        return VastatosaurusRex.texture(coat(entity));
    }

    @Override
    protected void scale(VastatosaurusRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute (bigger female, smaller juvenile) is applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(VastatosaurusRex entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<VastatosaurusRex, VastatosaurusRexModel<VastatosaurusRex>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<VastatosaurusRex, VastatosaurusRexModel<VastatosaurusRex>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, VastatosaurusRex entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(VastatosaurusRex.glowTexture(coat(entity))));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
