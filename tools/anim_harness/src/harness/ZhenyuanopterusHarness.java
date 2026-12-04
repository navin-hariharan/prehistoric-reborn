package harness;

import com.prehistoricreborn.client.model.ZhenyuanopterusModel;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchPose;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL ZhenyuanopterusModel (the boreopterid lake fisher: knuckle-walking on its folded wings, the fishing stance and the
 * sideways sweep of the needle-toothed jaws, floating on the water, the quad launch from land and water, flight, the snatch) +
 * ZhenyuanopterusPoser + IndominusAnimState through every behaviour, 3 render frames per tick,
 * validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops).
 */
public class ZhenyuanopterusHarness {
    /** The model with the poser on top (its floating pose), for the shared swim test (SwimHarness). */
    public static final class Posed extends ZhenyuanopterusModel<IndominusRex> {
        final com.prehistoricreborn.client.model.ZhenyuanopterusPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new com.prehistoricreborn.client.model.ZhenyuanopterusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            this.poser.pose(e.getAnimState(), pt, 0.0F, 0.0F, false, ageInTicks, null);
        }
    }

    static IndominusRex rex = newZhen();
    static IndominusRex newZhen() { IndominusRex r = new IndominusRex(); r.knuckle = true; return r; }
    static ZhenyuanopterusModel<IndominusRex> model;
    static com.prehistoricreborn.client.model.ZhenyuanopterusPoser poser;
    static float wade, sweep, sweepO; static boolean sweepLeft;
    static List<ModelPart> parts;
    static Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json = new StringBuilder("{");
    static final java.util.Set<String> SEQ = new java.util.HashSet<>(java.util.Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump; static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, ikL, ikR;
    static double rise, climbRate;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();
    static final Map<String, String> jumpPartByPhase = new HashMap<>();

    public static void main(String[] a) throws Exception {
        model = new ZhenyuanopterusModel<>(ZhenyuanopterusModel.createBodyLayer().bakeRoot());
        poser = new com.prehistoricreborn.client.model.ZhenyuanopterusPoser(model);
        parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        run("idle", 120, 100);
        // the fishing stance (wading): the neck lowered, the snout in the water; then the sweeps - right to left, left to
        // right - the jaws snapping shut at 18/26, and back to the stance; and up out of it
        for (int i = 1; i <= 12; i++) { wade = i / 12F; run("wade_in", 1, -1); }
        run("wade", 40, 30);
        sweepSeq("sweep_rl", true);
        run("wade_between", 20, -1);
        sweepSeq("sweep_lr", false);
        for (int i = 11; i >= 0; i--) { wade = i / 12F; run("wade_out", 1, -1); }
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
        // on the water like a duck: settle, float still, paddle along, fish from the water (the stance and a sweep), and the
        // quad launch off the water
        rex.water = true; rex.fluid = 3.0; rex.ground = false; rex.style = com.prehistoricreborn.entity.swim.SwimStyle.FLIER;
        run("float_settle", 30, -1); run("float", 60, 50);
        speed = 0.06F; run("float_paddle", 60, 50); speed = 0;
        for (int i = 1; i <= 12; i++) { wade = i / 12F; run("float_fish_in", 1, -1); }
        run("float_fish", 30, 20);
        sweepSeq("float_sweep", true);
        for (int i = 11; i >= 0; i--) { wade = i / 12F; run("float_fish_out", 1, -1); }
        action(IndominusAction.POUNCE, "water_launch");
        rex.water = false; rex.fluid = 0; rex.ground = true; run("float_off", 30, -1);
        // swimming: into deep water, tread water, swim forward and turn, back out onto land
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0; run("swim_tread", 60, 50);
        speed = 0.08F; run("swim", 60, 50); turnRate = 4F; run("swim_turn", 30, 20); turnRate = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = 0.13F; run("swim_exit", 40, 35); speed = 0;
        // (no wall climbing: the Zhenyuanopterus never climbs - the Scorpios-only climb pose would wind its folded wing fingers past a full turn)
        // holding prey up in the hand (Distortus), then letting go
        rex.holding = true; run("hold", 40, 30); rex.holding = false; run("hold_off", 20, -1);
        // prey clamped in the jaws and shaken (Vastatosaurus rex), then dropped
        rex.jaws = true; rex.holding = true; run("jaw_hold", 60, 30); rex.holding = false; run("jaw_hold_off", 20, -1); rex.jaws = false;
        // knuckle-walking (Distortus): the big arms walk with the legs
        rex.knuckle = true; speed = 0.13F; run("knuckle_walk", 60, 50); speed = 0.3F; run("knuckle_run", 40, 30); speed = 0; rex.knuckle = true;
        run("knuckle_off", 20, -1);
        // Indoraptor: the deep, low stalk (arms held out), crouched low walking indoors, a door opened with the claws
        rex.lowStalker = true;
        rex.stalking = true; speed = 0.07F; run("low_stalk", 70, 60); speed = 0; run("low_stalk_still", 40, 30); rex.stalking = false;
        rex.low = true; speed = 0.13F; run("crouched_indoors", 50, 40);
        speed = 0; action(IndominusAction.DOOR_OPEN, "door_open_low"); rex.low = false; run("low_off", 30, -1);
        // playing dead: collapse, lie there, then spring up and bite
        rex.feigning = true; run("feign_collapse", 60, 40); run("feign_still", 80, 60);
        rex.feigning = false; action(IndominusAction.BITE, "feign_spring_bite"); run("feign_off", 20, -1);
        rex.stalking = true; action(IndominusAction.REACH, "reach_stalking"); action(IndominusAction.CLAW_TAP, "claw_tap_stalking");
        rex.stalking = false; rex.lowStalker = false; run("indo_settle", 30, -1);
        // Dilophosaurus: the frill fans out and folds away; the display and the spit, frill flared
        rex.frill = true; run("frill_out", 30, 20); action(IndominusAction.FRILL_DISPLAY, "frill_display");
        action(IndominusAction.SPIT, "spit_flared"); rex.frill = false; run("frill_fold", 40, 30);
        action(IndominusAction.SPIT, "spit_folded"); run("dilo_settle", 30, -1);
        // flight: the quad launch, flap, climb, glide, the dive, and land
        rex.flying = true; rex.ground = false; speed = 0.3F; run("takeoff", 20, 10); run("fly", 60, 50); cycle("fly", 30);
        climbRate = 0.12; run("fly_climb", 30, 20); climbRate = 0;
        rex.gliding = true; run("glide", 60, 50); turnRate = 4F; run("glide_turn", 30, 20); turnRate = 0;
        rex.gliding = false; rex.diving = true; speed = 0.45F; run("dive", 30, 20);
        action(IndominusAction.POUNCE, "dive_strike"); rex.diving = false;
        // the snatch (SnatchAnimator via the Zhenyuanopterus' poser: a fish held in the needle teeth): climbing over the quarry, the dive (feet / beak reaching), the grab
        // (the braking flare, the grip closing), laden flight (each grip, light and heavy load; a struggle), the drop, watching
        // the fall, coming down to land at the kill, and feeding on it (tearing, swallowing)
        rex.diving = false; rex.gliding = false; speed = 0.3F;
        SnatchSeq.beak = true; SnatchSeq.phase = SnatchPhase.STALK; climbRate = 0.05; run("snatch_stalk_beak", 30, -1); climbRate = 0;
        rex.diving = true; speed = 0.45F; SnatchSeq.phase = SnatchPhase.DIVE; run("snatch_dive_beak", 24, 18);
        rex.diving = false; speed = 0.2F; SnatchSeq.holding = true; SnatchSeq.load = 0.45F; SnatchSeq.phase = SnatchPhase.GRAB;
        run("snatch_grab_beak", 6, 3); run("snatch_grab_close_beak", SnatchPose.GRAB_TICKS - 6, 3);
        SnatchSeq.phase = SnatchPhase.CARRY; speed = 0.22F; climbRate = 0.1; run("carry_beak", 50, 40); cycle("carry_beak", 24);
        SnatchSeq.struck = true; run("carry_struggle_beak", 12, 2); climbRate = 0;
        SnatchSeq.holding = false; SnatchSeq.phase = SnatchPhase.DROP; speed = 0.25F; run("snatch_drop_beak", SnatchPose.DROP_TICKS, 3);
        SnatchSeq.phase = SnatchPhase.WATCH; rex.gliding = true; turnRate = 4F; run("snatch_watch_beak", 30, 20); turnRate = 0; rex.gliding = false;
        SnatchSeq.phase = SnatchPhase.DESCEND; climbRate = -0.15; run("snatch_descend", 30, 20);
        SnatchSeq.near = true; speed = 0.12F; run("snatch_land", 14, 8); climbRate = 0; SnatchSeq.near = false;
        rex.flying = false; rex.ground = true; speed = 0; SnatchSeq.phase = SnatchPhase.FEED; state(IndominusState.FEED);
        run("snatch_feed_in", 10, -1);
        run("snatch_feed", 3 * SnatchPose.TEAR_TICKS - 10, -1);
        phase = "snatch_feed_cycle";
        for (int c = 0; c < 3; c++) { for (int t = 0; t < SnatchPose.TEAR_TICKS; t++) { tick(); if (t == 5) snap("feed_dip_" + c); if (t == 12) snap("feed_pull_" + c); if (t == 15) snap("feed_shake_" + c); } }
        SnatchSeq.phase = SnatchPhase.NONE; state(IndominusState.IDLE); run("snatch_feed_out", 40, -1);
        rex.flying = true; rex.ground = false; speed = 0.3F; run("snatch_retakeoff", 20, -1);
        SnatchSeq.beak = true; SnatchSeq.phase = SnatchPhase.STALK; climbRate = 0.05; run("snatch_stalk_beak_heavy", 30, -1); climbRate = 0;
        rex.diving = true; speed = 0.45F; SnatchSeq.phase = SnatchPhase.DIVE; run("snatch_dive_beak_heavy", 24, 18);
        rex.diving = false; speed = 0.2F; SnatchSeq.holding = true; SnatchSeq.load = 0.85F; SnatchSeq.phase = SnatchPhase.GRAB;
        run("snatch_grab_beak_heavy", 6, 3); run("snatch_grab_close_beak_heavy", SnatchPose.GRAB_TICKS - 6, 3);
        SnatchSeq.phase = SnatchPhase.CARRY; speed = 0.22F; climbRate = 0.1; run("carry_beak_heavy", 50, 40); cycle("carry_beak_heavy", 24);
        SnatchSeq.struck = true; run("carry_struggle_beak_heavy", 12, 2); climbRate = 0;
        SnatchSeq.holding = false; SnatchSeq.phase = SnatchPhase.DROP; speed = 0.25F; run("snatch_drop_beak_heavy", SnatchPose.DROP_TICKS, 3);
        SnatchSeq.phase = SnatchPhase.WATCH; rex.gliding = true; turnRate = 4F; run("snatch_watch_beak_heavy", 30, 20); turnRate = 0; rex.gliding = false;
        SnatchSeq.phase = SnatchPhase.NONE; run("snatch_off", 20, -1);
        rex.flying = false; rex.ground = true; speed = 0.1F; run("land", 30, 20); speed = 0; run("fold_wings", 40, 30);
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
        rex = newZhen(); rex.baby = true; rex.crest = 0.35F; last.clear(); SnatchSeq.reset(); wade = 0;
        run("baby_idle", 60, 50);
        speed = 0.05F; run("baby_walk", 40, 30);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_zhenyuanopterus.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f (%s)%n", e.getKey(), e.getValue(), jumpPartByPhase.get(e.getKey())));
    }

    static void state(IndominusState s) { rex.state = s; }

    /** One sweep of the jaws (Zhenyuanopterus.SWEEP_TICKS = 26 ticks, the snap at 18), snapped at the start, the far side
     *  (the swing), just before the snap and the toss after it. */
    static void sweepSeq(String name, boolean left) {
        phase = name; sweepLeft = left;
        sweep = 0F;
        for (int t = 1; t <= 26; t++) {
            sweepO = sweep; sweep = t / 26F;          // (the renderer lerps the client's sweep progress the same way)
            tick();
            if (t == 4) snap(name + "_out");
            if (t == 11) snap(name);
            if (t == 17) snap(name + "_snap");
            if (t == 22) snap(name + "_toss");
            if (SEQ.contains(name)) snap(name + "_f" + t);
        }
        sweep = 0; sweepO = 0;
    }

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
        rex.updateAnimations();
        rex.getAnimState().setLegHeights(ikL, ikR);
        rex.getAnimState().tick();
        SnatchSeq.tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, 0);
        poser.pose(rex.getAnimState(), pt, wade, sweep > 0F ? sweepO + (sweep - sweepO) * pt : 0F, sweepLeft, rex.tickCount + pt, SnatchSeq.sp);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < (p.name.startsWith("eyelid") ? 0.04F : 0.1F) || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.0F)));   // (the wing membranes gather up to 12 %)
                if (bad && problems++ < 20) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name + " phase " + phase);
            }
            float[] prev = last.get(p);
            if (prev != null) {
                for (int i = 3; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    if (d > jumpByPhase.getOrDefault(phase, 0F)) jumpPartByPhase.put(phase, p.name);
                    jumpByPhase.merge(phase, d, Math::max);
                    if (d > worstJump) { worstJump = d; worstWhere = p.name + " in " + phase; }
                }
            }
            last.put(p, v);
        }
    }

    static void snap(String name) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, headYaw, 0);
        poser.pose(rex.getAnimState(), 0.5F, wade, sweep > 0F ? sweepO + (sweep - sweepO) * 0.5F : 0F, sweepLeft, rex.tickCount + 0.5F, SnatchSeq.sp);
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
}
