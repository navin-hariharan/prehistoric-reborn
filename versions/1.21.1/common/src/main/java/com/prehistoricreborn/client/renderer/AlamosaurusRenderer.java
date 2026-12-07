package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AlamosaurusModel;
import com.prehistoricreborn.client.model.AlamosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Alamosaurus;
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
 * Alamosaurus: its own model on the shared quadruped rig with the sauropod layer (the neck rising from high shoulders,
 * the stocky, deep body on wide-set pillar legs, the double row of osteoderm knobs down the back and the plates on the
 * flanks; a short heave of the fore quarters for the stomp; the herd call), plus its cousin the Patagotitan's
 * infrasound pose on top (Posed: {@link AlamosaurusPoser}). The hide in one of five colour schemes (a calf wears its
 * parent's), and a faint eye-shine in the dark. Its culling box covers the neck and tail
 * (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class AlamosaurusRenderer extends MobRenderer<Alamosaurus, AlamosaurusModel<Alamosaurus>> {
    private static final float SHADOW = 3.7F;

    public AlamosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AlamosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Alamosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.4F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Alamosaurus entity) {
        return Alamosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Alamosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Alamosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Alamosaurus's own pose on top of the shared animation: the infrasound rumble. */
    static final class Posed extends AlamosaurusModel<Alamosaurus> {
        private final AlamosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new AlamosaurusPoser(this);
        }

        @Override
        public void setupAnim(Alamosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(entity.rumbleProgress(pt), ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Alamosaurus, AlamosaurusModel<Alamosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Alamosaurus, AlamosaurusModel<Alamosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Alamosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Alamosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
