package harness;

import com.prehistoricreborn.client.model.FeedingAnimator;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The FEEDING layer's test (client/model/FeedingAnimator), run by every plant-eater's harness: whole meals with the
 * plant at the ground, low, at mid height, high and off to one side - checking that the mouth really gets to the plant
 * at each bite (the miss distance), that the feet stay where they stood (feeding moves the neck, head and trunk, not
 * the legs - a hadrosaur's rise onto its hind legs excepted: its fore feet are then off the ground), and snapping
 * the bite and chewing poses for tools/docs_images/render.py ("feed_<case>_bite" / "_chew").
 */
public final class FeedTest {
    private FeedTest() {
    }

    /** Feet that must stay planted while it feeds. */
    static final String[] QUAD_FEET = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
    static final String[] BIPED_FEET = {"leftFoot", "rightFoot"};

    static final class Case {
        final String name;
        final float x, up, fwd;
        final FeedingCycle.Style style;
        final boolean mustReach;

        Case(String name, float x, float up, float fwd, FeedingCycle.Style style, boolean mustReach) {
            this.name = name;
            this.x = x;
            this.up = up;
            this.fwd = fwd;
            this.style = style;
            this.mustReach = mustReach;
        }
    }

    /** The entity id of each harness' animal (its poses file's key), for the envelope file. */
    static final Map<String, String> SPECIES = new HashMap<>();

    static {
        String[] pairs = {"trike", "triceratops", "stego", "stegosaurus", "styraco", "styracosaurus", "sino", "sinoceratops",
                "proto", "protoceratops", "anky", "ankylosaurus", "vecti", "vectipelta", "brachio", "brachiosaurus", "diplo", "diplodocus", "ankydoc", "ankylodocus", "apato", "apatosaurus",
                "mamen", "mamenchisaurus", "camara", "camarasaurus", "niger", "nigersaurus", "dread", "dreadnoughtus",
                "para", "parasaurolophus", "cory", "corythosaurus", "edmonto", "edmontosaurus", "lambeo", "lambeosaurus", "maia", "maiasaura",
                "galli", "gallimimus", "hypsi", "hypsilophodon", "pachy", "pachycephalosaurus", "theri", "therizinosaurus",
                "microcera", "microceratus"};
        for (int i = 0; i < pairs.length; i += 2) SPECIES.put(pairs[i], pairs[i + 1]);
        SPECIES.put("patago", "patagotitan");
    }

    static {
        SPECIES.put("leaellyn", "leaellynasaura");
        SPECIES.put("stygi", "stygimoloch");
        SPECIES.put("bronto", "brontosaurus");
        SPECIES.put("iguano", "iguanodon");
    }

    static {
        SPECIES.put("chasmo", "chasmosaurus");
    }

    static {
        SPECIES.put("mammoth", "mammoth");
    }

    static {
        SPECIES.put("deino", "deinotherium");
    }

    static {
        SPECIES.put("elasmo", "elasmotherium");
    }

    static {
        SPECIES.put("arsino", "arsinoitherium");
    }

    static {
        SPECIES.put("paracer", "paraceratherium");
    }

    static {
        SPECIES.put("mega", "megatherium");
    }

    /**
     * Measures the feeding ENVELOPE, then runs the meals. {@code tick} advances one game tick (animation state + 3
     * rendered frames), {@code snap} records a pose, {@code animator} gives the model's feeding layer (after the first
     * frame), {@code standsUp}: the fore feet may leave the ground for the high plants (hadrosaurs), {@code control}
     * makes a second model the feet are compared with (the same pose without the feeding layer).
     * Returns false if the mouth misses a plant inside its envelope, or the feeding layer moves a planted foot.
     */
    static boolean run(String posesFile, HierarchicalModel<IndominusRex> model, IndominusRex rex, Runnable tick, Consumer<String> snap,
                       Supplier<FeedingAnimator> animator, String[] feet, boolean standsUp,
                       Supplier<? extends HierarchicalModel<IndominusRex>> control) {
        String key = posesFile.replace("poses_", "").replace(".json", "");
        String species = SPECIES.getOrDefault(key, key);
        HierarchicalModel<IndominusRex> bare = control.get();
        Map<String, ModelPart> bareNames = new HashMap<>();
        bare.root().getAllParts().forEach(p -> bareNames.put(p.name, p));
        Map<ModelPart, ModelPart> bareParent = new IdentityHashMap<>();
        link(bare.root(), bareParent);
        boolean ok = true;
        Map<String, ModelPart> byName = new HashMap<>();
        model.root().getAllParts().forEach(p -> byName.put(p.name, p));
        Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();
        link(model.root(), parent);
        // settle into the old head-down FEED pose first (no plant), then stand normally: the mouth's normal carriage
        rex.state = IndominusState.FEED;
        rex.feedAim = 0F;
        for (int i = 0; i < 30; i++) tick.run();
        rex.state = IndominusState.IDLE;
        for (int i = 0; i < 40; i++) {
            prep.accept(rex, -1F);
            tick.run();
        }
        model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
        float[] mouthRest = pointIn(byName.get("head"), parent, mouth[0], mouth[1]);
        float restUp = 24F - mouthRest[1];
        float restF = -mouthRest[2];
        lastRestUp = restUp;
        System.out.printf("  feeding (%s): the mouth at rest is %.1f units up, %.1f forward%n", species, restUp, restF);

        // ---- the envelope: where the mouth gets to, height by height
        rex.state = IndominusState.FEED;
        for (int i = 0; i < 30; i++) tick.run();
        float tol = Math.max(0.8F, 0.025F * restF);
        int rows = 13;
        float top = restUp * (standsUp ? 2.7F : 2.0F) + 4F;
        float[] hs = new float[rows];
        float[] near = new float[rows], far = new float[rows], best = new float[rows];
        int cols = 26;
        StringBuilder env = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            float h = r == 0 ? 0.5F : top * r / (rows - 1);
            hs[r] = h;
            near[r] = far[r] = best[r] = Float.NaN;
            float bestMiss = Float.MAX_VALUE;
            boolean[] hit = new boolean[cols];
            float[] fs = new float[cols];
            for (int c = 0; c < cols; c++) {
                float f = restF * (0.4F + 1.2F * c / (cols - 1));        // (not straight up over its own head)
                fs[c] = f;
                float miss = reach(model, rex, animator, h, f, standsUp ? 50 : 8);
                hit[c] = miss <= tol;
                if (miss < bestMiss) {
                    bestMiss = miss;
                    best[r] = f;
                }
            }
            // the band of reach around the best spot
            int bi = -1;
            for (int c = 0; c < cols; c++) if (fs[c] == best[r]) bi = c;
            if (bi >= 0 && hit[bi]) {
                int a = bi, b = bi;
                while (a > 0 && hit[a - 1]) a--;
                while (b < cols - 1 && hit[b + 1]) b++;
                if (b > a) {                               // (a single spot is too fine a margin to stand on)
                    near[r] = fs[a];
                    far[r] = fs[b];
                }
            }
            env.append(String.format(Locale.ROOT, "%.2f %s %s%n", h, Float.isNaN(near[r]) ? "NaN" : String.format(Locale.ROOT, "%.2f", near[r]),
                    Float.isNaN(far[r]) ? "NaN" : String.format(Locale.ROOT, "%.2f", far[r])));
            System.out.printf("  envelope %5.1f up: %s%n", h, Float.isNaN(near[r]) ? "out of reach" : String.format("%.1f .. %.1f forward", near[r], far[r]));
        }
        try (java.io.FileWriter w = new java.io.FileWriter("out/feed_envelope_" + species + ".txt")) {
            w.write(env.toString());
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
        rex.feedAim = 0F;
        rex.state = IndominusState.IDLE;
        for (int i = 0; i < 40; i++) {
            prep.accept(rex, -1F);
            tick.run();
        }

        // ---- the meals, inside the envelope: the plant at the ground, low, mid height, as high as it reaches, to one side
        List<Case> cases = new ArrayList<>();
        int topRow = -1;
        for (int r = 0; r < rows; r++) if (!Float.isNaN(near[r])) topRow = r;
        int lowRow = -1, midRow = -1;
        for (int r = 1; r < rows; r++) {
            if (Float.isNaN(near[r])) continue;
            if (lowRow < 0 && hs[r] >= restUp * 0.3F) lowRow = r;
            if (midRow < 0 && hs[r] >= restUp * 0.9F) midRow = r;
        }
        if (!Float.isNaN(near[0])) {
            float f0 = mid(near[0], far[0]);
            cases.add(new Case("ground", 0F, hs[0], f0, FeedingCycle.Style.GRAZE, true));
            cases.add(new Case("side", f0 * 0.22F, hs[0], f0 * 0.95F, FeedingCycle.Style.GRAZE, true));
        } else {
            System.out.println("  FEEDING PROBLEM: it can't reach the ground");
            ok = false;
        }
        if (lowRow > 0) cases.add(new Case("low", 0F, hs[lowRow], mid(near[lowRow], far[lowRow]), FeedingCycle.Style.BROWSE, true));
        if (midRow > 0) cases.add(new Case("mid", 0F, hs[midRow], mid(near[midRow], far[midRow]), FeedingCycle.Style.STRIP, true));
        if (topRow > 0 && topRow != midRow) cases.add(new Case("high", 0F, hs[topRow], mid(near[topRow], far[topRow]), FeedingCycle.Style.STRIP, true));
        if (topRow > 0) cases.add(new Case("tall_stem", -restF * 0.1F, hs[topRow] * 0.8F, mid(near[topRow], far[topRow]), FeedingCycle.Style.PULL, false));
        float mealTol = Math.max(1.2F, 0.04F * restF);
        for (Case c : cases) {
            rex.feedAt = new float[] {c.x, 24F - c.up, -c.fwd};
            rex.feedStyle = c.style.ordinal();
            rex.state = IndominusState.FEED;
            rex.feedAim = 0F;
            rex.meal = 0;
            for (int i = 0; i < 40; i++) {                 // (the rig settled into its FEED state: the feet compared from there)
                prep.accept(rex, c.up);
                tick.run();
            }
            float worstFoot = 0F;
            String worstFootName = "";
            Map<String, float[]> feetRef = new HashMap<>(), bareRef = new HashMap<>();
            float biteMiss = -1F;
            for (int m = 0; m <= FeedingCycle.LENGTH; m++) {
                rex.meal = m;
                rex.feedAim = FeedingCycle.smooth(m / 8F);
                prep.accept(rex, c.up);
                tick.run();
                if (m == FeedingCycle.BITES[0] || m == FeedingCycle.BITES[1]) {
                    // a frame at the very moment the jaws close (meal time = the bite tick: the next frame's time,
                    // with the meal clock held back one tick)
                    rex.meal = m - 1;
                    model.setupAnim(rex, 0, 0, rex.tickCount + 1F, 0, 0);
                    rex.meal = m;
                    float[] mo = aimPoint(byName, parent, c.style);
                    float dx = mo[0] - rex.feedAt[0], dy = mo[1] - rex.feedAt[1], dz = mo[2] - rex.feedAt[2];
                    if (System.getProperty("feeddbg") != null) System.out.printf("    bite t=%d mouth %s aim %s lastMiss %.2f%n", m, Arrays.toString(mo), Arrays.toString(animator.get().lastTarget), animator.get().lastMiss);
                    biteMiss = Math.max(biteMiss, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
                    if (m == FeedingCycle.BITES[0]) snap.accept("feed_" + c.name + "_bite");
                }
                if (m == 38) snap.accept("feed_" + c.name + "_chew");
                if (m == FeedingCycle.BITES[0] + 4) snap.accept("feed_" + c.name + "_tug");
                if (m == 12) {                             // the reference stance: the meal under way, the aim fully in
                    feetRef.clear();
                    bareRef.clear();
                }
                if (m >= 12) {
                    float keep = rex.feedAim;
                    rex.feedAim = 0F;
                    bare.setupAnim(rex, 0, 0, rex.tickCount + 2F / 3F, 0, 0);
                    rex.feedAim = keep;
                    model.setupAnim(rex, 0, 0, rex.tickCount + 2F / 3F, 0, 0);
                    for (String f : feet) {
                        if (standsUp && f.endsWith("Hand")) continue;
                        // how far the foot has moved since the reference, against how far the same foot moved without the
                        // feeding layer (the rig's own weight shifts and shuffles are not the feeding's doing)
                        float[] p = world(byName.get(f), parent);
                        float[] q = world(bareNames.get(f), bareParent);
                        float[] p0 = feetRef.computeIfAbsent(f, k -> p.clone());
                        float[] q0 = bareRef.computeIfAbsent(f, k -> q.clone());
                        float ex = (p[0] - p0[0]) - (q[0] - q0[0]), ey = (p[1] - p0[1]) - (q[1] - q0[1]), ez = (p[2] - p0[2]) - (q[2] - q0[2]);
                        float d = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
                        if (d > worstFoot) {
                            worstFoot = d;
                            worstFootName = f;
                        }
                    }
                }
            }
            for (int i = 0; i < 12; i++) {                 // the meal over: back up
                rex.feedAim = 1F - (i + 1) / 12F;
                prep.accept(rex, -1F);
                rex.state = i < 2 ? IndominusState.FEED : IndominusState.IDLE;
                tick.run();
            }
            rex.feedAim = 0F;
            rex.state = IndominusState.IDLE;
            for (int i = 0; i < 30; i++) {
                prep.accept(rex, -1F);
                tick.run();
            }
            boolean reached = biteMiss <= mealTol;
            boolean feetOk = worstFoot <= (standsUp ? 0.75F : 0.25F);       // (a hadrosaur rising onto its hind legs: its rig's own stance)
            System.out.printf("  meal %-9s plant %5.1f up %5.1f fwd %5.1f side: the mouth misses it by %5.2f at the bites%s; feet moved %.2f%s%n",
                    c.name, c.up, c.fwd, c.x, biteMiss, reached ? "" : (c.mustReach ? "  << MISSES" : "  (just out of reach)"), worstFoot,
                    feetOk ? "" : "  << FEET MOVE (" + worstFootName + ")");
            if (c.mustReach && !reached) ok = false;
            if (!feetOk) ok = false;
        }
        System.out.println(ok ? "  FEEDING: MOUTH ON THE PLANT, FEET PLANTED" : "  FEEDING PROBLEM (" + species + ")");
        return ok;
    }

    private static float mid(float a, float b) {
        return 0.5F * (a + b);
    }

    /**
     * How close the mouth gets to a plant here: a meal's start is played out (from a fresh solve: the head coming down /
     * up / out to it from its normal carriage) to the first bite, where the miss is read.
     */
    static float reach(HierarchicalModel<IndominusRex> model, IndominusRex rex, Supplier<FeedingAnimator> animator, float up, float fwd, int frames) {
        rex.feedAim = 0F;
        rex.tickCount += 20;
        model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);                 // (the layer forgets the last plant)
        frames = Math.max(frames, settle);
        for (int i = 0; i < settle; i++) prep.accept(rex, -1F);
        rex.feedAt = new float[] {0F, 24F - up, -fwd};
        rex.feedStyle = (up < 0.25F * lastRestUp ? FeedingCycle.Style.GRAZE : up < 0.8F * lastRestUp ? FeedingCycle.Style.BROWSE
                : FeedingCycle.Style.STRIP).ordinal();
        rex.feedAim = 1F;
        int lead = Math.max(0, frames - FeedingCycle.BITES[0] - 1);
        for (int i = 0; i < lead + FeedingCycle.BITES[0] + 1; i++) {
            rex.meal = Math.max(0, i - lead);
            prep.accept(rex, up);
            rex.tickCount++;
            model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
        }
        return animator.get().lastMiss;
    }

    /** The model's mouth constants (its static MOUTH field), or the feeding layer's. */
    static float[] mouthOf(HierarchicalModel<?> model) {
        try {
            for (Class<?> k = model.getClass(); k != null; k = k.getSuperclass()) {
                for (Field f : k.getDeclaredFields()) {
                    if (f.getName().equals("MOUTH")) {
                        f.setAccessible(true);
                        return (float[]) f.get(null);
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    /** The model's feeding layer (its private "feeding" field). */
    static FeedingAnimator animatorOf(Object holder) {
        try {
            for (Class<?> k = holder.getClass(); k != null; k = k.getSuperclass()) {
                for (Field f : k.getDeclaredFields()) {
                    if (f.getType() == FeedingAnimator.class) {
                        f.setAccessible(true);
                        return (FeedingAnimator) f.get(holder);
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    static float[] mouth;
    /** Frames a probe needs at least (a sauropod's neck reach eases in: 10 % a tick). */
    static int settle = 0;
    /** The mouth's height in the normal carriage (model units), measured as the test starts. */
    static float lastRestUp = 1F;
    /** Called every tick of a meal with the plant's height (a sauropod's harness sets the neck's reach from it). */
    static java.util.function.BiConsumer<IndominusRex, Float> prep = (r, up) -> {
    };

    /** The point the layer aims (the mouth, or between it and the chin for ground plants). */
    static float[] aimPoint(Map<String, ModelPart> byName, Map<ModelPart, ModelPart> parent, FeedingCycle.Style style) {
        boolean ground = style == FeedingCycle.Style.GRAZE || style == FeedingCycle.Style.DIP;
        float[] p = ground ? pointIn(byName.get("head"), parent, mouth[2], mouth[3]) : pointIn(byName.get("head"), parent, mouth[0], mouth[1]);
        if (ground) p[1] += FeedingAnimator.GROUND_CLEARANCE;          // (the chin is meant to clear the bite point by this)
        return p;
    }

    static void link(ModelPart p, Map<ModelPart, ModelPart> parent) {
        for (ModelPart c : p.children.values()) {
            parent.put(c, p);
            link(c, parent);
        }
    }

    static float[] world(ModelPart part, Map<ModelPart, ModelPart> parent) {
        return pointIn(part, parent, 0F, 0F);
    }

    static float[] pointIn(ModelPart part, Map<ModelPart, ModelPart> parent, float y, float z) {
        List<ModelPart> chain = new ArrayList<>();
        for (ModelPart p = part; p != null; p = parent.get(p)) chain.add(0, p);
        double[][] m = QuadHarness.identity();
        for (ModelPart p : chain) {
            m = QuadHarness.mul(m, QuadHarness.translate(p.x, p.y, p.z));
            m = QuadHarness.mul(m, QuadHarness.rotZ(p.zRot));
            m = QuadHarness.mul(m, QuadHarness.rotY(p.yRot));
            m = QuadHarness.mul(m, QuadHarness.rotX(p.xRot));
            m = QuadHarness.mul(m, QuadHarness.scale(p.xScale, p.yScale, p.zScale));
        }
        return new float[] {(float) (m[0][1] * y + m[0][2] * z + m[0][3]), (float) (m[1][1] * y + m[1][2] * z + m[1][3]),
                (float) (m[2][1] * y + m[2][2] * z + m[2][3])};
    }
}
