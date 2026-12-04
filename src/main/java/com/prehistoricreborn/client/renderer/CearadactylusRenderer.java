package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.CearadactylusModel;
import com.prehistoricreborn.client.model.CearadactylusPoser;
import com.prehistoricreborn.entity.Cearadactylus;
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
 * Cearadactylus: its own model on the Pteranodon's pterosaur rig (the long jaws with the rosette of interlocking fangs at
 * the tip, the membrane wings it walks about on), one of four colour schemes (a hatchling wears its parent's) and a faint
 * eye-shine in the dark. Its own poses on top (CearadactylusPoser): the skim and the snap, the snatch in its jaws.
 */
public class CearadactylusRenderer extends MobRenderer<Cearadactylus, CearadactylusRenderer.Model> {

    /** The generated model, plus the Cearadactylus's own touches on top: the snatch (CearadactylusPoser). */
    public static final class Model extends CearadactylusModel<Cearadactylus> {
        private final CearadactylusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new CearadactylusPoser(this);
        }

        @Override
        public void setupAnim(Cearadactylus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, entity.snatch().pose(), ageInTicks, entity.skimAmount(pt), entity.snapAmount(pt));
            }
        }
    }

    public CearadactylusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(CearadactylusModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Cearadactylus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.15F : entity.isFlying() ? 0.9F : 0.5F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Cearadactylus entity) {
        return Cearadactylus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Cearadactylus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Cearadactylus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark (big eyes). */
    private static final class EyeShine extends RenderLayer<Cearadactylus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Cearadactylus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Cearadactylus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Cearadactylus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
