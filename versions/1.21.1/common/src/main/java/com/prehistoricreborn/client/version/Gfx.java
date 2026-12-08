//#if MC >= 12106
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import net.minecraft.client.gui.Font;
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.resources.ResourceLocation;
//$$ import net.minecraft.world.item.ItemStack;
//$$
//$$ /**
//$$  * Minecraft 1.21.6 rewrote GUI drawing (a 2D pose, blits with a pipeline and colour, no blend state, tooltips set for the
//$$  * next frame) and 26.1 renamed GuiGraphics' methods (GuiGraphicsExtractor: text, item...). The mod's screens keep their
//$$  * 1.21.1 calls; renames.json sends them here (g.blit(...) -> Gfx.blit(g, ...), g.pose().pushPose() -> Gfx.pushPose(g)...).
//$$  */
//$$ public final class Gfx {
//$$     /** The colour 1.21.1's GuiGraphics#setColor set for the next blits (ARGB). */
//$$     private static int color = -1;
//$$
//$$     private Gfx() {}
//$$
//$$     public static void setColor(GuiGraphics g, float r, float gr, float b, float a) {
//$$         color = (int) (a * 255.0F + 0.5F) << 24 | (int) (r * 255.0F + 0.5F) << 16 | (int) (gr * 255.0F + 0.5F) << 8 | (int) (b * 255.0F + 0.5F);
//$$     }
//$$
//$$     public static void pushPose(GuiGraphics g) {
//$$         g.pose().pushMatrix();
//$$     }
//$$
//$$     public static void popPose(GuiGraphics g) {
//$$         g.pose().popMatrix();
//$$     }
//$$
//$$     /** (The depth is gone: GUI elements stack in the order they are drawn.) */
//$$     public static void translate(GuiGraphics g, double x, double y, double z) {
//$$         g.pose().translate((float) x, (float) y);
//$$     }
//$$
//$$     public static void scale(GuiGraphics g, float x, float y, float z) {
//$$         g.pose().scale(x, y);
//$$     }
//$$
//$$     /** The GUI pose's translation (x, y). */
//$$     public static float originX(GuiGraphics g) {
//$$         return g.pose().m20();
//$$     }
//$$
//$$     public static float originY(GuiGraphics g) {
//$$         return g.pose().m21();
//$$     }
//$$
//$$     /** blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight): a region drawn scaled. */
//$$     public static void blit(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, float u, float v, int uw, int vh, int tw, int th) {
//$$         g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, uw, vh, tw, th, color);
//$$     }
//$$
//$$     /** blit(texture, x, y, u, v, width, height, textureWidth, textureHeight). */
//$$     public static void blit(GuiGraphics g, ResourceLocation tex, int x, int y, float u, float v, int w, int h, int tw, int th) {
//$$         g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, tw, th, color);
//$$     }
//$$
//$$     /** blit(texture, x, y, u, v, width, height) on a 256 x 256 texture. */
//$$     public static void blit(GuiGraphics g, ResourceLocation tex, int x, int y, int u, int v, int w, int h) {
//$$         g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, 256, 256, color);
//$$     }
//$$
//$$     public static void fill(GuiGraphics g, int x0, int y0, int x1, int y1, int argb) {
//$$         g.fill(x0, y0, x1, y1, argb);
//$$     }
//$$
//$$     /** Text (1.21.6+ needs an alpha in the colour: an RGB colour is drawn opaque). */
//$$     public static void drawString(GuiGraphics g, Font font, String s, int x, int y, int color, boolean shadow) {
//#if MC >= 260100
//$$         g.text(font, s, x, y, opaque(color), shadow);
//#else
//$$         g.drawString(font, s, x, y, opaque(color), shadow);
//#endif
//$$     }
//$$
//$$     public static void drawString(GuiGraphics g, Font font, Component s, int x, int y, int color, boolean shadow) {
//#if MC >= 260100
//$$         g.text(font, s, x, y, opaque(color), shadow);
//#else
//$$         g.drawString(font, s, x, y, opaque(color), shadow);
//#endif
//$$     }
//$$
//$$     public static void drawString(GuiGraphics g, Font font, net.minecraft.util.FormattedCharSequence s, int x, int y, int color, boolean shadow) {
//#if MC >= 260100
//$$         g.text(font, s, x, y, opaque(color), shadow);
//#else
//$$         g.drawString(font, s, x, y, opaque(color), shadow);
//#endif
//$$     }
//$$
//$$     private static int opaque(int color) {
//$$         return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
//$$     }
//$$
//$$     public static void renderItem(GuiGraphics g, ItemStack stack, int x, int y) {
//#if MC >= 260100
//$$         g.item(stack, x, y);
//#else
//$$         g.renderItem(stack, x, y);
//#endif
//$$     }
//$$
//$$     public static void renderTooltip(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
//$$         g.setTooltipForNextFrame(font, stack, x, y);
//$$     }
//$$
//$$     public static void renderTooltip(GuiGraphics g, Font font, Component text, int x, int y) {
//$$         g.setTooltipForNextFrame(font, text, x, y);
//$$     }
//$$
//$$     public static void renderComponentTooltip(GuiGraphics g, Font font, java.util.List<Component> lines, int x, int y) {
//$$         g.setComponentTooltipForNextFrame(font, lines, x, y);
//$$     }
//$$ }
//#endif
