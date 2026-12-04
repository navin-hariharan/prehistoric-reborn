package harness;

import com.prehistoricreborn.client.model.LeptictidiumModel;
import com.prehistoricreborn.client.model.LeptictidiumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL LeptictidiumModel + IndominusAnimState + LeptictidiumPoser through every behaviour of the shared rig -
 * and its own, at its real scale and speeds: pottering on all fours (the hands must reach the ground), the hop and the
 * flat-out hop (both legs together, the body flying), turning mid-hop, the freeze (reared up on its hind legs, ears
 * pricked, head turned), the foot drum, the alarm and the zig-zag bolt, pointing out a hidden danger, snuffling in the
 * leaf litter (standing and on the move), the hop onto a bug, peering, the happy chirp, the cornered hiss and nip, the
 * pup - 3 render frames per tick, validating every part transform (finite, bounded) and measuring frame-to-frame jumps
 * (pops).
 */
public class LeptictidiumHarness {
    static IndominusRex rex = new IndominusRex();   // the rig's reference scale for the shared set (as every model's harness)

    /** The stand-in at the Leptictidium's own scale (Leptictidium.MODEL_SCALE), so its real speeds pick its real gaits. */
    static IndominusRex tiny(boolean baby) {
        hopPhase = hopPhaseO = ground = groundO = 0;
        IndominusRex r = new IndominusRex() {
            @Override
            public float sizeScale() {
                return 0.048F * (this.baby ? BABY_SCALE : 1.0F);
            }
        };
        r.baby = baby;
        return r;
    }
    static LeptictidiumModel<IndominusRex> model;
    static LeptictidiumPoser poser;
    static List<ModelPart> parts;
    static Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json = new StringBuilder("{");
    static final java.util.Set<String> SEQ = new java.util.HashSet<>(java.util.Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump; static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, ikL, ikR, upright, snuffle, drum;
    /** Its real speeds (blocks per tick): pottering on all fours, the hop (trot), the flat-out hop (run / fleeing). */
    static final float WALK = 0.063F, TROT = 0.106F, RUN = 0.158F;
    /** Its own hop cycle and smoothed ground speed (as Leptictidium#tick keeps them, client side). */
    static float hopPhase, hopPhaseO, ground, groundO;
    static float handLow = 99F, handHigh = -99F; static String handWhere = "";
    static double rise, climbRate;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();

    public static void main(String[] a) throws Exception {
        model = new LeptictidiumModel<>(LeptictidiumModel.createBodyLayer().bakeRoot());
        poser = new LeptictidiumPoser(model);
                parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        run("idle", 120, 100);
        speed = 0.13F; run("walk", 80, 70); cycle("walk", 40);
        speed = 0.22F; run("trot", 50, 45); cycle("trot", 30);
        speed = 0.33F; run("run", 60, 50); cycle("run", 30);
        turnRate = 7F; run("run_turn", 16, 12); turnRate = 0;
        for (int i = 0; i < 12; i++) { speed *= 0.7F; tick(); }
        phase = "stop"; speed = 0; run("stop", 6, 3);
        run("settle", 40, -1);
        turnRate = 6F; run("turn_in_place", 30, 20); turnRate = 0;
        run("settle2", 30, -1);
        speed = -0.08F; run("backup", 40, 30); cycle("backup", 40); speed = 0;
        run("settle3", 30, -1);

        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 35; run("alert_listen", 60, 50); headYaw = 0;
        rex.alert = 0F; state(IndominusState.IDLE); action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        // a small pet peering at something: the head cocked right over, one side then the other
        rex.peering = 1F; run("peer", 160, 60); rex.peering = 0F; run("peer_off", 40, -1);
        state(IndominusState.THREAT); run("threat", 60, 50);
        state(IndominusState.SUBMIT); speed = -0.06F; run("submit", 60, 50); speed = 0;
        state(IndominusState.FEED); run("feed", 60, 50); action(IndominusAction.TEAR, "act_TEAR"); action(IndominusAction.SWALLOW, "act_SWALLOW");
        state(IndominusState.DRINK); run("drink", 60, 50); action(IndominusAction.LAP, "act_LAP");
        state(IndominusState.REST); run("rest", 80, 70);
        state(IndominusState.NEST); run("nest", 80, 70); action(IndominusAction.EGG_NUDGE, "act_EGG_NUDGE");
        state(IndominusState.IDLE); run("rest_to_idle", 60, -1);
        state(IndominusState.SLEEP); run("sleep", 140, 130); action(IndominusAction.DREAM_TWITCH, "act_DREAM_TWITCH");
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("get_up", 50, 10);

        for (IndominusAction act : IndominusAction.values()) {
            if (act == IndominusAction.CALM_SETTLE || act == IndominusAction.TEAR || act == IndominusAction.SWALLOW
                    || act == IndominusAction.LAP || act == IndominusAction.EGG_NUDGE || act == IndominusAction.DREAM_TWITCH) continue;
            action(act, "act_" + act.name());
            run("gap", 12, -1);
        }
        // its own gaits at its real scale and speeds: pottering on all fours (the hands reach down), the hop, the flat-out hop
        rex = tiny(false); last.clear(); run("tiny_settle", 20, -1);
        speed = WALK; run("crawl", 60, 40); cycle("crawl", 30); crawlHands(); speed = 0; run("crawl_stop", 20, -1);
        speed = TROT; run("hop", 50, 40); cycle("hop", 20);
        speed = RUN; run("hop_fast", 50, 40); cycle("hop_fast", 16);
        turnRate = 9F; run("hop_turn", 12, 8); turnRate = -9F; run("hop_turn_back", 12, -1); turnRate = 0F;
        for (int i = 9; i >= 0; i--) { speed = RUN * i / 10F; run("hop_stop", 1, -1); }
        speed = 0; run("hop_settle", 30, -1);
        speed = WALK; run("crawl_to_hop", 20, -1); for (int i = 1; i <= 10; i++) { speed = WALK + (RUN - WALK) * i / 10F; run("crawl_to_hop", 2, -1); }
        speed = RUN; run("hop_again", 30, -1); speed = 0; run("hop_settle2", 30, -1);
        // the freeze: reared up on its hind legs, ears pricked, staring (head turned), then the drum and the bolt
        rex.alert = 0.8F; state(IndominusState.ALERT); easeUp("rear_up", 1); headYaw = 30; run("upright_watch", 60, 40);
        headYaw = -25; run("upright_look", 30, 20); headYaw = 0;
        easeDrum("drum_in", 1); run("drum", 20, 6); easeDrum("drum_out", 0);
        action(IndominusAction.ALERT_SNAP, "act_ALERT_squeak"); easeUp("rear_down", 0);
        for (int i = 1; i <= 10; i++) { speed = RUN * i / 10F; run("bolt", 1, -1); }
        turnRate = 12F; run("bolt_zig", 6, 3); turnRate = -12F; run("bolt_zag", 6, 3); turnRate = 12F; run("bolt_zig2", 6, -1); turnRate = 0F;
        speed = RUN; run("bolt_run", 30, 20); for (int i = 9; i >= 0; i--) { speed = RUN * i / 10F; run("bolt_stop", 1, -1); }
        speed = 0; rex.alert = 0F; state(IndominusState.IDLE); run("bolt_settle", 30, -1);
        // the Snuffler pointing out a hidden danger: up on its hind legs, the snout aimed at it, a squeak, a sniff
        easeUp("point_up", 1); headYaw = -40; action(IndominusAction.SNIFF, "act_SNIFF_point"); action(IndominusAction.CHIRP, "act_CHIRP_point");
        run("point_hold", 30, 15); headYaw = 0; easeUp("point_down", 0);
        // snuffling in the leaf litter: nose down, the snout working, the hands scratching; then a grub, chewed
        easeSnuffle("snuffle_in", 1); run("snuffle", 80, 40); easeSnuffle("snuffle_out", 0); action(IndominusAction.CHEW, "act_CHEW_grub");
        // snuffling while it potters along (the walk and the snuffle blended), then a hop onto a silverfish
        snuffle = 0.6F; speed = WALK; run("snuffle_walk", 30, 20); snuffle = 0F; speed = 0; run("snuffle_walk_off", 20, -1);
        speed = TROT; run("leap_approach", 20, -1); action(IndominusAction.POUNCE, "act_POUNCE_bug"); speed = 0; run("gap_leap", 12, -1);
        action(IndominusAction.BITE, "act_BITE_bug"); action(IndominusAction.CHEW, "act_CHEW_bug");
        // peering at you (a lure held out), the happy chirp for its owner
        rex.peering = 1F; run("peer_lure", 60, 30); rex.peering = 0F; action(IndominusAction.CHIRP, "act_CHIRP_happy"); run("peer_off", 30, -1);
        // the cornered nip (a hiss first)
        state(IndominusState.THREAT); action(IndominusAction.HISS, "act_HISS_cornered"); action(IndominusAction.BITE, "act_BITE_nip");
        state(IndominusState.IDLE); run("cornered_off", 30, -1);
        // the rig's usual set (the template's own gait speeds at its reference scale, for completeness)
        rex = new IndominusRex(); last.clear(); hopPhase = hopPhaseO = ground = groundO = 0; run("ref_settle", 20, -1);
        rex.charging = true; speed = 0.42F; run("charge", 50, 40); rex.charging = false;
        speed = 0.07F; rex.stalking = true; run("stalk", 70, 60);
        // ambush: silent stalk explodes into a charge, overshoots, skids and swings round, then a running chase
        rex.stalking = false; rex.charging = true;
        for (int i = 1; i <= 8; i++) { speed = 0.07F + (0.42F - 0.07F) * i / 8F; run("ambush_burst", 1, -1); }
        run("ambush_charge", 30, 20);
        rex.charging = false;
        for (int i = 9; i >= 0; i--) { speed = 0.42F * i / 10F; turnRate = i < 6 ? 7F : 0F; run("skid", 1, -1); }
        turnRate = 7F; run("skid_swing", 14, 8); turnRate = 0F;
        for (int i = 1; i <= 10; i++) { speed = 0.33F * i / 10F; run("chase_accel", 1, -1); }
        turnRate = 8.5F; run("chase_turn", 24, 16); turnRate = -8.5F; run("chase_turn_back", 24, -1); turnRate = 0F;
        speed = 0.22F; run("exhausted_trot", 40, 30);
        speed = 0; run("pant", 60, 40);
        run("idle_again", 60, -1);
        // terrain: walking down / up a slope (body pitches), stepping up a block (body rises over a few ticks)
        speed = 0.13F;
        rex.getAnimState().setTerrain(-1.5F, 1.5F, 7.68F); run("slope_down", 40, 35);
        rex.getAnimState().setTerrain(1.5F, -1.5F, 7.68F); run("slope_up", 40, 35);
        rex.getAnimState().setTerrain(0F, 0F, 7.68F); run("slope_flat", 30, -1);
        for (int i = 0; i < 3; i++) { rise = 1.0; run("step_up", 12, 1); }
        speed = 0;
        // camouflage: fade in, then the slow reveal when seen
        rex.camo = true; run("camo_in", 90, 85); rex.revealing = true; run("camo_reveal", 70, 35);
        rex.camo = false; rex.revealing = false; run("camo_off", 20, -1);
        // swimming: into deep water, tread water, swim forward and turn, back out onto land
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0; run("swim_tread", 60, 50);
        speed = 0.08F; run("swim", 60, 50); turnRate = 4F; run("swim_turn", 30, 20); turnRate = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = 0.13F; run("swim_exit", 40, 35); speed = 0;
        // climbing (Scorpios): up a trunk, then back onto the ground
        rex.climbing = true; rex.ground = false; climbRate = 0.12; run("climb", 40, 30); climbRate = 0; run("climb_hold", 30, 20);
        rex.climbing = false; rex.ground = true; run("climb_off", 30, -1);
        // holding prey up in the hand (Distortus), then letting go
        rex.holding = true; run("hold", 40, 30); rex.holding = false; run("hold_off", 20, -1);
        // knuckle-walking (Distortus): the big arms walk with the legs
        rex.knuckle = true; speed = 0.13F; run("knuckle_walk", 60, 50); speed = 0.3F; run("knuckle_run", 40, 30); speed = 0; rex.knuckle = false;
        run("knuckle_off", 20, -1);
        ikR = 0.6F; run("ik_step_right_lower", 30, 25); ikR = 0F;
        ikL = 1.0F; run("ik_ledge_left_lower", 30, 25); ikL = 0F;
        run("ik_settle", 30, -1);
        // death
        phase = "death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            rex.deathTime = t;
            tick();
            if (t == 12) snap("death_buckle");
            if (t == 30) snap("death_collapse");
            if (t == 60) snap("death_end");
        }
        // baby
        rex = tiny(true); last.clear();
        run("baby_idle", 60, 50);
        speed = WALK * 0.3F; run("baby_crawl", 40, 30); speed = RUN * 0.3F; run("baby_hop", 40, 30); speed = 0;
        easeUp("baby_up", 1); run("baby_upright", 30, 20); easeUp("baby_down", 0);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_leptictidium.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.printf("on all fours: the hands reach %.1f px above the ground at the lowest, %.1f px at the highest (%s)%n", handLow, handHigh, handWhere);
        if (handLow > 3.0F || handLow < -1.5F) { System.out.println("BAD: the hands don't touch down in the crawl (or go into the ground)"); problems++; }
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
    }

