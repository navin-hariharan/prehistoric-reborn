package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.DimorphodonModel;
import com.prehistoricreborn.client.model.DimorphodonPoser;
import com.prehistoricreborn.entity.Dimorphodon;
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
 * Dimorphodon: its own model on the Pteranodon's pterosaur rig (the big deep head full of fangs, the membrane wings it
 * scrambles about on, the long vaned tail), one of four colour schemes (a hatchling wears its parent's) and a faint
 * eye-shine in the dark. Clinging to a trunk it takes the shared climbing pose (driven by the climbing flag).
 */
public class DimorphodonRenderer extends MobRenderer<Dimorphodon, DimorphodonRenderer.Model> {

    /** The generated model, plus the Dimorphodon's own touches on top: the snatch (DimorphodonPoser). */
    public static final class Model extends DimorphodonModel<Dimorphodon> {
        private final DimorphodonPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new DimorphodonPoser(this);
        }

        @Override
        public void setupAnim(Dimorphodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, entity.snatch().pose(), ageInTicks);
            }
        }
    }

    public DimorphodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(DimorphodonModel.LAYER_LOCATION)), 0.25F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Dimorphodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.08F : entity.isClinging() ? 0.0F : entity.isFlying() ? 0.35F : 0.25F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Dimorphodon entity) {
        return Dimorphodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Dimorphodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Dimorphodon entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark (a dusk-and-dawn hunter). */
    private static final class EyeShine extends RenderLayer<Dimorphodon, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Dimorphodon, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Dimorphodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Dimorphodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
