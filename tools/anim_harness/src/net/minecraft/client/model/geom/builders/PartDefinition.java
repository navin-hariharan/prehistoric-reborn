package net.minecraft.client.model.geom.builders;
import net.minecraft.client.model.geom.*;
import java.util.*;
public class PartDefinition {
    final String name; final PartPose pose; final List<float[]> cubes;
    final Map<String, PartDefinition> children = new LinkedHashMap<>();
    PartDefinition(String name, PartPose pose, List<float[]> cubes) { this.name = name; this.pose = pose; this.cubes = cubes; }
    public PartDefinition addOrReplaceChild(String n, CubeListBuilder b, PartPose p) {
        PartDefinition c = new PartDefinition(n, p, b.cubes); children.put(n, c); return c;
    }
    ModelPart bake() {
        Map<String, ModelPart> m = new LinkedHashMap<>();
        for (PartDefinition c : children.values()) m.put(c.name, c.bake());
        return new ModelPart(name, pose, m, cubes);
    }
}
