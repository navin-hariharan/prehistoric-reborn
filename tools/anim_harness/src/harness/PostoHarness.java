package harness;

import com.prehistoricreborn.client.model.PostosuchusModel;
import com.prehistoricreborn.client.model.PostosuchusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.Map;

/**
 * The Postosuchus model (the shared quadruped rig, pillar-erect, + PostosuchusPoser): every gait, state and action of
 * QuadHarness (and its four-foot slide test, with the poser applied), then its own: the stalk / lying in wait in cover
 * (feet planted by the poser's leg IK), the ambush burst, the bite, grab and shake (with the worrying SHAKE while
 * holding), the roar, the hiss, scent marking (the rump lowered on IK hind legs), panting in the drought - and REARING UP
 * on its hind legs: the threat display, the dominance fight (roar and shove from up there), turning while reared, and
 * coming back down.
 * <p>
 * Checked on every frame: (1) in the stalk and the marking the ankles and wrists of the posed model stay where the shared
 * animation puts them (at most {@link #MAX_PLANT} units); (2) reared up, the HIND feet stay exactly where the same frame
 * without the rearing puts them (at most 0.05 units) while the fore feet are off the ground; (3) no head, neck, body or
 * tail box goes into the ground (y 24) by more than {@link #MAX_SINK}.
 */
public class PostoHarness {
    static final float MAX_PLANT = 0.35F;
    static final float MAX_SINK = 0.3F;
    static final String[] FEET = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
    static final String[] LEGS = {"Thigh", "Shin", "Meta", "Foot", "UpperArm", "Forearm", "Hand", "Toe", "Finger", "Claw"};
    /** The rearing wanted (1) or not (0), and its eased value (Postosuchus#rearAnim: +0.09 / -0.11 a tick). */
    static float rearTarget, rearEased, pant;
    static float lastAge = -1;
    static float worstPlant, worstSink = -1000.0F, worstRearFoot, foreLift = -1;
    static String worstPlantWhere = "", worstSinkWhere = "", worstRearWhere = "";
    static int failures, rearFrames;
    /** The same model without the poser: where the shared animation puts the feet. */
    static PostosuchusModel<IndominusRex> plain;
    /** The posed model without the rearing: where the hind feet must stay when it rears. */
    static Posed bare;

    /** The generated model with the Postosuchus' poses around it, as PostosuchusRenderer.Posed applies them. */
    public static final class Posed extends PostosuchusModel<IndominusRex> {
        final PostosuchusPoser poser;
        final boolean noRear;

        public Posed(ModelPart root, boolean noRear) {
            super(root);
            this.poser = new PostosuchusPoser(this);
            this.noRear = noRear;
        }

        public Posed(ModelPart root) {
            this(root, false);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            IndominusAnimState a = e.getAnimState();
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            if (!this.noRear && lastAge >= 0 && ageInTicks > lastAge) {
                float k = ageInTicks - lastAge;
                rearEased = rearTarget > rearEased ? Math.min(rearTarget, rearEased + 0.09F * k) : Math.max(rearTarget, rearEased - 0.11F * k);
            }
            if (!this.noRear) lastAge = ageInTicks;
            float rear = this.noRear ? 0.0F : PostosuchusPoser.rearFor(a, pt, e.isBaby() ? 0.0F : rearEased, life);
            this.poser.rear(rear);
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.poser.pose(a, pt, ageInTicks, life, rear, pant);
        }
    }

