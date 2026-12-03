package harness;

import com.prehistoricreborn.entity.flight.SnatchPhase;
import com.prehistoricreborn.entity.flight.SnatchPose;

/**
 * The flier harnesses' snatch driver: the synced inputs of {@link SnatchPose} (phase, holding, load, grip, near the
 * ground, a struggle) set by each harness's snatch sequence, ticked once per harness tick like the real entity does.
 */
public final class SnatchSeq {
    public static final SnatchPose sp = new SnatchPose();
    public static SnatchPhase phase = SnatchPhase.NONE;
    public static boolean holding, beak, near, struck;
    public static float load;

    private SnatchSeq() {}

    public static void tick() {
        sp.tick(phase, holding, load, beak, near, struck);
        struck = false;
    }

    public static void reset() {
        sp.reset();
        phase = SnatchPhase.NONE;
        holding = beak = near = struck = false;
        load = 0F;
    }
}
