package harness;

import com.prehistoricreborn.client.model.MaiasauraModel;
import com.prehistoricreborn.client.model.MaiasauraPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** The Maiasaura model (the shared hadrosaur rig + MaiasauraPoser): every gait - on four legs and on two - state and
 *  action, the call, browsing high, standing guard over the colony (the sentinel stand), then the foot-slide test;
 *  then FEEDING THE YOUNG (the poser: head down over a nestling, the bill working) - eased in and out with no pops, and
 *  the feet must not move. */
public class MaiaHarness {
    /** The generated model with the Maiasaura's poser on top; FEED drives it (the entity's feedYoung in game). */
    static final class Posed extends MaiasauraModel<IndominusRex> {
        static float FEED;
        private final MaiasauraPoser poser = new MaiasauraPoser(this);

        Posed(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.poser.pose(FEED, ageInTicks);
        }
    }

    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new Posed(MaiasauraModel.createBodyLayer().bakeRoot()), "poses_maia.json");
        // ---- feeding the young
        HadrosaurHarness.rex = new HadrosaurHarness.Stub();
        HadrosaurHarness.model = new Posed(MaiasauraModel.createBodyLayer().bakeRoot());
        HadrosaurHarness.parts = HadrosaurHarness.model.root().getAllParts().toList();
        HadrosaurHarness.parent.clear();
        HadrosaurHarness.link(HadrosaurHarness.model.root());
        HadrosaurHarness.last.clear();
        HadrosaurHarness.jumpByPhase.clear();
        HadrosaurHarness.json = new StringBuilder("{");
        HadrosaurHarness.problems = 0;
        HadrosaurHarness.worstJump = 0;
        HadrosaurHarness.speed = 0;
        HadrosaurHarness.rex.state = IndominusState.IDLE;
        HadrosaurHarness.run("young_settle", 40, -1);
        Map<String, ModelPart> byName = new HashMap<>();
        HadrosaurHarness.parts.forEach(p -> byName.put(p.name, p));
        String[] feet = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
        HadrosaurHarness.phase = "feed_young_down";
        for (int t = 1; t <= 10; t++) { Posed.FEED = t / 10F; HadrosaurHarness.tick(); }
        HadrosaurHarness.run("feed_young", 50, 20);
        HadrosaurHarness.run("feed_young_drop", 10, 4);
        // the feet with the feeding layer against the same frame without it: the poser must not move them
        double drift = 0;
        float age = HadrosaurHarness.rex.tickCount + 0.5F;
        float[][] with = new float[feet.length][];
        HadrosaurHarness.model.setupAnim(HadrosaurHarness.rex, 0, 0, age, 0, 0);
        for (int i = 0; i < feet.length; i++) with[i] = HadrosaurHarness.world(byName.get(feet[i]));
        Posed.FEED = 0F;
        HadrosaurHarness.model.setupAnim(HadrosaurHarness.rex, 0, 0, age, 0, 0);
        for (int i = 0; i < feet.length; i++) {
            float[] w = HadrosaurHarness.world(byName.get(feet[i]));
            drift = Math.max(drift, Math.abs(w[0] - with[i][0]) + Math.abs(w[1] - with[i][1]) + Math.abs(w[2] - with[i][2]));
        }
        Posed.FEED = 1F;
        HadrosaurHarness.phase = "feed_young_up";
        for (int t = 9; t >= 0; t--) { Posed.FEED = t / 10F; HadrosaurHarness.tick(); }
        // standing guard over the colony (the sentinel stand) while it watches
        HadrosaurHarness.phase = "guard_up";
        for (int i = 1; i <= 20; i++) { HadrosaurHarness.rex.stand = i / 20F; HadrosaurHarness.tick(); }
        HadrosaurHarness.run("guard", 30, 20);
        HadrosaurHarness.phase = "guard_down";
        for (int i = 19; i >= 0; i--) { HadrosaurHarness.rex.stand = i / 20F; HadrosaurHarness.tick(); }
        float young = 0;
        for (Map.Entry<String, Float> e : HadrosaurHarness.jumpByPhase.entrySet()) young = Math.max(young, e.getValue());
        System.out.printf("feeding the young: problems %d, largest frame jump %.3f rad, feet moved %.3f units%n",
                HadrosaurHarness.problems, young, drift);
        // merge the new poses into the poses file
        Path f = Path.of("poses_maia.json");
        String all = Files.readString(f).trim();
        StringBuilder extra = HadrosaurHarness.json;
        extra.setLength(extra.length() - 1);
        Files.writeString(f, all.substring(0, all.length() - 1) + "," + extra.substring(1) + "}");
        boolean ok = HadrosaurHarness.problems == 0 && young < 0.35F && drift < 0.01;
        System.out.println(ok ? "FEEDING THE YOUNG OK (FEET STAY PLANTED)" : "FEEDING THE YOUNG: PROBLEMS");
        if (!ok) System.exit(1);
    }
}
