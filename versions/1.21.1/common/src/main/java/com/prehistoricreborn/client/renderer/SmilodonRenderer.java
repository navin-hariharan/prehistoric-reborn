package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.SmilodonModel;
import com.prehistoricreborn.client.model.SmilodonPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Smilodon;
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
 * Smilodon: its own model on the shared quadruped rig (the sabres and chin flange, the heavy fore limbs, the bobbed
 * tail) with the cat's poses laid over the shared animation (SmilodonPoser: the stalking crouch, the pounce, pinning
 * its prey and the sabre stab, the wide gape, the paw cuff), one of four coats (a cub wears its parent's), a cat's
 * eye-shine in the dark - and a snapped-off sabre on a Half Tooth.
 */
public class SmilodonRenderer extends MobRenderer<Smilodon, SmilodonModel<Smilodon>> {
    private static final float SHADOW = 0.8F;

    public SmilodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(SmilodonModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Smilodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Smilodon entity) {
        return Smilodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Smilodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Smilodon entity) {
        return 0.0F;
    }

    /** The generated model, plus the cat's own poses on top of the shared animation, and the broken sabre. */
    static final class Posed extends SmilodonModel<Smilodon> {
        private final SmilodonPoser poser;
        private final ModelPart sabreR;

        Posed(ModelPart root) {
            super(root);
            this.poser = new SmilodonPoser(this);
            this.sabreR = this.head.getChild("sabreR");
        }

        @Override
        public void setupAnim(Smilodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            IndominusAnimState a = entity.getAnimState();
            if (a != null) this.poser.pose(a, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
            if (entity.isHalfTooth()) this.sabreR.yScale *= 0.35F;          // Half Tooth: a stump where a sabre was
        }
    }

    /** Emissive layer: a cat's eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Smilodon, SmilodonModel<Smilodon>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Smilodon, SmilodonModel<Smilodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Smilodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Smilodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
