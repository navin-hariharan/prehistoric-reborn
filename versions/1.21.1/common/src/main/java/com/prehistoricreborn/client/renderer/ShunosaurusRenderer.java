package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ShunosaurusModel;
import com.prehistoricreborn.client.model.ShunosaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import com.prehistoricreborn.entity.Shunosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Shunosaurus: its own model on the shared quadruped rig with the sauropod layer (the neck carried up at ~30 degrees,
 * the small, low head, the compact body, the tail ending in the spiked bony club; rearing up for the stomp, the call),
 * plus the CLUB SWING on top (Posed: {@link ShunosaurusPoser} - cocked to the far side, whipped across, the club
 * arriving last). The hide in one of four colour schemes (a calf wears its parent's), and a faint eye-shine in the dark.
 * Its culling box covers the neck and tail (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class ShunosaurusRenderer extends MobRenderer<Shunosaurus, ShunosaurusModel<Shunosaurus>> {
    private static final float SHADOW = 1.7F;

    public ShunosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ShunosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Shunosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Shunosaurus entity) {
        return Shunosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Shunosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Shunosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the club swing (ShunosaurusPoser) on top of the shared animation. */
    static final class Posed extends ShunosaurusModel<Shunosaurus> {
        private final ShunosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new ShunosaurusPoser(this);
        }

        @Override
        public void setupAnim(Shunosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float t = a.action(IndominusAction.TAIL_WHIP, pt);
            if (t >= 0.0F) this.poser.pose(t, a.actionSide(IndominusAction.TAIL_WHIP), 1.0F);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Shunosaurus, ShunosaurusModel<Shunosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Shunosaurus, ShunosaurusModel<Shunosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Shunosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Shunosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
