package com.prehistoricreborn.client.guidebook;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What the guidebook draws, read from the mod's assets (written by tools/guidebook/gen.py and art.py):
 * guidebook/layout.json (every position on the 576 x 320 page), guidebook/sprites.json (the sprite sheet) and
 * guidebook/animals.json (each animal's stats, drops, formula, skins...). Read once per resource reload, lazily.
 */
public final class GuideData {
    public static final String NS = PrehistoricReborn.MODID;

    public record Drop(String item, int min, int max) {}

    public record Variant(String id, String nameKey) {}

    public record Animal(String id, String group, String diet, String temper, String scene, int facts, List<String> abilities,
                         double health, double attack, double armor, double speed, int gHealth, int gAttack, int gArmor, int gSpeed,
                         List<Drop> drops, String tame, List<Variant> variants, String tier, List<String> parents, boolean why,
                         List<String> usedIn, String reproduction, double length, double height, boolean hatchStamp, String tameStamp) {}

    private static GuideData cache;

    public final JsonObject layout;
    public final Map<String, int[]> sprites = new HashMap<>();
    public final int sheetW, sheetH;
    public final Map<String, Animal> animals = new LinkedHashMap<>();

    private GuideData(JsonObject layout, JsonObject sprites, JsonObject book) {
        this.layout = layout;
        JsonArray size = sprites.getAsJsonArray("size");
        this.sheetW = size.get(0).getAsInt();
        this.sheetH = size.get(1).getAsInt();
        for (Map.Entry<String, JsonElement> e : sprites.getAsJsonObject("sprites").entrySet()) {
            this.sprites.put(e.getKey(), ints(e.getValue().getAsJsonArray()));
        }
        for (Map.Entry<String, JsonElement> e : book.getAsJsonObject("animals").entrySet()) {
            JsonObject a = e.getValue().getAsJsonObject();
            JsonObject st = a.getAsJsonObject("stats"), g = a.getAsJsonObject("gauges"), size2 = a.getAsJsonObject("size");
            JsonObject stamps = a.getAsJsonObject("stamps");
            List<Drop> drops = new ArrayList<>();
            for (JsonElement d : a.getAsJsonArray("drops")) {
                JsonObject o = d.getAsJsonObject();
                drops.add(new Drop(o.get("item").getAsString(), o.get("min").getAsInt(), o.get("max").getAsInt()));
            }
            List<Variant> variants = new ArrayList<>();
            for (JsonElement v : a.getAsJsonArray("variants")) {
                JsonObject o = v.getAsJsonObject();
                variants.add(new Variant(o.get("id").getAsString(), o.get("name").getAsString()));
            }
            String tier = "STAGE_1";
            List<String> parents = List.of();
            boolean why = false;
            if (a.has("formula") && a.get("formula").isJsonObject()) {
                JsonObject f = a.getAsJsonObject("formula");
                tier = f.get("tier").getAsString();
                parents = strings(f.getAsJsonArray("parents"));
                why = f.get("why").getAsBoolean();
            }
            JsonElement tamed = stamps.get("tamed");
            this.animals.put(e.getKey(), new Animal(e.getKey(), a.get("group").getAsString(), a.get("diet").getAsString(),
                    a.get("temper").getAsString(), a.get("scene").getAsString(), a.get("facts").getAsInt(), strings(a.getAsJsonArray("abilities")),
                    st.get("health").getAsDouble(), st.get("attack").getAsDouble(), st.get("armor").getAsDouble(), st.get("speed").getAsDouble(),
                    g.get("health").getAsInt(), g.get("attack").getAsInt(), g.get("armor").getAsInt(), g.get("speed").getAsInt(),
                    drops, a.get("tame").getAsString(), variants, tier, parents, why, strings(a.getAsJsonArray("used_in")),
                    a.get("reproduction").getAsString(), size2.get("length").getAsDouble(), size2.get("height").getAsDouble(),
                    stamps.get("hatched").getAsBoolean(), tamed == null || tamed.isJsonNull() ? null : tamed.getAsString()));
        }
    }

    /** The data, read on first use (and again after a resource reload, see {@link #invalidate()}). */
    public static GuideData get() {
        if (cache == null) {
            cache = new GuideData(read("layout.json"), read("sprites.json"), read("animals.json"));
        }
        return cache;
    }

    public static void invalidate() {
        cache = null;
    }

    private static JsonObject read(String file) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(NS, "guidebook/" + file);
        Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(rl);
        if (res.isEmpty()) {
            com.prehistoricreborn.util.ModLog.error("guidebook: missing {}", rl);
            return new JsonObject();
        }
        try (Reader r = res.get().openAsReader()) {
            return JsonParser.parseReader(r).getAsJsonObject();
        } catch (Exception e) {
            com.prehistoricreborn.util.ModLog.error("guidebook: can't read {}: {}", rl, e.toString());
            return new JsonObject();
        }
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : a) out.add(e.getAsString());
        return out;
    }

    private static int[] ints(JsonArray a) {
        int[] out = new int[a.size()];
        for (int i = 0; i < out.length; i++) out[i] = a.get(i).getAsInt();
        return out;
    }

    // ------------------------------------------------------------------------------------------ layout access

    private JsonElement at(String path) {
        JsonElement e = this.layout;
        for (String k : path.split("\\.")) {
            if (e == null || !e.isJsonObject()) return null;
            e = e.getAsJsonObject().get(k);
        }
        return e;
    }

    /** A number in layout.json ("profile.stat_step"). */
    public float f(String path) {
        JsonElement e = this.at(path);
        return e == null ? 0 : e.getAsFloat();
    }

    public int i(String path) {
        return Math.round(this.f(path));
    }

    /** A number of an array in layout.json ("profile.polaroid", 2). */
    public float f(String path, int index) {
        JsonElement e = this.at(path);
        return e == null || !e.isJsonArray() || index >= e.getAsJsonArray().size() ? 0 : e.getAsJsonArray().get(index).getAsFloat();
    }

    public int i(String path, int index) {
        return Math.round(this.f(path, index));
    }
}
