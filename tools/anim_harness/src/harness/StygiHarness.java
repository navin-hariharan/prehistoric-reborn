package harness;

import com.prehistoricreborn.client.model.StygimolochModel;
import com.prehistoricreborn.client.model.StygimolochPoser;
import com.prehistoricreborn.entity.anim.PachyRamAnim;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL StygimolochModel + IndominusAnimState through every behaviour, 3 render frames per tick,
 * validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops). The model is drawn as
 * StygimolochRenderer draws it: with StygimolochPoser on top, which plays the barrier sequence (listening,
 * sizing up, pawing, backing up, the charge, the impact, the head shake, smashing through, nudging a door open) - those
 * phases also check that the planted feet stay exactly where the shared animation put them (the poser's leg IK) and
 * that the pawing foot never goes into the ground.
 */
public class StygiHarness {
    /** The generated model with the Stygimoloch' own poses on top, as StygimolochRenderer draws it. */
    public static final class Posed extends StygimolochModel<IndominusRex> {
        final StygimolochPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new StygimolochPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            this.poser.pose(ram, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
            this.poser.display(displayW * (1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead)), ageInTicks);
            if (ram.active()) {
                lockErr = Math.max(lockErr, this.poser.lastLockError);
                lockByPhase.merge(phase, this.poser.lastLockError, Math::max);
            }
        }
    }

    static IndominusRex rex = new IndominusRex();
    static PachyRamAnim ram = new PachyRamAnim();
    static byte ramPacked;
    static float lockErr, pawDepth = -1e9F, displayW;
    static final Map<String, Float> lockByPhase = new LinkedHashMap<>();
    static StygimolochModel<IndominusRex> model;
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
        model = new Posed(StygimolochModel.createBodyLayer().bakeRoot());
        StygiSlipTest.parent.clear();
        StygiSlipTest.link(model.root());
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
        barrierSequence();

        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 35; run("alert_listen", 60, 50); headYaw = 0;
        rex.alert = 0F; state(IndominusState.IDLE); action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        // a small pet peering at something: the head cocked right over, one side then the other
        rex.peering = 1F; run("peer", 160, 60); rex.peering = 0F; run("peer_off", 40, -1);
        state(IndominusState.THREAT); run("threat", 60, 50);
        // the crown display (StygimolochPoser.display): eased in as the renderer does, held, eased out - while threatening
        for (int i = 1; i <= 10; i++) { displayW = i / 10F; run("display_in", 1, -1); }
        run("crown_display", 90, 60);
        speed = 0.13F; run("crown_display_walk", 40, 30); speed = 0;
        for (int i = 9; i >= 0; i--) { displayW = i / 10F; run("display_out", 1, -1); }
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
        rex = new IndominusRex(); rex.baby = true; last.clear();
        run("baby_idle", 60, 50);
        speed = 0.05F; run("baby_walk", 40, 30);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_stygi.json")) { w.write(json.toString()); }
        System.out.printf("barrier sequence: planted feet held to %.3f px (worst phase: %s); pawing foot lowest %.3f px above the ground%n",
                lockErr, lockByPhase.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("-"), -pawDepth);
        if (lockErr > 0.35F) { problems++; System.out.println("BAD: a planted foot moved " + lockErr + " px during the barrier sequence"); }
        if (pawDepth > 0.25F) { problems++; System.out.println("BAD: the pawing foot went " + pawDepth + " px into the ground"); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
    }

    static void ramPhase(int phase, int strength) { ramPacked = PachyRamAnim.pack(phase, strength); }

    /** The barrier sequence (StygimolochPoser), as PachycephalosaurusBarrierGoal plays it. */
    static void barrierSequence() {
        // a bell rings: it listens, head up and cocked (the head turned toward the sound)
        ramPhase(PachyRamAnim.LISTEN, 0); headYaw = 30; run("ram_listen", PachyRamAnim.LISTEN_TICKS, 4); headYaw = 0;
        // to the door: sizing it up, pawing the ground
        ramPhase(PachyRamAnim.SIZE_UP, 0); run("ram_size_up", PachyRamAnim.SIZE_UP_TICKS, 14);
        ramPhase(PachyRamAnim.PAW, 0); pawRun("ram_paw", PachyRamAnim.PAW_TICKS);
        for (int hit = 0; hit < 3; hit++) {
            ramPhase(PachyRamAnim.BACK_UP, 0); speed = -0.085F; run(hit == 0 ? "ram_back_up" : "ram_back_up" + hit, 30, 20);
            for (int i = 1; i <= 4; i++) { speed = -0.085F * (4 - i) / 4F; run("ram_back_stop", 1, -1); }
            ramPhase(PachyRamAnim.CHARGE, 0); rex.charging = true;
            for (int i = 1; i <= 8; i++) { speed = 0.42F * i / 8F; run(hit == 0 && i == 8 ? "ram_charge" : "ram_charge_run", 1, i == 8 ? 0 : -1); }
            rex.charging = false;
            if (hit < 2) {
                // the door holds: the impact (pushed back a little), then the head shake
                ramPhase(PachyRamAnim.IMPACT, hit == 0 ? PachyRamAnim.MEDIUM : PachyRamAnim.HEAVY);
                String n = hit == 0 ? "ram_impact" : "ram_impact_heavy";
                for (int t = 0; t < PachyRamAnim.IMPACT_TICKS; t++) {
                    speed = t < 1 ? 0F : -0.14F * (float) Math.pow(0.7, t);
                    run(n, 1, -1);
                    if (t == 1) snap(n);
                    if (t == 4) snap(n + "_recoil");
                }
                speed = 0;
                ramPhase(PachyRamAnim.DAZED, 0); run(hit == 0 ? "ram_dazed" : "ram_dazed2", PachyRamAnim.DAZED_TICKS, 6);
            } else {
                // the door gives way: lurching through, the head toss
                ramPhase(PachyRamAnim.SMASH, PachyRamAnim.MEDIUM);
                for (int t = 0; t < PachyRamAnim.SMASH_TICKS; t++) {
                    speed = 0.2F * (float) Math.pow(0.8, t);
                    run("ram_smash", 1, -1);
                    if (t == 2) snap("ram_smash");
                    if (t == 9) snap("ram_toss");
                }
                speed = 0;
                // then it barges in through the doorway: the lunge off the mark, then head low, a steady drive
                ramPhase(PachyRamAnim.BARGE, PachyRamAnim.MEDIUM);
                for (int t = 0; t < 26; t++) {
                    speed = t < 5 ? 0.11F + 0.02F * t : 0.19F;
                    run(t < PachyRamAnim.BARGE_LUNGE ? "ram_barge_lunge" : "ram_barge", 1, -1);
                    if (t == 3) snap("ram_barge_lunge");
                    if (t == 16) snap("ram_barge");
                }
                // inside: the chase goes on (the barge fades into the ordinary run)
                ramPhase(PachyRamAnim.NONE, 0); speed = 0.3F; run("ram_barge_to_chase", 20, -1);
                for (int i = 0; i < 8; i++) { speed *= 0.7F; run("ram_barge_to_chase", 1, -1); }
                speed = 0;
            }
        }
        ramPhase(PachyRamAnim.NONE, 0); run("ram_off", 40, -1);
        // mobGriefing off: nudging the door open, then in through it
        ramPhase(PachyRamAnim.NUDGE, 0); run("ram_nudge", PachyRamAnim.NUDGE_TICKS, PachyRamAnim.NUDGE_OPEN_TICK - 1);
        ramPhase(PachyRamAnim.BARGE, 0);
        for (int t = 0; t < 18; t++) { speed = t < 5 ? 0.11F + 0.02F * t : 0.19F; run("ram_nudge_barge", 1, -1); }
        ramPhase(PachyRamAnim.NONE, 0); speed = 0.13F; run("ram_nudge_off", 16, -1);
        for (int i = 0; i < 8; i++) { speed *= 0.7F; run("ram_nudge_off", 1, -1); }
        speed = 0; run("ram_nudge_settle", 20, -1);
        // phases cut short (fades): listening interrupted by sizing up, pawing cut by the charge
        ramPhase(PachyRamAnim.LISTEN, 0); run("ram_cut_listen", 8, -1);
        ramPhase(PachyRamAnim.SIZE_UP, 0); run("ram_cut_size_up", 5, -1);
        ramPhase(PachyRamAnim.PAW, 0); run("ram_cut_paw", 9, -1);
        ramPhase(PachyRamAnim.IMPACT, PachyRamAnim.LIGHT); run("ram_cut_impact", 4, -1);
        ramPhase(PachyRamAnim.BARGE, 0); run("ram_cut_barge", 3, -1);         // a barge cut off at once (held up in the doorway)
        ramPhase(PachyRamAnim.NONE, 0); run("ram_cut_off", 40, -1);
    }

    /** Pawing: also checks the scraping foot never goes into the ground (it may only rise above the planted one). */
    static void pawRun(String name, int ticks) {
        phase = name;
        for (int t = 0; t < ticks; t++) {
            tick();
            for (int f = 0; f < 3; f++) {
                model.setupAnim(rex, 0, 0, rex.tickCount + f / 3.0F, headYaw, 0);
                float yl = StygiSlipTest.world(((Posed) model).leftFoot)[1];
                float yr = StygiSlipTest.world(((Posed) model).rightFoot)[1];
                pawDepth = Math.max(pawDepth, yr - yl);
            }
            if (t == 5) snap(name + "_lift");
            if (t == 8) snap(name + "_reach");
            if (t == 12) snap(name);
            if (t == 15) snap(name + "_kick");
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
        ram.tick(ramPacked);
        rex.getAnimState().setLegHeights(ikL, ikR);
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, 0);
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
