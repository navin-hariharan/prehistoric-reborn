package harness;

import com.prehistoricreborn.entity.mount.SeatDrop;
import net.minecraft.client.model.geom.ModelPart;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * For a ground mount's harness (Elasmotherium, Paraceratherium): where the saddle's seat is while it is RIDDEN. In game
 * the rider sits at the profile's seat height (WalkMountProfile.Seat) sunk by the species' SeatDrop at its speed (the
 * gait carries the body lower), eased as the entity eases it - so the drawn seat must stay under them: in every
 * "ridden" phase (walk, gallop / trot, the charge, the strikes) the seat may be at most MAX_OFF blocks above or below
 * where the rider is put. Prints the seat's height in each ridden phase (the numbers SeatDrop's tables come from).
 * Positions are model space (y down, 1/16 block) x the animal's model scale.
 */
final class RideCheck {
    /** Most the seat may be off from where the rider is put, in blocks. */
    static final float MAX_OFF = 0.15F;

    private final float scale;
    private final float[][] drops;
    private float drop;
    private int dropTick = Integer.MIN_VALUE;
    private float worstOff;
    private String worstOffWhere = "";
    private final Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();
    private float restUp = Float.NaN;
    private float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
    private String loWhere = "", hiWhere = "";
    private int samples;
    private final Map<String, float[]> byPhase = new java.util.LinkedHashMap<>();     // min, max, sum, n

    RideCheck(float scale, float[][] drops) {
        this.scale = scale;
        this.drops = drops;
    }

    void link(ModelPart p) {
        for (ModelPart c : p.children.values()) {
            this.parent.put(c, p);
            this.link(c);
        }
    }

    /** The seat's height above the feet (blocks), for this frame. */
    float seatUp(ModelPart saddle, float[] seat) {
        double[][] m = QuadHarness.identity();
        java.util.List<ModelPart> chain = new java.util.ArrayList<>();
        for (ModelPart p = saddle; p != null; p = this.parent.get(p)) chain.add(0, p);
        for (ModelPart p : chain) {
            m = QuadHarness.mul(m, QuadHarness.translate(p.x, p.y, p.z));
            m = QuadHarness.mul(m, QuadHarness.rotZ(p.zRot));
            m = QuadHarness.mul(m, QuadHarness.rotY(p.yRot));
            m = QuadHarness.mul(m, QuadHarness.rotX(p.xRot));
            m = QuadHarness.mul(m, QuadHarness.scale(p.xScale, p.yScale, p.zScale));
        }
        double y = m[1][0] * seat[0] + m[1][1] * seat[1] + m[1][2] * seat[2] + m[1][3];
        return (float) ((24.0 - y) / 16.0 * this.scale);
    }

    void sample(ModelPart saddle, float[] seat, String phase) {
        if (!this.parent.containsKey(saddle)) return;                 // (a model the slip test made: not linked)
        float up = this.seatUp(saddle, seat);
        if (Float.isNaN(this.restUp) && phase.equals("idle")) this.restUp = up;
        int tick = QuadHarness.rex.tickCount;
        if (tick != this.dropTick) {                                   // (eased once a tick, as the entity does)
            this.dropTick = tick;
            this.drop = phase.startsWith("ridden") ? SeatDrop.ease(this.drop, this.drops, Math.abs(QuadHarness.speed)) : 0.0F;
        }
        if (phase.startsWith("rear_ridden") || phase.startsWith("kick_ridden")) {          // (the strikes: shown, not checked)
            float[] ph = this.byPhase.computeIfAbsent(phase, k -> new float[] {Float.MAX_VALUE, -Float.MAX_VALUE, 0, 0});
            ph[0] = Math.min(ph[0], up); ph[1] = Math.max(ph[1], up); ph[2] += up; ph[3]++;
        }
        if (!phase.startsWith("ridden")) return;
        this.samples++;
        float off = Math.abs(up - (this.restUp - this.drop));
        if (off > this.worstOff) { this.worstOff = off; this.worstOffWhere = phase; }
        float[] ph = this.byPhase.computeIfAbsent(phase, k -> new float[] {Float.MAX_VALUE, -Float.MAX_VALUE, 0, 0});
        ph[0] = Math.min(ph[0], up); ph[1] = Math.max(ph[1], up); ph[2] += up; ph[3]++;
        if (up < this.lo) { this.lo = up; this.loWhere = phase; }
        if (up > this.hi) { this.hi = up; this.hiWhere = phase; }
    }

    boolean report(String who) {
        System.out.printf("ridden: seat %.2f blocks up at rest; %.2f (%s) .. %.2f (%s) over %d ridden frames; the rider (sunk by"
                + " SeatDrop) is at most %.2f blocks off the seat (%s)%n", this.restUp, this.lo, this.loWhere, this.hi, this.hiWhere,
                this.samples, this.worstOff, this.worstOffWhere);
        this.byPhase.forEach((k, v) -> System.out.printf("  %-24s seat %.2f .. %.2f (mean %.2f)%n", k, v[0], v[1], v[2] / v[3]));
        if (this.samples == 0 || !(this.worstOff <= MAX_OFF)) {
            System.out.println(who + " RIDDEN: the seat moves too far under its rider");
            return false;
        }
        System.out.println(who + " RIDDEN OK - the seat stays under its rider");
        return true;
    }
}
