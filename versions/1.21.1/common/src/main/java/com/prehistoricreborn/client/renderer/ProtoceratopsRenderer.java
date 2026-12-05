package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ProtoceratopsModel;
import com.prehistoricreborn.entity.Protoceratops;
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
 * Protoceratops: its own model on the shared quadruped rig at a sheep's size (the hooked parrot beak, the cheek flares,
 * the broad frill pierced by its two openings), the hide in one of four colour schemes (a hatchling wears its parent's),
 * a faint eye-shine in the dark, and its own touches laid over the shared animation (the Posed subclass): a female's
 * frill and nasal bump drawn smaller than a male's, and the beak lock - jaws clamped shut on a raptor, the head
 * wrenching side to side.
 */
public class ProtoceratopsRenderer extends MobRenderer<Protoceratops, ProtoceratopsModel<Protoceratops>> {
    private static final float SHADOW = 0.5F;

    public ProtoceratopsRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ProtoceratopsModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Protoceratops entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.2F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Protoceratops entity) {
        return Protoceratops.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Protoceratops entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Protoceratops entity) {
        return 0.0F;
    }

    /** The generated model, plus the Protoceratops' own touches on top of the shared animation. */
    static final class Posed extends ProtoceratopsModel<Protoceratops> {
        Posed(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Protoceratops entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            // a female's frill and nasal bump are smaller (the sexes differ in the fossils)
            if (entity.isFemale() && !entity.isBaby()) {
                scale(this.shield, 0.8F);
                ModelPart nose = this.head.getChild("hornNose");
                scale(nose, 0.6F);
            }
            if (entity.deathTime > 0) return;
            if (entity.isBeakLocked()) {
                // jaws clamped on the raptor's arm, head down and wrenching side to side
                float t = ageInTicks * 0.9F;
                this.jaw.xRot = 0.05F;
                this.neck1.xRot += 0.12F;
                this.head.xRot += 0.15F;
                this.head.yRot += Mth.sin(t) * 0.22F;
                this.neck1.yRot += Mth.sin(t - 0.6F) * 0.12F;
                this.body.zRot += Mth.sin(t) * 0.03F;
            }
        }

        private static void scale(ModelPart p, float s) {
            p.xScale *= s;
            p.yScale *= s;
            p.zScale *= s;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark (big eyes - it was out at night too). */
    private static final class EyeShine extends RenderLayer<Protoceratops, ProtoceratopsModel<Protoceratops>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Protoceratops, ProtoceratopsModel<Protoceratops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Protoceratops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Protoceratops.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
