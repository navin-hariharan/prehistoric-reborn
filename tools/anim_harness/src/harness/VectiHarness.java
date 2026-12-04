package harness;

import com.prehistoricreborn.client.model.VectipeltaModel;
import com.prehistoricreborn.client.model.VectipeltaPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.VectipeltaSwing;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Vectipelta model (the shared quadruped rig + VectipeltaPoser): every gait, state and action (the spiked tail
 * swipe is the shared TAIL_WHIP), then its own poses - the defensive crouch (and walking crouched), the flank swing to
 * the left and to the right, standing and crouched, lying flipped on its back, a calf - and the four-foot slide test.
 * <p>
 * Through every frame of its own poses it checks that (1) the planted feet stay where the shared animation put them
 * (the poser's leg IK: at most {@link #MAX_PLANT} model units off), (2) nothing but the legs goes into the ground and
 * (3) at the strike of a flank swing the shoulder blades really have swung out toward the side the server strikes
 * (Vectipelta#strikeFlank hits only that side): the spike tips on that side at least {@link #MIN_THROW} units further
 * out than at rest.
 */
public class VectiHarness {
    static final float MAX_PLANT = 0.35F, MIN_THROW = 1.5F;
    /** How far (model units) a part other than the legs may dip below the ground. */
    static final float MAX_SINK = 0.3F;
    // the animal's own state, as Vectipelta syncs it to the renderer
    static float crouch, flip;
    static int swingAge = -1, side = 1;
    static float worstPlant, worstSink = -1000.0F, leastThrow = 1000.0F, lowestBelly = 1000.0F;
    static String worstPlantWhere = "", worstSinkWhere = "", leastThrowWhere = "";
    static int failures;

    /** The generated model with the Vectipelta's poses on top, as VectipeltaRenderer draws it. */
    public static final class Posed extends VectipeltaModel<IndominusRex> {
        final VectipeltaPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new VectipeltaPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            float swing = swingAge < 0 ? -1.0F : Math.min(1.0F, (swingAge + pt) / VectipeltaSwing.DURATION);
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), crouch, flip, swing, side);
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            QuadHarness.speed = 0;
            ease("crouch_down", 1.0F, 30);
            held("crouched", 30, 20);
            belly("crouched");
            QuadHarness.speed = 0.04F; held("crouch_walk", 60, 50); QuadHarness.speed = 0;
            held("crouch_settle", 20, -1);
            swing("swing_crouch_L", 1);
            swing("swing_crouch_R", -1);
            ease("crouch_up", 0.0F, 30);
            swing("swing_L", 1);
            QuadHarness.run("swing_gap", 10, -1);
            swing("swing_R", -1);
            QuadHarness.run("swing_gap2", 10, -1);
            // flipped onto its back and heaving itself over again
            for (int t = 0; t < 30; t++) { flip = Math.min(1.0F, flip + 0.12F); QuadHarness.phase = "flip"; QuadHarness.tick(); }
            QuadHarness.run("flipped", 40, 30);
            for (int t = 0; t < 30; t++) { flip = Math.max(0.0F, flip - 0.06F); QuadHarness.phase = "unflip"; QuadHarness.tick(); }
            flip = 0;
            QuadHarness.run("after_flip", 20, -1);
            // a calf (its blades are small nubs) - and a calf's swing
            IndominusRex adult = QuadHarness.rex;
            QuadHarness.rex = new IndominusRex();
            QuadHarness.rex.baby = true;
            QuadHarness.last.clear();
            QuadHarness.run("calf", 20, 10);
            swing("calf_swing", 1);
            QuadHarness.rex = adult;
            QuadHarness.last.clear();
        };
        QuadHarness.run(() -> new Posed(VectipeltaModel.createBodyLayer().bakeRoot()), "poses_vecti.json");
        System.out.printf("own poses: planted feet off by at most %.2f units (%s); the flank swing throws the near spikes out "
                + "at least %.2f units (%s); crouched, the belly %.2f units off the ground%n", worstPlant, worstPlantWhere, leastThrow,
                leastThrowWhere, lowestBelly);
        System.out.printf("lowest head / body / tail point: %.2f units %s the ground (%s)%n", Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("VECTIPELTA POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("VECTIPELTA POSES OK");
    }

    /** Eases the crouch toward a value at the entity's rate (0.1 per tick). */
    static void ease(String name, float to, int ticks) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            crouch = to > crouch ? Math.min(to, crouch + 0.1F) : Math.max(to, crouch - 0.1F);
            QuadHarness.tick();
            check(name + " tick " + t);
        }
    }

    /** Runs a phase like QuadHarness.run, checking every tick (the feet, the ground). */
    static void held(String name, int ticks, int snapAt) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            check(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    static void check(String where) {
        Posed posed = (Posed) QuadHarness.model;
        if (posed.poser.plantError > worstPlant) {
            worstPlant = posed.poser.plantError;
            worstPlantWhere = where;
        }
        if (posed.poser.plantError > MAX_PLANT && failures++ < 10) {
            System.out.printf("FEET SLIDE: %.2f units in %s%n", posed.poser.plantError, where);
        }
        sink(where);
    }

    /** The lowest point of the belly (the ribcage), crouched: right down near the ground. */
    static void belly(String where) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        for (ModelPart p : QuadHarness.parts) {
            if (!p.name.equals("ribcage")) continue;
            float low = lowest(p);
            lowestBelly = 24.0F - low;
            if (lowestBelly > 6.0F && failures++ < 10) System.out.printf("CROUCH TOO HIGH: belly %.2f units up in %s%n", lowestBelly, where);
        }
    }

    /** The lowest corner (largest y) of a part's cubes in the last rendered frame. */
    static float lowest(ModelPart p) {
        double[][] m = AnkyHarness.matrix(p);
        float low = -1000.0F;
        for (float[] c : p.cubes) {
            for (int i = 0; i < 8; i++) {
                double x = c[0] + ((i & 1) == 0 ? 0 : c[3]), y = c[1] + ((i & 2) == 0 ? 0 : c[4]), z = c[2] + ((i & 4) == 0 ? 0 : c[5]);
                low = Math.max(low, (float) (m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3]));
            }
        }
        return low;
    }

    /** Every cube that is not part of a leg (head, neck, body, spikes, tail) must stay above the ground (y 24). */
    static void sink(String where) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        float low = -1000.0F;
        String part = "";
        for (ModelPart p : QuadHarness.parts) {
            if (p.cubes.isEmpty() || AnkyHarness.isLeg(p)) continue;
            float l = lowest(p);
            if (l > low) {
                low = l;
                part = p.name;
            }
        }
        float sink = low - 24.0F;
        if (sink > worstSink) {
            worstSink = sink;
            worstSinkWhere = part + " in " + where;
        }
        if (sink > MAX_SINK && failures++ < 10) System.out.printf("INTO THE GROUND: %s %.2f units in %s%n", part, sink, where);
    }

    /** The mean sideways position (+x = its left) of the tips of the blade spikes on one side of the body (rest pose: s). */
    static float spikeSide(int s) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        float sum = 0.0F;
        int n = 0;
        for (ModelPart p : QuadHarness.parts) {
            if (!p.name.startsWith("blade") || !p.name.endsWith("t")) continue;
            ModelPart base = QuadHarness.parent.get(p);
            ModelPart host = base == null ? null : QuadHarness.parent.get(base);
            if (host == null || !host.name.equals("body") || Math.signum(base.x) != s) continue;
            float[] w = QuadHarness.world(p);
            sum += w[0];
            n++;
        }
        return n == 0 ? 0.0F : sum / n;
    }

    /** One whole swing, frame by frame: the checks, and poses for the pictures (coil, strike, recovery). */
    static void swing(String name, int s) {
        side = s;
        QuadHarness.phase = name;
        swingAge = -1;
        QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, QuadHarness.rex.tickCount, 0, 0);
        float rest = spikeSide(s);
        int hitTick = Math.round(VectipeltaSwing.HIT_AT * VectipeltaSwing.DURATION);
        for (swingAge = 0; swingAge <= VectipeltaSwing.DURATION; swingAge++) {
            QuadHarness.tick();
            for (int f = 0; f < 3; f++) {
                float pt = f / 3.0F;
                QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, QuadHarness.rex.tickCount + pt, 0, 0);
                check(name + " tick " + swingAge);
            }
            if (swingAge == hitTick && !QuadHarness.rex.baby) {
                QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, QuadHarness.rex.tickCount, 0, 0);
                float thrown = (spikeSide(s) - rest) * s;
                if (thrown < leastThrow) {
                    leastThrow = thrown;
                    leastThrowWhere = name;
                }
                float need = crouch > 0.5F ? MIN_THROW * 0.6F : MIN_THROW;   // (crouched, the throw is shorter)
                if (thrown < need && failures++ < 10) {
                    System.out.printf("SWING MISMATCH: the %s spikes only move %.2f units toward the struck side in %s%n",
                            s > 0 ? "left" : "right", thrown, name);
                }
            }
            if (swingAge == 5) QuadHarness.snap(name + "_coil");
            if (swingAge == hitTick) QuadHarness.snap(name + "_strike");
            if (swingAge == 14) QuadHarness.snap(name + "_recover");
            if (QuadHarness.SEQ.contains(name)) QuadHarness.snap(name + "_f" + swingAge);
        }
        swingAge = -1;
    }
}
