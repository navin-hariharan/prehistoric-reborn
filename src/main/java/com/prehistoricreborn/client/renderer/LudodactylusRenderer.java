package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.LudodactylusModel;
import com.prehistoricreborn.client.model.LudodactylusPoser;
import com.prehistoricreborn.entity.Ludodactylus;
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
 * Ludodactylus: its own model on the shared pterosaur rig (the toothed snout, the Pteranodon-like crest, the chin keel,
 * the membrane wings it walks on) with its own touches on top (LudodactylusPoser: the crest display, the leaf cough,
 * the snatch), one of four colour schemes (a hatchling wears its parent's), the crest by sex (a female's is small),
 * the leaf in its jaws while it coughs one up, and a faint eye-shine in the dark.
 */
public class LudodactylusRenderer extends MobRenderer<Ludodactylus, LudodactylusRenderer.Model> {

    /** The generated model, plus the poser and what depends on the animal itself: the crest's size and the leaf. */
    public static final class Model extends LudodactylusModel<Ludodactylus> {
        private final LudodactylusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new LudodactylusPoser(this);
        }

        @Override
        public void setupAnim(Ludodactylus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float cough = entity.coughProgress(pt);
            if (a != null) {
                this.poser.pose(a, pt, Mth.lerp(pt, entity.displayAnimO, entity.displayAnim), cough, ageInTicks, entity.snatch().pose());
            }
            // the leaf: in its jaws until the head-shake throws it out
            this.leaf.visible = cough > 0.0F && cough < 0.82F;
            // the crest: a broad blade on a male, a small one on a female, a bump on a hatchling
            float size = entity.isBaby() ? 0.35F : entity.crestScale();
            this.crestBone.xScale = 1.0F;
            this.crestBone.yScale = entity.isBaby() ? 0.5F : 0.6F + 0.4F * size;
            this.crestBone.zScale = size;
            this.chinKeel.yScale = entity.isBaby() ? 0.4F : 0.7F + 0.3F * size;
        }
    }

    public LudodactylusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(LudodactylusModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Ludodactylus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.2F : entity.isFlying() ? 0.6F : 0.45F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Ludodactylus entity) {
        return Ludodactylus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Ludodactylus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Ludodactylus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Ludodactylus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Ludodactylus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ludodactylus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Ludodactylus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
