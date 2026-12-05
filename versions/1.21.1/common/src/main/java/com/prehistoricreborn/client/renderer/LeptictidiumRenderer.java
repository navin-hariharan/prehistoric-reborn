package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.LeptictidiumModel;
import com.prehistoricreborn.client.model.LeptictidiumPoser;
import com.prehistoricreborn.entity.Leptictidium;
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
 * Leptictidium: its own model on the shared biped rig (the long, mobile snout, the big ears, the five-fingered hands,
 * the big haunches and long feet, the very long thin tail) with LeptictidiumPoser on top (the hop, on all fours, the
 * alert posture, snuffling, drumming, the twitching snout); the fur in one of four colour schemes (a pup wears its
 * parent's), and a faint eye-shine in the dark.
 */
public class LeptictidiumRenderer extends MobRenderer<Leptictidium, LeptictidiumModel<Leptictidium>> {
    private static final float SHADOW = 0.14F;

    public LeptictidiumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(LeptictidiumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Leptictidium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = entity.isBaby() ? 0.06F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Leptictidium entity) {
        return Leptictidium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Leptictidium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Leptictidium entity) {
        return 0.0F;
    }

    /** The generated model, plus the Leptictidium's own layer (LeptictidiumPoser) on top of the shared animation. */
    static final class Posed extends LeptictidiumModel<Leptictidium> {
        private final LeptictidiumPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new LeptictidiumPoser(this);
        }

        @Override
        public void setupAnim(Leptictidium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.getAnimState() == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(entity.getAnimState(), pt, entity.uprightBlend(pt), entity.snuffleBlend(pt), entity.drumBlend(pt),
                    entity.hopPhase(pt), entity.groundSpeed(pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Leptictidium, LeptictidiumModel<Leptictidium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Leptictidium, LeptictidiumModel<Leptictidium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Leptictidium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Leptictidium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
