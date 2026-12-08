package com.prehistoricreborn.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.effect.DilophosaurusVenomEffect;
import com.prehistoricreborn.registry.ModEffects;
//#if MC >= 12100
import net.minecraft.client.DeltaTracker;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * The Dilophosaurus' venom on your face: while you have the DILOPHOSAURUS_VENOM effect the black venom is drawn
 * splattered over the screen - it lands with a little "splat" (it grows in over a few frames and wobbles), the slimy
 * runs slide slowly down the screen, and it thins out and fades as the effect wears off. Milk washes it off.
 */
public final class DilophosaurusVenomOverlay {
    private static final ResourceLocation SPLAT = tex("venom_splat");
    private static final ResourceLocation DRIPS = tex("venom_drips");
    /** Texture sizes (px). */
    private static final int SPLAT_W = 512, SPLAT_H = 288, DRIPS_W = 512, DRIPS_H = 512;

    private DilophosaurusVenomOverlay() {}

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/" + name + ".png");
    }

    /** The HUD layer's id (each loader adds {@link #render} to the HUD: above the camera overlays where it can). */
    public static final ResourceLocation LAYER_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "dilophosaurus_venom");

    //#if MC >= 12100
    public static void render(GuiGraphics g, DeltaTracker delta) {
        render(g, delta.getGameTimeDeltaPartialTick(false));
    }
    //#endif

    /** The splat, partialTick: the frame's partial tick (game time). */
    public static void render(GuiGraphics g, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || !PrehistoricClientConfig.diloScreenSplat()) return;
        MobEffectInstance venom = player.getEffect(ModEffects.DILOPHOSAURUS_VENOM.delegate());
        if (venom == null) return;
        float pt = partialTick;
        float remaining = Math.max(0.0F, venom.getDuration() - pt);
        float total = DilophosaurusVenomEffect.DURATION;
        float age = Mth.clamp(total - remaining, 0.0F, total);           // ticks since it hit
        int w = g.guiWidth();
        int h = g.guiHeight();
        // it lands: grows in over 3 ticks with a little overshoot, then a slow wobble as it settles
        float land = Mth.clamp(age / 3.0F, 0.0F, 1.0F);
        float grow = land < 1.0F ? 0.6F + 0.5F * land : 1.0F + 0.06F * Mth.sin(age * 0.9F) * Math.max(0.0F, 1.0F - (age - 3.0F) / 20.0F);
        // and wears off: full for most of the time, thinning over the last 3 seconds
        float fade = Mth.clamp(remaining / 60.0F, 0.0F, 1.0F);
        float alpha = Mth.clamp(land * 1.2F, 0.0F, 1.0F) * (0.25F + 0.75F * fade);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        // the runs: slide down the screen, slowing as they go
        float slide = 1.0F - (float) Math.exp(-age / 70.0F);
        int dripH = (int) (h * 1.4F);
        int dy = (int) (-h * 0.25F + slide * h * 0.55F);
        g.setColor(1.0F, 1.0F, 1.0F, alpha * 0.92F);
        g.blit(DRIPS, 0, dy, w, dripH, 0.0F, 0.0F, DRIPS_W, DRIPS_H, DRIPS_W, DRIPS_H);
        // the splat itself, a little off centre (it hit you in the face)
        int sw = (int) (w * 1.05F * grow);
        int sh = (int) (h * 1.05F * grow);
        int sx = (w - sw) / 2 - (int) (w * 0.04F);
        int sy = (h - sh) / 2 - (int) (h * 0.06F) + (int) (slide * h * 0.04F);
        g.setColor(1.0F, 1.0F, 1.0F, alpha);
        g.blit(SPLAT, sx, sy, sw, sh, 0.0F, 0.0F, SPLAT_W, SPLAT_H, SPLAT_W, SPLAT_H);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}
