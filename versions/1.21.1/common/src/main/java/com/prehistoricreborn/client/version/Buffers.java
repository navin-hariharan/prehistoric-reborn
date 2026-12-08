//#if MC >= 12109
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//$$ import com.mojang.blaze3d.vertex.VertexConsumer;
//$$ import net.minecraft.client.renderer.RenderType;
//$$ import net.minecraft.client.renderer.SubmitNodeCollector;
//$$
//$$ /**
//$$  * Minecraft 1.21.9+: the mod's layers keep drawing as in 1.21.1 - getBuffer(renderType), then vertices (a model's
//$$  * renderToBuffer / draw) - while vanilla only takes submissions that are drawn later in the frame. Each buffer records
//$$  * the vertices it gets (already transformed by the pose stack, as ModelPart writes them) and is submitted as custom
//$$  * geometry that replays them when the frame is drawn.
//$$  */
//$$ public final class Buffers {
//$$     private static final PoseStack IDENTITY = new PoseStack();
//$$     private final SubmitNodeCollector collector;
//$$
//$$     public Buffers(SubmitNodeCollector collector) {
//$$         this.collector = collector;
//$$     }
//$$
//$$     /** What the layer may submit directly (items, ...). */
//$$     public SubmitNodeCollector collector() {
//$$         return this.collector;
//$$     }
//$$
//$$     public VertexConsumer getBuffer(RenderType type) {
//$$         Recorder recorder = new Recorder();
//$$         this.collector.submitCustomGeometry(IDENTITY, type, recorder);
//$$         return recorder;
//$$     }
//$$
//$$     /** Records vertices (position, colour, texture, overlay, light, normal) and writes them again when drawn. */
//$$     private static final class Recorder implements VertexConsumer, SubmitNodeCollector.CustomGeometryRenderer {
//$$         private static final int F = 8;     // x y z u v nx ny nz
//$$         private static final int I = 3;     // colour overlay light
//$$         private float[] f = new float[F * 64];
//$$         private int[] i = new int[I * 64];
//$$         private int n = -1;
//$$
//$$         private void next() {
//$$             this.n++;
//$$             if ((this.n + 1) * F > this.f.length) {
//$$                 this.f = java.util.Arrays.copyOf(this.f, this.f.length * 2);
//$$                 this.i = java.util.Arrays.copyOf(this.i, this.i.length * 2);
//$$             }
//$$             this.i[this.n * I] = -1;
//$$         }
//$$
//$$         @Override
//$$         public void render(PoseStack.Pose pose, VertexConsumer out) {
//$$             for (int k = 0; k <= this.n; k++) {
//$$                 int a = k * F;
//$$                 int b = k * I;
//$$                 out.addVertex(this.f[a], this.f[a + 1], this.f[a + 2], this.i[b], this.f[a + 3], this.f[a + 4], this.i[b + 1],
//$$                         this.i[b + 2], this.f[a + 5], this.f[a + 6], this.f[a + 7]);
//$$             }
//$$         }
//$$
//$$         @Override
//$$         public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
//$$             this.next();
//$$             int a = this.n * F;
//$$             int b = this.n * I;
//$$             this.f[a] = x;
//$$             this.f[a + 1] = y;
//$$             this.f[a + 2] = z;
//$$             this.f[a + 3] = u;
//$$             this.f[a + 4] = v;
//$$             this.f[a + 5] = nx;
//$$             this.f[a + 6] = ny;
//$$             this.f[a + 7] = nz;
//$$             this.i[b] = color;
//$$             this.i[b + 1] = overlay;
//$$             this.i[b + 2] = light;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer addVertex(float x, float y, float z) {
//$$             this.next();
//$$             int a = this.n * F;
//$$             this.f[a] = x;
//$$             this.f[a + 1] = y;
//$$             this.f[a + 2] = z;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setColor(int r, int g, int b, int alpha) {
//$$             return this.setColor((alpha & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF);
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setColor(int argb) {
//$$             this.i[this.n * I] = argb;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setUv(float u, float v) {
//$$             this.f[this.n * F + 3] = u;
//$$             this.f[this.n * F + 4] = v;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setUv1(int u, int v) {
//$$             this.i[this.n * I + 1] = u & 0xFFFF | (v & 0xFFFF) << 16;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setUv2(int u, int v) {
//$$             this.i[this.n * I + 2] = u & 0xFFFF | (v & 0xFFFF) << 16;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setUv3(float u, float v) {
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setNormal(float x, float y, float z) {
//$$             int a = this.n * F;
//$$             this.f[a + 5] = x;
//$$             this.f[a + 6] = y;
//$$             this.f[a + 7] = z;
//$$             return this;
//$$         }
//$$
//$$         @Override
//$$         public VertexConsumer setLineWidth(float width) {
//$$             return this;
//$$         }
//$$     }
//$$ }
//#endif