    public static void main(String[] args) throws Exception {
        bare = new Posed(PostosuchusModel.createBodyLayer().bakeRoot(), true);
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            plain = new PostosuchusModel<>(PostosuchusModel.createBodyLayer().bakeRoot());
            QuadHarness.speed = 0;
            // the stalk, and lying in wait in cover (crouched low), then the burst out of it
            r.stalking = true; held("stalk", 60, 50, true);
            QuadHarness.speed = 0.07F; held("stalk_walk", 70, 60, false);
            r.stalking = false; QuadHarness.speed = 0; held("stalk_off", 30, -1, true);
            r.low = true; held("lurk_in_cover", 60, 50, true);
            r.low = false; act(IndominusAction.POUNCE, "ambush_burst");
            // the bite, grab and shake (holding the prey: the worrying shakes)
            act(IndominusAction.BITE, "bite");
            r.holding = true;
            act(IndominusAction.GRAB, "grab_and_shake");
            act(IndominusAction.SHAKE, "shake_prey");
            act(IndominusAction.SHAKE, "shake_prey2");
            r.holding = false;
            held("release", 20, -1, false);
            act(IndominusAction.ROAR, "roar");
            act(IndominusAction.HISS, "hiss");
            // scent marking: the rump lowered on the hind legs (IK), the tail up, the head turned back
            act(IndominusAction.SCRATCH, "scent_mark");
            // panting in the drought heat
            for (int i = 1; i <= 20; i++) { pant = i / 20F; held("pant_in", 1, -1, true); }
            held("panting", 60, 40, true);
            for (int i = 19; i >= 0; i--) { pant = i / 20F; held("pant_out", 1, -1, true); }
            // REARING UP: the threat display on the hind legs
            QuadHarness.state(IndominusState.THREAT);
            rearTarget = 1;
            reared("rear_up", 20, 6);
            reared("rear_display", 40, 30);
            rearAct(IndominusAction.FRILL_DISPLAY, "rear_threat_display");
            // the dominance fight from up there: the roar, the shove (both sides), a bite
            QuadHarness.state(IndominusState.IDLE);
            rearAct(IndominusAction.ROAR, "rear_roar");
            rearAct(IndominusAction.HEADBUTT, "rear_shove");
            reared("rear_hold", 10, -1);
            rearAct(IndominusAction.HEADBUTT, "rear_shove2");
            rearAct(IndominusAction.BITE, "rear_bite");
            QuadHarness.turnRate = 4F; reared("rear_turn", 20, 12); QuadHarness.turnRate = 0;
            // back down on all fours
            rearTarget = 0;
            reared("rear_down", 30, 4);
            // rearing to look over the cover at a noise, and down again
            r.alert = 0.8F; QuadHarness.state(IndominusState.ALERT); rearTarget = 1;
            reared("rear_look", 40, 25);
            rearTarget = 0; r.alert = 0F; QuadHarness.state(IndominusState.IDLE);
            reared("look_down", 30, -1);
            QuadHarness.speed = 0.13F; held("walk_after", 40, 30, false); QuadHarness.speed = 0;
            held("after", 20, -1, false);
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.standsUp = true;                     // (reared up, the fore feet leave the ground)
        QuadHarness.run(() -> new Posed(PostosuchusModel.createBodyLayer().bakeRoot()), "poses_posto.json");
        System.out.printf("own poses: planted feet off by at most %.2f units (%s); lowest head / body / tail point %.2f units %s the ground (%s)%n",
                worstPlant, worstPlantWhere, Math.abs(worstSink), worstSink > 0 ? "below" : "above", worstSinkWhere);
        System.out.printf("reared up on %d frames: the hind feet moved by at most %.4f units against the unreared frame (%s); the fore feet %.1f units off the ground at full rear%n",
                rearFrames, worstRearFoot, worstRearWhere, foreLift);
        if (failures > 0 || QuadHarness.problems > 0 || rearFrames == 0 || worstRearFoot > 0.05F || foreLift < 3.0F) {
            System.out.println("POSTOSUCHUS POSES: " + failures + " FAILURES - FEET NOT PLANTED / INTO THE GROUND / NOT REARED");
            System.exit(1);
        }
        System.out.println("POSTOSUCHUS POSES OK - FEET STAY PLANTED (the stalk, the marking; the hind feet fixed reared up)");
    }

