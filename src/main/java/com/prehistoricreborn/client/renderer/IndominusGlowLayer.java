package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.IndominusRexModel;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Emissive layer: glowing red eyes on every variant (+ faint red stripe glow on Raven). */
public class IndominusGlowLayer extends RenderLayer<IndominusRex, IndominusRexModel<IndominusRex>> {
    private static final int FULL_BRIGHT = 15728640;

    public IndominusGlowLayer(RenderLayerParent<IndominusRex, IndominusRexModel<IndominusRex>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, IndominusRex entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(entity.getVariant().getGlowTexture()));
        this.getParentModel().setGlowPass(true);                 // eyes stay a faint glint under camouflage
        this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        this.getParentModel().setGlowPass(false);
    }
}
