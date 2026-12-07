package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.UtahraptorModel;
import com.prehistoricreborn.client.model.UtahraptorPoser;
import com.prehistoricreborn.entity.Utahraptor;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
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
 * Utahraptor: its own model on the shared rig (the raptor frame at its largest: the long, deep, convex-snouted skull,
 * the crest of plumes, the giant sickle claws) with UtahraptorPoser on top (the display, and the pin: crouched over its
 * quarry, the arms beating for balance); the feather coat always shown (it bristles with its mood and in the display,
 * when the shared arm fan spreads its flight feathers); five colour schemes (a hatchling wears its parent's); a saddle
 * once one is put on; a faint eye-shine in the dark.
 */
public class UtahraptorRenderer extends MobRenderer<Utahraptor, UtahraptorModel<Utahraptor>> {
    private static final float SHADOW = 0.85F;

    public UtahraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(UtahraptorModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Utahraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.model.saddle.visible = entity.isSaddled() && !entity.isBaby();
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Utahraptor entity) {
        return Utahraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Utahraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Utahraptor entity) {
        return 0.0F;
    }

    /** The generated model, plus the Utahraptor's own layer (UtahraptorPoser) on top of the shared animation. */
    static final class Posed extends UtahraptorModel<Utahraptor> {
        private final UtahraptorPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new UtahraptorPoser(this);
        }

        @Override
        public void setupAnim(Utahraptor entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.isAggressive() || entity.isFighting()) roused = Math.max(roused, 0.6F);
            this.poser.pose(a.frillFlare.get(pt), roused, a.stateWeight(IndominusState.SLEEP, pt), entity.getPinAmount(pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Utahraptor, UtahraptorModel<Utahraptor>> {
        EyeShine(RenderLayerParent<Utahraptor, UtahraptorModel<Utahraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Utahraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Utahraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
