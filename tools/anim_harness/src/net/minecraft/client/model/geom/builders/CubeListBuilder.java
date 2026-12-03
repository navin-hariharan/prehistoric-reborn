package net.minecraft.client.model.geom.builders;
import java.util.*;
public class CubeListBuilder {
    final List<float[]> cubes = new ArrayList<>();
    private int u, v;
    public static CubeListBuilder create() { return new CubeListBuilder(); }
    public CubeListBuilder texOffs(int u, int v) { this.u = u; this.v = v; return this; }
    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d) {
        if (w <= 0 || h <= 0 || d <= 0) throw new IllegalArgumentException("bad box");
        cubes.add(new float[]{x, y, z, w, h, d, u, v}); return this;
    }
}
