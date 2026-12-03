package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PteranodonModel;
import com.prehistoricreborn.client.model.PteranodonPoser;
import com.prehistoricreborn.entity.Pteranodon;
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
 * Pteranodon: its own model on the shared rig (the long beak, the swept-back crest, the membrane wings it walks on),
 * its own touches on top (PteranodonPoser: the snatch - the dive, the grab, laden flight, the drop, feeding at the
 * kill), one of four colour schemes (a hatchling wears its parent's), the crest by sex (a female's is short and rounded),
 * the saddle when it wears one, and a faint eye-shine in the dark.
 */
public class PteranodonRenderer extends MobRenderer<Pteranodon, PteranodonRenderer.Model> {

    /** The generated model, plus its own touches (PteranodonPoser: the snatch) and what depends on the animal itself: the
     *  crest's size and the saddle. */
    public static final class Model extends PteranodonModel<Pteranodon> {
        private final PteranodonPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new PteranodonPoser(this);
        }

        @Override
        public void setupAnim(Pteranodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, entity.snatch().pose(), ageInTicks);
            }
            this.saddle.visible = entity.isSaddled() && !entity.isBaby();
            // the crest: a long blade on a male, a short rounded one on a female, a bump on a chick
            float length = entity.isBaby() ? 0.3F : entity.crestScale();
            this.crestBone.xScale = 1.0F;
            this.crestBone.yScale = entity.isBaby() ? 0.5F : length < 1.0F ? 0.8F : 1.0F;
            this.crestBone.zScale = length;
        }
    }

    public PteranodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(PteranodonModel.LAYER_LOCATION)), 0.7F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Pteranodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.25F : entity.isFlying() ? 0.9F : 0.7F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Pteranodon entity) {
        return Pteranodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Pteranodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Pteranodon entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Pteranodon, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Pteranodon, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pteranodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Pteranodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
