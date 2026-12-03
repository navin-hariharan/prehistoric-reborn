package harness;

import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.GallimimusModel;
import com.prehistoricreborn.client.model.HypsilophodonModel;
import com.prehistoricreborn.client.model.MicroceratusModel;
import com.prehistoricreborn.client.model.PachycephalosaurusModel;
import com.prehistoricreborn.client.model.TherizinosaurusModel;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;
import java.util.function.Supplier;

/**
 * The two-legged plant-eaters' FEEDING (client/model/BipedFeedPoser on their biped-template models, exactly as their
 * renderers' Posed models apply it): for each species the envelope and the meals of FeedTest - the mouth on the plant at
 * the ground, low, mid height and as high as it reaches, the feet planted - every frame checked (finite, bounded, no
 * pops), the poses written to poses_<species>_feed.json for tools/docs_images/render.py.
 */
public final class BipedFeedHarness {
    private BipedFeedHarness() {
    }

    static IndominusRex rex;
    static HierarchicalModel<IndominusRex> model;
    static List<ModelPart> parts;
    static final Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json;
    static int frames, problems;
    static float worstJump;
    static String worstWhere = "";

    public static void main(String[] a) throws Exception {
        boolean ok = true;
        ok &= one("galli", () -> galli());
        ok &= one("hypsi", () -> hypsi());
        ok &= one("pachy", () -> pachy());
        ok &= one("theri", () -> theri());
        ok &= one("microcera", () -> microcera());
        if (!ok) System.exit(1);
    }

