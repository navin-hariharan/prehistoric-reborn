package harness;

import com.prehistoricreborn.client.model.HyaenodonModel;
import com.prehistoricreborn.client.model.HyaenodonPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Hyaenodon model (the shared quadruped rig + HyaenodonPoser: the bone-crushing bite, the lunge, the whoop, the
 * snarl, the mob display, tearing at a carcass, the stalk): every gait, state and action, then its own poses - the
 * stalk standing and walking, the bite, the lunge, the whoop, the snarl and the mob display one after another - and
 * the four-foot slide test (with the poser applied).
 * <p>
 * Through every frame of its own poses it checks that (1) the ankles and wrists of the posed model stay where the
 * shared animation (the unposed model, same state) puts them - the stalk's leg IK keeps the feet planted: at most
 * {@link #MAX_PLANT} model units off - and (2) no head, body or tail cube goes into the ground (y 24).
 */
public class HyaenoHarness {
    static final float MAX_PLANT = 0.35F;
    static final float MAX_SINK = 0.3F;
    static final String[] FEET = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
    static final String[] LEGS = {"Thigh", "Shin", "Meta", "Foot", "UpperArm", "Forearm", "Hand", "Toe", "Finger"};
    static float worstPlant, worstSink = -1000.0F;
    static String worstPlantWhere = "", worstSinkWhere = "";
    static int failures;
    /** The same model without the poser: where the shared animation puts the feet. */
    static HyaenodonModel<IndominusRex> plain;

    /** The generated model with the Hyaenodon's poses on top, as HyaenodonRenderer draws it. */
    public static final class Posed extends HyaenodonModel<IndominusRex> {
        private final HyaenodonPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new HyaenodonPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            plain = new HyaenodonModel<>(HyaenodonModel.createBodyLayer().bakeRoot());
            r.stalking = true; QuadHarness.speed = 0; held("stalk", 60, 50, true);
            QuadHarness.speed = 0.07F; held("stalk_walk", 70, 60, false);
            r.stalking = false; QuadHarness.speed = 0; held("stalk_off", 30, -1, true);
            act(IndominusAction.BITE, "crunch");
            act(IndominusAction.POUNCE, "lunge");
            act(IndominusAction.ROAR, "whoop");
            act(IndominusAction.SNARL, "snarl");
            act(IndominusAction.HISS, "mob_display");
            r.state = com.prehistoricreborn.entity.IndominusState.FEED;
            held("feeding", 30, 20, false);
            act(IndominusAction.TEAR, "tear_carcass");
            r.state = com.prehistoricreborn.entity.IndominusState.IDLE;
            held("after", 30, -1, false);
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.run(() -> new Posed(HyaenodonModel.createBodyLayer().bakeRoot()), "poses_hyaeno.json");
        System.out.printf("own poses: planted feet off by at most %.2f units (%s); lowest head / body / tail point %.2f units %s the ground (%s)%n",
                worstPlant, worstPlantWhere, Math.abs(worstSink), worstSink > 0 ? "below" : "above", worstSinkWhere);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("HYAENODON POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("HYAENODON POSES OK");
    }

    /** An action of its own, every tick checked (no ground check on the feet: a lunge leaves the ground). */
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

    /** Runs a phase like QuadHarness.run, checking every tick (the feet when standing, the ground). */
    static void held(String name, int ticks, int snapAt, boolean feet) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            if (feet) plant(name + " tick " + t);
            sink(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /** The posed model's ankles and wrists against the unposed model's, in the same state and frame. */
    static void plant(String where) {
        IndominusRex r = QuadHarness.rex;
        plain.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.model.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        QuadHarness.link(plain.root());
        for (String f : FEET) {
            float[] p = QuadHarness.world(find(QuadHarness.model.root(), f));
            float[] q = QuadHarness.world(find(plain.root(), f));
            float d = (float) Math.sqrt((p[0] - q[0]) * (p[0] - q[0]) + (p[1] - q[1]) * (p[1] - q[1]) + (p[2] - q[2]) * (p[2] - q[2]));
            if (d > worstPlant) {
                worstPlant = d;
                worstPlantWhere = f + " in " + where;
            }
            if (d > MAX_PLANT && failures++ < 10) System.out.printf("FEET SLIDE: %s %.2f units in %s%n", f, d, where);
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
        if (below > worstSink) {
            worstSink = below;
            worstSinkWhere = lowName + " in " + where;
        }
        if (below > MAX_SINK && failures++ < 10) System.out.printf("INTO THE GROUND: %s %.2f units in %s%n", lowName, below, where);
    }

    static ModelPart find(ModelPart root, String name) {
        if (name.equals(root.name)) return root;
        for (ModelPart c : root.children.values()) {
            ModelPart f = find(c, name);
            if (f != null) return f;
        }
        return null;
    }
}
