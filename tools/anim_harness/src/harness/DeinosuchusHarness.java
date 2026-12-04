package harness;

import com.prehistoricreborn.client.model.DeinosuchusModel;
import com.prehistoricreborn.client.model.DeinosuchusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Deinosuchus model (the shared quadruped rig + DeinosuchusPoser): every gait, state and action of QuadHarness -
 * including its four-foot slide test with the high walk's swing gain - then its own poses: the belly crawl (walking),
 * basking with the jaws agape, lying in wait in the water with only the eyes out, the bellow, the hiss, the jaw hold and
 * the death roll's tucked legs, carrying a hatchling, and the way back out of each.
 * <p>
 * Every frame is checked for pops (QuadHarness), and: (1) in the belly crawl the feet stay on the ground - a sole that
 * is planted in the high walk at the same moment is at most {@link #MAX_FOOT} model units off its height there (the
 * body sinks by exactly what the splayed legs lose), and a foot in the air never swings into the ground; (2) on land no head, body or tail cube goes into the ground (y 24) by more than
 * {@link #MAX_SINK} - lying flat it rests on its belly.
 */
public class DeinosuchusHarness {
    static final float MAX_FOOT = 0.6F;
    static final float MAX_SINK = 0.35F;
    static final String[] FEET = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
    static final String[] LEGS = {"Thigh", "Shin", "Meta", "Foot", "UpperArm", "Forearm", "Hand", "Toe", "Finger"};
    static float worstFoot, worstSink = -1000.0F;
    static String worstFootWhere = "", worstSinkWhere = "";
    static int failures;
    static final java.util.Map<String, Float> sinkByPhase = new java.util.LinkedHashMap<>();

    /** The generated model + the poser, as DeinosuchusRenderer.Posed draws it (the entity's smoothed values as fields). */
    public static final class Posed extends DeinosuchusModel<IndominusRex> {
        final DeinosuchusPoser poser;
        float lurk, bask, bellow, roll, carry, crawl;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new DeinosuchusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dying = e.deathTime > 0 ? Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, dying, this.lurk, this.bask, this.bellow, this.roll, this.carry, this.crawl);
        }
    }

    static Posed posed() {
        return (Posed) QuadHarness.model;
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            Posed m = posed();
            Posed ref = new Posed(DeinosuchusModel.createBodyLayer().bakeRoot());
            // ---- the belly crawl: in, walking, out (feet on the ground throughout)
            for (int i = 1; i <= 20; i++) { m.crawl = i / 20F; held("crawl_in", 1, -1, ref); }
            QuadHarness.speed = 0.06F; held("crawl_walk", 80, 60, ref);
            QuadHarness.speed = 0.0F; held("crawl_stop", 20, -1, ref);
            for (int i = 19; i >= 0; i--) { m.crawl = i / 20F; held("crawl_out", 1, -1, ref); }
            // ---- basking: lying flat, the jaws agape
            r.state = IndominusState.REST; held("lie_down", 40, -1, null);
            for (int i = 1; i <= 25; i++) { m.bask = i / 25F; held("bask_in", 1, -1, null); }
            held("bask", 60, 40, null);
            for (int i = 24; i >= 0; i--) { m.bask = i / 25F; held("bask_out", 1, -1, null); }
            r.state = IndominusState.IDLE; r.getAnimState().start(IndominusAction.GET_UP); held("get_up", 40, -1, null);
            // ---- the hiss and the threat
            act(IndominusAction.HISS, "hiss");
            r.state = IndominusState.THREAT; held("threat", 40, 30, null); r.state = IndominusState.IDLE; held("threat_off", 30, -1, null);
            // ---- carrying a hatchling (walking)
            for (int i = 1; i <= 10; i++) { m.carry = i / 10F; held("carry_in", 1, -1, null); }
            QuadHarness.speed = 0.1F; held("carry_walk", 60, 40, null); QuadHarness.speed = 0.0F;
            for (int i = 9; i >= 0; i--) { m.carry = i / 10F; held("carry_out", 1, -1, null); }
            // ---- the jaw hold on land, and the death roll's tucked legs
            r.holding = true; held("jaw_hold", 40, 30, null);
            for (int i = 1; i <= 5; i++) { m.roll = i / 5F; QuadHarness.run("roll_in", 1, -1); }
            QuadHarness.run("death_roll", 30, 15);
            for (int i = 4; i >= 0; i--) { m.roll = i / 5F; QuadHarness.run("roll_out", 1, -1); }
            r.holding = false; held("hold_release", 30, -1, null);
            // ---- in the water: swimming, lying in wait (eyes only), the bellow, the drag under with the roll
            r.water = true; r.fluid = 3.0; r.ground = false; r.style = com.prehistoricreborn.entity.swim.SwimStyle.CROCODILIAN;
            QuadHarness.speed = 0.12F; QuadHarness.run("swim", 60, 50); QuadHarness.speed = 0.0F;
            QuadHarness.run("swim_stop", 40, -1);
            for (int i = 1; i <= 20; i++) { m.lurk = i / 20F; QuadHarness.run("lurk_in", 1, -1); }
            QuadHarness.run("lurk", 80, 60);
            for (int i = 19; i >= 0; i--) { m.lurk = i / 20F; QuadHarness.run("lurk_out", 1, -1); }
            for (int i = 1; i <= 12; i++) { m.bellow = i / 12F; QuadHarness.run("bellow_in", 1, -1); }
            QuadHarness.run("bellow", 60, 40);
            for (int i = 11; i >= 0; i--) { m.bellow = i / 12F; QuadHarness.run("bellow_out", 1, -1); }
            r.holding = true; r.under = true;
            for (int i = 1; i <= 5; i++) { m.roll = i / 5F; QuadHarness.run("roll_water_in", 1, -1); }
            QuadHarness.run("death_roll_water", 30, 15);
            for (int i = 4; i >= 0; i--) { m.roll = i / 5F; QuadHarness.run("roll_water_out", 1, -1); }
            r.holding = false; r.under = false;
            r.water = false; r.fluid = 0; r.ground = true; QuadHarness.run("haul_out", 40, -1);
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.run(() -> new Posed(DeinosuchusModel.createBodyLayer().bakeRoot()), "poses_deinosuchus.json");
        System.out.printf("own poses: belly crawl soles off the high walk's by at most %.2f units (%s); lowest head / body / tail"
                + " point %.2f units %s the ground (%s)%n", worstFoot, worstFootWhere, Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere);
        if (failures > 0 || QuadHarness.problems > 0) {
            sinkByPhase.forEach((k, v) -> System.out.printf("  into the ground: %-40s %.2f%n", k, v));
            System.out.println("DEINOSUCHUS POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("DEINOSUCHUS POSES OK");
    }

    /** An action of its own, every tick checked against the ground. */
    static void act(IndominusAction act, String name) {
        QuadHarness.rex.getAnimState().start(act);
        if (act.keyframed) { QuadHarness.rex.setAnimation(act.animation); QuadHarness.rex.setAnimationTick(0); }
        QuadHarness.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            QuadHarness.tick();
            sink(name + " tick " + t);
            if (t == Math.round(act.duration * 0.45F)) QuadHarness.snap(name);
        }
        QuadHarness.run(name + "_gap", 12, -1);
    }

    /** Runs a phase like QuadHarness.run, checking every tick: the ground, and (given a reference) the crawl's feet. */
    static void held(String name, int ticks, int snapAt, Posed ref) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            if (ref != null) feet(ref, name + " tick " + t);
            sink(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /** The crawling model's soles against the same model in the high walk (crawl 0), same state and frame: height only. */
    static void feet(Posed ref, String where) {
        IndominusRex r = QuadHarness.rex;
        ref.crawl = 0.0F;
        ref.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.model.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        QuadHarness.link(ref.root());
        for (String f : FEET) {
            float p = VectiHarness.lowest(HyaenoHarness.find(QuadHarness.model.root(), f));
            float q = VectiHarness.lowest(HyaenoHarness.find(ref.root(), f));
            // a foot planted in the high walk must stay planted; one in the air must not swing into the ground
            float d = q >= 23.8F ? Math.abs(p - q) : Math.max(0.0F, p - 24.0F);
            if (d > worstFoot) {
                worstFoot = d;
                worstFootWhere = f + " in " + where;
            }
            if (d > MAX_FOOT && failures++ < 10) System.out.printf("CRAWL FOOT OFF THE GROUND: %s %.2f units in %s%n", f, p - q, where);
        }
    }

    /** Every cube that is not part of a leg (head, neck, body, tail) must stay above the ground (y 24). */
    static void sink(String where) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        float low = -1000.0F;
        String lowName = "";
        for (ModelPart p : QuadHarness.parts) {
            boolean leg = false;
            for (String l : LEGS) leg |= p.name.contains(l);
            if (leg || p.cubes.isEmpty()) continue;
            float y = VectiHarness.lowest(p);
            if (y > low) {
                low = y;
                lowName = p.name;
            }
        }
        float below = low - 24.0F;
        if (below > MAX_SINK) sinkByPhase.merge(where.replaceAll(" tick \\d+$", "") + " (" + lowName + ")", below, Math::max);
        if (below > worstSink) {
            worstSink = below;
            worstSinkWhere = lowName + " in " + where;
        }
        if (below > MAX_SINK && failures++ < 10) System.out.printf("INTO THE GROUND: %s %.2f units in %s%n", lowName, below, where);
    }
}
