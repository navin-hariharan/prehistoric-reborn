package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PyroraptorModel;
import com.prehistoricreborn.client.model.PyroraptorPoser;
import com.prehistoricreborn.entity.Pyroraptor;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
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
 * Pyroraptor: its own model on the shared rig (the Velociraptor's frame, feathered all over) with PyroraptorPoser
 * on top (the display: drawn up, the tail fan lifted and swayed); the feather coat always shown (it bristles with its
 * mood and in the display, when the shared arm fan spreads its flight feathers); five colour schemes (a hatchling wears
 * its parent's); a faint eye-shine in the dark.
 */
public class PyroraptorRenderer extends MobRenderer<Pyroraptor, PyroraptorModel<Pyroraptor>> {
    private static final float SHADOW = 0.6F;

    public PyroraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(PyroraptorModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Pyroraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.22F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Pyroraptor entity) {
        return Pyroraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Pyroraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Pyroraptor entity) {
        return 0.0F;
    }

    /** The generated model, plus the Pyroraptor's own layer (PyroraptorPoser) on top of the shared animation. */
    static final class Posed extends PyroraptorModel<Pyroraptor> {
        private final PyroraptorPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new PyroraptorPoser(this);
        }

        @Override
        public void setupAnim(Pyroraptor entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.isAggressive()) roused = Math.max(roused, 0.6F);
            this.poser.pose(a.frillFlare.get(pt), roused, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Pyroraptor, PyroraptorModel<Pyroraptor>> {
        EyeShine(RenderLayerParent<Pyroraptor, PyroraptorModel<Pyroraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pyroraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Pyroraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
