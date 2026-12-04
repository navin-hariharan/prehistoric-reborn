package harness;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.entity.marine.SwimAnim;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives a REAL swimmer-rig model (generated from MarineModel.java.tpl, with its poser if it has one) through the
 * swimmer's whole repertoire, 3 render frames per tick, with IndominusAnimState AND the swimmer's own SwimAnim fed
 * from simulated 3-D motion (speed eased like the water's drag, the body's pitch turned at a limited rate like
 * MarineMoveControl does):
 * <ul>
 *   <li>swimming: hover, cruise, swim, sprint (+ cycle snapshots), banked turns, the glide, stopping, the turn on the
 *       spot (C-bend), the climb and the dive (pitched), breathing at the surface (the blow);</li>
 *   <li>states and every action, holding prey, stranding, death, a baby;</li>
 *   <li>the hunt, phase by phase (MarinePhase as the server sends it): stalk, the dive, the charge up from below, the
 *       strike (GRAB / BITE), the drag under with the death roll, the boat ram, the full leap, the lunge onto the bank
 *       and the slide back with the catch.</li>
 * </ul>
 * Every part transform is validated (finite, bounded); frame-to-frame rotation jumps are measured per phase, and any
 * jump above POP_LIMIT (outside the deliberately instant jaw snap of a bite) is a problem: no pops.
 * Snapshots (poses_*.json) carry the renderer's body pitch on the root part, about the middle of the body, so the
 * documentation renders show a dive or a charge as the game draws it.
 */
public class SwimmerHarness {
    /** The largest rotation change allowed between two render frames (1/3 tick), radians. */
    static final float POP_LIMIT = 0.2F;

    /** The stand-in entity: the test double plus the swimmer's own animation state. */
    static final class Stub extends IndominusRex implements SwimAnim.Holder {
        final SwimAnim swim = new SwimAnim();
        MarinePhase phase = MarinePhase.NONE;
        float pitch, size = 1.6F;
        boolean surface;

        @Override
        public SwimAnim swimAnim() {
            return this.swim;
        }

        @Override
        public float sizeScale() {
            return this.size * (this.baby ? 0.25F : 1.0F);
        }
    }

    final HierarchicalModel<IndominusRex> model;
    final String out;
    final float adultSize, pivot;
    final boolean seizes;
    Stub rex;
    List<ModelPart> parts;
    ModelPart rootPart;
    final Map<ModelPart, float[]> last = new IdentityHashMap<>();
    final StringBuilder json = new StringBuilder("{");
    final Set<String> seq = new HashSet<>(Arrays.asList(System.getProperty("seq", "").split(",")));
    int frames, problems, pops;
    float worstJump;
    String worstWhere = "";
    String phase = "";
    float speed, speedTarget, speedRate = 0.1F, turnRate, headYaw, headYawShown, headYawO, pitchTarget, pitchRate = 4.5F;
    double rise;
    final Map<String, Float> jumpByPhase = new LinkedHashMap<>();
    final Map<String, String> jumpPart = new HashMap<>();

    SwimmerHarness(HierarchicalModel<IndominusRex> model, String out, float size, float pivot, boolean seizes) {
        this.model = model;
        this.out = out;
        this.adultSize = size;
        this.pivot = pivot;
        this.seizes = seizes;
    }

