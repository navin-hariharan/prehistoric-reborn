package harness;

import com.prehistoricreborn.client.model.*;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.swim.SwimStyle;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;
import java.util.function.Supplier;

/**
 * The SWIMMING layer (client/model/SwimAnimator) on every body plan, on the real models (and their posers): each
 * animal walks into the water, wades deeper, starts to swim, treads water, gets under way, cruises, turns both ways,
 * swims hard, (a diver: dives, glides under the water, surfaces), slows to tread again, hauls itself out up a bank and
 * walks off - 3 render frames a tick. Every part transform must stay finite and bounded, and NO POPS: no part may turn
 * more than {@link #MAX_TURN} rad or move more than {@link #MAX_MOVE} model units between two frames anywhere in the
 * sequence (the transitions in and out included - wading -> swimming -> climbing out blend, they never snap).
 * The poses go to poses_swim_<animal>.json (tools/docs_images/render_swim.py draws them at the water line).
 */
public final class SwimHarness {
    private SwimHarness() {
    }

    /** Most a part may turn (rad) / move (model units) in one render frame (a third of a tick). */
    static final float MAX_TURN = 0.16F, MAX_MOVE = 1.2F;
    /** The model sunk into the water this far while swimming (model units; see SwimProfile#sinkPx): render_swim.py
     *  draws the surface that much higher (written to the poses file as "_sink"). */
    static final float SINK = 6.0F;

    record Case(String name, SwimStyle style, boolean diver, Supplier<IndominusRex> rex, Supplier<HierarchicalModel<IndominusRex>> model) {
    }

    static IndominusRex rex;
    static HierarchicalModel<IndominusRex> model;
    static List<ModelPart> parts;
    static final Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json;
    static String phase = "";
    static float speed, turnRate;
    static double rise;
    static int frames, problems, pops;
    static final Map<String, float[]> worstByPhase = new LinkedHashMap<>();
    /** The walk on dry land, each part's largest turn per frame: while it is still walking (wading in, walking off) a
     *  part may move as fast as its own walk cycle moves it - the pop check is on what the swim layer adds. */
    static final Map<ModelPart, Float> walkBaseline = new IdentityHashMap<>();
    static boolean gait, measuring;

