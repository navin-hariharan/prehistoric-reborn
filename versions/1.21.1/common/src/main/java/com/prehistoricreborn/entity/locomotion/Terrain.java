package com.prehistoricreborn.entity.locomotion;

/**
 * What the dinosaurs' path planner ({@link GroundPlanner}) needs to know about one block cell, packed in an int:
 * flag bits (low 16) and the top of the cell's collision shape in sixteenths (bits 16..23, 0..24 - a fence is 24).
 * Pure: the game reads it from block states ({@code McTerrain}), the anim harness builds voxel worlds by hand
 * (NavTest).
 */
public interface Terrain {
    /** Has a collision shape. */
    int COLLIDE = 1;
    /** A plant a big animal can crash through / trample (leaves, saplings, bushes, flowers, grass, ferns, crops, vines...). */
    int PLANT = 2;
    int WATER = 4;
    /** Lava - or any fluid that must never be entered: a modded fluid nothing says is safe ({@link #fluidFlags}). */
    int LAVA = 8;
    /** Fire, soul fire, a lit campfire: burns. */
    int FIRE = 16;
    /** Hurts what stands on it (magma block, a lit campfire as a floor). */
    int HURT_FLOOR = 32;
    /** A trap for the feet: powder snow, cobweb, honey (sinks in / sticks). Never stepped into. */
    int TRAP = 64;
    /** Sweet berry bush: slows and pricks small animals. */
    int BERRY = 128;
    /** A closed wooden door (passable only by an animal that opens doors). */
    int DOOR = 256;
    /** A door nothing can open by walking into it (iron). */
    int LOCKED = 512;
    /** Taller than a block (fences, walls): never a floor, never stepped onto. */
    int FENCE = 1024;
    /** Marked by stuck recovery: treat as solid for a while. */
    int AVOID = 2048;
    /** An open door / open gate: passable for a narrow body only. */
    int OPEN_DOOR = 4096;
    /** Cactus and the like: hurts what touches it. */
    int HURT_TOUCH = 8192;
    /** Unknown (unloaded chunk): solid. */
    int UNKNOWN = 16384;

    /** The packed cell: flags | (collision top in sixteenths << 16). Air = 0. */
    int kind(int x, int y, int z);

    static int pack(int flags, float top) {
        return flags | (Math.round(top * 16.0F) & 0xFF) << 16;
    }

    static float top(int kind) {
        return ((kind >> 16) & 0xFF) / 16.0F;
    }

    /**
     * What a non-empty fluid is to the planner. Modded fluids are unknown ground: unless a data tag or the vanilla water
     * tag says otherwise, one is never entered (like lava) - oil, acid, molten metal, poison... a dinosaur must not walk
     * or swim into something the planner can't judge. The tags (data/prehistoricreborn/tags/fluid/): dinosaur_dangerous
     * (never entered, even if it is also tagged water), dinosaur_swimmable (like water), dinosaur_passable (walked through
     * like air: harmless shallow fluids).
     */
    static int fluidFlags(boolean water, boolean lava, boolean dangerous, boolean swimmable, boolean passable) {
        if (dangerous) return LAVA;
        if (water || swimmable) return WATER;
        if (lava) return LAVA;
        return passable ? 0 : LAVA;
    }

    static boolean has(int kind, int flag) {
        return (kind & flag) != 0;
    }
}