    /** An action of its own, every tick checked (no ground check on the feet: a lunge leaves the ground). */
    static void act(IndominusAction act, String name) {
        QuadHarness.rex.getAnimState().start(act);
        if (act.keyframed) { QuadHarness.rex.setAnimation(act.animation); QuadHarness.rex.setAnimationTick(0); }
        QuadHarness.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            QuadHarness.tick();
            sink(name + " tick " + t);
            if (act == IndominusAction.SCRATCH) plantHind(name + " tick " + t);
            if (t == Math.round(act.duration * 0.45F)) QuadHarness.snap(name);
        }
        QuadHarness.run(name + "_gap", 12, -1);
    }

    /** An action while reared up: the rearing check on every tick. */
    static void rearAct(IndominusAction act, String name) {
        QuadHarness.rex.getAnimState().start(act);
        if (act.keyframed) { QuadHarness.rex.setAnimation(act.animation); QuadHarness.rex.setAnimationTick(0); }
        QuadHarness.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            QuadHarness.tick();
            sink(name + " tick " + t);
            rearCheck(name + " tick " + t);
            if (t == Math.round(act.duration * 0.45F)) QuadHarness.snap(name);
        }
    }

    static void reared(String name, int ticks, int snapAt) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            sink(name + " tick " + t);
            rearCheck(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /** Runs a phase like QuadHarness.run, checking every tick (the feet when standing, the ground). */
    static void held(String name, int ticks, int snapAt, boolean feet) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            if (feet) plant(name + " tick " + t, FEET);
            sink(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /** Reared up: the hind feet against the same frame drawn without the rearing; the fore feet's lift at full rear. */
    static void rearCheck(String where) {
        IndominusRex r = QuadHarness.rex;
        HierarchicalModel<IndominusRex> m = QuadHarness.model;
        m.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        Map<String, ModelPart> on = MegatheriumHarness.names(m.root());
        Map<ModelPart, ModelPart> par = MegatheriumHarness.parents(m.root());
        float[] lf = MegatheriumHarness.world(on.get("leftFoot"), par), rf = MegatheriumHarness.world(on.get("rightFoot"), par);
        float handLow = Math.max(MegatheriumHarness.lowest(on.get("leftHand"), par), MegatheriumHarness.lowest(on.get("rightHand"), par));
        float rearNow = ((Posed) m).poser.lastRear;
        bare.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        Map<String, ModelPart> off = MegatheriumHarness.names(bare.root());
        Map<ModelPart, ModelPart> bpar = MegatheriumHarness.parents(bare.root());
        float[] lb = MegatheriumHarness.world(off.get("leftFoot"), bpar), rb = MegatheriumHarness.world(off.get("rightFoot"), bpar);
        float d = Math.max(MegatheriumHarness.dist(lf, lb), MegatheriumHarness.dist(rf, rb));
        if (d > worstRearFoot) {
            worstRearFoot = d;
            worstRearWhere = where;
        }
        if (rearNow > 0.95F) {
            rearFrames++;
            float lift = 24.0F - handLow;
            foreLift = foreLift < 0 ? lift : Math.min(foreLift, lift);
        }
        if (d > 0.05F && failures++ < 10) System.out.printf("HIND FEET SLIDE REARED: %.3f units in %s%n", d, where);
    }

    /** The posed model's ankles and wrists against the unposed model's, in the same state and frame. */
    static void plant(String where, String[] feet) {
        IndominusRex r = QuadHarness.rex;
        plain.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.model.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        QuadHarness.link(plain.root());
        for (String f : feet) {
            float[] p = QuadHarness.world(HyaenoHarness.find(QuadHarness.model.root(), f));
            float[] q = QuadHarness.world(HyaenoHarness.find(plain.root(), f));
            float d = (float) Math.sqrt((p[0] - q[0]) * (p[0] - q[0]) + (p[1] - q[1]) * (p[1] - q[1]) + (p[2] - q[2]) * (p[2] - q[2]));
            if (d > worstPlant) {
                worstPlant = d;
                worstPlantWhere = f + " in " + where;
            }
            if (d > MAX_PLANT && failures++ < 10) System.out.printf("FEET SLIDE: %s %.2f units in %s%n", f, d, where);
        }
    }

    static void plantHind(String where) {
        plant(where, new String[] {"leftFoot", "rightFoot"});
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
}
