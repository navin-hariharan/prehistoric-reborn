package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.LeaellynasauraModel;
import com.prehistoricreborn.client.model.LeaellynasauraPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Leaellynasaura;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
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
 * Leaellynasaura: its own model on the shared rig (the enormous eyes, the very long tail) with LeaellynasauraPoser on
 * top (the tail wrapped round it at rest, the big eyelids) and the feeding layer (BipedFeedPoser: its beak on the plant);
 * the hide in one of four colour schemes (a hatchling wears its parent's) - the winter coats with their fuzz (the model's
 * "feather" group) - the matriarch drawn a little bigger, and the bright eye-shine of a night-sighted animal (the
 * tapetum: the glow layer).
 */
public class LeaellynasauraRenderer extends MobRenderer<Leaellynasaura, LeaellynasauraModel<Leaellynasaura>> {
    private static final float SHADOW = 0.3F;

    public LeaellynasauraRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(LeaellynasauraModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Leaellynasaura entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Leaellynasaura.coated(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.1F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Leaellynasaura entity) {
        return Leaellynasaura.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Leaellynasaura entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // (the matriarch's extra size is in modelScale; SCALE is applied by LivingEntityRenderer)
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Leaellynasaura entity) {
        return 0.0F;
    }

    /** Emissive layer: the eye-shine (bright: the night eyes). */
    private static final class EyeShine extends RenderLayer<Leaellynasaura, LeaellynasauraModel<Leaellynasaura>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Leaellynasaura, LeaellynasauraModel<Leaellynasaura>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Leaellynasaura entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Leaellynasaura.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer and the Leaellynasaura's own (LeaellynasauraPoser) on top. */
    static final class Posed extends LeaellynasauraModel<Leaellynasaura> {
        private final BipedFeedPoser feeding;
        private final LeaellynasauraPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new LeaellynasauraPoser(this);
            this.feeding = new BipedFeedPoser(LeaellynasauraPoser.FEED, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Leaellynasaura entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.feeding.pose(entity, entity.getAnimState(), pt, ageInTicks, entity.deathTime > 0);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float rest = Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.NEST, pt));
            float life = entity.deathTime > 0 ? 1.0F - Mth.clamp((entity.deathTime + pt) / 20.0F, 0.0F, 1.0F) : 1.0F;
            this.poser.pose(rest, a.stateWeight(IndominusState.SLEEP, pt), life);
        }
    }
}
