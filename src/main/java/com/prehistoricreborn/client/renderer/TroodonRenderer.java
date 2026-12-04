package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TroodonModel;
import com.prehistoricreborn.client.model.TroodonPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Troodon;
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
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Troodon: its own model on the shared rig (the broad braincase, the huge forward-facing eyes, the narrow toothy snout,
 * the long legs with the raised sickle claws, the long folding arms with their wing feathers, the tail fan) with
 * TroodonPoser on top (the folded wings, the sprint, the night stalk, the mantling threat); the coat in one of four
 * colour schemes (a hatchling wears its parent's): the scaly Evolution skin without the feather coat, the three natural
 * schemes with it; and the eye-shine - faint by day, bright in the dark (the tapetum lucidum catching the light).
 */
public class TroodonRenderer extends MobRenderer<Troodon, TroodonModel<Troodon>> {
    private static final float SHADOW = 0.38F;

    public TroodonRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(TroodonModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Troodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Troodon.feathered(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.13F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Troodon entity) {
        return Troodon.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Troodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    @Override
    protected float getFlipDegrees(Troodon entity) {
        return 0.0F;
    }

    /** The generated model, plus the Troodon's own layer (TroodonPoser) on top of the shared animation. */
    static final class Posed extends TroodonModel<Troodon> {
        private final TroodonPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new TroodonPoser(this);
        }

        @Override
        public void setupAnim(Troodon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float threat = Math.max(a.stateWeight(IndominusState.THREAT, pt), a.frillFlare.get(pt));
            this.poser.pose(a.run.get(pt), a.turn.get(pt), threat, a.stalk.get(pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine, from a faint gleam in daylight to a bright glow in the dark. */
    private static final class EyeShine extends RenderLayer<Troodon, TroodonModel<Troodon>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Troodon, TroodonModel<Troodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Troodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            float k = 0.25F + 0.75F * entity.darkness();
            int v = Mth.clamp((int) (k * 255.0F), 0, 255);
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Troodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(255, v, v, v));
            this.getParentModel().setGlowPass(false);
        }
    }
}
