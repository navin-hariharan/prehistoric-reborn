package net.minecraft.util;
public class RandomSource {
    private final java.util.Random r;
    private RandomSource(long seed) { r = new java.util.Random(seed); }
    public static RandomSource create() { return new RandomSource(42L); }
    public boolean nextBoolean() { return r.nextBoolean(); }
    public float nextFloat() { return r.nextFloat(); }
    public int nextInt(int n) { return r.nextInt(n); }
}
