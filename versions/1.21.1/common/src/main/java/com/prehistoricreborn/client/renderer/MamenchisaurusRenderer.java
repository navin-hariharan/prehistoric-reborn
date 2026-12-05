package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MamenchisaurusModel;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Mamenchisaurus;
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
 * Mamenchisaurus: its own model on the shared quadruped rig with the sauropod layer (the 19-segment neck's reach to the
 * ground and up, rearing, the sneeze, the call), the hide in one of four colour schemes (a calf wears its parent's), a
 * faint eye-shine in the dark, and two animations of its own laid over the shared ones (Posed): the LONG REACH - the
 * neck swings out to the side over the plant it is cropping, shared out along all nineteen segments
 * (Mamenchisaurus#neckYaw) - and the CLUB SWING - the short tail swings round with the weight of the club behind it,
 * the club snapping over at the hit frame. Its culling box covers the neck and tail (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class MamenchisaurusRenderer extends MobRenderer<Mamenchisaurus, MamenchisaurusModel<Mamenchisaurus>> {
    private static final float SHADOW = 2.6F;

    public MamenchisaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MamenchisaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Mamenchisaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.35F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Mamenchisaurus entity) {
        return Mamenchisaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Mamenchisaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Mamenchisaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Mamenchisaurus' long reach and club swing on top of the shared animation. */
    static final class Posed extends MamenchisaurusModel<Mamenchisaurus> {
        private final ModelPart[] neckChain;
        private final ModelPart[] tailChain;

        Posed(ModelPart root) {
            super(root);
            this.neckChain = new ModelPart[]{this.neck1, this.neck2, this.neck3, this.neck4, this.neck5, this.neck6, this.neck7, this.neck8,
                    this.neck9, this.neck10, this.neck11, this.neck12, this.neck13, this.neck14, this.neck15, this.neck16, this.neck17,
                    this.neck18, this.neck19};
            this.tailChain = new ModelPart[]{this.tail1, this.tail2, this.tail3, this.tail4, this.tail5, this.tail6, this.tail7, this.tail8,
                    this.tail9, this.tail10, this.tail11, this.tail12};
        }

        @Override
        public void setupAnim(Mamenchisaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float t = a.action(IndominusAction.TAIL_WHIP, pt);
                if (t >= 0.0F) this.clubSwing(t, a.actionSide(IndominusAction.TAIL_WHIP));
            }
            // (the long reach swing, unless the shared feeding layer is already putting the mouth on the plant)
            float yaw = entity.neckYaw(pt) * (1.0F - entity.feedAim(pt));
            if (Math.abs(yaw) > 0.001F) this.reach(yaw);
            // the long neck never quite keeps still: a slow sway runs along it
            int n = this.neckChain.length;
            for (int i = n / 3; i < n; i++) {
                float u = (float) i / n;
                this.neckChain[i].yRot += Mth.sin(ageInTicks * 0.035F - u * 3.0F) * 0.008F;
            }
        }

        /** The club swing: the tail swings round from its base, the heavy club lagging and then snapping over (~0.46). */
        private void clubSwing(float t, int side) {
            int n = this.tailChain.length;
            for (int i = 0; i < n; i++) {
                float u = (float) i / (n - 1);
                float c = 0.22F + 0.22F * u;
                float out = bell(t, c, 0.16F);
                float back = bell(t, c + 0.14F, 0.14F);
                float amp = 0.05F + 0.12F * u;
                this.tailChain[i].yRot += side * (out - 0.7F * back) * amp;
            }
            this.tailClub.yRot += side * (bell(t, 0.46F, 0.1F) - 0.6F * bell(t, 0.6F, 0.1F)) * 0.45F;
        }

        /** The neck swung out to one side (-1 .. 1), shared out along the chain (more at the base); the head turns back toward the line. */
        private void reach(float yaw) {
            int n = this.neckChain.length;
            float total = 0.0F;
            for (int i = 0; i < n; i++) total += n - i * 0.6F;
            for (int i = 0; i < n; i++) {
                this.neckChain[i].yRot += yaw * 0.6F * (n - i * 0.6F) / total;
            }
            this.head.yRot -= yaw * 0.12F;
            this.body.yRot += yaw * 0.04F;
        }

        private static float bell(float t, float c, float hw) {
            float d = (t - c) / hw;
            if (d <= -1.0F || d >= 1.0F) return 0.0F;
            float k = 1.0F - d * d;
            return k * k;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Mamenchisaurus, MamenchisaurusModel<Mamenchisaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Mamenchisaurus, MamenchisaurusModel<Mamenchisaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Mamenchisaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Mamenchisaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
