package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ParasaurolophusModel;
import com.prehistoricreborn.entity.Parasaurolophus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Parasaurolophus: its own model on the shared hadrosaur rig (the duck bill, the long tube crest; on four legs to graze,
 * on two to run and call), the hide in one of four colour schemes (a calf wears its parent's), and a faint eye-shine.
 */
public class ParasaurolophusRenderer extends MobRenderer<Parasaurolophus, ParasaurolophusModel<Parasaurolophus>> {
    private static final float SHADOW = 1.4F;

    public ParasaurolophusRenderer(EntityRendererProvider.Context context) {
        super(context, new ParasaurolophusModel<>(context.bakeLayer(ParasaurolophusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Parasaurolophus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Parasaurolophus entity) {
        return Parasaurolophus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Parasaurolophus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Parasaurolophus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Parasaurolophus, ParasaurolophusModel<Parasaurolophus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Parasaurolophus, ParasaurolophusModel<Parasaurolophus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Parasaurolophus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Parasaurolophus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
