package harness;

import com.prehistoricreborn.client.model.TropeognathusModel;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchPose;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL TropeognathusModel (the ornithocheirid sea soarer: knuckle-walking on its folded wings, the quad launch, soaring, skim-fishing, the lek display and the crest duel) + IndominusAnimState through every behaviour, 3 render frames per tick,
 * validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops).
 */
public class TropeognathusHarness {
    static IndominusRex rex = newTropeo();
    static IndominusRex newTropeo() { IndominusRex r = new IndominusRex(); r.knuckle = true; return r; }
    static TropeognathusModel<IndominusRex> model;
    static com.prehistoricreborn.client.model.TropeognathusPoser poser;
    static float display, slap, skim;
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

    public static void main(String[] a) throws Exception {
        model = new TropeognathusModel<>(TropeognathusModel.createBodyLayer().bakeRoot());
        poser = new com.prehistoricreborn.client.model.TropeognathusPoser(model);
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
        state(IndominusState.THREAT); run("threat", 60, 50);
        // the lek display (TropeognathusPoser): drawn up, head tossing, jaws clapping, wings mantled; and back down
        for (int i = 1; i <= 12; i++) { display = i / 12F; run("display_in", 1, -1); }
        run("display", 60, 40);
        // the crest duel: the head swings, keels first, and back (the client smooths the slap flag: 0.2 / tick)
        for (int n = 0; n < 4; n++) {
            phase = "crest_slap";
            for (int t = 0; t < 26; t++) {
                slap = t < 12 ? Math.min(1F, slap + 0.2F) : Math.max(0F, slap - 0.2F);
                tick();
                if (n == 1 && t == 7) snap("crest_slap");
                if (SEQ.contains("crest_slap")) snap("crest_slap_f" + (n * 26 + t));
            }
        }
        slap = 0;
        for (int i = 11; i >= 0; i--) { display = i / 12F; run("display_out", 1, -1); }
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
        // swimming: into deep water, tread water, swim forward and turn, back out onto land
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0; run("swim_tread", 60, 50);
        speed = 0.08F; run("swim", 60, 50); turnRate = 4F; run("swim_turn", 30, 20); turnRate = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = 0.13F; run("swim_exit", 40, 35); speed = 0;
        // (no wall climbing: the Tropeognathus never climbs - the Scorpios-only climb pose would wind its folded wing fingers past a full turn)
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
        // Tropeognathus (the Pteranodon recipe): take off, flap, climb, glide, the dive, and land
        rex.flying = true; rex.ground = false; speed = 0.3F; run("takeoff", 20, 10); run("fly", 60, 50); cycle("fly", 30);
        climbRate = 0.12; run("fly_climb", 30, 20); climbRate = 0;
        rex.gliding = true; run("glide", 60, 50); turnRate = 4F; run("glide_turn", 30, 20); turnRate = 0;
        // skim-fishing (TropeognathusPoser): down to the water, the jaws open, the chin keel cutting the surface; a catch
        // (the swallow), up again; the client smooths the skim flag (0.07 / tick)
        rex.gliding = true; speed = 0.35F; climbRate = -0.1;
        for (int i = 0; i < 15; i++) { skim = Math.min(1F, skim + 0.07F); run("skim_in", 1, -1); }
        climbRate = 0; run("skim", 60, 40); turnRate = 2F; run("skim_turn", 20, 10); turnRate = 0;
        action(IndominusAction.SWALLOW, "skim_catch");
        climbRate = 0.12;
        for (int i = 0; i < 15; i++) { skim = Math.max(0F, skim - 0.07F); run("skim_out", 1, -1); }
        climbRate = 0; skim = 0; run("skim_off", 20, -1);
        rex.gliding = false; rex.diving = true; speed = 0.45F; run("dive", 30, 20);
        action(IndominusAction.POUNCE, "dive_strike"); rex.diving = false;
        // the snatch (SnatchAnimator via the Tropeognathus poser): climbing over the quarry, the dive (feet / beak reaching), the grab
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
        rex = newTropeo(); rex.baby = true; last.clear(); SnatchSeq.reset();
        run("baby_idle", 60, 50);
        speed = 0.05F; run("baby_walk", 40, 30);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_tropeo.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
        System.out.println("its own poses (TropeognathusPoser), largest jump:");
        for (String ph : new String[]{"display_in", "display", "crest_slap", "display_out", "skim_in", "skim", "skim_turn", "skim_catch", "skim_out", "act_GROOM"}) {
            System.out.printf("  %-22s %.3f%n", ph, jumpByPhase.getOrDefault(ph, -1F));
        }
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
        rex.updateAnimations();
        rex.getAnimState().setLegHeights(ikL, ikR);
        rex.getAnimState().tick();
        SnatchSeq.tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, 0);
        poser.pose(rex.getAnimState(), pt, display, slap, 1.0F, skim, rex.tickCount + pt, SnatchSeq.sp);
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
                    jumpByPhase.merge(phase, d, Math::max);
                    if (d > worstJump) { worstJump = d; worstWhere = p.name + " in " + phase; }
                }
            }
            last.put(p, v);
        }
    }

    static void snap(String name) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, headYaw, 0);
        poser.pose(rex.getAnimState(), 0.5F, display, slap, 1.0F, skim, rex.tickCount + 0.5F, SnatchSeq.sp);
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
