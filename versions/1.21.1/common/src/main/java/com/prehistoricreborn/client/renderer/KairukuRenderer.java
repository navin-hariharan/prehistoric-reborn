package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.KairukuDance;
import com.prehistoricreborn.client.model.KairukuModel;
import com.prehistoricreborn.client.model.KairukuPoser;
import com.prehistoricreborn.entity.Kairuku;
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
 * Kairuku: its own model on the shared biped rig (an upright penguin's body on it: the spindle-shaped trunk, the long
 * slender bill, the long flippers, the webbed feet; the plumage painted by build.py kairuku_skin) with KairukuPoser on top
 * (the waddle, flying under water, the porpoising leap, the belly-slide, the bray, preening, the huddle, brooding, the
 * dance to a jukebox), in
 * one of four plumages - the chicks and the fledgling plumage wearing their tufts of down - and a faint eye-shine.
 */
public class KairukuRenderer extends MobRenderer<Kairuku, KairukuModel<Kairuku>> {
    private static final float SHADOW = 0.4F;

    public KairukuRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(KairukuModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Kairuku entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Kairuku.downy(entity.getVariantId(), entity.isBaby()));
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Kairuku entity) {
        return Kairuku.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Kairuku entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model topples forward onto its belly itself. */
    @Override
    protected float getFlipDegrees(Kairuku entity) {
        return 0.0F;
    }

    /** The generated model, plus the Kairuku's own layer (KairukuPoser) on top of the shared animation. */
    static final class Posed extends KairukuModel<Kairuku> {
        private final KairukuPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new KairukuPoser(this);
        }

        @Override
        public void setupAnim(Kairuku entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.getAnimState() == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(entity.getAnimState(), pt, entity.slideBlend(pt), entity.huddleBlend(pt), entity.broodBlend(pt),
                    entity.leapBlend(pt), entity.leapPitch(pt), entity.deadBlend(pt), ageInTicks,
                    entity.danceBlend(pt), KairukuDance.loopPhase(entity.level().getGameTime(), pt));  // (the world's clock: all in step)
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Kairuku, KairukuModel<Kairuku>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Kairuku, KairukuModel<Kairuku>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Kairuku entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Kairuku.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().draw(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
