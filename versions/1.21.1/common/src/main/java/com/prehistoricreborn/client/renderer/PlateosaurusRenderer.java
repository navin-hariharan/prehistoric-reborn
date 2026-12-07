package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.PlateosaurusModel;
import com.prehistoricreborn.client.model.PlateosaurusPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Plateosaurus;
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
 * Plateosaurus: its own model on the shared rig, built on its cousin the Mussaurus' (the long, low head with its rows of
 * leaf-shaped teeth on a long neck, the barrel of a trunk, the big thumb claws, the long, deep tail) with
 * PlateosaurusPoser (the Mussaurus' poses, its own copy) before and after the feeding layer
 * (BipedFeedPoser): the hatchling on all fours - its trunk tipped onto its longer arms, the hands stepping with the
 * opposite feet - rising onto two legs as it grows; rearing up to browse; the rearing display. One of five colour
 * schemes (a chick wears a parent's); a faint eye-shine in the dark. Scaled by its growth (Plateosaurus#modelScale).
 */
public class PlateosaurusRenderer extends MobRenderer<Plateosaurus, PlateosaurusModel<Plateosaurus>> {
    private static final float SHADOW = 1.05F;

    public PlateosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(PlateosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Plateosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = SHADOW * entity.ageSize();
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Plateosaurus entity) {
        return Plateosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Plateosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Plateosaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Plateosaurus, PlateosaurusModel<Plateosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Plateosaurus, PlateosaurusModel<Plateosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Plateosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Plateosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, with PlateosaurusPoser around the feeding layer (as the anim harness applies them). */
    static final class Posed extends PlateosaurusModel<Plateosaurus> {
        private final BipedFeedPoser feeding;
        private final PlateosaurusPoser poser;
        private final float[] plant = new float[3];

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(PlateosaurusPoser.FEED_SPEC, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            this.poser = new PlateosaurusPoser(this);
        }

        @Override
        public void setupAnim(Plateosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            boolean dying = entity.deathTime > 0;
            float quad = entity.quadrupedWeight();
            float display = 0.0F, aim = 0.0F, plantY = 24.0F;
            if (a != null) {
                // lying down (rest, sleep, the nest), swimming or dying: the hands come off the ground
                float down = Math.min(1.0F, Math.max(Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.SLEEP, pt)),
                        Math.max(a.stateWeight(IndominusState.NEST, pt), a.swim.get(pt))));
                quad *= (1.0F - down) * (dying ? Math.max(0.0F, 1.0F - (entity.deathTime + pt) / 10.0F) : 1.0F);
                display = a.frillFlare.get(pt);
                if (entity.feedTarget(pt, this.plant)) {
                    aim = entity.feedAim(pt);
                    plantY = this.plant[1];
                }
            }
            this.poser.pre(quad, display, aim, plantY, ageInTicks);
            this.feeding.pose(entity, a, pt, ageInTicks, dying);
            this.poser.post(quad);
        }
    }
}
