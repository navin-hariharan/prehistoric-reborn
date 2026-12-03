package net.minecraft.resources;
public class ResourceLocation {
    private final String s;
    private ResourceLocation(String s) { this.s = s; }
    public static ResourceLocation fromNamespaceAndPath(String ns, String p) { return new ResourceLocation(ns + ":" + p); }
    public String toString() { return s; }
}