    static boolean one(String key, Supplier<HierarchicalModel<IndominusRex>> factory) throws Exception {
        System.out.println("--- " + key + " (biped template + BipedFeedPoser) ---");
        rex = new IndominusRex();
        model = factory.get();
        parts = model.root().getAllParts().toList();
        json = new StringBuilder("{");
        last.clear();
        frames = problems = 0;
        worstJump = 0F;
        FeedTest.mouth = mouthOf(model);
        FeedTest.prep = (r, up) -> {
        };
        FeedTest.settle = 0;
        for (int i = 0; i < 60; i++) tick();
        boolean fed = FeedTest.run("poses_" + key + ".json", model, rex, BipedFeedHarness::tick, BipedFeedHarness::snap,
                () -> poserOf(model).animator(), FeedTest.BIPED_FEET, false, factory);
        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_" + key + "_feed.json")) {
            w.write(json.toString());
        }
        System.out.printf("frames rendered: %d, problems: %d, largest frame-to-frame rotation jump %.3f rad (%s)%n", frames, problems, worstJump, worstWhere);
        return fed && problems == 0 && worstJump < 0.6F;
    }

    static void tick() {
        rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
        rex.tickCount++;
        rex.updateAnimations();
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, 0, 0);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < 0.2F || v[i] > 2.0F));
                if (bad && problems++ < 20) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name);
            }
            float[] prev = last.get(p);
            if (prev != null) {
                for (int i = 3; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    if (d > worstJump) { worstJump = d; worstWhere = p.name; }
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

    // ---- the Posed models (as the renderers make them)

    interface HasPoser {
        BipedFeedPoser poser();
        float[] mouth();
    }

    static BipedFeedPoser poserOf(HierarchicalModel<?> m) {
        return ((HasPoser) m).poser();
    }

    static float[] mouthOf(HierarchicalModel<?> m) {
        return ((HasPoser) m).mouth();
    }

    static float[] arr(BipedFeedPoser.Spec s) {
        return new float[] {s.mouthY(), s.mouthZ(), s.chinY(), s.chinZ()};
    }

    static HierarchicalModel<IndominusRex> galli() {
        final class P extends GallimimusModel<IndominusRex> implements HasPoser {
            final BipedFeedPoser poser = new BipedFeedPoser(BipedFeedPoser.GALLIMIMUS, this.root(), this.hips, this.body, this.neck1, this.neck2,
                    this.neck3, this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            P() { super(GallimimusModel.createBodyLayer().bakeRoot()); }
            @Override public void setupAnim(IndominusRex e, float ls, float la, float age, float yaw, float pitch) {
                super.setupAnim(e, ls, la, age, yaw, pitch);
                this.poser.pose(e, e.getAnimState(), Math.max(0F, Math.min(1F, age - e.tickCount)), age, e.deathTime > 0);
            }
            public BipedFeedPoser poser() { return this.poser; }
            public float[] mouth() { return arr(BipedFeedPoser.GALLIMIMUS); }
        }
        return new P();
    }

    static HierarchicalModel<IndominusRex> hypsi() {
        final class P extends HypsilophodonModel<IndominusRex> implements HasPoser {
            final BipedFeedPoser poser = new BipedFeedPoser(BipedFeedPoser.HYPSILOPHODON, this.root(), this.hips, this.body, this.neck1, this.neck2,
                    this.neck3, this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            P() { super(HypsilophodonModel.createBodyLayer().bakeRoot()); }
            @Override public void setupAnim(IndominusRex e, float ls, float la, float age, float yaw, float pitch) {
                super.setupAnim(e, ls, la, age, yaw, pitch);
                this.poser.pose(e, e.getAnimState(), Math.max(0F, Math.min(1F, age - e.tickCount)), age, e.deathTime > 0);
            }
            public BipedFeedPoser poser() { return this.poser; }
            public float[] mouth() { return arr(BipedFeedPoser.HYPSILOPHODON); }
        }
        return new P();
    }

    static HierarchicalModel<IndominusRex> pachy() {
        final class P extends PachycephalosaurusModel<IndominusRex> implements HasPoser {
            final BipedFeedPoser poser = new BipedFeedPoser(BipedFeedPoser.PACHYCEPHALOSAURUS, this.root(), this.hips, this.body, this.neck1,
                    this.neck2, this.neck3, this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm,
                    this.rightForearm);
            P() { super(PachycephalosaurusModel.createBodyLayer().bakeRoot()); }
            @Override public void setupAnim(IndominusRex e, float ls, float la, float age, float yaw, float pitch) {
                super.setupAnim(e, ls, la, age, yaw, pitch);
                this.poser.pose(e, e.getAnimState(), Math.max(0F, Math.min(1F, age - e.tickCount)), age, e.deathTime > 0);
            }
            public BipedFeedPoser poser() { return this.poser; }
            public float[] mouth() { return arr(BipedFeedPoser.PACHYCEPHALOSAURUS); }
        }
        return new P();
    }

    static HierarchicalModel<IndominusRex> theri() {
        final class P extends TherizinosaurusModel<IndominusRex> implements HasPoser {
            final BipedFeedPoser poser = new BipedFeedPoser(BipedFeedPoser.THERIZINOSAURUS, this.root(), this.hips, this.body, this.neck1, this.neck2,
                    this.neck3, this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            P() { super(TherizinosaurusModel.createBodyLayer().bakeRoot()); }
            @Override public void setupAnim(IndominusRex e, float ls, float la, float age, float yaw, float pitch) {
                super.setupAnim(e, ls, la, age, yaw, pitch);
                this.poser.pose(e, e.getAnimState(), Math.max(0F, Math.min(1F, age - e.tickCount)), age, e.deathTime > 0);
            }
            public BipedFeedPoser poser() { return this.poser; }
            public float[] mouth() { return arr(BipedFeedPoser.THERIZINOSAURUS); }
        }
        return new P();
    }

    static HierarchicalModel<IndominusRex> microcera() {
        final class P extends MicroceratusModel<IndominusRex> implements HasPoser {
            final BipedFeedPoser poser = new BipedFeedPoser(BipedFeedPoser.MICROCERATUS, this.root(), this.hips, this.body, this.neck1, this.neck2,
                    this.neck3, this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            P() { super(MicroceratusModel.createBodyLayer().bakeRoot()); }
            @Override public void setupAnim(IndominusRex e, float ls, float la, float age, float yaw, float pitch) {
                super.setupAnim(e, ls, la, age, yaw, pitch);
                this.poser.pose(e, e.getAnimState(), Math.max(0F, Math.min(1F, age - e.tickCount)), age, e.deathTime > 0);
            }
            public BipedFeedPoser poser() { return this.poser; }
            public float[] mouth() { return arr(BipedFeedPoser.MICROCERATUS); }
        }
        return new P();
    }
}
