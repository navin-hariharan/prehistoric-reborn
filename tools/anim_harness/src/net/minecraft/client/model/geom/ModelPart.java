package net.minecraft.client.model.geom;
import java.util.*;
import java.util.stream.Stream;
public final class ModelPart {
    public float x, y, z, xRot, yRot, zRot, xScale = 1, yScale = 1, zScale = 1;
    public boolean visible = true;
    public boolean skipDraw;
    public final String name;
    public final Map<String, ModelPart> children;
    public final List<float[]> cubes;
    private PartPose initial;
    public ModelPart(String name, PartPose pose, Map<String, ModelPart> children, List<float[]> cubes) {
        this.name = name; this.initial = pose; this.children = children; this.cubes = cubes; loadPose(pose);
    }
    public ModelPart getChild(String n) {
        ModelPart p = children.get(n);
        if (p == null) throw new NoSuchElementException("Can't find part " + n);
        return p;
    }
    public boolean hasChild(String n) { return children.containsKey(n); }
    public void render(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, int color) {}
    public void loadPose(PartPose p) { x = p.x; y = p.y; z = p.z; xRot = p.xRot; yRot = p.yRot; zRot = p.zRot; xScale = yScale = zScale = 1; }
    public void resetPose() { loadPose(initial); }
    public PartPose getInitialPose() { return initial; }
    public void setInitialPose(PartPose p) { initial = p; }
    public Stream<ModelPart> getAllParts() { return Stream.concat(Stream.of(this), children.values().stream().flatMap(ModelPart::getAllParts)); }
}