    void run() throws Exception {
        this.parts = this.model.root().getAllParts().toList();
        for (ModelPart p : this.parts) if (p.name.equals("root")) this.rootPart = p;
        System.out.println("parts baked: " + this.parts.size());
        this.rex = this.fresh(false);

        // ---------------------------------------------------------------- swimming
        this.go("idle", 120, 100);
        this.speedTo(0.2F); this.go("cruise", 80, 70); this.cycle("cruise", 40);
        this.speedTo(0.32F); this.go("swim", 60, 50); this.cycle("swim", 30);
        this.speedTo(0.5F); this.go("chase", 60, 50); this.cycle("chase", 24);
        this.turnRate = 5F; this.go("chase_turn", 24, 16); this.turnRate = -5F; this.go("chase_turn_back", 30, 20); this.turnRate = 0;
        // the glide: the tail stops, it coasts (the water's drag slows it)
        this.speedTarget = 0; this.speedRate = 0.03F; this.go("glide", 40, 14); this.speedRate = 0.1F;
        this.go("stop", 20, -1);
        this.go("hover", 60, 40);
        this.speedTo(0.02F); this.turnRate = 5F; this.go("turn_in_place", 40, 28); this.turnRate = 0; this.speedTo(0);
        this.go("settle", 30, -1);
        // climbing and diving (the body pitched: the renderer's), levelling out
        this.speedTo(0.25F); this.pitchTarget = -55F; this.go("climb", 60, 45); this.pitchTarget = 0; this.go("level_out", 30, -1);
        this.pitchTarget = 50F; this.go("dive", 60, 45); this.pitchTarget = 0; this.go("level_out2", 30, -1);
        // up at the surface to breathe: the blow
        this.speedTo(0.04F); this.rex.surface = true; this.rex.phase = MarinePhase.BREATHE; this.go("breathe", 60, 9);
        this.rex.phase = MarinePhase.NONE; this.go("breathe_after", 30, -1); this.rex.surface = false; this.speedTo(0);
        this.go("under_again", 30, -1);

        // ---------------------------------------------------------------- states and actions
        this.rex.alert = 0.8F; this.state(IndominusState.ALERT); this.headYaw = 35; this.go("alert_listen", 60, 50); this.headYaw = 0;
        this.rex.alert = 0F; this.state(IndominusState.IDLE); this.action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        this.state(IndominusState.THREAT); this.go("threat", 60, 50);
        this.state(IndominusState.SUBMIT); this.speedTo(0.06F); this.go("submit", 60, 50); this.speedTo(0);
        this.state(IndominusState.FEED); this.go("feed", 60, 50); this.action(IndominusAction.TEAR, "act_TEAR"); this.action(IndominusAction.SWALLOW, "act_SWALLOW");
        this.state(IndominusState.REST); this.go("rest", 80, 70);
        this.state(IndominusState.IDLE); this.go("rest_to_idle", 60, -1);
        this.state(IndominusState.SLEEP); this.go("sleep", 140, 130); this.action(IndominusAction.DREAM_TWITCH, "act_DREAM_TWITCH");
        this.state(IndominusState.IDLE); this.rex.getAnimState().start(IndominusAction.GET_UP); this.go("get_up", 50, 10);
        for (IndominusAction act : IndominusAction.values()) {
            if (act == IndominusAction.CALM_SETTLE || act == IndominusAction.TEAR || act == IndominusAction.SWALLOW
                    || act == IndominusAction.DREAM_TWITCH) continue;
            this.action(act, "act_" + act.name());
            this.go("gap", 12, -1);
        }
        this.speedTo(0.4F); this.go("chase2", 30, -1); this.action(IndominusAction.BITE, "chase_bite"); this.speedTo(0); this.go("gap2", 30, -1);
        this.rex.holding = true; this.speedTo(0.2F); this.go("hold", 60, 40); this.action(IndominusAction.SHAKE, "hold_shake");
        this.rex.holding = false; this.speedTo(0); this.go("hold_off", 30, -1);

        // ---------------------------------------------------------------- the hunt: the dive-charge from below
        this.speedTo(0.22F); this.rex.phase = MarinePhase.STALK; this.go("stalk", 50, 40);
        this.rex.phase = MarinePhase.DIVE; this.speedTo(0.3F); this.pitchTarget = 45F; this.pitchRate = 7F; this.go("hunt_dive", 50, 30);
        this.rex.phase = MarinePhase.STALK; this.pitchTarget = 0; this.turnRate = 3F; this.go("hunt_under", 40, -1); this.turnRate = 0;
        this.rex.phase = MarinePhase.CHARGE; this.speedTo(0.65F); this.speedRate = 0.15F; this.pitchTarget = -75F;
        this.go("charge", 26, 8); this.snap("charge_gape");
        if (this.seizes) {
            // the strike from below: seized, then the drag under with the death roll
            this.rex.phase = MarinePhase.NONE; this.action(IndominusAction.GRAB, "strike_grab");
            this.rex.holding = true; this.rex.phase = MarinePhase.DRAG; this.speedTo(0.2F); this.speedRate = 0.1F; this.pitchTarget = 25F;
            this.go("drag", 50, 24); this.snap("drag_roll"); this.action(IndominusAction.SHAKE, "drag_shake"); this.go("drag2", 40, -1);
            this.rex.holding = false; this.rex.phase = MarinePhase.NONE; this.pitchTarget = 0; this.speedTo(0.1F); this.go("drag_release", 40, -1);
        } else {
            this.rex.phase = MarinePhase.NONE; this.action(IndominusAction.BITE, "strike_bite");
            this.speedTo(0.1F); this.speedRate = 0.1F; this.pitchTarget = 0; this.go("strike_after", 40, -1);
        }
        // the boat: the charge up into the hull, the ram
        this.rex.phase = MarinePhase.CHARGE; this.speedTo(0.6F); this.speedRate = 0.15F; this.pitchTarget = -70F; this.go("ram_charge", 20, -1);
        this.rex.phase = MarinePhase.RAM; this.action(IndominusAction.HEADBUTT, "ram");
        this.rex.phase = MarinePhase.NONE; this.speedTo(0.15F); this.speedRate = 0.1F; this.pitchTarget = 20F; this.go("ram_after", 40, -1);
        this.pitchTarget = 0; this.go("ram_level", 30, -1);
        // the full leap out of the water (the breach) and back in
        this.rex.phase = MarinePhase.CHARGE; this.speedTo(0.6F); this.pitchTarget = -60F; this.go("breach_rush", 24, -1);
        this.rex.phase = MarinePhase.NONE;
        this.rex.water = false; this.rex.fluid = 0; this.rex.ground = false; this.rex.flying = true;
        this.rex.getAnimState().start(IndominusAction.POUNCE); this.rex.setAnimation(IndominusAction.POUNCE.animation); this.rex.setAnimationTick(0);
        this.phase = "breach";
        for (int t = 0; t < 22; t++) {
            this.rise = 0.9 - t * 0.08;
            this.pitchTarget = (float) Math.toDegrees(-Math.atan2(this.rise, 0.4));
            this.tick();
            if (t == 4) this.snap("breach_rise");
            if (t == 9) this.snap("breach_strike");
        }
        this.rex.water = true; this.rex.fluid = 3.0; this.rex.flying = false; this.pitchTarget = 20F; this.speedTo(0.2F);
        this.go("breach_splashdown", 30, 5); this.pitchTarget = 0; this.speedTo(0); this.go("breach_settle", 40, -1);
        // the lunge at the water's edge: up to the bank, the surge out onto it, the grab, the slide back in with it
        this.rex.phase = MarinePhase.STALK; this.speedTo(0.18F); this.go("edge_approach", 40, 30); this.speedTo(0); this.go("edge_wait", 20, 10);
        this.rex.phase = MarinePhase.LUNGE; this.speed = 0.55F; this.speedTarget = 0; this.speedRate = 0.15F; this.pitchTarget = -14F;
        this.rex.getAnimState().start(this.seizes ? IndominusAction.GRAB : IndominusAction.BITE);
        IndominusAction strike = this.seizes ? IndominusAction.GRAB : IndominusAction.BITE;
        this.rex.setAnimation(strike.animation); this.rex.setAnimationTick(0);
        this.phase = "lunge";
        for (int t = 0; t < 18; t++) {
            if (t == 6) { this.rex.water = false; this.rex.fluid = 0; this.rex.ground = true; }
            if (t == 5) this.pitchTarget = 10F;
            this.tick();
            if (t == 4) this.snap("lunge_surge");
            if (t == 9) this.snap("lunge_grab");
        }
        this.rex.holding = this.seizes; this.rex.phase = MarinePhase.SLIDE; this.speed = -0.2F; this.speedTarget = -0.2F; this.pitchTarget = 0;
        this.phase = "slide_back";
        for (int t = 0; t < 30; t++) {
            if (t == 14) { this.rex.water = true; this.rex.fluid = 3.0; this.rex.ground = false; }
            this.tick();
            if (t == 8) this.snap("slide_back");
        }
        this.rex.phase = MarinePhase.DRAG; this.speedTo(0.15F); this.go("slide_drag", 40, -1);
        this.rex.holding = false; this.rex.phase = MarinePhase.NONE; this.speedTo(0); this.go("slide_settle", 40, -1);

        // ---------------------------------------------------------------- stranded, death, baby
        this.rex.water = false; this.rex.fluid = 0; this.rex.ground = true; this.go("stranded_in", 30, -1); this.go("stranded", 80, 60);
        this.speedTo(0.05F); this.go("stranded_flop", 40, 30); this.speedTo(0);
        this.rex.water = true; this.rex.fluid = 3.0; this.rex.ground = false; this.go("back_in_water", 40, -1);
        this.speedTo(0.2F); this.pitchTarget = 30F; this.go("death_dive", 20, -1);
        this.phase = "death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            this.rex.deathTime = t;
            this.speedTarget = 0;
            this.tick();
            if (t == 12) this.snap("death_buckle");
            if (t == 30) this.snap("death_collapse");
            if (t == 60) this.snap("death_end");
        }
        this.rex = this.fresh(true);
        this.last.clear();
        this.pitchTarget = 0; this.speed = 0; this.speedTarget = 0;
        this.go("baby_idle", 60, 50);
        this.speedTo(0.08F); this.go("baby_swim", 40, 30);
        this.speedTo(0.16F); this.turnRate = 8F; this.go("baby_turn", 30, 20);

