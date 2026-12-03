package net.minecraft.util;
public final class Mth {
    public static final float PI = (float) Math.PI;
    public static final float DEG_TO_RAD = PI / 180.0F;
    public static final float RAD_TO_DEG = 180.0F / PI;
    public static float sin(float v) { return (float) Math.sin(v); }
    public static float cos(float v) { return (float) Math.cos(v); }
    public static float clamp(float v, float a, float b) { return v < a ? a : Math.min(v, b); }
    public static int clamp(int v, int a, int b) { return v < a ? a : Math.min(v, b); }
    public static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }
    public static float lerp(float t, float a, float b) { return a + t * (b - a); }
    public static int floor(float v) { return (int) Math.floor(v); }
    public static int floor(double v) { return (int) Math.floor(v); }
    public static float wrapDegrees(float v) { float f = v % 360.0F; if (f >= 180.0F) f -= 360.0F; if (f < -180.0F) f += 360.0F; return f; }
}
