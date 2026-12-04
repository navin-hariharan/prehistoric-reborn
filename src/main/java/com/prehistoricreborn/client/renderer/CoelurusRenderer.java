package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.CoelurusModel;
import com.prehistoricreborn.client.model.CoelurusPoser;
import com.prehistoricreborn.entity.Coelurus;
import com.prehistoricreborn.entity.IndominusState;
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
 * Coelurus: its own model on the shared rig (the long, low head, the long slender neck, the long legs with their very
 * long metatarsus, the long arms and hooked fingers, the very long thin tail) with CoelurusPoser on top (the sprint,
 * the tail swung out as a balancing pole in the zig-zag, the threat); the coat in one of four colour schemes (a
 * hatchling wears its parent's): the scaly Dino Rivals skin without the filament coat, the three natural schemes with
 * it; a faint eye-shine in the dark.
 */
public class CoelurusRenderer extends MobRenderer<Coelurus, CoelurusModel<Coelurus>> {
    private static final float SHADOW = 0.35F;

    public CoelurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(CoelurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Coelurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Coelurus.feathered(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.12F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Coelurus entity) {
        return Coelurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Coelurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Coelurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Coelurus' own layer (CoelurusPoser) on top of the shared animation. */
    static final class Posed extends CoelurusModel<Coelurus> {
        private final CoelurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new CoelurusPoser(this);
        }

        @Override
        public void setupAnim(Coelurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float threat = Math.max(a.stateWeight(IndominusState.THREAT, pt), a.frillFlare.get(pt));
            this.poser.pose(a.run.get(pt), a.turn.get(pt), threat, ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Coelurus, CoelurusModel<Coelurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Coelurus, CoelurusModel<Coelurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Coelurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Coelurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
