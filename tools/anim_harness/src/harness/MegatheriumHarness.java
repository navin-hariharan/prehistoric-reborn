package harness;

import com.prehistoricreborn.client.model.MegatheriumModel;
import com.prehistoricreborn.client.model.MegatheriumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Megatherium model (the shared quadruped rig + MegatheriumPoser): every gait, state and action, the feeding layer
 * (FeedTest - rearing up on the tripod for the high branches: its fore feet leave the ground, the hind feet must stay
 * put), then its own: the rearing display (up on the hind legs and the tail, claws out, the bellow), the swipe and the
 * two-handed stab from up there, the branch pull, coming back down - and the four-foot slide test. The TRIPOD is
 * checked on every frame of the reared sequences: the hind feet stay exactly where the same frame without the rearing
 * puts them, and the tail is down on the ground behind as the third leg.
 */
public class MegatheriumHarness {
    /** The display / fight rearing wanted (1) or not (0), and its eased value (Megatherium#rearAnim: +0.06 / -0.08 a tick). */
    static float rearTarget, rearEased;
    static float lastAge = -1;
    static float worstFoot;
    static String worstFootWhere = "";
    static float tailLow = 99F, tailHigh = -99F;
    static int tripodFrames;

    /** The generated model with the sloth's poser around it, as MegatheriumRenderer.Posed applies it. */
    public static final class Posed extends MegatheriumModel<IndominusRex> {
        final MegatheriumPoser poser;
        final boolean noRear;
        private final float[] plant = new float[3];

        public Posed(ModelPart root, boolean noRear) {
            super(root);
            this.poser = new MegatheriumPoser(this);
            this.noRear = noRear;
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            IndominusAnimState a = e.getAnimState();
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            if (!this.noRear && lastAge >= 0 && ageInTicks > lastAge) {
                float k = ageInTicks - lastAge;
                rearEased = rearTarget > rearEased ? Math.min(rearTarget, rearEased + 0.06F * k) : Math.max(rearTarget, rearEased - 0.08F * k);
            }
            if (!this.noRear) lastAge = ageInTicks;
            float rear = this.noRear ? 0.0F : MegatheriumPoser.rearFor(e, a, pt, e.isBaby() ? 0.0F : rearEased, life, this.plant);
            this.poser.rear(rear);
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.poser.pose(a, pt, ageInTicks, life, rear);
        }
    }

    // ------------------------------------------------------------------------------------------ the tripod check

    static Posed bare;

    /** Compares this frame with the same frame drawn without the rearing: the hind feet must not move; the tail's low point. */
    static void tripod(String where) {
        IndominusRex r = QuadHarness.rex;
        HierarchicalModel<IndominusRex> m = QuadHarness.model;
        m.setupAnim(r, 0, 0, r.tickCount + 0.5F, 0, 0);
        Map<String, ModelPart> on = names(m.root());
        Map<ModelPart, ModelPart> par = parents(m.root());
        float[] lf = world(on.get("leftFoot"), par), rf = world(on.get("rightFoot"), par);
        float lowTail = -99F;                                   // (the lowest corner of any box of the tail)
        for (String t : new String[] {"tail1", "tail2", "tail3", "tail4", "tail5"}) lowTail = Math.max(lowTail, lowest(on.get(t), par));
        float rearNow = ((Posed) m).poser.lastRear;
        bare.setupAnim(r, 0, 0, r.tickCount + 0.5F, 0, 0);
        Map<String, ModelPart> off = names(bare.root());
        Map<ModelPart, ModelPart> bpar = parents(bare.root());
        float[] lb = world(off.get("leftFoot"), bpar), rb = world(off.get("rightFoot"), bpar);
        float d = Math.max(dist(lf, lb), dist(rf, rb));
        if (d > worstFoot) {
            worstFoot = d;
            worstFootWhere = where;
        }
        if (rearNow > 0.95F) {
            tripodFrames++;
            tailLow = Math.min(tailLow, lowTail);
            tailHigh = Math.max(tailHigh, lowTail);
        }
    }

