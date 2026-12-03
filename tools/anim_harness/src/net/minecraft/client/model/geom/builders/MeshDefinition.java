package net.minecraft.client.model.geom.builders;
import net.minecraft.client.model.geom.PartPose;
public class MeshDefinition {
    private final PartDefinition root = new PartDefinition("root", PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0), new java.util.ArrayList<>());
    public PartDefinition getRoot() { return root; }
}
