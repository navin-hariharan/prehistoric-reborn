package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AnkylodocusModel;
import com.prehistoricreborn.client.model.AnkylodocusPoser;
import com.prehistoricreborn.entity.Ankylodocus;
import com.prehistoricreborn.entity.IndominusRex;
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
 * Ankylodocus: its own model on the shared quadruped rig with the sauropod layer (the neck's reach to the ground and up,
 * the half-rear, the sneeze, the call) - the Diplodocus' frame in an Ankylosaurus' armour (osteoderm half-rings down the
 * neck, plates and spikes over the back and tail, the horned, armoured face, the tail club) - the hide in one of four
 * colour schemes (a calf wears its parent's), a faint eye-shine in the dark, and its own pose laid over the shared
 * animation (AnkylodocusPoser): THE FLAIL - the tail-club swing, left or right, on the server's timeline (the whip wave
 * down the tail, the club arriving last). Its culling box covers the neck and tail (SauropodDinosaur#getBoundingBoxForCulling).
 */
public class AnkylodocusRenderer extends MobRenderer<Ankylodocus, AnkylodocusModel<Ankylodocus>> {
    private static final float SHADOW = 2.8F;

    public AnkylodocusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AnkylodocusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Ankylodocus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.4F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Ankylodocus entity) {
        return Ankylodocus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Ankylodocus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Ankylodocus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Ankylodocus' tail-club swing on top of the shared animation (AnkylodocusPoser). */
    static final class Posed extends AnkylodocusModel<Ankylodocus> {
        private final AnkylodocusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new AnkylodocusPoser(this);
        }

        @Override
        public void setupAnim(Ankylodocus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, life, entity.clubProgress(pt), entity.clubSide());
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Ankylodocus, AnkylodocusModel<Ankylodocus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Ankylodocus, AnkylodocusModel<Ankylodocus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ankylodocus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Ankylodocus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
