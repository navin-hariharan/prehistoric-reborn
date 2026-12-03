package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.RaphusRexModel;
import com.prehistoricreborn.client.model.RaphusRexPoser;
import com.prehistoricreborn.entity.RaphusRex;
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
 * Raphus rex (the DodoRex): its own model on the shared rig (the T. rex's body with a dodo's head and hooked beak, the
 * feather coat, the stubby wings), in one of four colour schemes (a hatchling wears its parent's), a faint eye-shine in
 * the dark, and its own touches on top of the shared animation (RaphusRexPoser: the strut and head-bob, the feather
 * display, the dust bath, the head-cock).
 */
public class RaphusRexRenderer extends MobRenderer<RaphusRex, RaphusRexRenderer.Posed> {
    private static final float SHADOW = 2.4F;

    public RaphusRexRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(RaphusRexModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(RaphusRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.75F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RaphusRex entity) {
        return RaphusRex.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(RaphusRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();          // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(RaphusRex entity) {
        return 0.0F;
    }

    /** The generated model, plus the Raphus rex's own touches on top (RaphusRexPoser). */
    public static final class Posed extends RaphusRexModel<RaphusRex> {
        private final RaphusRexPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new RaphusRexPoser(this);
        }

        @Override
        public void setupAnim(RaphusRex entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.poser.pose(entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<RaphusRex, Posed> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<RaphusRex, Posed> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, RaphusRex entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(RaphusRex.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
