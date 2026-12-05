package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.SegisaurusModel;
import com.prehistoricreborn.client.model.SegisaurusPoser;
import com.prehistoricreborn.entity.Segisaurus;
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
 * Segisaurus: its own model on the shared rig (the long, low, kinked coelophysoid head, the long neck, the stout body,
 * the long arms and powerful legs) with SegisaurusPoser on top (the sand bath, digging, the gular flutter); the coat in
 * one of four colour schemes (a hatchling wears its parent's): the scaly Game Gear skin without the filament coat, the
 * three natural schemes with it; a faint eye-shine in the dark, and the find it carries to its owner held in its jaws.
 */
public class SegisaurusRenderer extends MobRenderer<Segisaurus, SegisaurusModel<Segisaurus>> {
    private static final float SHADOW = 0.22F;

    public SegisaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(SegisaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInJaws(this, context.getItemRenderer()));
    }

    @Override
    public void render(Segisaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Segisaurus.feathered(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.09F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Segisaurus entity) {
        return Segisaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Segisaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Segisaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Segisaurus' own layer (SegisaurusPoser) on top of the shared animation. */
    static final class Posed extends SegisaurusModel<Segisaurus> {
        private final SegisaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new SegisaurusPoser(this);
        }

        @Override
        public void setupAnim(Segisaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(entity.sandBath(pt), entity.digging(pt), entity.panting(pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Segisaurus, SegisaurusModel<Segisaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Segisaurus, SegisaurusModel<Segisaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Segisaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Segisaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it carries, gripped in the tip of its jaws (follows the posed head). */
    private static final class HeldInJaws extends RenderLayer<Segisaurus, SegisaurusModel<Segisaurus>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInJaws(RenderLayerParent<Segisaurus, SegisaurusModel<Segisaurus>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Segisaurus entity, float limbSwing,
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
            poseStack.translate(0.0F, 2.0F / 16.0F, -17.5F / 16.0F);   // between the jaw tips
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.3F / Math.max(0.02F, entity.modelScale());     // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