    public static void main(String[] args) throws Exception {
        Supplier<IndominusRex> plain = IndominusRex::new;
        Supplier<IndominusRex> sauro = SauropodHarness.Stub::new;
        List<Case> cases0 = List.of(
                new Case("baryonyx", SwimStyle.THEROPOD, true, plain, () -> new BaryonyxModel<>(BaryonyxModel.createBodyLayer().bakeRoot())),
                new Case("suchomimus", SwimStyle.THEROPOD, true, plain, () -> new SuchomimusModel<>(SuchomimusModel.createBodyLayer().bakeRoot())),
                new Case("spinoraptor", SwimStyle.THEROPOD, true, plain, () -> new com.prehistoricreborn.client.model.SpinoraptorModel<>(com.prehistoricreborn.client.model.SpinoraptorModel.createBodyLayer().bakeRoot())),
                new Case("guanlong", SwimStyle.THEROPOD, true, plain, () -> new com.prehistoricreborn.client.model.GuanlongModel<>(com.prehistoricreborn.client.model.GuanlongModel.createBodyLayer().bakeRoot())),
                new Case("ceratosaurus", SwimStyle.THEROPOD, true, plain, () -> new CeratosaurusModel<>(CeratosaurusModel.createBodyLayer().bakeRoot())),
                new Case("trex", SwimStyle.THEROPOD, false, plain, () -> new TyrannosaurusRexModel<>(TyrannosaurusRexModel.createBodyLayer().bakeRoot())),
                new Case("indominus", SwimStyle.THEROPOD, false, plain, () -> new IndominusRexModel<>(IndominusRexModel.createBodyLayer().bakeRoot())),
                new Case("compy", SwimStyle.THEROPOD, false, plain, () -> new CompsognathusModel<>(CompsognathusModel.createBodyLayer().bakeRoot())),
                new Case("gallimimus", SwimStyle.THEROPOD, false, plain, () -> new GallimimusModel<>(GallimimusModel.createBodyLayer().bakeRoot())),
                new Case("spino", SwimStyle.SPINOSAUR, true, plain, () -> new SpinosaurusModel<>(SpinosaurusModel.createBodyLayer().bakeRoot())),
                new Case("ptero", SwimStyle.FLIER, false, plain, () -> new PteranodonModel<>(PteranodonModel.createBodyLayer().bakeRoot())),
                new Case("zhen", SwimStyle.FLIER, false, plain, () -> new ZhenyuanopterusHarness.Posed(com.prehistoricreborn.client.model.ZhenyuanopterusModel.createBodyLayer().bakeRoot())),
                new Case("para", SwimStyle.HADROSAUR, false, plain, () -> new ParasaurolophusModel<>(ParasaurolophusModel.createBodyLayer().bakeRoot())),
                new Case("cory", SwimStyle.HADROSAUR, false, plain, () -> new CorythosaurusModel<>(CorythosaurusModel.createBodyLayer().bakeRoot())),
                new Case("edmonto", SwimStyle.HADROSAUR, false, plain, () -> new EdmontosaurusModel<>(EdmontosaurusModel.createBodyLayer().bakeRoot())),
                new Case("iguano", SwimStyle.HADROSAUR, false, plain, () -> new com.prehistoricreborn.client.model.IguanodonModel<>(com.prehistoricreborn.client.model.IguanodonModel.createBodyLayer().bakeRoot())),
                new Case("lambeo", SwimStyle.HADROSAUR, false, plain, () -> new LambeosaurusModel<>(LambeosaurusModel.createBodyLayer().bakeRoot())),
                new Case("maia", SwimStyle.HADROSAUR, false, plain, () -> new com.prehistoricreborn.client.model.MaiasauraModel<>(com.prehistoricreborn.client.model.MaiasauraModel.createBodyLayer().bakeRoot())),
                new Case("brachio", SwimStyle.SAUROPOD, false, sauro, () -> new BrachiosaurusModel<>(BrachiosaurusModel.createBodyLayer().bakeRoot())),
                new Case("diplo", SwimStyle.SAUROPOD, false, sauro, () -> new DiplodocusModel<>(DiplodocusModel.createBodyLayer().bakeRoot())),
                new Case("ankydoc", SwimStyle.SAUROPOD, false, sauro, () -> new AnkydocHarness.Posed(AnkylodocusModel.createBodyLayer().bakeRoot())),
                new Case("apato", SwimStyle.SAUROPOD, false, sauro, () -> new ApatosaurusModel<>(ApatosaurusModel.createBodyLayer().bakeRoot())),
                new Case("bronto", SwimStyle.SAUROPOD, false, sauro, () -> new com.prehistoricreborn.client.model.BrontosaurusModel<>(com.prehistoricreborn.client.model.BrontosaurusModel.createBodyLayer().bakeRoot())),
                new Case("mamen", SwimStyle.SAUROPOD, false, sauro, () -> new MamenchisaurusModel<>(MamenchisaurusModel.createBodyLayer().bakeRoot())),
                new Case("camara", SwimStyle.SAUROPOD, false, sauro, () -> new CamarasaurusModel<>(CamarasaurusModel.createBodyLayer().bakeRoot())),
                new Case("niger", SwimStyle.SAUROPOD, false, sauro, () -> new NigersaurusModel<>(NigersaurusModel.createBodyLayer().bakeRoot())),
                new Case("dread", SwimStyle.SAUROPOD, false, sauro, () -> new DreadnoughtusModel<>(DreadnoughtusModel.createBodyLayer().bakeRoot())),
                new Case("patago", SwimStyle.SAUROPOD, false, sauro, () -> new PatagoHarness.Posed(com.prehistoricreborn.client.model.PatagotitanModel.createBodyLayer().bakeRoot())),
                new Case("scorpios", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.ScorpiosRexModel<>(com.prehistoricreborn.client.model.ScorpiosRexModel.createBodyLayer().bakeRoot())),
                new Case("distortus", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.DistortusRexModel<>(com.prehistoricreborn.client.model.DistortusRexModel.createBodyLayer().bakeRoot())),
                new Case("vastato", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.VastatosaurusRexModel<>(com.prehistoricreborn.client.model.VastatosaurusRexModel.createBodyLayer().bakeRoot())),
                new Case("indoraptor", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.IndoraptorModel<>(com.prehistoricreborn.client.model.IndoraptorModel.createBodyLayer().bakeRoot())),
                new Case("dilo", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.DilophosaurusModel<>(com.prehistoricreborn.client.model.DilophosaurusModel.createBodyLayer().bakeRoot())),
                new Case("velo", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.VelociraptorModel<>(com.prehistoricreborn.client.model.VelociraptorModel.createBodyLayer().bakeRoot())),
                new Case("giga", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.GiganotosaurusModel<>(com.prehistoricreborn.client.model.GiganotosaurusModel.createBodyLayer().bakeRoot())),
                new Case("rugops", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.RugopsModel<>(com.prehistoricreborn.client.model.RugopsModel.createBodyLayer().bakeRoot())),
                new Case("carchar", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.CarcharodontosaurusModel<>(com.prehistoricreborn.client.model.CarcharodontosaurusModel.createBodyLayer().bakeRoot())),
                new Case("carno", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.CarnotaurusModel<>(com.prehistoricreborn.client.model.CarnotaurusModel.createBodyLayer().bakeRoot())),
                new Case("allo", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.AllosaurusModel<>(com.prehistoricreborn.client.model.AllosaurusModel.createBodyLayer().bakeRoot())),
                new Case("metria", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.MetriacanthosaurusModel<>(com.prehistoricreborn.client.model.MetriacanthosaurusModel.createBodyLayer().bakeRoot())),
                new Case("herrera", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.HerrerasaurusModel<>(com.prehistoricreborn.client.model.HerrerasaurusModel.createBodyLayer().bakeRoot())),
                new Case("procera", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.ProceratosaurusModel<>(com.prehistoricreborn.client.model.ProceratosaurusModel.createBodyLayer().bakeRoot())),
                new Case("majunga", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.MajungasaurusModel<>(com.prehistoricreborn.client.model.MajungasaurusModel.createBodyLayer().bakeRoot())),
                new Case("coelurus", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.CoelurusModel<>(com.prehistoricreborn.client.model.CoelurusModel.createBodyLayer().bakeRoot())),
                new Case("alvarez", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.AlvarezsaurusModel<>(com.prehistoricreborn.client.model.AlvarezsaurusModel.createBodyLayer().bakeRoot())),
                new Case("achillo", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.AchillobatorModel<>(com.prehistoricreborn.client.model.AchillobatorModel.createBodyLayer().bakeRoot())),
                new Case("utah", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.UtahraptorModel<>(com.prehistoricreborn.client.model.UtahraptorModel.createBodyLayer().bakeRoot())),
                new Case("titanis", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.TitanisModel<>(com.prehistoricreborn.client.model.TitanisModel.createBodyLayer().bakeRoot())),
                new Case("tarbo", SwimStyle.THEROPOD, false, plain, () -> new com.prehistoricreborn.client.model.TarbosaurusModel<>(com.prehistoricreborn.client.model.TarbosaurusModel.createBodyLayer().bakeRoot())),
                new Case("chile", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.ChilesaurusModel<>(com.prehistoricreborn.client.model.ChilesaurusModel.createBodyLayer().bakeRoot())),
                new Case("mussaurus", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.MussaurusModel<>(com.prehistoricreborn.client.model.MussaurusModel.createBodyLayer().bakeRoot())),
                new Case("styraco", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.StyracosaurusModel<>(com.prehistoricreborn.client.model.StyracosaurusModel.createBodyLayer().bakeRoot())),
                new Case("sino", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.SinoceratopsModel<>(com.prehistoricreborn.client.model.SinoceratopsModel.createBodyLayer().bakeRoot())),
                new Case("chasmo", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.ChasmosaurusModel<>(com.prehistoricreborn.client.model.ChasmosaurusModel.createBodyLayer().bakeRoot())),
                new Case("deinoth", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.DeinotheriumModel<>(com.prehistoricreborn.client.model.DeinotheriumModel.createBodyLayer().bakeRoot())),
                new Case("elasmo", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.ElasmotheriumModel<>(com.prehistoricreborn.client.model.ElasmotheriumModel.createBodyLayer().bakeRoot())),
                new Case("megath", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.MegatheriumModel<>(com.prehistoricreborn.client.model.MegatheriumModel.createBodyLayer().bakeRoot())),
                new Case("ornitho", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.OrnithomimusModel<>(com.prehistoricreborn.client.model.OrnithomimusModel.createBodyLayer().bakeRoot())),
                new Case("pachy", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.PachycephalosaurusModel<>(com.prehistoricreborn.client.model.PachycephalosaurusModel.createBodyLayer().bakeRoot())),
                new Case("stygi", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.StygimolochModel<>(com.prehistoricreborn.client.model.StygimolochModel.createBodyLayer().bakeRoot())),
                new Case("parac", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.ParaceratheriumModel<>(com.prehistoricreborn.client.model.ParaceratheriumModel.createBodyLayer().bakeRoot())),
                new Case("theri", SwimStyle.QUADRUPED, false, plain, () -> new com.prehistoricreborn.client.model.TherizinosaurusModel<>(com.prehistoricreborn.client.model.TherizinosaurusModel.createBodyLayer().bakeRoot())),
                new Case("trike", SwimStyle.QUADRUPED, false, plain, () -> new TriceratopsModel<>(TriceratopsModel.createBodyLayer().bakeRoot())),
                new Case("stego", SwimStyle.QUADRUPED, false, plain, () -> new StegosaurusModel<>(StegosaurusModel.createBodyLayer().bakeRoot())),
                new Case("proto", SwimStyle.QUADRUPED, false, plain, () -> new ProtoceratopsModel<>(ProtoceratopsModel.createBodyLayer().bakeRoot())),
                new Case("anky", SwimStyle.QUADRUPED, false, plain, () -> new AnkyHarness.Posed(AnkylosaurusModel.createBodyLayer().bakeRoot())),
                new Case("vecti", SwimStyle.QUADRUPED, false, plain, () -> new VectiHarness.Posed(com.prehistoricreborn.client.model.VectipeltaModel.createBodyLayer().bakeRoot())),
                new Case("smilo", SwimStyle.CAT, false, plain, () -> new SmiloHarness.Posed(SmilodonModel.createBodyLayer().bakeRoot())),
                new Case("hyaeno", SwimStyle.CAT, false, plain, () -> new HyaenoHarness.Posed(com.prehistoricreborn.client.model.HyaenodonModel.createBodyLayer().bakeRoot())),
                new Case("posto", SwimStyle.CROCODILIAN, false, plain, () -> new PostoHarness.Posed(com.prehistoricreborn.client.model.PostosuchusModel.createBodyLayer().bakeRoot())),
                new Case("beelz", SwimStyle.CROCODILIAN, false, plain, () -> new BeelzebufoHarness.Posed(com.prehistoricreborn.client.model.BeelzebufoModel.createBodyLayer().bakeRoot())),
                new Case("arsino", SwimStyle.QUADRUPED, false, plain, () -> new ArsinoHarness.Posed(ArsinoitheriumModel.createBodyLayer().bakeRoot())),
                new Case("deinosuchus", SwimStyle.CROCODILIAN, false, plain, () -> new DeinosuchusHarness.Posed(com.prehistoricreborn.client.model.DeinosuchusModel.createBodyLayer().bakeRoot())),
                new Case("dimetro", SwimStyle.CROCODILIAN, false, plain, () -> new DimetroHarness.Posed(DimetrodonModel.createBodyLayer().bakeRoot())));
        List<Case> cases = new java.util.ArrayList<>(cases0);
        cases.addAll(GenSwimCases.cases(plain));   // the animals added from tools/new_species/specs
        boolean ok = true;
        for (Case c : cases) ok &= run(c);
        System.out.println(ok ? "SWIMMING: NO POPS, ALL VALUES SANE" : "SWIMMING: FAILED");
        if (!ok) System.exit(1);
    }

