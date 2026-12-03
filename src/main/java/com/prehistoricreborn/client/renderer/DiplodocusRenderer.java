package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DiplodocusModel;
import com.prehistoricreborn.entity.Diplodocus;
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
 * Diplodocus: its own model on the shared quadruped rig with the sauropod layer (the neck's reach to the ground and up,
 * rearing up - here into the tripod, the tail on the ground behind - the sneeze, the call), the hide in one of four
 * colour schemes (a calf wears its parent's), a faint eye-shine in the dark, and two animations of its own laid over the
 * shared ones (Posed): the WHIP CRACK - a wave runs down the 18-segment tail during the tail swing and the thin lash
 * snaps over at the hit frame - and the NECK SWEEP - the level neck swings out across a wide arc while it grazes
 * (Diplodocus#neckSweep). Its culling box covers the neck and tail (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class DiplodocusRenderer extends MobRenderer<Diplodocus, DiplodocusModel<Diplodocus>> {
    private static final float SHADOW = 2.6F;

    public DiplodocusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DiplodocusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Diplodocus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.35F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Diplodocus entity) {
        return Diplodocus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Diplodocus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Diplodocus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Diplodocus' whip crack and neck sweep on top of the shared animation. */
    static final class Posed extends DiplodocusModel<Diplodocus> {
        private final ModelPart[] neckChain;
        private final ModelPart[] tailChain;

        Posed(ModelPart root) {
            super(root);
            this.neckChain = new ModelPart[]{this.neck1, this.neck2, this.neck3, this.neck4, this.neck5, this.neck6, this.neck7, this.neck8, this.neck9};
            this.tailChain = new ModelPart[]{this.tail1, this.tail2, this.tail3, this.tail4, this.tail5, this.tail6, this.tail7, this.tail8, this.tail9,
                    this.tail10, this.tail11, this.tail12, this.tail13, this.tail14, this.tail15, this.tail16, this.tail17, this.tail18};
        }

        @Override
        public void setupAnim(Diplodocus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float t = a.action(IndominusAction.TAIL_WHIP, pt);
                if (t >= 0.0F) this.whip(t, a.actionSide(IndominusAction.TAIL_WHIP));
            }
            float sweep = entity.neckSweep(pt);
            if (Math.abs(sweep) > 0.001F) this.sweep(sweep);
            // the lash never quite keeps still: a slow ripple runs down it
            int n = this.tailChain.length;
            for (int i = n / 2; i < n; i++) {
                float u = (float) i / n;
                this.tailChain[i].yRot += Mth.sin(ageInTicks * 0.09F - u * 6.0F) * 0.035F * u;
            }
        }

        /** The whip: a wave travels from the base of the tail to the tip; the lash snaps over at the hit frame (~0.46). */
        private void whip(float t, int side) {
            int n = this.tailChain.length;
            for (int i = 0; i < n; i++) {
                float u = (float) i / (n - 1);
                float c = 0.2F + 0.28F * u;                          // the wave reaches the tip at the hit frame
                float out = bell(t, c, 0.14F);
                float back = bell(t, c + 0.12F, 0.12F);
                float amp = 0.04F + 0.22F * u * u;
                this.tailChain[i].yRot += side * (out - 0.8F * back) * amp;
                this.tailChain[i].xRot -= out * 0.03F * u;           // a little lift as the wave passes
            }
        }

        /** The neck swung out to one side (sweep -1 .. 1), shared out along the chain; the head turns back toward the line. */
        private void sweep(float sweep) {
            int n = this.neckChain.length;
            for (int i = 0; i < n; i++) {
                float w = (float) (n - i) / (n * (n + 1) / 2.0F);    // more at the base
                this.neckChain[i].yRot += sweep * 0.95F * w;
            }
            this.head.yRot -= sweep * 0.15F;
            this.body.yRot += sweep * 0.05F;
        }

        private static float bell(float t, float c, float hw) {
            float d = (t - c) / hw;
            if (d <= -1.0F || d >= 1.0F) return 0.0F;
            float k = 1.0F - d * d;
            return k * k;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Diplodocus, DiplodocusModel<Diplodocus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Diplodocus, DiplodocusModel<Diplodocus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Diplodocus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Diplodocus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
