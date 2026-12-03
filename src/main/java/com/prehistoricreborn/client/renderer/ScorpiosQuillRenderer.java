package com.prehistoricreborn.client.renderer;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ScorpiosQuill;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** A flying / stuck venom quill (drawn like an arrow: dark shaft, rust-banded barb). */
public class ScorpiosQuillRenderer extends ArrowRenderer<ScorpiosQuill> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/scorpios_quill.png");

    public ScorpiosQuillRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(ScorpiosQuill entity) {
        return TEXTURE;
    }
}
