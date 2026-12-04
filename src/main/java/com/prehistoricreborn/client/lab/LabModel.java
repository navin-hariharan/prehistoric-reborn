package com.prehistoricreborn.client.lab;

import java.util.ArrayList;
import java.util.List;

/**
 * A lab machine model: a tree of parts holding boxes, and the motions that move them - the data that
 * tools/lab_art/lab_redesign/export.py writes into {@link LabMachineModels} from the machines' cube DSL. Plain Java (no
 * Minecraft classes): {@link LabMachineRenderer} draws it, the anim harness tests it.
 *
 * <p>Parts work like Minecraft's ModelPart (position in pixels, then the rotation in Minecraft's order z, y, x, then
 * xScale / yScale / zScale), only with y up and the machine's front towards -z. Boxes keep the DSL's own box-UV:
 * each face shows the face-sized corner of its slot in the atlas (a 0.6 px wide box shows 0.6 of a texel), exactly as
 * the package's renderer samples it - which Minecraft's own cubes cannot do for fractional sizes.
 *
 * <p>A motion is a curve of the loop phase p (0..1, one loop = {@link LabMachineModels#LOOP} seconds of work) on one
 * channel of one part: ROT (radians added to a rotation), MOV (pixels added to the position), SCL (a factor on the
 * scale) or VIS (shown or hidden). {@link #pose} plays them; w (0..1) is how far the machine is up to speed: turning
 * parts keep their angle (the clock itself slows down) and come to rest square-on, every other motion fades with w
 * into the model's rest pose, and the parts that only flash or fly (bubbles, sparks, ticker lights) hide when idle.
 *
 * <p>Besides its geometry a model says where the machine's slots show their real items ({@link #items}: an anchor on
 * a part, the item's size and pose, the slots it shows), where its live status display is ({@link #screens}) and
 * which parts only show while a slot holds something ({@link #showIf}).
 */
public final class LabModel {
    /** Box passes: drawn solid, see-through (liquids, amber) or as glass (last); GLOW: part of the box glows. */
    public static final int SOLID = 0, TRANSLUCENT = 1, GLASS = 2, GLOW = 4;
    /** Motion channels. */
    public static final int ROT = 0, MOV = 1, SCL = 2, VIS = 3;
    /** Motion curves (see {@link #curve}). */
    public static final int SPIN = 0, SINE = 1, PULSE = 2, SWEEP = 3, SAW = 4, WINDOW = 5, CONST = 6;
    private static final double TAU = Math.PI * 2.0;

    public final String name;
    public final int parts;
    public final int[] parent;
    public final String[] partName;
    public final int[][] children;
    /** The boxes of each part. */
    public final int[][] partBoxes;
    /** Each box's pass (SOLID / TRANSLUCENT / GLASS, + GLOW). */
    public final int[] boxPass;
    /** Per box, 6 faces x 4 corners (counter-clockwise seen from outside) x (x, y, z in px, u, v in 0..1). */
    public final float[] vertices;
    /** Per box, 6 faces x (nx, ny, nz). */
    public final float[] normals;
    /** Per box: its corners' extent (x0, y0, z0, x1, y1, z1, in px, in its part's space). */
    public final float[] bounds;
    private final float[] base;
    /** The current pose of each part: x, y, z, xRot, yRot, zRot, xScale, yScale, zScale. */
    public final float[] pose;
    /** Whether each part (and so its children) shows in the current pose. */
    public final boolean[] visible;
    private final int[] animPart, animKind, animAxis, animCurve;
    private final double[] animParam;
    /** Item poses: standing up (facing the front), lying flat on its back, a block item standing on the point. */
    public static final int ITEM_UP = 0, ITEM_FLAT = 1, ITEM_BLOCK = 2;
    /** The item anchors: their part, name, pose and slots (the first that holds something shows). */
    public final int[] itemPart, itemPose;
    public final String[] itemName;
    public final int[][] itemSlots;
    /** Per anchor: x, y, z (px, part space), yRot, tilt (x), roll (z) in radians, the sprite size and the block size (px). */
    public final float[] itemData;
    /** The status screens: their part, lanes and (x0, y0, z, w, h): the lower-left corner seen from the front (px, part
     * space; the screen runs towards -x from x0 and up from y0 on the face at z, facing -z). */
    public final int[] screenPart, screenLanes;
    public final float[] screenData;
    /** Per part: the slot that must hold something for the part to show, or -1. */
    public final int[] showIf;

