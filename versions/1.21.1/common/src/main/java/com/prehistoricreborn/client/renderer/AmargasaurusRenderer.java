package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AmargasaurusModel;
import com.prehistoricreborn.client.model.AmargasaurusPoser;
import com.prehistoricreborn.entity.Amargasaurus;
import com.prehistoricreborn.entity.IndominusAction;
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
 * Amargasaurus: its own model on the shared quadruped rig with the sauropod layer (the short neck with its two rows of
 * tall spines, the compact body, the whip tail; the neck's reach, rearing into the tripod, the sneeze, the call), the
 * hide in one of five colour schemes (a calf wears its parent's), a faint eye-shine in the dark, and its own poses on top
 * (Posed: {@link AmargasaurusPoser} - its cousin the Diplodocus' whip and neck sweep, the spines raised and rattled,
 * the spine thrust). Its culling box covers the neck and tail (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class AmargasaurusRenderer extends MobRenderer<Amargasaurus, AmargasaurusModel<Amargasaurus>> {
    private static final float SHADOW = 1.5F;

    public AmargasaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AmargasaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Amargasaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Amargasaurus entity) {
        return Amargasaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Amargasaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Amargasaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Amargasaurus' own poses on top of the shared animation (AmargasaurusPoser). */
    static final class Posed extends AmargasaurusModel<Amargasaurus> {
        private final AmargasaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new AmargasaurusPoser(this);
        }

        @Override
        public void setupAnim(Amargasaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            float whip = -1.0F;
            int side = 1;
            if (a != null) {
                whip = a.action(IndominusAction.TAIL_WHIP, pt);
                side = a.actionSide(IndominusAction.TAIL_WHIP);
            }
            this.poser.pose(whip, side, entity.neckSweep(pt), entity.spineRaise(pt), entity.isRattling(), entity.thrustProgress(pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Amargasaurus, AmargasaurusModel<Amargasaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Amargasaurus, AmargasaurusModel<Amargasaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Amargasaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Amargasaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
