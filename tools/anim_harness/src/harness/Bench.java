package harness;

import com.prehistoricreborn.client.model.AllosaurusModel;
import com.prehistoricreborn.client.model.BrachiosaurusModel;
import com.prehistoricreborn.client.model.IndominusRexModel;
import com.prehistoricreborn.client.model.ParasaurolophusModel;
import com.prehistoricreborn.client.model.TriceratopsModel;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.locomotion.Gait;
import com.prehistoricreborn.entity.locomotion.GroundPlanner;
import com.prehistoricreborn.entity.locomotion.Terrain;
import net.minecraft.client.model.HierarchicalModel;

/**
 * Micro-benchmark of the hot code the harness can run outside the game (not a pass / fail test; run.sh does not call it):
 * <ul>
 *   <li>client: one render frame of a model (setupAnim) and one client tick of the animation state, per animal;</li>
 *   <li>server: one full path search (GroundPlanner) across a wooded 48-block field, per body plan.</li>
 * </ul>
 * Usage (after run.sh has compiled into out/): {@code java -cp tools/anim_harness/out harness.Bench [seconds per case]}
 */
public final class Bench {
    private static double seconds = 1.5D;

    public static void main(String[] args) {
        if (args.length > 0) seconds = Double.parseDouble(args[0]);
        System.out.println("case                                   ns/op      ops");
        model("IndominusRexModel.setupAnim", new IndominusRexModel<>(IndominusRexModel.createBodyLayer().bakeRoot()));
        model("AllosaurusModel.setupAnim", new AllosaurusModel<>(AllosaurusModel.createBodyLayer().bakeRoot()));
        model("TriceratopsModel.setupAnim", new TriceratopsModel<>(TriceratopsModel.createBodyLayer().bakeRoot()));
        model("ParasaurolophusModel.setupAnim", new ParasaurolophusModel<>(ParasaurolophusModel.createBodyLayer().bakeRoot()));
        model("BrachiosaurusModel.setupAnim", new BrachiosaurusModel<>(BrachiosaurusModel.createBodyLayer().bakeRoot()));
        animTick();
        planner("GroundPlanner.plan strider (T. rex)", NavTest.trex());
        planner("GroundPlanner.plan heavy (Triceratops)", NavTest.trike());
        planner("GroundPlanner.plan agile (raptor)", NavTest.raptor());
    }

    private static <M extends HierarchicalModel<IndominusRex>> void model(String name, M model) {
        IndominusRex rex = new IndominusRex();
        float[] speed = {0.0F};
        Runnable tick = () -> {
            rex.xo = rex.x;
            rex.zo = rex.z;
            rex.yBodyRotO = rex.yBodyRot;
            rex.tickCount++;
            speed[0] = (rex.tickCount / 200) % 2 == 0 ? 0.13F : 0.33F;
            rex.yBodyRot += (rex.tickCount / 50) % 3 == 0 ? 4.0F : 0.0F;
            float yaw = rex.yBodyRot * (float) Math.PI / 180F;
            rex.x += -Math.sin(yaw) * speed[0];
            rex.z += Math.cos(yaw) * speed[0];
            rex.updateAnimations();
            rex.getAnimState().tick();
        };
        int[] frame = {0};
        time(name, () -> {
            if (frame[0]++ % 3 == 0) tick.run();
            model.setupAnim(rex, 0, 0, rex.tickCount + (frame[0] % 3) / 3.0F, 10.0F, 0);
        });
    }

    private static void animTick() {
        IndominusRex rex = new IndominusRex();
        time("IndominusAnimState.tick (client tick)", () -> {
            rex.xo = rex.x;
            rex.tickCount++;
            rex.x += 0.2D;
            rex.updateAnimations();
            rex.getAnimState().tick();
        });
    }

    private static void planner(String name, Gait g) {
        NavTest.World w = new NavTest.World(64);
        java.util.Random r = new java.util.Random(7);
        for (int i = 0; i < 90; i++) {
            int x = r.nextInt(56) - 4, z = r.nextInt(40) - 20;
            if (Math.abs(z) < 2 && x < 2) continue;
            for (int y = 0; y < 6; y++) w.set(x, 64 + y, z, Terrain.pack(Terrain.COLLIDE, 1.0F));
        }
        w.wall(20, 22, -12, 8, 3);
        GroundPlanner.Options o = NavTest.opts(false);
        Dense d = new Dense(w);                           // (an array lookup, like the game's per-animal cell cache)
        time(name, () -> GroundPlanner.plan(d, g, o, 0.5D, 64, 0.5D, 46, 64, 2));
    }

    /** The voxel world copied into an array: terrain reads cost what McTerrain's cell cache costs, not a HashMap<Long>. */
    private static final class Dense implements Terrain {
        static final int X0 = -100, Y0 = 40, Z0 = -100, SX = 260, SY = 60, SZ = 200;
        final int[] k = new int[SX * SY * SZ];
        final int ground;

        Dense(NavTest.World w) {
            this.ground = 64;
            for (int x = 0; x < SX; x++) for (int y = 0; y < SY; y++) for (int z = 0; z < SZ; z++) {
                this.k[(x * SY + y) * SZ + z] = w.kind(x + X0, y + Y0, z + Z0);
            }
        }

        @Override
        public int kind(int x, int y, int z) {
            int i = x - X0, j = y - Y0, l = z - Z0;
            if (i < 0 || j < 0 || l < 0 || i >= SX || j >= SY || l >= SZ) return y < this.ground ? Terrain.pack(Terrain.COLLIDE, 1.0F) : 0;
            return this.k[(i * SY + j) * SZ + l];
        }
    }

    private static void time(String name, Runnable op) {
        long warm = System.nanoTime() + (long) (seconds * 0.5E9);
        while (System.nanoTime() < warm) op.run();
        long n = 0;
        long start = System.nanoTime();
        long end = start + (long) (seconds * 1.0E9);
        long now;
        do {
            for (int i = 0; i < 16; i++) op.run();
            n += 16;
            now = System.nanoTime();
        } while (now < end);
        System.out.printf("%-38s %8.0f %8d%n", name, (now - start) / (double) n, n);
    }
}