    private LabModel(Builder b) {
        this.name = b.name;
        this.parts = b.parent.size();
        this.parent = toInts(b.parent);
        this.partName = b.names.toArray(new String[0]);
        this.base = toFloats(b.base);
        this.pose = new float[this.parts * 9];
        this.visible = new boolean[this.parts];
        List<List<Integer>> kids = new ArrayList<>(), boxes = new ArrayList<>();
        for (int i = 0; i < this.parts; i++) {
            kids.add(new ArrayList<>());
            boxes.add(new ArrayList<>());
        }
        for (int i = 1; i < this.parts; i++) kids.get(this.parent[i]).add(i);
        int n = b.boxPart.size();
        for (int i = 0; i < n; i++) boxes.get(b.boxPart.get(i)).add(i);
        this.children = new int[this.parts][];
        this.partBoxes = new int[this.parts][];
        for (int i = 0; i < this.parts; i++) {
            this.children[i] = kids.get(i).stream().mapToInt(Integer::intValue).toArray();
            this.partBoxes[i] = boxes.get(i).stream().mapToInt(Integer::intValue).toArray();
        }
        this.boxPass = toInts(b.boxPass);
        this.vertices = new float[n * 120];
        this.normals = new float[n * 18];
        this.bounds = new float[n * 6];
        for (int i = 0; i < n; i++) this.faces(i, b.box.get(i), b.texWidth, b.texHeight);
        int m = b.animPart.size();
        this.animPart = toInts(b.animPart);
        this.animKind = toInts(b.animKind);
        this.animAxis = toInts(b.animAxis);
        this.animCurve = toInts(b.animCurve);
        this.animParam = new double[m * 5];
        for (int i = 0; i < m * 5; i++) this.animParam[i] = b.animParam.get(i);
        this.itemPart = toInts(b.itemPart);
        this.itemPose = toInts(b.itemPose);
        this.itemName = b.itemName.toArray(new String[0]);
        this.itemSlots = b.itemSlots.toArray(new int[0][]);
        this.itemData = toFloats(b.itemData);
        this.screenPart = toInts(b.screenPart);
        this.screenLanes = toInts(b.screenLanes);
        this.screenData = toFloats(b.screenData);
        this.showIf = new int[this.parts];
        java.util.Arrays.fill(this.showIf, -1);
        for (int i = 0; i < b.showIfPart.size(); i++) this.showIf[b.showIfPart.get(i)] = b.showIfSlot.get(i);
        this.pose(0.0, 0.0F);
    }

