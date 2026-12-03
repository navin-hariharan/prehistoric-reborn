package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DreadnoughtusModel;
import com.prehistoricreborn.entity.Dreadnoughtus;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Dreadnoughtus: its own model on the shared quadruped rig with the sauropod layer (the thick neck held out nearly level,
 * the massive body set with osteoderm plates, the deep tail, a short heave of the fore quarters for the stomp, the call),
 * plus its own pose on top: the male's THROAT SAC blown up in display (Posed). The hide in one of four colour schemes (a
 * calf wears its parent's), and a faint eye-shine in the dark. Its culling box covers the neck and tail
 * (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class DreadnoughtusRenderer extends MobRenderer<Dreadnoughtus, DreadnoughtusModel<Dreadnoughtus>> {
    private static final float SHADOW = 3.6F;

    public DreadnoughtusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DreadnoughtusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Dreadnoughtus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.4F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Dreadnoughtus entity) {
        return Dreadnoughtus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Dreadnoughtus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Dreadnoughtus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Dreadnoughtus' own pose on top of the shared animation: the throat-sac display. */
    static final class Posed extends DreadnoughtusModel<Dreadnoughtus> {
        Posed(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Dreadnoughtus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.throatSac.xScale = 1.0F;
            this.throatSac.yScale = 1.0F;
            this.throatSac.zScale = 1.0F;
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float p = entity.sacProgress(pt);
            if (p < 0.0F) return;
            // swells over the first fifth, held (pulsing with each boom), let go over the last quarter
            float e = p < 0.2F ? p / 0.2F : p > 0.75F ? (1.0F - p) / 0.25F : 1.0F;
            e = e * e * (3.0F - 2.0F * e);
            float pulse = 1.0F + 0.08F * Mth.sin(ageInTicks * 0.9F) * e;
            this.throatSac.xScale = (1.0F + 0.7F * e) * pulse;
            this.throatSac.yScale = (1.0F + 1.4F * e) * pulse;
            this.throatSac.zScale = (1.0F + 0.9F * e) * pulse;
            this.throatSac.y += 1.2F * e;
            // the neck lifted and drawn back a little, the head tipped up, the jaw parted with each boom
            this.neck1.xRot -= 0.12F * e;
            this.neck2.xRot -= 0.06F * e;
            this.head.xRot -= 0.18F * e;
            this.jaw.xRot += (0.06F + 0.06F * Math.max(0.0F, Mth.sin(ageInTicks * 0.45F))) * e;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Dreadnoughtus, DreadnoughtusModel<Dreadnoughtus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Dreadnoughtus, DreadnoughtusModel<Dreadnoughtus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Dreadnoughtus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Dreadnoughtus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
