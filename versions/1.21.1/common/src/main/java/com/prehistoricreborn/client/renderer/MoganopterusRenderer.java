package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MoganopterusModel;
import com.prehistoricreborn.client.model.MoganopterusPoser;
import com.prehistoricreborn.entity.Moganopterus;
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
 * Moganopterus: its own model on the shared rig (the Pteranodon's pterosaur recipe: the needle head with its comb of
 * teeth, the long low crest, the long neck, the membrane wings it walks on) with its own touches on top
 * (MoganopterusPoser: the head in line with the neck in flight, skim-fishing, the fishing stance, the gape, the snatch),
 * one of four colour schemes (a hatchling wears its parent's), the crest by sex (a female's is a short low ridge), and a
 * faint eye-shine in the dark.
 */
public class MoganopterusRenderer extends MobRenderer<Moganopterus, MoganopterusRenderer.Model> {

    /** The generated model, plus the poser and what depends on the animal itself: the crest's size. */
    public static final class Model extends MoganopterusModel<Moganopterus> {
        private final MoganopterusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new MoganopterusPoser(this);
        }

        @Override
        public void setupAnim(Moganopterus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.saddle.visible = entity.taming().isSaddled() && !entity.isBaby();   // (tamed and saddled: FlierTaming)
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, Mth.lerp(pt, entity.skimAnimO, entity.skimAnim), Mth.lerp(pt, entity.fishAnimO, entity.fishAnim),
                        Mth.lerp(pt, entity.gapeAnimO, entity.gapeAnim), ageInTicks, entity.snatch().pose());
            }
            // the parietal crest: long on a male, a short low ridge on a female, a stub on a hatchling
            float size = entity.isBaby() ? 0.3F : entity.crestScale();
            this.crestBone.xScale = 1.0F;
            this.crestBone.yScale = 0.7F + 0.3F * size;
            this.crestBone.zScale = size;
        }
    }

    public MoganopterusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(MoganopterusModel.LAYER_LOCATION)), 1.0F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Moganopterus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.25F : entity.isFlying() ? 1.2F : 0.8F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Moganopterus entity) {
        return Moganopterus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Moganopterus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Moganopterus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Moganopterus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Moganopterus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Moganopterus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Moganopterus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