        this.json.setLength(this.json.length() - 1);
        this.json.append("}");
        try (FileWriter w = new FileWriter(this.out)) { w.write(this.json.toString()); }
        System.out.println("frames rendered: " + this.frames + ", problems: " + this.problems + " (pops: " + this.pops + ")");
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", this.worstJump, this.worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        this.jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f  %s%n", e.getKey(), e.getValue(), this.jumpPart.get(e.getKey())));
        if (this.problems > 0) System.exit(1);
    }

    Stub fresh(boolean baby) {
        Stub s = new Stub();
        s.size = this.adultSize;
        s.baby = baby;
        s.water = true;
        s.fluid = 3.0;
        s.ground = false;
        return s;
    }

    void speedTo(float v) {
        this.speedTarget = v;
    }

    void state(IndominusState s) {
        this.rex.state = s;
    }

    void cycle(String name, int ticks) {
        for (int t = 0; t < ticks; t++) {
            this.tick();
            this.snap(name + "_c" + t);
        }
    }

    void action(IndominusAction act, String name) {
        this.rex.getAnimState().start(act);
        if (act.keyframed) {
            this.rex.setAnimation(act.animation);
            this.rex.setAnimationTick(0);
        }
        this.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            this.tick();
            if (t == Math.round(act.duration * 0.45F)) this.snap(name);
            if (this.seq.contains(name)) this.snap(name + "_f" + t);
        }
    }

    void go(String name, int ticks, int snapAt) {
        this.phase = name;
        for (int t = 0; t < ticks; t++) {
            this.tick();
            if (t == snapAt) this.snap(name);
            if (this.seq.contains(name)) this.snap(name + "_f" + t);
        }
    }

    void tick() {
        Stub r = this.rex;
        r.xo = r.x; r.yo = r.y; r.zo = r.z; r.yBodyRotO = r.yBodyRot;
        // the water's drag eases the speed; the body pitches at a limited rate (MarineMoveControl)
        this.speed += (this.speedTarget - this.speed) * this.speedRate;
        float dp = Math.max(-this.pitchRate, Math.min(this.pitchRate, (this.pitchTarget - r.pitch) * 0.3F));
        r.pitch += dp;
        r.yBodyRot += this.turnRate;
        float yaw = (float) Math.toRadians(r.yBodyRot);
        float p = (float) Math.toRadians(r.pitch);
        double h = this.speed * Math.cos(p);
        r.x += -Math.sin(yaw) * h;
        r.z += Math.cos(yaw) * h;
        r.y += -Math.sin(p) * this.speed + this.rise;
        this.rise = 0;
        // the head turns at the look control's rate (the game lerps netHeadYaw between ticks)
        this.headYawO = this.headYawShown;
        this.headYawShown += Math.max(-12F, Math.min(12F, this.headYaw - this.headYawShown));
        r.tickCount++;
        r.updateAnimations();
        r.getAnimState().setLegHeights(0, 0);
        r.getAnimState().tick();
        r.swim.tick(r.x - r.xo, r.y - r.yo, r.z - r.zo, r.yBodyRot, r.pitch, r.sizeScale(), r.water, r.surface, r.deathTime <= 0, r.phase);
        for (int f = 0; f < 3; f++) this.render(f / 3.0F);
    }

    void render(float pt) {
        this.model.setupAnim(this.rex, 0, 0, this.rex.tickCount + pt, this.headYawO + (this.headYawShown - this.headYawO) * pt, 0);
        this.frames++;
        boolean biting = this.phase.contains("BITE") || this.phase.contains("bite") || this.phase.contains("lunge");
        for (ModelPart p : this.parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < (p.name.startsWith("eyelid") ? 0.04F : 0.5F) || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.0F)));
                if (bad && this.problems++ < 20) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name + " phase " + this.phase);
            }
            float[] prev = this.last.get(p);
            if (prev != null) {
                for (int i = 3; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    if (d > this.jumpByPhase.getOrDefault(this.phase, 0F)) {
                        this.jumpByPhase.put(this.phase, d);
                        this.jumpPart.put(this.phase, p.name + "." + "xyz".charAt(i - 3) + "Rot");
                    }
                    if (d > this.worstJump) {
                        this.worstJump = d;
                        this.worstWhere = p.name + " in " + this.phase;
                    }
                    boolean snapJaw = biting && (p.name.equals("jaw") || p.name.equals("jawFront") || p.name.equals("head"));
                    if (d > POP_LIMIT && !snapJaw) {
                        this.pops++;
                        if (this.problems++ < 20) System.out.printf("POP %.3f rad on %s (idx %d) in %s%n", d, p.name, i, this.phase);
                    }
                }
            }
            this.last.put(p, v);
        }
    }

    /** A snapshot of the pose (mid-tick), with the renderer's body pitch on the root part about the body's middle. */
    void snap(String name) {
        this.model.setupAnim(this.rex, 0, 0, this.rex.tickCount + 0.5F, (this.headYawO + this.headYawShown) * 0.5F, 0);
        float th = (float) Math.toRadians(this.rex.pitch * (this.rex.deathTime > 0 ? Math.max(0F, 1F - this.rex.deathTime / 20F) : 1F));
        float sx = 0, sy = 0, sr = 0;
        if (this.rootPart != null) {
            sx = this.rootPart.y; sy = this.rootPart.z; sr = this.rootPart.xRot;
            float midY = this.rootPart.y - this.pivot;
            this.rootPart.y = midY + this.pivot * (float) Math.cos(th);
            this.rootPart.z = this.pivot * (float) Math.sin(th);
            this.rootPart.xRot = th;
        }
        this.json.append('"').append(name).append("\":{");
        for (ModelPart p : this.parts) {
            this.json.append('"').append(p.name).append("\":[")
                    .append(p.x).append(',').append(p.y).append(',').append(p.z).append(',')
                    .append(p.xRot).append(',').append(p.yRot).append(',').append(p.zRot).append(',')
                    .append(p.xScale).append(',').append(p.yScale).append(',').append(p.zScale).append("],");
        }
        this.json.setLength(this.json.length() - 1);
        this.json.append("},");
        if (this.rootPart != null) {
            this.rootPart.y = sx; this.rootPart.z = sy; this.rootPart.xRot = sr;
        }
    }
}
