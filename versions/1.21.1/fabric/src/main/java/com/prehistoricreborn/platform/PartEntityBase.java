package com.prehistoricreborn.platform;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
//#if MC >= 12100
import net.minecraft.server.level.ServerEntity;
//#endif
import net.minecraft.world.entity.Entity;

/**
 * Fabric version of the per-loader PartEntityBase (the common copy in src/main/java is the API the common code compiles
 * against; the Fabric build excludes it and compiles this one). A plain entity that is never added to the level, like
 * the ender dragon's parts; the multipart mixins (fabric/mixin: LevelMixin, ServerLevelMixin) make hit detection and
 * interaction find it, as NeoForge's / Forge's PartEntity support does.
 */
public abstract class PartEntityBase<T extends Entity> extends Entity {
    private final T parent;

    protected PartEntityBase(T parent) {
        super(parent.getType(), parent.level());
        this.parent = parent;
    }

    public T getParent() {
        return this.parent;
    }

    /** Reserves {@code count} consecutive entity ids and returns the first (parts follow their animal's id, MC-158205). */
    public static int reserveIds(net.minecraft.world.level.Level level, int count) {
        //#if MC >= 260200
        //$$ int first = level.getNextEntityId();                          // 26.2: the level hands out the ids (one at a time, in a row)
        //$$ for (int i = 1; i < count; i++) level.getNextEntityId();
        //$$ return first - 1;
        //#else
        return ENTITY_COUNTER.getAndAdd(count);                       // accessible: prehistoricreborn.accesswidener
        //#endif
    }

    @Override
    //#if MC >= 12100
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
    //#else
    //$$ public Packet<ClientGamePacketListener> getAddEntityPacket() {
    //#endif
        throw new UnsupportedOperationException("body parts are never sent on their own");
    }
}
