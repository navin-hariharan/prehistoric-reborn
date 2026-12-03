package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.MicroceratusModel;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import com.prehistoricreborn.entity.Microceratus;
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
 * Microceratus: its own model on the shared biped rig (beak, cheek bosses, little frill), the hide in one of four colour
 * schemes (a hatchling wears its parent's), a faint eye-shine in the dark, and whatever it carries (berries, a mushroom
 * or a flower it foraged for its owner) held in its beak.
 */
public class MicroceratusRenderer extends MobRenderer<Microceratus, MicroceratusModel<Microceratus>> {
    private static final float SHADOW = 0.15F;

    public MicroceratusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MicroceratusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInJaws(this, context.getItemRenderer()));
    }

    @Override
    public void render(Microceratus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.06F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Microceratus entity) {
        return Microceratus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Microceratus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Microceratus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Microceratus, MicroceratusModel<Microceratus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Microceratus, MicroceratusModel<Microceratus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Microceratus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Microceratus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it carries, gripped in the tip of its jaws (follows the posed head). */
    private static final class HeldInJaws extends RenderLayer<Microceratus, MicroceratusModel<Microceratus>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInJaws(RenderLayerParent<Microceratus, MicroceratusModel<Microceratus>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Microceratus entity, float limbSwing,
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
            poseStack.translate(0.0F, 2.5F / 16.0F, -24.0F / 16.0F);   // in the tip of the beak
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.22F / Math.max(0.02F, entity.modelScale());     // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }

    /** The generated model, plus the feeding layer on top (BipedFeedPoser: the mouth on the plant it is eating, at any height). */
    static final class Posed extends MicroceratusModel<Microceratus> {
        private final BipedFeedPoser feeding;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.MICROCERATUS, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Microceratus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.feeding.pose(entity, entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
        }
    }
}
