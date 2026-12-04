package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.HyaenodonModel;
import com.prehistoricreborn.client.model.HyaenodonPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Hyaenodon;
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
 * Hyaenodon: its own model on the shared quadruped rig (the huge long skull with its sagittal crest, the long canines and
 * shearing cheek teeth, the semi-plantigrade paws, the long tail) with its poses laid over the shared animation
 * (HyaenodonPoser: the bone-crushing bite, the lunge, the whoop, the snarl, the mob display, tearing at a carcass, the
 * stalk), one of four coats (a pup wears its parent's) and a faint eye-shine in the dark.
 */
public class HyaenodonRenderer extends MobRenderer<Hyaenodon, HyaenodonModel<Hyaenodon>> {
    private static final float SHADOW = 0.65F;

    public HyaenodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(HyaenodonModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Hyaenodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Hyaenodon entity) {
        return Hyaenodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Hyaenodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Hyaenodon entity) {
        return 0.0F;
    }

    /** The generated model, plus the Hyaenodon's own poses on top of the shared animation. */
    static final class Posed extends HyaenodonModel<Hyaenodon> {
        private final HyaenodonPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new HyaenodonPoser(this);
        }

        @Override
        public void setupAnim(Hyaenodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            IndominusAnimState a = entity.getAnimState();
            if (a != null) this.poser.pose(a, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Hyaenodon, HyaenodonModel<Hyaenodon>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Hyaenodon, HyaenodonModel<Hyaenodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Hyaenodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Hyaenodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
