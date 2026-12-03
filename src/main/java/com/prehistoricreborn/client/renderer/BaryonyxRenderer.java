package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BaryonyxModel;
import com.prehistoricreborn.entity.Baryonyx;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Baryonyx: its own model on the shared rig (the long crocodile snout, the hooked thumb claws, the armoured back), the
 * hide in one of four colour schemes (Fallen Kingdom, Riverine, Sandbar, Umber) and a faint eye-shine in the dark. No
 * camouflage, no feathers. A fish it has caught is held in its jaws (the model's jaw-hold pose).
 */
public class BaryonyxRenderer extends MobRenderer<Baryonyx, BaryonyxModel<Baryonyx>> {

    public BaryonyxRenderer(EntityRendererProvider.Context context) {
        super(context, new BaryonyxModel<>(context.bakeLayer(BaryonyxModel.LAYER_LOCATION)), 1.1F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Baryonyx entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.35F : 1.1F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Baryonyx entity) {
        return Baryonyx.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Baryonyx entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death (or while it plays dead): the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Baryonyx entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Baryonyx, BaryonyxModel<Baryonyx>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Baryonyx, BaryonyxModel<Baryonyx>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Baryonyx entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Baryonyx.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
