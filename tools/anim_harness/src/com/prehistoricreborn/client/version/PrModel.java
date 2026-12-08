package com.prehistoricreborn.client.version;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

/** Stand-in for the mod's model base class (client.version.PrModel: a HierarchicalModel on 1.21.1). */
public abstract class PrModel<T> extends HierarchicalModel<T> {
    protected PrModel(ModelPart root) {
    }
}
