package harness;

import com.prehistoricreborn.client.lab.LabMachineModels;
import com.prehistoricreborn.client.lab.LabModel;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The genetics-lab machine models (client/lab/LabModel + the generated LabMachineModels): every model is played the way
 * LabMachineRenderer plays it - the work clock eased up to speed, run for several loops, then run down - and checked:
 * no NaN anywhere, no box jumps between frames (seen at 240 frames a second), the loop tiles seamlessly at
 * LabMachineModels.LOOP seconds (phase 0 = phase 1), every face is wound counter-clockwise seen from outside and its
 * UVs stay inside the texture; the item anchors, status screens (LabDisplay's layout: every bar and lamp inside the
 * screen, none overlapping) and conditional parts are valid. Then it writes out/lab_poses.txt (every box's and part's
 * transform at 80 phases of the loop, the anchors and screens) for tools/lab_art/lab_redesign/verify.py, which
 * compares them with the DSL, re-runs the moving-part collision test on them and renders them.
 */
public final class LabMachineTest {
    static int failures = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            failures++;
            if (failures < 30) System.out.println("  FAIL " + what);
        }
    }

    /** The 8 corners of every box in world space (px), NaN for hidden boxes. */
    static double[] corners(LabModel m) {
        double[] w = m.world();
        boolean[] shown = new boolean[m.parts];
        for (int i = 0; i < m.parts; i++) shown[i] = m.visible[i] && (m.parent[i] < 0 || shown[m.parent[i]]);
        int nb = m.boxPass.length;
        double[] out = new double[nb * 24];
        for (int i = 0; i < m.parts; i++) {
            for (int b : m.partBoxes[i]) {
                for (int c = 0; c < 8; c++) {
                    double x = m.bounds[b * 6 + ((c & 4) != 0 ? 3 : 0)], y = m.bounds[b * 6 + 1 + ((c & 2) != 0 ? 3 : 0)],
                            z = m.bounds[b * 6 + 2 + ((c & 1) != 0 ? 3 : 0)];
                    for (int k = 0; k < 3; k++) {
                        int o = i * 12;
                        out[b * 24 + c * 3 + k] = shown[i] ? w[o + 9 + k] + w[o + k * 3] * x + w[o + k * 3 + 1] * y + w[o + k * 3 + 2] * z : Double.NaN;
                    }
                }
            }
        }
        return out;
    }

    /** Largest move of a box seen in both frames, in px. */
    static double jump(double[] a, double[] b) {
        double worst = 0.0;
        for (int i = 0; i < a.length; i += 3) {
            if (Double.isNaN(a[i]) || Double.isNaN(b[i])) continue;
            worst = Math.max(worst, Math.sqrt(sq(a[i] - b[i]) + sq(a[i + 1] - b[i + 1]) + sq(a[i + 2] - b[i + 2])));
        }
        return worst;
    }

    static double sq(double x) {
        return x * x;
    }

    static boolean finite(LabModel m) {
        for (float v : m.pose) if (!Float.isFinite(v)) return false;
        for (double v : m.world()) if (!Double.isFinite(v)) return false;
        return true;
    }

    public static void main(String[] args) throws IOException {
        Map<String, Supplier<LabModel>> models = new LinkedHashMap<>();
        models.put("dna_extractor", LabMachineModels::dnaExtractor);
        models.put("dna_sequencer", LabMachineModels::dnaSequencer);
        models.put("dna_combinator", LabMachineModels::dnaCombinator);
        models.put("dna_hybridizer", LabMachineModels::dnaHybridizer);
        models.put("dna_synthesizer", LabMachineModels::dnaSynthesizer);
        models.put("embryonic_machine", LabMachineModels::embryonicMachine);
        models.put("embryo_calcification_machine", LabMachineModels::embryoCalcificationMachine);
        models.put("incubator", LabMachineModels::incubator);
        final float LOOP = LabMachineModels.LOOP;
        final float dt = 1.0F / 240.0F;
        try (PrintWriter dump = new PrintWriter(new FileWriter("out/lab_poses.txt"))) {
            for (Map.Entry<String, Supplier<LabModel>> e : models.entrySet()) {
                LabModel m = e.getValue().get();
                int nb = m.boxPass.length;
                // faces: counter-clockwise from outside, UVs inside the texture
                for (int b = 0; b < nb; b++) {
                    for (int f = 0; f < 6; f++) {
                        int v = b * 120 + f * 20;
                        float[] p = m.vertices;
                        double ax = p[v + 5] - p[v], ay = p[v + 6] - p[v + 1], az = p[v + 7] - p[v + 2];
                        double bx = p[v + 10] - p[v], by = p[v + 11] - p[v + 1], bz = p[v + 12] - p[v + 2];
                        double nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
                        int n = b * 18 + f * 3;
                        check(nx * m.normals[n] + ny * m.normals[n + 1] + nz * m.normals[n + 2] > 0, e.getKey() + " box " + b + " face " + f + " wound clockwise");
                        for (int c = 0; c < 4; c++)
                            check(p[v + c * 5 + 3] >= 0 && p[v + c * 5 + 3] <= 1 && p[v + c * 5 + 4] >= 0 && p[v + c * 5 + 4] <= 1,
                                    e.getKey() + " box " + b + " UV outside the texture");
                    }
                }
                // item anchors, status screens, conditional parts: valid parts, sizes, slots; the display layout fits
                for (int a = 0; a < m.itemPart.length; a++) {
                    check(m.itemPart[a] >= 0 && m.itemPart[a] < m.parts, e.getKey() + " item " + m.itemName[a] + " on no part");
                    check(m.itemData[a * 8 + 6] > 0.5F && m.itemData[a * 8 + 7] > 0.5F, e.getKey() + " item " + m.itemName[a] + " has no size");
                    check(m.itemSlots[a].length > 0, e.getKey() + " item " + m.itemName[a] + " shows no slot");
                    for (int sl : m.itemSlots[a]) check(sl >= 0 && sl < 12, e.getKey() + " item " + m.itemName[a] + " slot " + sl);
                    for (int k = 0; k < 8; k++) check(Float.isFinite(m.itemData[a * 8 + k]), e.getKey() + " item data NaN");
                }
                check(m.screenPart.length >= 1, e.getKey() + " has no status screen");
                for (int sc = 0; sc < m.screenPart.length; sc++) {
                    float w = m.screenData[sc * 5 + 3], h = m.screenData[sc * 5 + 4];
                    int lanes = m.screenLanes[sc];
                    float[][] r = com.prehistoricreborn.client.lab.LabDisplay.layout(w, h, lanes);
                    for (int i = 0; i < r.length; i++) {
                        check(r[i][0] >= 0 && r[i][1] >= 0 && r[i][2] > 0.25F && r[i][3] > 0.25F && r[i][0] + r[i][2] <= w + 1e-4F && r[i][1] + r[i][3] <= h + 1e-4F,
                                e.getKey() + " display element " + i + " outside its " + w + " x " + h + " screen");
                        for (int j = 0; j < i; j++) {
                            boolean overlap = r[i][0] < r[j][0] + r[j][2] && r[j][0] < r[i][0] + r[i][2] && r[i][1] < r[j][1] + r[j][3] && r[j][1] < r[i][1] + r[i][3];
                            check(!overlap, e.getKey() + " display elements " + j + " and " + i + " overlap");
                        }
                    }
                }
                for (int p = 0; p < m.parts; p++) check(m.showIf[p] < 12, e.getKey() + " part " + p + " shows for slot " + m.showIf[p]);
                // the renderer's clock: 2 s idle, start, 3 loops, stop, 5 s run-down
                float time = 0.0F, speed = 0.0F;
                m.pose(0.0, 0.0F);
                double[] last = corners(m);
                double worstJump = 0.0;
                int frames = 0;
                for (int step = 0; step < (int) ((2.0F + 3 * LOOP + 5.0F) / dt); step++) {
                    float t = step * dt;
                    float target = t >= 2.0F && t < 2.0F + 3 * LOOP ? 1.0F : 0.0F;
                    speed += (target - speed) * Math.min(1.0F, dt * 1.5F);
                    time = (time + speed * dt) % LOOP;
                    m.pose(time / LOOP, speed);
                    check(finite(m), e.getKey() + " NaN at t=" + t);
                    double[] now = corners(m);
                    worstJump = Math.max(worstJump, jump(last, now));
                    last = now;
                    frames++;
                }
                check(worstJump < 0.25, e.getKey() + " a box jumps " + worstJump + " px in one frame");
                // the loop tiles: phase 0 and phase 1 (just before the wrap) are the same pose
                m.pose(0.0, 1.0F);
                double[] a = corners(m);
                m.pose(1.0 - 1.0E-9, 1.0F);
                double[] b = corners(m);
                double seam = jump(a, b);
                check(seam < 1.0E-4, e.getKey() + " loop seam " + seam + " px");
                // the full-speed loop at 1/240 s: largest move between frames
                double worstLoop = 0.0;
                m.pose(0.0, 1.0F);
                double[] prev = corners(m);
                for (int k = 1; k <= 1152; k++) {
                    m.pose(k / 1152.0 % 1.0, 1.0F);
                    double[] now = corners(m);
                    worstLoop = Math.max(worstLoop, jump(prev, now));
                    prev = now;
                }
                check(worstLoop < 0.25, e.getKey() + " a box jumps " + worstLoop + " px in the loop");
                System.out.printf("  %-40s %3d parts %4d boxes: %d frames, no NaN; largest move per 1/240 s %.3f px (loop %.3f px), loop seam %.1e px%n",
                        e.getKey(), m.parts, nb, frames, worstJump, worstLoop, seam);
                // the dump: every box's part transform at the 80 GIF frames (w = 1)
                dump.println("model " + e.getKey() + " " + m.parts + " " + nb);
                for (int bx = 0; bx < nb; bx++) {
                    StringBuilder sb = new StringBuilder("box ").append(bx).append(' ').append(m.boxPass[bx]);
                    for (int k = 0; k < 6; k++) sb.append(' ').append(m.bounds[bx * 6 + k]);
                    for (int k = 0; k < 120; k++) sb.append(' ').append(m.vertices[bx * 120 + k]);
                    dump.println(sb);
                }
                for (int ia = 0; ia < m.itemPart.length; ia++) {
                    StringBuilder sb = new StringBuilder("item ").append(m.itemName[ia]).append(' ').append(m.itemPart[ia]).append(' ').append(m.itemPose[ia]);
                    for (int k = 0; k < 8; k++) sb.append(' ').append(m.itemData[ia * 8 + k]);
                    for (int sl : m.itemSlots[ia]) sb.append(' ').append(sl);
                    dump.println(sb);
                }
                for (int sc = 0; sc < m.screenPart.length; sc++) {
                    StringBuilder sb = new StringBuilder("screen ").append(m.screenPart[sc]).append(' ').append(m.screenLanes[sc]);
                    for (int k = 0; k < 5; k++) sb.append(' ').append(m.screenData[sc * 5 + k]);
                    dump.println(sb);
                }
                for (int p = 0; p < m.parts; p++) if (m.showIf[p] >= 0) dump.println("showif " + p + " " + m.showIf[p]);
                int[] boxPartOf = new int[nb];
                for (int i = 0; i < m.parts; i++) for (int bx : m.partBoxes[i]) boxPartOf[bx] = i;
                for (int f = 0; f < 80; f++) {
                    m.pose(f / 80.0, 1.0F);
                    double[] w = m.world();
                    boolean[] shown = new boolean[m.parts];
                    for (int i = 0; i < m.parts; i++) shown[i] = m.visible[i] && (m.parent[i] < 0 || shown[m.parent[i]]);
                    dump.println("frame " + f);
                    for (int bx = 0; bx < nb; bx++) {
                        int pi = boxPartOf[bx];
                        StringBuilder sb = new StringBuilder(shown[pi] ? "1" : "0");
                        for (int k = 0; k < 12; k++) sb.append(' ').append(w[pi * 12 + k]);
                        dump.println(sb);
                    }
                    for (int pi = 0; pi < m.parts; pi++) {
                        StringBuilder sb = new StringBuilder("P ").append(shown[pi] ? "1" : "0");
                        for (int k = 0; k < 12; k++) sb.append(' ').append(w[pi * 12 + k]);
                        dump.println(sb);
                    }
                }
            }
        }
        if (failures > 0) {
            System.out.println("LabMachineTest: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("LabMachineTest: " + models.size() + " models OK (wrote out/lab_poses.txt)");
    }
}