    static boolean run(Case c) throws Exception {
        rex = c.rex().get();
        rex.style = c.style();
        model = c.model().get();
        parts = model.root().getAllParts().toList();
        last.clear();
        worstByPhase.clear();
        json = new StringBuilder("{");
        frames = problems = pops = 0;
        speed = turnRate = 0;
        walkBaseline.clear();
        measuring = true;
        speed = 0.10F; run("baseline_walk", 60, -1);
        measuring = false;
        speed = 0.0F;
        rex = c.rex().get();
        rex.style = c.style();
        rex.sink = SINK;
        last.clear();

        gait = true;
        run("land_idle", 20, -1);
        // into the water: walking, wading deeper and deeper
        rex.water = true;
        speed = 0.10F;
        for (int t = 0; t < 40; t++) { rex.depth = t / 40F * 0.9F; run("wade_in", 1, -1); }
        run("wade", 20, 10);
        // off the bottom: swimming
        rex.fluid = 3.0; rex.ground = false; rex.depth = 1.0F;
        for (int t = 0; t < 12; t++) { speed = 0.10F - 0.08F * t / 12F; run("swim_start", 1, -1); }
        gait = false;
        speed = 0.0F; run("swim_tread", 80, 60); cycle("swim_tread", 24);
        for (int t = 1; t <= 20; t++) { speed = 0.09F * t / 20F; run("swim_accel", 1, -1); }
        run("swim_cruise", 60, 40); cycle("swim_cruise", 24);
        turnRate = 4F; run("swim_turn_right", 40, 30); turnRate = -4F; run("swim_turn_left", 40, 30); turnRate = 0F;
        run("swim_straighten", 20, -1);
        for (int t = 1; t <= 15; t++) { speed = 0.09F + 0.06F * t / 15F; run("swim_speedup", 1, -1); }
        run("swim_fast", 50, 40); cycle("swim_fast", 16);
        for (int t = 1; t <= 15; t++) { speed = 0.15F - 0.06F * t / 15F; run("swim_ease", 1, -1); }
        if (c.diver()) {
            // under: nose down, a glide along under the water, back up for air
            for (int t = 0; t < 30; t++) { rise = -0.07; rex.under = t > 6; run("dive", 1, -1); if (t == 20) snap("swim_dive"); }
            run("swim_glide", 90, 60); cycle("swim_glide", 24);
            for (int t = 0; t < 30; t++) { rise = 0.07; rex.under = t < 24; run("surface", 1, -1); if (t == 15) snap("swim_surface"); }
            run("surfaced", 20, -1);
        }
        for (int t = 1; t <= 20; t++) { speed = 0.09F * (1F - t / 20F); run("swim_slow", 1, -1); }
        run("swim_tread_again", 30, -1);
        // a bank: it swims into it and heaves itself up and out
        speed = 0.04F;
        for (int t = 0; t < 12; t++) {
            rise = 0.22;
            if (t == 8) { rex.fluid = 1.0; rex.depth = 0.4F; }
            run("haul", 1, -1);
            if (t == 6) snap("haul");
        }
        rex.ground = true; rex.depth = 0.2F;
        gait = true;
        speed = 0.10F; run("haul_out", 8, -1);
        rex.water = false; rex.fluid = 0; rex.depth = 0;
        run("walk_off", 40, 30);
        speed = 0; run("land_settle", 30, -1);

        json.append("\"_sink\":").append(SINK);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_swim_" + c.name() + ".json")) { w.write(json.toString()); }
        float worstTurn = 0, worstMove = 0; String wt = "", wm = "";
        for (Map.Entry<String, float[]> e : worstByPhase.entrySet()) {
            if (e.getValue()[0] > worstTurn) { worstTurn = e.getValue()[0]; wt = e.getKey(); }
            if (e.getValue()[1] > worstMove) { worstMove = e.getValue()[1]; wm = e.getKey(); }
        }
        System.out.printf("%-12s %-11s frames %5d, problems %d, pops %d; largest turn %.3f rad/frame (%s), move %.2f units/frame (%s)%n",
                c.name(), c.style(), frames, problems, pops, worstTurn, wt, worstMove, wm);
        return problems == 0 && pops == 0;
    }

