package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TarbosaurusModel;
import com.prehistoricreborn.entity.Tarbosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Tarbosaurus: its own model (the T. rex's rig and animation code: the narrow skull, the smallest arms), the coat of its
 * variant - or the spotted juvenile coat while it is a hatchling - the feather coat only on the Gobi coat, and a faint
 * amber eye-shine. No camouflage layer.
 */
public class TarbosaurusRenderer extends MobRenderer<Tarbosaurus, TarbosaurusModel<Tarbosaurus>> {

    public TarbosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new TarbosaurusModel<>(context.bakeLayer(TarbosaurusModel.LAYER_LOCATION)), 2.0F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Tarbosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(entity.hasFeathers());
        this.shadowRadius = entity.isBaby() ? 0.6F : 2.0F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Tarbosaurus entity) {
        return Tarbosaurus.textureFor(entity.getVariantId(), entity.isBaby());
    }

    private static ResourceLocation glowTexture(Tarbosaurus entity) {
        return Tarbosaurus.glowFor(entity.getVariantId(), entity.isBaby());
    }

    @Override
    protected void scale(Tarbosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute (bigger females) is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Tarbosaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint amber eye-shine (it glints in the dark, it doesn't glow like the Indominus). */
    private static final class EyeShine extends RenderLayer<Tarbosaurus, TarbosaurusModel<Tarbosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Tarbosaurus, TarbosaurusModel<Tarbosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Tarbosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(glowTexture(entity)));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