    /**
     * The box's six faces with the DSL's box-UV (paint.build_atlas / render.sample): the slot of a box is laid out
     * from its whole-pixel size (west, north, east, south in a row under up and down), each face showing its real
     * (possibly fractional) size from the slot's corner.
     */
    private void faces(int i, float[] b, int tw, int th) {
        float x0 = b[0], y0 = b[1], z0 = b[2], dx = b[3], dy = b[4], dz = b[5];
        float x1 = x0 + dx, y1 = y0 + dy, z1 = z0 + dz;
        int ix = (int) Math.ceil(dx - 1.0E-6), iz = (int) Math.ceil(dz - 1.0E-6);
        float u0 = b[6], v0 = b[7];
        System.arraycopy(new float[]{x0, y0, z0, x1, y1, z1}, 0, this.bounds, i * 6, 6);
        // per face: the corners TL, BL, BR, TR as seen from outside, the texture slot's corner, its size, the normal
        float[][] corners = {
                {x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1},       // west:  right = +z
                {x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0},       // north: right = -x
                {x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0},       // east:  right = -z
                {x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1},       // south: right = +x
                {x1, y1, z1, x1, y1, z0, x0, y1, z0, x0, y1, z1},       // up:    right = -x, down the texture = -z
                {x1, y0, z0, x1, y0, z1, x0, y0, z1, x0, y0, z0}};      // down:  right = -x, down the texture = +z
        float[][] slot = {
                {u0, v0 + iz, dz, dy}, {u0 + iz, v0 + iz, dx, dy}, {u0 + iz + ix, v0 + iz, dz, dy},
                {u0 + iz + ix + iz, v0 + iz, dx, dy}, {u0 + iz, v0, dx, dz}, {u0 + iz + ix, v0, dx, dz}};
        float[][] normal = {{-1, 0, 0}, {0, 0, -1}, {1, 0, 0}, {0, 0, 1}, {0, 1, 0}, {0, -1, 0}};
        float[] us = {0, 0, 1, 1}, vs = {0, 1, 1, 0};
        for (int f = 0; f < 6; f++) {
            for (int c = 0; c < 4; c++) {
                int o = i * 120 + f * 20 + c * 5;
                this.vertices[o] = corners[f][c * 3];
                this.vertices[o + 1] = corners[f][c * 3 + 1];
                this.vertices[o + 2] = corners[f][c * 3 + 2];
                this.vertices[o + 3] = (slot[f][0] + us[c] * slot[f][2]) / tw;
                this.vertices[o + 4] = (slot[f][1] + vs[c] * slot[f][3]) / th;
            }
            System.arraycopy(normal[f], 0, this.normals, i * 18 + f * 3, 3);
        }
    }

    /** Whether a part shows in the current pose: it and every part it hangs from. */
    public boolean shown(int part) {
        for (int p = part; p >= 0; p = this.parent[p]) if (!this.visible[p]) return false;
        return true;
    }

    /** The parts from the root down to this one (the order their transforms apply in). */
    public int[] chain(int part) {
        int n = 0;
        for (int p = part; p >= 0; p = this.parent[p]) n++;
        int[] out = new int[n];
        for (int p = part; p >= 0; p = this.parent[p]) out[--n] = p;
        return out;
    }

    /** The index of the first part with this name, or -1. */
    public int find(String part) {
        for (int i = 0; i < this.parts; i++) if (this.partName[i].equals(part)) return i;
        return -1;
    }

    // ------------------------------------------------------------------------------------------------ motion

    /** Poses the model at loop phase {@code phase} (0..1) with the machine {@code w} (0..1) up to speed. */
    public void pose(double phase, float w) {
        for (int i = 0; i < this.parts; i++) {
            System.arraycopy(this.base, i * 6, this.pose, i * 9, 6);
            this.pose[i * 9 + 6] = this.pose[i * 9 + 7] = this.pose[i * 9 + 8] = 1.0F;
            this.visible[i] = true;
        }
        for (int a = 0; a < this.animPart.length; a++) {
            int c = this.animCurve[a];
            double v = curve(c, this.animParam, a * 5, phase);
            int o = this.animPart[a] * 9 + this.animAxis[a];
            switch (this.animKind[a]) {
                case ROT -> this.pose[o + 3] += c == SPIN ? settle((float) v, w) : (float) (v * w);
                case MOV -> this.pose[o] += (float) (v * w);
                case SCL -> this.pose[o + 6] *= (float) (1.0 + (v - 1.0) * w);
                default -> {
                    if (v < 0.5 || w < 0.5F) this.visible[this.animPart[a]] = false;
                }
            }
        }
    }

    private static double frac(double x) {
        return x - Math.floor(x);
    }

    private static double smooth(double x) {
        return x * x * (3.0 - 2.0 * x);
    }