    static void state(IndominusState s) { rex.state = s; }

    static void cycle(String name, int ticks) {
        for (int t = 0; t < ticks; t++) { tick(); snap(name + "_c" + t); }
    }

    static void action(IndominusAction act, String name) {
        rex.getAnimState().start(act);
        if (act.keyframed) { rex.setAnimation(act.animation); rex.setAnimationTick(0); }
        phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            tick();
            if (t == Math.round(act.duration * 0.45F)) snap(name);
            if (SEQ.contains(name)) snap(name + "_f" + t);   // every frame, for the animated GIFs (-Dseq=act_ROAR,...)
        }
    }

    static void run(String name, int ticks, int snapAt) {
        phase = name;
        for (int t = 0; t < ticks; t++) {
            tick();
            if (t == snapAt) snap(name);
            if (SEQ.contains(name)) snap(name + "_f" + t);
        }
    }

    static void tick() {
        rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
        rex.y += rise + climbRate; rise = 0;
        rex.yBodyRot += turnRate;
        float yaw = rex.yBodyRot * (float) Math.PI / 180F;
        rex.x += -Math.sin(yaw) * speed;
        rex.z += Math.cos(yaw) * speed;
        rex.tickCount++;
        float d = (float) Math.sqrt((rex.x - rex.xo) * (rex.x - rex.xo) + (rex.z - rex.zo) * (rex.z - rex.zo)) / (rex.baby ? IndominusRex.BABY_SCALE : 1.0F);
        groundO = ground;
        ground += (d - ground) * com.prehistoricreborn.entity.anim.LeptictidiumHop.EASE;
        hopPhaseO = hopPhase;
        hopPhase += d / com.prehistoricreborn.entity.anim.LeptictidiumHop.length(ground);
        rex.updateAnimations();
        rex.getAnimState().setLegHeights(ikL, ikR);
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void pose(float pt) {
        poser.pose(rex.getAnimState(), pt, upright, snuffle, drum, hopPhaseO + (hopPhase - hopPhaseO) * pt, groundO + (ground - groundO) * pt,
                rex.tickCount + pt);
    }

    /** The entity eases its synced flags into blends (Leptictidium#tick: 0.12 a tick): the same here. */
    static void easeUp(String name, float to) {
        phase = name;
        for (int t = 0; t < 12; t++) { upright += Math.signum(to - upright) * Math.min(0.12F, Math.abs(to - upright)); tick(); }
    }

    static void easeSnuffle(String name, float to) {
        phase = name;
        for (int t = 0; t < 12; t++) { snuffle += Math.signum(to - snuffle) * Math.min(0.12F, Math.abs(to - snuffle)); tick(); }
    }

    static void easeDrum(String name, float to) {
        phase = name;
        for (int t = 0; t < 12; t++) { drum += Math.signum(to - drum) * Math.min(0.12F, Math.abs(to - drum)); tick(); }
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, 0);
        pose(pt);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < (p.name.startsWith("eyelid") ? 0.04F : 0.5F) || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.0F)));
                if (bad && problems++ < 20) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name + " phase " + phase);
            }
            float[] prev = last.get(p);
            if (prev != null) {
                for (int i = 3; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    jumpByPhase.merge(phase, d, Math::max);
                    if (d > worstJump) { worstJump = d; worstWhere = p.name + " in " + phase; }
                }
            }
            last.put(p, v);
        }
    }

    static void snap(String name) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, headYaw, 0);
        pose(0.5F);
        json.append('"').append(name).append("\":{");
        for (ModelPart p : parts) {
            json.append('"').append(p.name).append("\":[")
                .append(p.x).append(',').append(p.y).append(',').append(p.z).append(',')
                .append(p.xRot).append(',').append(p.yRot).append(',').append(p.zRot).append(',')
                .append(p.xScale).append(',').append(p.yScale).append(',').append(p.zScale).append("],");
        }
        json.setLength(json.length() - 1);
        json.append("},");
    }

    /** On all fours: how far above the ground (model px; 0 = the ground, under the feet) the hands come over a stride. */
    static void crawlHands() {
        java.util.Map<ModelPart, ModelPart> par = new java.util.IdentityHashMap<>();
        link(model.root(), par);
        for (int t = 0; t < 40; t++) {
            tick();
            model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, 0, 0);
            pose(0.5F);
            float ground = Math.max(world(model.leftFoot, par, 0, 3.0F, 0)[1], world(model.rightFoot, par, 0, 3.0F, 0)[1]);
            for (ModelPart h : new ModelPart[] {model.leftHand, model.rightHand}) {
                float y = ground - world(h, par, 0, 3.75F, 0)[1];      // the fingertips (the hand is ~1.75 + 2 px long)
                if (y < handLow) { handLow = y; handWhere = "tick " + t; }
                handHigh = Math.max(handHigh, y);
            }
        }
    }

    static void link(ModelPart p, java.util.Map<ModelPart, ModelPart> par) {
        for (ModelPart c : p.children.values()) { par.put(c, p); link(c, par); }
    }

    /** A point (local px) of a part in model space, composing every ancestor's translate + ZYX rotation + scale. */
    static float[] world(ModelPart part, java.util.Map<ModelPart, ModelPart> par, float lx, float ly, float lz) {
        java.util.List<ModelPart> chain = new java.util.ArrayList<>();
        for (ModelPart p = part; p != null; p = par.get(p)) chain.add(0, p);
        double[][] m = LeptictidiumSlipTest.identity();
        for (ModelPart p : chain) {
            m = LeptictidiumSlipTest.mul(m, LeptictidiumSlipTest.translate(p.x, p.y, p.z));
            m = LeptictidiumSlipTest.mul(m, LeptictidiumSlipTest.rotZ(p.zRot));
            m = LeptictidiumSlipTest.mul(m, LeptictidiumSlipTest.rotY(p.yRot));
            m = LeptictidiumSlipTest.mul(m, LeptictidiumSlipTest.rotX(p.xRot));
            m = LeptictidiumSlipTest.mul(m, LeptictidiumSlipTest.scale(p.xScale, p.yScale, p.zScale));
        }
        return new float[] {(float) (m[0][0] * lx + m[0][1] * ly + m[0][2] * lz + m[0][3]),
                (float) (m[1][0] * lx + m[1][1] * ly + m[1][2] * lz + m[1][3]), (float) (m[2][0] * lx + m[2][1] * ly + m[2][2] * lz + m[2][3])};
    }
}
