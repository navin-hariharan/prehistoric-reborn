package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ChilesaurusModel;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.ChilesaurusPoser;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import com.prehistoricreborn.entity.Chilesaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Chilesaurus: its own model on the shared rig (the small beaked head with its leaf-shaped teeth, the stout two-fingered
 * arms, the broad four-toed feet) with the feeding layer (BipedFeedPoser) and ChilesaurusPoser (the bluff: reared up,
 * arms spread) on top; one of four colour schemes (a chick wears a parent's) - the filament fuzz only on the Aysen and
 * Ashfall skins; a faint eye-shine in the dark.
 */
public class ChilesaurusRenderer extends MobRenderer<Chilesaurus, ChilesaurusModel<Chilesaurus>> {
    private static final float SHADOW = 0.5F;

    public ChilesaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ChilesaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Chilesaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Chilesaurus.feathered(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Chilesaurus entity) {
        return Chilesaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Chilesaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Chilesaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Chilesaurus, ChilesaurusModel<Chilesaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Chilesaurus, ChilesaurusModel<Chilesaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Chilesaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Chilesaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer (BipedFeedPoser: the mouth on the plant it is eating) and the bluff on top. */
    static final class Posed extends ChilesaurusModel<Chilesaurus> {
        private final BipedFeedPoser feeding;
        private final ChilesaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.CHILESAURUS, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            this.poser = new ChilesaurusPoser(this);
        }

        @Override
        public void setupAnim(Chilesaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.feeding.pose(entity, entity.getAnimState(), pt, ageInTicks, entity.deathTime > 0);
            if (entity.getAnimState() != null) this.poser.pose(entity.getAnimState().frillFlare.get(pt), ageInTicks);
        }
    }
}
