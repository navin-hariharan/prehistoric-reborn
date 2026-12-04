package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AlvarezsaurusModel;
import com.prehistoricreborn.client.model.AlvarezsaurusPoser;
import com.prehistoricreborn.entity.Alvarezsaurus;
import com.prehistoricreborn.entity.IndominusAction;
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
 * Alvarezsaurus: its own model on the shared rig (the small bird-like head with its long slender snout and big eyes,
 * the long legs, the stubby arms with one great thumb claw, the long tail) with AlvarezsaurusPoser on top (the one-claw
 * dig, the sprint, the cornered threat); the filament coat in one of four colour schemes (a hatchling wears its
 * parent's); a faint eye-shine in the dark (a red one on the Nightjar skin).
 */
public class AlvarezsaurusRenderer extends MobRenderer<Alvarezsaurus, AlvarezsaurusModel<Alvarezsaurus>> {
    private static final float SHADOW = 0.22F;

    public AlvarezsaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AlvarezsaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Alvarezsaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);                  // every scheme is feathered
        this.shadowRadius = entity.isBaby() ? 0.08F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Alvarezsaurus entity) {
        return Alvarezsaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Alvarezsaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Alvarezsaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Alvarezsaurus' own layer (AlvarezsaurusPoser) on top of the shared animation. */
    static final class Posed extends AlvarezsaurusModel<Alvarezsaurus> {
        private final AlvarezsaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new AlvarezsaurusPoser(this);
        }

        @Override
        public void setupAnim(Alvarezsaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float threat = Math.max(a.stateWeight(IndominusState.THREAT, pt), a.frillFlare.get(pt));
            this.poser.pose(a.run.get(pt), threat, a.action(IndominusAction.SCRATCH, pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Alvarezsaurus, AlvarezsaurusModel<Alvarezsaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Alvarezsaurus, AlvarezsaurusModel<Alvarezsaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Alvarezsaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Alvarezsaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
