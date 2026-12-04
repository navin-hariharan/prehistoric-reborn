package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.VectipeltaModel;
import com.prehistoricreborn.client.model.VectipeltaPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Vectipelta;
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
 * Vectipelta: its own model on the shared quadruped rig (the blade spikes over the shoulders and down the flanks, the
 * sacral shield, the spiked tail without a club), the hide in one of four colour schemes (a calf wears its parent's),
 * a faint eye-shine in the dark, and its own poses laid over the shared animation (VectipeltaPoser): the DEFENSIVE CROUCH
 * (Vectipelta#isCrouched, eased in and out: the belly pressed down on folded legs - the feet stay planted), the FLANK
 * SWING (left or right, on the server's timeline) and FLIPPED (Vectipelta#isFlipped: rolled onto its back about the
 * middle of its body, legs flailing, until it heaves itself upright).
 */
public class VectipeltaRenderer extends MobRenderer<Vectipelta, VectipeltaModel<Vectipelta>> {
    private static final float SHADOW = 0.8F;
    /** Height of the middle of the body above the feet, in model units / 16 (what it rolls over about). */
    private static final float ROLL_PIVOT = 20.0F / 16.0F;

    public VectipeltaRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(VectipeltaModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Vectipelta entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Vectipelta entity) {
        return Vectipelta.textureFor(entity.getVariantId());
    }

    /** The model's scale, and the roll onto its back about the middle of the body. */
    @Override
    protected void scale(Vectipelta entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
        float roll = Mth.lerp(partialTick, entity.flipAnimO, entity.flipAnim);
        if (roll > 0.001F && entity.deathTime <= 0) {
            float e = roll * roll * (3.0F - 2.0F * roll);
            poseStack.translate(0.0F, -ROLL_PIVOT, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F * e));
            poseStack.translate(0.0F, ROLL_PIVOT, 0.0F);
        }
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Vectipelta entity) {
        return 0.0F;
    }

    /** The generated model, plus the Vectipelta's own poses on top of the shared animation (VectipeltaPoser). */
    static final class Posed extends VectipeltaModel<Vectipelta> {
        private final VectipeltaPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new VectipeltaPoser(this);
        }

        @Override
        public void setupAnim(Vectipelta entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            float crouch = Mth.lerp(pt, entity.crouchAnimO, entity.crouchAnim);
            float flip = entity.deathTime > 0 ? 0.0F : Mth.lerp(pt, entity.flipAnimO, entity.flipAnim);
            this.poser.pose(a, pt, ageInTicks, life, crouch, flip, entity.swingProgress(pt), entity.swingSide());
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Vectipelta, VectipeltaModel<Vectipelta>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Vectipelta, VectipeltaModel<Vectipelta>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Vectipelta entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Vectipelta.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
