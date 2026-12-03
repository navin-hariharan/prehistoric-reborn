package net.minecraft.client.model.geom;
public final class PartPose {
    public final float x, y, z, xRot, yRot, zRot;
    private PartPose(float x, float y, float z, float a, float b, float c) { this.x = x; this.y = y; this.z = z; xRot = a; yRot = b; zRot = c; }
    public static PartPose offsetAndRotation(float x, float y, float z, float a, float b, float c) { return new PartPose(x, y, z, a, b, c); }
}
