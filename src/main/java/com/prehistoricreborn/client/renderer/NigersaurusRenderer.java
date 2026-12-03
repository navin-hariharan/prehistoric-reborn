package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.NigersaurusModel;
import com.prehistoricreborn.entity.Nigersaurus;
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
 * Nigersaurus: its own model on the shared quadruped rig with the sauropod layer (the short neck sloping down to the
 * head carried at the ground, the wide "vacuum-cleaner" muzzle, the call, the snort), the hide in one of four colour
 * schemes (a calf wears its parent's), a faint eye-shine in the dark, and its own animation laid over the shared ones
 * (Posed): the MOWING SWEEP - the neck swings the head from side to side across the ground while it mows
 * (Nigersaurus#mowSweep), the head tilting into each stroke. Its culling box covers the neck and tail.
 */
public class NigersaurusRenderer extends MobRenderer<Nigersaurus, NigersaurusModel<Nigersaurus>> {
    private static final float SHADOW = 1.4F;

    public NigersaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(NigersaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Nigersaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Nigersaurus entity) {
        return Nigersaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Nigersaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Nigersaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Nigersaurus' mowing sweep on top of the shared animation. */
    static final class Posed extends NigersaurusModel<Nigersaurus> {
        private final ModelPart[] neckChain;

        Posed(ModelPart root) {
            super(root);
            this.neckChain = new ModelPart[]{this.neck1, this.neck2, this.neck3, this.neck4, this.neck5, this.neck6, this.neck7};
        }

        @Override
        public void setupAnim(Nigersaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float sweep = entity.mowSweep(pt);
            if (Math.abs(sweep) > 0.001F) this.sweep(sweep);
        }

        /** The head swung out to one side (sweep -1 .. 1), shared out along the neck (more at the base); the muzzle
         *  rolls into the stroke and the jaw works as it crops. */
        private void sweep(float sweep) {
            int n = this.neckChain.length;
            for (int i = 0; i < n; i++) {
                float w = (float) (n - i) / (n * (n + 1) / 2.0F);
                this.neckChain[i].yRot += sweep * 0.62F * w;
            }
            this.head.zRot -= sweep * 0.12F;
            this.jaw.xRot += 0.08F * Math.abs(sweep);
            this.body.yRot += sweep * 0.03F;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Nigersaurus, NigersaurusModel<Nigersaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Nigersaurus, NigersaurusModel<Nigersaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Nigersaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Nigersaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
