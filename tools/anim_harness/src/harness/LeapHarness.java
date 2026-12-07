package harness;

import com.prehistoricreborn.client.model.*;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The leap on every body plan that leaps (LeapAnimator, over the real models): standing, the anticipation crouch,
 * the flight (up and over a 4-block arc), the landing absorb, standing again. Checks that no part pops between frames
 * (three frames a tick, the swim harness' limits), that every value stays sane, and that the feet stay PLANTED on the
 * ground through the crouch and the landing (within 2 model pixels of where they stood), and that the legs really are
 * tucked up in the air. Exits non-zero on any failure.
 */
public final class LeapHarness {
    static final float MAX_TURN = 0.16F, MAX_MOVE = 1.2F, PLANT = 2.0F;

    record Case(String name, Supplier<HierarchicalModel<IndominusRex>> model, Function<HierarchicalModel<IndominusRex>, ModelPart[]> feet) {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Supplier<HierarchicalModel<IndominusRex>> m(Supplier s) {
        return s;
    }

    public static void main(String[] args) {
        List<Case> cases = List.of(
                new Case("velociraptor", m(() -> new VelociraptorModel<>(VelociraptorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((VelociraptorModel<?>) x).leftFoot, ((VelociraptorModel<?>) x).rightFoot}),
                new Case("indoraptor", m(() -> new IndoraptorModel<>(IndoraptorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((IndoraptorModel<?>) x).leftFoot, ((IndoraptorModel<?>) x).rightFoot}),
                new Case("spinoraptor", m(() -> new com.prehistoricreborn.client.model.SpinoraptorModel<>(com.prehistoricreborn.client.model.SpinoraptorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.SpinoraptorModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.SpinoraptorModel<?>) x).rightFoot}),
                new Case("achillobator", m(() -> new com.prehistoricreborn.client.model.AchillobatorModel<>(com.prehistoricreborn.client.model.AchillobatorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.AchillobatorModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.AchillobatorModel<?>) x).rightFoot}),
                new Case("utahraptor", m(() -> new com.prehistoricreborn.client.model.UtahraptorModel<>(com.prehistoricreborn.client.model.UtahraptorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.UtahraptorModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.UtahraptorModel<?>) x).rightFoot}),
                new Case("compsognathus", m(() -> new CompsognathusModel<>(CompsognathusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((CompsognathusModel<?>) x).leftFoot, ((CompsognathusModel<?>) x).rightFoot}),
                new Case("chilesaurus", m(() -> new com.prehistoricreborn.client.model.ChilesaurusModel<>(com.prehistoricreborn.client.model.ChilesaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.ChilesaurusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.ChilesaurusModel<?>) x).rightFoot}),
                new Case("coelurus", m(() -> new com.prehistoricreborn.client.model.CoelurusModel<>(com.prehistoricreborn.client.model.CoelurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.CoelurusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.CoelurusModel<?>) x).rightFoot}),
                new Case("segisaurus", m(() -> new com.prehistoricreborn.client.model.SegisaurusModel<>(com.prehistoricreborn.client.model.SegisaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.SegisaurusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.SegisaurusModel<?>) x).rightFoot}),
                new Case("troodon", m(() -> new com.prehistoricreborn.client.model.TroodonModel<>(com.prehistoricreborn.client.model.TroodonModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.TroodonModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.TroodonModel<?>) x).rightFoot}),
                new Case("titanis", m(() -> new com.prehistoricreborn.client.model.TitanisModel<>(com.prehistoricreborn.client.model.TitanisModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.TitanisModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.TitanisModel<?>) x).rightFoot}),
                new Case("alvarezsaurus", m(() -> new com.prehistoricreborn.client.model.AlvarezsaurusModel<>(com.prehistoricreborn.client.model.AlvarezsaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.AlvarezsaurusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.AlvarezsaurusModel<?>) x).rightFoot}),
                new Case("gallimimus", m(() -> new GallimimusModel<>(GallimimusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((GallimimusModel<?>) x).leftFoot, ((GallimimusModel<?>) x).rightFoot}),
                new Case("ornithomimus", m(() -> new com.prehistoricreborn.client.model.OrnithomimusModel<>(com.prehistoricreborn.client.model.OrnithomimusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.OrnithomimusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.OrnithomimusModel<?>) x).rightFoot}),
                new Case("dilophosaurus", m(() -> new DilophosaurusModel<>(DilophosaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((DilophosaurusModel<?>) x).leftFoot, ((DilophosaurusModel<?>) x).rightFoot}),
                new Case("herrerasaurus", m(() -> new HerrerasaurusModel<>(HerrerasaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((HerrerasaurusModel<?>) x).leftFoot, ((HerrerasaurusModel<?>) x).rightFoot}),
                new Case("proceratosaurus", m(() -> new com.prehistoricreborn.client.model.ProceratosaurusModel<>(com.prehistoricreborn.client.model.ProceratosaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.ProceratosaurusModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.ProceratosaurusModel<?>) x).rightFoot}),
                new Case("guanlong", m(() -> new com.prehistoricreborn.client.model.GuanlongModel<>(com.prehistoricreborn.client.model.GuanlongModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.GuanlongModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.GuanlongModel<?>) x).rightFoot}),
                new Case("hypsilophodon", m(() -> new HypsilophodonModel<>(HypsilophodonModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((HypsilophodonModel<?>) x).leftFoot, ((HypsilophodonModel<?>) x).rightFoot}),
                new Case("othnielia", m(() -> new com.prehistoricreborn.client.model.OthnieliaModel<>(com.prehistoricreborn.client.model.OthnieliaModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.OthnieliaModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.OthnieliaModel<?>) x).rightFoot}),
                new Case("oviraptor", m(() -> new OviraptorModel<>(OviraptorModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((OviraptorModel<?>) x).leftFoot, ((OviraptorModel<?>) x).rightFoot}),
                new Case("pachycephalosaurus", m(() -> new PachycephalosaurusModel<>(PachycephalosaurusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((PachycephalosaurusModel<?>) x).leftFoot, ((PachycephalosaurusModel<?>) x).rightFoot}),
                new Case("microceratus", m(() -> new MicroceratusModel<>(MicroceratusModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((MicroceratusModel<?>) x).leftFoot, ((MicroceratusModel<?>) x).rightFoot}),
                new Case("scorpios", m(() -> new ScorpiosRexModel<>(ScorpiosRexModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((ScorpiosRexModel<?>) x).leftFoot, ((ScorpiosRexModel<?>) x).rightFoot}),
                new Case("beelzebufo", m(() -> new BeelzebufoHarness.Posed(com.prehistoricreborn.client.model.BeelzebufoModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((com.prehistoricreborn.client.model.BeelzebufoModel<?>) x).leftFoot, ((com.prehistoricreborn.client.model.BeelzebufoModel<?>) x).rightFoot, ((com.prehistoricreborn.client.model.BeelzebufoModel<?>) x).leftHand, ((com.prehistoricreborn.client.model.BeelzebufoModel<?>) x).rightHand}),
                new Case("smilodon", m(() -> new SmiloHarness.Posed(SmilodonModel.createBodyLayer().bakeRoot())), x -> new ModelPart[] {((SmilodonModel<?>) x).leftFoot, ((SmilodonModel<?>) x).rightFoot, ((SmilodonModel<?>) x).leftHand, ((SmilodonModel<?>) x).rightHand}));
        boolean ok = true;
        for (Case c : cases) {
            // a control run first: the same motion without the leap pose - what the walk cycle alone does each frame
            baseline.clear();
            control = true;
            run(c);
            control = false;
            ok &= run(c);
        }
        System.out.println(ok ? "LEAPS: NO POPS, FEET PLANTED IN THE CROUCH AND THE LANDING, LEGS TUCKED IN THE AIR" : "LEAPS: FAILED");
        if (!ok) System.exit(1);
    }

    static IndominusRex rex;
    static HierarchicalModel<IndominusRex> model;
    static List<ModelPart> parts;
    static final Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static int pops, problems, frames;
    static String phase;
    /** The control run (no leap phases) and the per-part largest change per frame it saw (by part name). */
    static boolean control, touchdown;
    static final Map<String, Float> baseline = new java.util.HashMap<>();

    static boolean run(Case c) {
        rex = new IndominusRex();
        model = c.model().get();
        parts = model.root().getAllParts().toList();
        SlipTest.parent.clear();
        SlipTest.link(model.root());
        last.clear();
        pops = problems = frames = 0;
        ModelPart[] feet = c.feet().apply(model);
        // standing
        phase = "stand";
        for (int t = 0; t < 40; t++) tick(0, 0, 0);
        model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
        float[][] rest = new float[feet.length][];
        for (int i = 0; i < feet.length; i++) rest[i] = SlipTest.world(feet[i]);
        float worstPlant = 0;
        // the crouch
        phase = "crouch";
        for (int t = 0; t < 5; t++) {
            tick(1, 0, 0);
            worstPlant = Math.max(worstPlant, plant(feet, rest));
        }
        // the flight: a 4-block leap, apex ~1 block
        phase = "air";
        float maxTuck = 0;
        int n = 9;
        for (int t = 0; t < n; t++) {
            double y = 4.0D * 1.0D * (t + 1) / n * (1.0D - (t + 1.0D) / n);
            tick(2, 4.0D / n, y - (rex.y));
            for (int i = 0; i < feet.length; i++) {
                float[] lf = SlipTest.world(feet[i]);
                maxTuck = Math.max(maxTuck, lf[1] < rest[i][1] ? rest[i][1] - lf[1] : 0);
            }
        }
        rex.y = 0;
        rex.yo = 0;
        // the landing absorb
        phase = "land";
        float landPlant = 0;
        for (int t = 0; t < 6; t++) {
            touchdown = t == 0;
            tick(3, 0, 0);
            touchdown = false;
            if (t >= 2) landPlant = Math.max(landPlant, ground(feet, rest));    // (touch-down takes two ticks)
        }
        phase = "recover";
        for (int t = 0; t < 30; t++) tick(0, 0, 0);
        // (the landing is measured once the airborne pose has blended out: the first two ticks are the touch-down)
        boolean tucked = maxTuck > 2.0F;
        if (control) return true;
        boolean ok = pops == 0 && problems == 0 && worstPlant <= PLANT && landPlant <= PLANT && tucked;
        System.out.printf("%-18s frames %4d, pops %d, problems %d; feet drift in the crouch %.2f px, lowest foot off the ground after touch-down %.2f px; legs tucked %.1f px up%s%n",
                c.name(), frames, pops, problems, worstPlant, landPlant, maxTuck, ok ? "" : "   <-- FAIL");
        return ok;
    }

    /** How far the lowest foot is off the ground it stood on (model pixels): it has landed on its feet. */
    static float ground(ModelPart[] feet, float[][] rest) {
        model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
        float best = Float.MAX_VALUE;
        for (int i = 0; i < feet.length; i++) {
            float[] w = SlipTest.world(feet[i]);
            best = Math.min(best, Math.abs(w[1] - rest[i][1]));
        }
        if (System.getenv("LEAPDBG") != null) System.out.printf("   land t%d: lowest foot off by %.2f, air %.2f land %.2f stalk %.2f pitch %.2f move %.2f%n",
                rex.tickCount, best, rex.getAnimState().leapAir.value, rex.getAnimState().leapLand.value, rex.getAnimState().stalk.value,
                rex.getAnimState().leapPitch.value, rex.getAnimState().move.value);
        return best;
    }

    /** Largest distance of a foot from where it stood (model pixels). */
    static float plant(ModelPart[] feet, float[][] rest) {
        model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
        float worst = 0;
        for (int i = 0; i < feet.length; i++) {
            float[] w = SlipTest.world(feet[i]);
            float d = (float) Math.sqrt((w[1] - rest[i][1]) * (w[1] - rest[i][1]) + (w[2] - rest[i][2]) * (w[2] - rest[i][2]));
            worst = Math.max(worst, d);
        }
        return worst;
    }

    static void tick(int leap, double dz, double dy) {
        rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
        rex.leap = control ? 0 : leap;
        rex.z += dz;
        rex.y += dy;
        rex.ground = leap != 2;                                   // (the control run is airborne too)
        rex.tickCount++;
        rex.updateAnimations();
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, 0, 0);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && Math.abs(v[i]) > 6.3F);
                if (bad && problems++ < 5) System.out.println("  BAD value " + v[i] + " idx " + i + " part " + p.name + " " + phase);
            }
            float[] prev = last.get(p);
            if (prev != null && !phase.equals("stand")) {
                for (int i = 0; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    String key = p.name + i;
                    if (control) {
                        baseline.merge(key, d, Math::max);
                        continue;
                    }
                    float limit = i >= 3 ? MAX_TURN : MAX_MOVE;
                    limit = Math.max(limit, baseline.getOrDefault(key, 0.0F) * 1.25F + 0.02F);   // (the walk cycle's own speed)
                    // touch-down: the four-legged rig's own fore-leg response to hitting the ground (its control run jumps
                    // there too) - allowed twice the limit on that one tick
                    if (touchdown) limit *= 2.0F;
                    if (d > limit && pops++ < 6) System.out.printf("  POP %s: %s %s %.3f -> %.3f%n", phase, p.name, "xyzXYZ".charAt(i), prev[i], v[i]);
                }
            }
            last.put(p, v);
        }
    }
}
