package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MaiasauraModel;
import com.prehistoricreborn.client.model.MaiasauraPoser;
import com.prehistoricreborn.entity.Maiasaura;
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
 * Maiasaura: its own model on the shared hadrosaur rig (the deep head with its broad bill and the solid brow crest; on
 * four legs to graze, on two to run and to call; up on its hind legs watching over the colony - HadrosaurSentinel) with
 * MaiasauraPoser on top (head down over a nestling, feeding it), the hide in one of four colour schemes (a calf wears
 * its parent's), and a faint eye-shine.
 */
public class MaiasauraRenderer extends MobRenderer<Maiasaura, MaiasauraModel<Maiasaura>> {
    private static final float SHADOW = 1.35F;

    public MaiasauraRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MaiasauraModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Maiasaura entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.45F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Maiasaura entity) {
        return Maiasaura.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Maiasaura entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Maiasaura entity) {
        return 0.0F;
    }

    /** The generated model, plus the Maiasaura's own layer (MaiasauraPoser) on top of the shared animation. */
    static final class Posed extends MaiasauraModel<Maiasaura> {
        private final MaiasauraPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new MaiasauraPoser(this);
        }

        @Override
        public void setupAnim(Maiasaura entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(entity.feedYoung(pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Maiasaura, MaiasauraModel<Maiasaura>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Maiasaura, MaiasauraModel<Maiasaura>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Maiasaura entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Maiasaura.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