    /**
     * The value of a motion curve at loop phase p, with its parameters at P[o..o+4] (the DSL's Part.spin / wave /
     * pulse / sweep / blink and its custom curves):
     * <ul>
     *   <li>SPIN (revs, phase): TAU (revs p + phase);</li>
     *   <li>SINE (offset, amp, cycles, phase): offset + amp sin(TAU (cycles p + phase));</li>
     *   <li>PULSE (amp, start, end, cycles, hold): in [start, end] of each cycle eases 0 -> amp, holds, eases back;</li>
     *   <li>SWEEP (amp, start, end, cycles): eases 0 -> amp over [start, end], holds, snaps back at the cycle's end;</li>
     *   <li>SAW (amp, cycles, phase): amp frac(cycles p + phase);</li>
     *   <li>WINDOW (cycles, phase, lo, hi, strict): 1 while frac(cycles p + phase) is in [lo, hi] (wrapping if lo &gt; hi;
     *       the open interval if strict is 1), else 0;</li>
     *   <li>CONST (value).</li>
     * </ul>
     */
    public static double curve(int type, double[] P, int o, double p) {
        switch (type) {
            case SPIN:
                return TAU * (P[o] * p + P[o + 1]);
            case SINE:
                return P[o] + P[o + 1] * Math.sin(TAU * (P[o + 2] * p + P[o + 3]));
            case PULSE: {
                double a = P[o], s = P[o + 1], e = P[o + 2], h = P[o + 4];
                double q = frac(p * P[o + 3]);
                if (q <= s || q >= e) return 0.0;
                double u = (q - s) / (e - s), up = (1.0 - h) / 2.0;
                double x = u < up ? u / up : u < up + h ? 1.0 : (1.0 - u) / up;
                return a * smooth(x);
            }
            case SWEEP: {
                double a = P[o], s = P[o + 1], e = P[o + 2];
                double q = frac(p * P[o + 3]);
                if (q <= s) return 0.0;
                if (q >= e) return a;
                return a * smooth((q - s) / (e - s));
            }
            case SAW:
                return P[o] * frac(P[o + 1] * p + P[o + 2]);
            case WINDOW: {
                double q = frac(P[o] * p + P[o + 1]), lo = P[o + 2], hi = P[o + 3];
                boolean in = P[o + 4] > 0.5 ? (lo <= hi ? q > lo && q < hi : q > lo || q < hi)
                        : (lo <= hi ? q >= lo && q <= hi : q >= lo || q <= hi);
                return in ? 1.0 : 0.0;
            }
            default:
                return P[o];
        }
    }

    /** Turning parts come to rest square-on: as the machine winds down the angle is drawn to the nearest quarter turn. */
    static float settle(float v, float w) {
        if (w >= 1.0F) return v;
        double q = Math.PI / 2.0;
        double n = Math.floor(v / q);
        double f = v / q - n;
        if (f <= 0.0 || f >= 1.0) return v;
        double k = 1.0 + 16.0 * (1.0 - Math.max(0.0F, w));
        double a = Math.pow(f, k), b = Math.pow(1.0 - f, k);
        return (float) ((n + a / (a + b)) * q);
    }

