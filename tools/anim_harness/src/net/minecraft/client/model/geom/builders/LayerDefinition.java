package net.minecraft.client.model.geom.builders;
import net.minecraft.client.model.geom.ModelPart;
public class LayerDefinition {
    private final MeshDefinition mesh; public final int w, h;
    private LayerDefinition(MeshDefinition m, int w, int h) { mesh = m; this.w = w; this.h = h; }
    public static LayerDefinition create(MeshDefinition m, int w, int h) { return new LayerDefinition(m, w, h); }
    public ModelPart bakeRoot() { return mesh.getRoot().bake(); }
}
