package com.prehistoricreborn.entity.locomotion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.ArrayList;
import java.util.List;

/**
 * A vanilla {@link Path} (so every goal that reads paths keeps working) that also knows, per node, HOW it is reached
 * (walk, stride, leap, drop, swim) and the exact floor height. Node coordinates are the body footprint's min corner,
 * which is what vanilla's Path#getEntityPosAtNode expects (it adds half the footprint: the body's centre).
 */
//#if MC >= 12109
//$$ public class DinoPath {
//$$     // 1.21.9 made Path final: a DinoPath wraps the vanilla Path it plans and is found again from it (lookup)
//$$     private static final java.util.Map<Path, DinoPath> BY_PATH = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
//$$     private final Path path;
//#else
public class DinoPath extends Path {
//#endif
    private final byte[] how;
    private final double[] floor;
    private final int[] cellX, cellZ;
    /** Plants pushed through at each node. */
    private final int[] plants;
    public final int window;

    private DinoPath(List<Node> nodes, BlockPos target, boolean reached, byte[] how, double[] floor, int[] cellX, int[] cellZ, int[] plants, int window) {
        //#if MC >= 12109
        //$$ this.path = new Path(nodes, target, reached);
        //$$ BY_PATH.put(this.path, this);
        //#else
        super(nodes, target, reached);
        //#endif
        this.how = how;
        this.floor = floor;
        this.cellX = cellX;
        this.cellZ = cellZ;
        this.plants = plants;
        this.window = window;
    }

    public static DinoPath of(List<GroundPlanner.Step> steps, BlockPos target, boolean reached, int window) {
        int n = steps.size();
        List<Node> nodes = new ArrayList<>(n);
        byte[] how = new byte[n];
        double[] floor = new double[n];
        int[] cx = new int[n], cz = new int[n], plants = new int[n];
        for (int i = 0; i < n; i++) {
            GroundPlanner.Step s = steps.get(i);
            Node node = new Node(s.ox, s.y, s.oz);
            node.type = s.how == GroundPlanner.SWIM ? PathType.WATER : PathType.WALKABLE;
            node.costMalus = 0.0F;
            nodes.add(node);
            how[i] = s.how;
            floor[i] = s.floor;
            cx[i] = s.x;
            cz[i] = s.z;
            plants[i] = s.plants;
        }
        return new DinoPath(nodes, target, reached, how, floor, cx, cz, plants, window);
    }

    /** This path with one more node at its end (the quarry moved a little: the path is extended, not re-planned). */
    public DinoPath extend(int x, int y, int z, double floor, BlockPos target, boolean replaceLast) {
        int keep = replaceLast ? this.getNodeCount() - 1 : this.getNodeCount();
        int n = keep + 1;
        List<Node> nodes = new ArrayList<>(n);
        byte[] how = new byte[n];
        double[] fl = new double[n];
        int[] cx = new int[n], cz = new int[n], pl = new int[n];
        for (int i = 0; i < keep; i++) {
            nodes.add(this.getNode(i));
            how[i] = this.how[i];
            fl[i] = this.floor[i];
            cx[i] = this.cellX[i];
            cz[i] = this.cellZ[i];
            pl[i] = this.plants[i];
        }
        int off = (this.window - 1) / 2;
        Node node = new Node(x - off, y, z - off);
        node.type = PathType.WALKABLE;
        nodes.add(node);
        how[keep] = GroundPlanner.WALK;
        fl[keep] = floor;
        cx[keep] = x;
        cz[keep] = z;
        DinoPath p = new DinoPath(nodes, target, this.canReach(), how, fl, cx, cz, pl, this.window);
        p.setNextNodeIndex(Math.min(this.getNextNodeIndex(), keep));
        return p;
    }

    public byte how(int i) {
        return this.how[i];
    }

    public double floor(int i) {
        return this.floor[i];
    }

    /** The body's centre at node i. */
    public double cx(int i) {
        return this.getNode(i).x + this.window * 0.5D;
    }

    public double cz(int i) {
        return this.getNode(i).z + this.window * 0.5D;
    }

    /** Reached by a leap or a stride (from node i - 1). */
    public boolean isJump(int i) {
        return this.how[i] == GroundPlanner.LEAP || this.how[i] == GroundPlanner.STRIDE;
    }

    /** A node a straight-line shortcut may not skip past (leaps, drops, swims: they need their own move). */
    public boolean isSpecial(int i) {
        return this.how[i] != GroundPlanner.WALK;
    }

    //#if MC >= 12109
    //$$ /** The DinoPath a vanilla path was made for, or null. */
    //$$ @org.jetbrains.annotations.Nullable
    //$$ public static DinoPath lookup(@org.jetbrains.annotations.Nullable Path path) {
    //$$     return path == null ? null : BY_PATH.get(path);
    //$$ }
    //$$
    //$$ /** The vanilla path (null for null). */
    //$$ @org.jetbrains.annotations.Nullable
    //$$ public static Path path(@org.jetbrains.annotations.Nullable DinoPath dp) {
    //$$     return dp == null ? null : dp.path;
    //$$ }
    //$$
    //$$ public int getNodeCount() { return this.path.getNodeCount(); }
    //$$ public Node getNode(int i) { return this.path.getNode(i); }
    //$$ public int getNextNodeIndex() { return this.path.getNextNodeIndex(); }
    //$$ public void setNextNodeIndex(int i) { this.path.setNextNodeIndex(i); }
    //$$ public boolean isDone() { return this.path.isDone(); }
    //$$ public boolean canReach() { return this.path.canReach(); }
    //#endif
}
