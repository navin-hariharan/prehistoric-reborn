package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.LystrosaurusModel;
import com.prehistoricreborn.client.model.LystrosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Lystrosaurus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Lystrosaurus: its own model on the shared quadruped rig, laid out on the Dimetrodon's sprawling synapsid frame made
 * stocky (the down-turned beak, the tusks, the barrel body, the stubby tail), with LystrosaurusPoser on top (the sprawl,
 * the waddle, lying flat, sunk in its den, digging, the tusk gape, being groomed); the wrinkled hide in one of five colour
 * schemes (a hatchling wears its parent's), a faint eye-shine in the dark, and what it dug up held in its beak.
 */
public class LystrosaurusRenderer extends MobRenderer<Lystrosaurus, LystrosaurusModel<Lystrosaurus>> {
    private static final float SHADOW = 0.4F;

    public LystrosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(LystrosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInBeak(this, context.getItemRenderer()));
    }

    @Override
    public void render(Lystrosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.15F : entity.isInDen() ? 0.0F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Lystrosaurus entity) {
        return Lystrosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Lystrosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Lystrosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Lystrosaurus' own layer (LystrosaurusPoser) on top of the shared animation. */
    static final class Posed extends LystrosaurusModel<Lystrosaurus> {
        private final LystrosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new LystrosaurusPoser(this);
        }

        @Override
        public void setupAnim(Lystrosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dying = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(a, pt, ageInTicks, dying, Mth.lerp(pt, entity.denAnimO, entity.denAnim),
                    Mth.lerp(pt, entity.digAnimO, entity.digAnim), Mth.lerp(pt, entity.petAnimO, entity.petAnim));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Lystrosaurus, LystrosaurusModel<Lystrosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Lystrosaurus, LystrosaurusModel<Lystrosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Lystrosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Lystrosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it dug up, gripped in its beak (follows the posed head). */
    private static final class HeldInBeak extends RenderLayer<Lystrosaurus, LystrosaurusModel<Lystrosaurus>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "head"};
        private final ItemRenderer itemRenderer;

        HeldInBeak(RenderLayerParent<Lystrosaurus, LystrosaurusModel<Lystrosaurus>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Lystrosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack held = entity.getHeldItem();
            if (held.isEmpty() || entity.isInvisible()) return;
            poseStack.pushPose();
            ModelPart part = this.getParentModel().root();
            part.translateAndRotate(poseStack);
            for (String name : HEAD_CHAIN) {
                if (!part.hasChild(name)) {
                    poseStack.popPose();
                    return;
                }
                part = part.getChild(name);
                part.translateAndRotate(poseStack);
            }
            poseStack.translate(0.0F, 4.9F / 16.0F, -22.4F / 16.0F);   // in the beak (the model is built at 1.4x)
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.35F / Math.max(0.02F, entity.modelScale());    // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