    static void cycle(String name, int ticks) {
        for (int t = 0; t < ticks; t++) { tick(); snap(name + "_c" + t); }
    }

    static void run(String name, int ticks, int snapAt) {
        phase = name;
        for (int t = 0; t < ticks; t++) {
            tick();
            if (t == snapAt) snap(name);
        }
    }

    static void tick() {
        rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
        rex.y += rise; rise = 0;
        rex.yBodyRot += turnRate;
        float yaw = rex.yBodyRot * (float) Math.PI / 180F;
        rex.x += -Math.sin(yaw) * speed;
        rex.z += Math.cos(yaw) * speed;
        rex.tickCount++;
        rex.updateAnimations();
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, 0, 0);
        frames++;
        float[] worst = worstByPhase.computeIfAbsent(phase, k -> new float[2]);
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < 0.05F || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.5F)));
                if (bad && problems++ < 10) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name + " phase " + phase);
            }
            float[] prev = last.get(p);
            if (prev != null) {
                for (int i = 0; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    boolean rot = i >= 3;
                    if (measuring) {
                        if (rot) walkBaseline.merge(p, d, Math::max);
                        continue;
                    }
                    worst[rot ? 0 : 1] = Math.max(worst[rot ? 0 : 1], d);
                    float limit = rot ? MAX_TURN : MAX_MOVE;
                    if (rot && gait) limit = Math.max(limit, walkBaseline.getOrDefault(p, 0F) * 1.25F + 0.02F);
                    if (d > limit && pops++ < 10) {
                        System.out.printf("POP %s: %s %s %.3f -> %.3f%n", phase, p.name, "xyzXYZ".charAt(i), prev[i], v[i]);
                    }
                }
            }
            last.put(p, v);
        }
    }

    static void snap(String name) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, 0, 0);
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
