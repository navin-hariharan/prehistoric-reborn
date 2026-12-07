package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.HeterodontosaurusModel;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import com.prehistoricreborn.entity.Heterodontosaurus;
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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Heterodontosaurus: its own model on the shared rig (the Heterodontosaurus's frame: the tusked, boxy head, the long arms with
 * big clawed hands, the bristles), the hide in one of four colour schemes (a hatchling wears its parent's) - the bristled
 * skins with their mane of long filaments (the model's feather group), the Scaly one bare - a faint eye-shine in the dark,
 * and an egg or a bug held in its beak. Nothing is drawn while it hides in its burrow (it is invisible then).
 */
public class HeterodontosaurusRenderer extends MobRenderer<Heterodontosaurus, HeterodontosaurusModel<Heterodontosaurus>> {
    private static final float SHADOW = 0.28F;

    public HeterodontosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(HeterodontosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInJaws(this, context.getItemRenderer()));
    }

    @Override
    public void render(Heterodontosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Heterodontosaurus.bristled(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.1F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Heterodontosaurus entity) {
        return Heterodontosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Heterodontosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Heterodontosaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Heterodontosaurus, HeterodontosaurusModel<Heterodontosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Heterodontosaurus, HeterodontosaurusModel<Heterodontosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Heterodontosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Heterodontosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it carries, gripped in the tip of its jaws (follows the posed head). */
    private static final class HeldInJaws extends RenderLayer<Heterodontosaurus, HeterodontosaurusModel<Heterodontosaurus>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInJaws(RenderLayerParent<Heterodontosaurus, HeterodontosaurusModel<Heterodontosaurus>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Heterodontosaurus entity, float limbSwing,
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
            poseStack.translate(0.0F, 0.5F / 16.0F, -13.5F / 16.0F);   // in the beak
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.3F / Math.max(0.02F, entity.modelScale());     // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }

    /** The generated model, plus the feeding layer on top (BipedFeedPoser: the mouth on the plant it is eating, at any height). */
    static final class Posed extends HeterodontosaurusModel<Heterodontosaurus> {
        private final BipedFeedPoser feeding;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.HYPSILOPHODON, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Heterodontosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.feeding.pose(entity, entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
        }
    }
}