    static void run(String name, int ticks, int snapAt) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            tripod(name);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    static void action(IndominusAction act, String name) {
        QuadHarness.rex.getAnimState().start(act);
        if (act.keyframed) { QuadHarness.rex.setAnimation(act.animation); QuadHarness.rex.setAnimationTick(0); }
        QuadHarness.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            QuadHarness.tick();
            tripod(name);
            if (t == Math.round(act.duration * 0.45F)) QuadHarness.snap(name);
        }
    }

    public static void main(String[] args) throws Exception {
        bare = new Posed(MegatheriumModel.createBodyLayer().bakeRoot(), true);
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            // the rearing display: up on the tripod, claws spread, the bellow
            QuadHarness.state(IndominusState.THREAT);
            rearTarget = 1;
            run("rear_up", 30, 8);
            run("rear_display", 50, 40);
            action(IndominusAction.FRILL_DISPLAY, "act_FRILL_DISPLAY_rear");
            action(IndominusAction.ROAR, "rear_bellow");
            // fighting from up there: the swipe, left and right, then the stab with both claws
            QuadHarness.state(IndominusState.IDLE);
            run("rear_fight", 20, 15);
            action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_rear");
            run("gap_swipe", 8, -1);
            action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_rear2");
            action(IndominusAction.POUNCE, "act_POUNCE_stab");
            run("rear_hold", 20, -1);
            // back down on all fours, and the swipe from standing
            rearTarget = 0;
            run("rear_down", 40, 6);
            action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_standing");
            run("settle_claws", 20, -1);
            // browsing: a branch high up - it rears up for it, hooks it down with a claw (GRAB) and strips it
            r.state = IndominusState.FEED;
            r.feedStyle = 2;
            for (int i = 0; i <= 20; i++) {
                r.feedAim = i / 20F;
                r.feedAt = new float[] {0F, 24F - 64F, -34F};
                run("browse_reach", 1, -1);
            }
            run("browse_high", 30, 20);
            action(IndominusAction.GRAB, "act_GRAB_branch");
            r.meal = 20; run("browse_chew", 20, 10); r.meal = 0;
            for (int i = 20; i >= 0; i--) {
                r.feedAim = i / 20F;
                run("browse_down", 1, -1);
            }
            r.feedAim = 0F;
            r.state = IndominusState.IDLE;
            run("browse_off", 30, -1);
            // reared up, then it turns to face something (turning on the spot while up)
            rearTarget = 1;
            QuadHarness.state(IndominusState.THREAT);
            run("rear_again", 40, -1);
            QuadHarness.turnRate = 4F; run("rear_turn", 20, 12); QuadHarness.turnRate = 0;
            rearTarget = 0;
            QuadHarness.state(IndominusState.IDLE);
            run("rear_down2", 40, -1);
            // the knuckle walk again
            QuadHarness.speed = 0.13F; run("walk_after", 40, 30); QuadHarness.speed = 0;
            run("idle_after", 20, -1);
        };
        QuadHarness.standsUp = true;               // (reared up for a high branch, the fore feet leave the ground)
        QuadHarness.run(() -> new Posed(MegatheriumModel.createBodyLayer().bakeRoot(), false), "poses_mega.json");
        System.out.printf("tripod: the hind feet moved by at most %.4f units against the unreared frame (%s)%n", worstFoot, worstFootWhere);
        System.out.printf("tripod: fully reared on %d frames, the tail's lowest point at y %.2f .. %.2f (the ground is 24: on it, not through it)%n", tripodFrames, tailLow, tailHigh);
        boolean ok = worstFoot <= 0.05F && tripodFrames > 0 && tailLow >= 21.5F && tailHigh <= 24.5F;   // (down on the ground: within ~0.15 block of it, never more than half a unit into it)
        if (!ok) {
            System.out.println("MEGATHERIUM POSES: the tripod failed (hind feet moved, or the tail not on the ground) - FEET NOT PLANTED");
            System.exit(1);
        }
        System.out.println("MEGATHERIUM POSES OK - FEET STAY PLANTED (hind feet fixed reared up, the tail on the ground)");
    }

    // ------------------------------------------------------------------------------------------ helpers

    static Map<String, ModelPart> names(ModelPart root) {
        Map<String, ModelPart> m = new HashMap<>();
        root.getAllParts().forEach(p -> m.put(p.name, p));
        return m;
    }

    static Map<ModelPart, ModelPart> parents(ModelPart root) {
        Map<ModelPart, ModelPart> m = new IdentityHashMap<>();
        link(root, m);
        return m;
    }

    static void link(ModelPart p, Map<ModelPart, ModelPart> m) {
        for (ModelPart c : p.children.values()) {
            m.put(c, p);
            link(c, m);
        }
    }

    static float[] world(ModelPart part, Map<ModelPart, ModelPart> par) {
        List<ModelPart> chain = new ArrayList<>();
        for (ModelPart p = part; p != null; p = par.get(p)) chain.add(0, p);
        double[][] mm = QuadHarness.identity();
        for (ModelPart p : chain) {
            mm = QuadHarness.mul(mm, QuadHarness.translate(p.x, p.y, p.z));
            mm = QuadHarness.mul(mm, QuadHarness.rotZ(p.zRot));
            mm = QuadHarness.mul(mm, QuadHarness.rotY(p.yRot));
            mm = QuadHarness.mul(mm, QuadHarness.rotX(p.xRot));
            mm = QuadHarness.mul(mm, QuadHarness.scale(p.xScale, p.yScale, p.zScale));
        }
        return new float[] {(float) mm[0][3], (float) mm[1][3], (float) mm[2][3]};
    }

    /** The lowest point (largest y: y is down) of any corner of any of the part's boxes, in the model frame. */
    static float lowest(ModelPart part, Map<ModelPart, ModelPart> par) {
        List<ModelPart> chain = new ArrayList<>();
        for (ModelPart p = part; p != null; p = par.get(p)) chain.add(0, p);
        double[][] mm = QuadHarness.identity();
        for (ModelPart p : chain) {
            mm = QuadHarness.mul(mm, QuadHarness.translate(p.x, p.y, p.z));
            mm = QuadHarness.mul(mm, QuadHarness.rotZ(p.zRot));
            mm = QuadHarness.mul(mm, QuadHarness.rotY(p.yRot));
            mm = QuadHarness.mul(mm, QuadHarness.rotX(p.xRot));
            mm = QuadHarness.mul(mm, QuadHarness.scale(p.xScale, p.yScale, p.zScale));
        }
        float low = -999F;
        for (float[] c : part.cubes) {
            for (int i = 0; i < 8; i++) {
                double x = c[0] + ((i & 1) != 0 ? c[3] : 0), y = c[1] + ((i & 2) != 0 ? c[4] : 0), z = c[2] + ((i & 4) != 0 ? c[5] : 0);
                low = Math.max(low, (float) (mm[1][0] * x + mm[1][1] * y + mm[1][2] * z + mm[1][3]));
            }
        }
        return low;
    }

    static float dist(float[] a, float[] b) {
        float dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
