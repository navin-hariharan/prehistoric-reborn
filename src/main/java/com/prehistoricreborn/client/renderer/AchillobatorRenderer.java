package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AchillobatorModel;
import com.prehistoricreborn.client.model.AchillobatorPoser;
import com.prehistoricreborn.entity.Achillobator;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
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
 * Achillobator: its own model on the shared rig (the Velociraptor's frame built robust, feathered) with AchillobatorPoser
 * on top (the display: drawn up, the tail fan lifted and swayed); the feather coat always shown (it bristles with its
 * mood and in the display, when the shared arm fan spreads its flight feathers); four colour schemes (a hatchling wears
 * its parent's); a faint eye-shine in the dark.
 */
public class AchillobatorRenderer extends MobRenderer<Achillobator, AchillobatorModel<Achillobator>> {
    private static final float SHADOW = 0.7F;

    public AchillobatorRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AchillobatorModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Achillobator entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.22F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Achillobator entity) {
        return Achillobator.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Achillobator entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Achillobator entity) {
        return 0.0F;
    }

    /** The generated model, plus the Achillobator's own layer (AchillobatorPoser) on top of the shared animation. */
    static final class Posed extends AchillobatorModel<Achillobator> {
        private final AchillobatorPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new AchillobatorPoser(this);
        }

        @Override
        public void setupAnim(Achillobator entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.getTarget() != null || entity.isFighting()) roused = Math.max(roused, 0.6F);
            this.poser.pose(a.frillFlare.get(pt), roused, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Achillobator, AchillobatorModel<Achillobator>> {
        EyeShine(RenderLayerParent<Achillobator, AchillobatorModel<Achillobator>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Achillobator entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Achillobator.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
