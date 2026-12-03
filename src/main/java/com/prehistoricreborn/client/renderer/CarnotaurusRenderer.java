package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.model.CarnotaurusModel;
import com.prehistoricreborn.entity.Carnotaurus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Carnotaurus: its own model on the shared rig (the bull horns, the rows of feature scales, the tiny arms), the hide in
 * one of four colour schemes (a hatchling wears its parent's), a faint eye-shine in the dark - and the chameleon skin
 * of the novel: the same chromatophore pass as the Indominus (its own camouflage.png on this model's UV layout),
 * tinted live with the colour of its surroundings.
 */
public class CarnotaurusRenderer extends MobRenderer<Carnotaurus, CarnotaurusModel<Carnotaurus>> {
    public static final ResourceLocation CAMO_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/carnotaurus/camouflage.png");
    private static final float SHADOW = 1.4F;

    public CarnotaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new CarnotaurusModel<>(context.bakeLayer(CarnotaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new Chromatophores(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Carnotaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        IndominusAnimState anim = entity.getAnimState();
        float camo = anim == null ? 0.0F : anim.camo.get(partialTick);
        if (camo <= IndominusRexRenderer.CAMO_MIN) camo = 0.0F;
        int tint = camo > 0.0F && anim != null ? anim.camoColor(partialTick) : 0xFFFFFF;
        this.model.setCamouflage(camo, tint);
        this.model.showFeathers(false);
        this.shadowRadius = (entity.isBaby() ? 0.45F : SHADOW) * (1.0F - 0.35F * camo);
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Carnotaurus entity) {
        return Carnotaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Carnotaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Carnotaurus entity) {
        return 0.0F;
    }

    /** The chameleon skin: see IndominusCamoLayer (the same pass, on this model and its own camouflage texture). */
    private static final class Chromatophores extends RenderLayer<Carnotaurus, CarnotaurusModel<Carnotaurus>> {
        Chromatophores(RenderLayerParent<Carnotaurus, CarnotaurusModel<Carnotaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Carnotaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            CarnotaurusModel<Carnotaurus> model = this.getParentModel();
            if (model.camouflageAmount() <= 0.0F || entity.isInvisible()) return;
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            model.setCamoPass(true);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucentCull(CAMO_TEXTURE)), packedLight, overlay, -1);
            model.setCamoPass(false);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Carnotaurus, CarnotaurusModel<Carnotaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Carnotaurus, CarnotaurusModel<Carnotaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Carnotaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || this.getParentModel().camouflageAmount() > 0.6F) return;   // (hidden: no eye-shine either)
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Carnotaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