    /**
     * Each part's transform in the current pose, as Minecraft's PoseStack builds it (translate, rotate z y x, scale):
     * 12 numbers per part (the 3 x 3 matrix row by row, then the translation), in pixels. For tests and tools; the
     * renderer uses the PoseStack itself.
     */
    public double[] world() {
        double[] out = new double[this.parts * 12];
        for (int i = 0; i < this.parts; i++) {
            double[] m = new double[12];
            if (this.parent[i] < 0) m[0] = m[4] = m[8] = 1.0;
            else System.arraycopy(out, this.parent[i] * 12, m, 0, 12);
            int o = i * 9;
            double x = this.pose[o], y = this.pose[o + 1], z = this.pose[o + 2];
            // t += M (x, y, z)
            double tx = m[9] + m[0] * x + m[1] * y + m[2] * z;
            double ty = m[10] + m[3] * x + m[4] * y + m[5] * z;
            double tz = m[11] + m[6] * x + m[7] * y + m[8] * z;
            double cx = Math.cos(this.pose[o + 3]), sx = Math.sin(this.pose[o + 3]);
            double cy = Math.cos(this.pose[o + 4]), sy = Math.sin(this.pose[o + 4]);
            double cz = Math.cos(this.pose[o + 5]), sz = Math.sin(this.pose[o + 5]);
            // R = Rz Ry Rx
            double[] r = {
                    cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx,
                    sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx,
                    -sy, cy * sx, cy * cx};
            double[] s = {this.pose[o + 6], this.pose[o + 7], this.pose[o + 8]};
            double[] res = new double[12];
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < 3; col++) {
                    double v = 0.0;
                    for (int k = 0; k < 3; k++) v += m[row * 3 + k] * r[k * 3 + col];
                    res[row * 3 + col] = v * s[col];
                }
            res[9] = tx;
            res[10] = ty;
            res[11] = tz;
            System.arraycopy(res, 0, out, i * 12, 12);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ building

    private static int[] toInts(List<Integer> l) {
        return l.stream().mapToInt(Integer::intValue).toArray();
    }

    private static float[] toFloats(List<Float> l) {
        float[] a = new float[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    /** Collects a model's parts, boxes and motions (LabMachineModels calls it). */
    public static final class Builder {
        final String name;
        final int texWidth, texHeight;
        final List<Integer> parent = new ArrayList<>(), boxPart = new ArrayList<>(), boxPass = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        final List<Float> base = new ArrayList<>();
        final List<float[]> box = new ArrayList<>();
        final List<Integer> animPart = new ArrayList<>(), animKind = new ArrayList<>(), animAxis = new ArrayList<>(), animCurve = new ArrayList<>();
        final List<Double> animParam = new ArrayList<>();
        final List<Integer> itemPart = new ArrayList<>(), itemPose = new ArrayList<>(), screenPart = new ArrayList<>(), screenLanes = new ArrayList<>();
        final List<String> itemName = new ArrayList<>();
        final List<int[]> itemSlots = new ArrayList<>();
        final List<Float> itemData = new ArrayList<>(), screenData = new ArrayList<>();
        final List<Integer> showIfPart = new ArrayList<>(), showIfSlot = new ArrayList<>();

        public Builder(String name, int texWidth, int texHeight) {
            this.name = name;
            this.texWidth = texWidth;
            this.texHeight = texHeight;
        }

        /** A part (its index is the order of the calls; the first is the root, parent -1). */
        public void part(int parent, String name, float x, float y, float z, float xRot, float yRot, float zRot) {
            this.parent.add(parent);
            this.names.add(name);
            for (float v : new float[]{x, y, z, xRot, yRot, zRot}) this.base.add(v);
        }

        /** A box of a part: its low corner, its size, its slot in the texture and its pass. */
        public void box(int part, float x, float y, float z, float w, float h, float d, int u, int v, int pass) {
            this.boxPart.add(part);
            this.boxPass.add(pass);
            this.box.add(new float[]{x, y, z, w, h, d, u, v});
        }

        /** A motion of a part: channel, axis (0 x, 1 y, 2 z), curve and its parameters. */
        public void anim(int part, int kind, int axis, int curve, double a, double b, double c, double d, double e) {
            this.animPart.add(part);
            this.animKind.add(kind);
            this.animAxis.add(axis);
            this.animCurve.add(curve);
            for (double v : new double[]{a, b, c, d, e}) this.animParam.add(v);
        }

        /** Where a slot's real item shows (see {@link LabModel#itemData}); the first of the slots that holds something. */
        public void item(int part, String name, float x, float y, float z, float yRot, float tilt, float roll, float size, float blockSize,
                         int pose, int... slots) {
            this.itemPart.add(part);
            this.itemName.add(name);
            this.itemPose.add(pose);
            this.itemSlots.add(slots);
            for (float v : new float[]{x, y, z, yRot, tilt, roll, size, blockSize}) this.itemData.add(v);
        }

        /** A live status display on a part (see {@link LabModel#screenData}). */
        public void screen(int part, float x0, float y0, float z, float w, float h, int lanes) {
            this.screenPart.add(part);
            this.screenLanes.add(lanes);
            for (float v : new float[]{x0, y0, z, w, h}) this.screenData.add(v);
        }

        /** The part only shows while the slot holds something. */
        public void showIf(int part, int slot) {
            this.showIfPart.add(part);
            this.showIfSlot.add(slot);
        }

        public LabModel build() {
            return new LabModel(this);
        }
    }
}
