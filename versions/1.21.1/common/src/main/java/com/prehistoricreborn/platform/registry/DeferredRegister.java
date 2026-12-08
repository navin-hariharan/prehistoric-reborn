package com.prehistoricreborn.platform.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Loader-neutral twin of NeoForge's DeferredRegister: the mod's registries list their entries here (in the registry
 * classes' static fields) and each loader puts them into the game's registries at its own time - NeoForge and Forge in
 * their RegisterEvent, Fabric directly during mod init (see the loader modules' registration code). Entries are
 * created in declaration order.
 */
public class DeferredRegister<T> {
    /** Every register the mod made, in creation order (the loaders walk this list). */
    private static final List<DeferredRegister<?>> ALL = new ArrayList<>();

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
    private boolean registered;

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = registryKey;
        this.namespace = namespace;
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        return new DeferredRegister<>(registryKey, namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    /** All registers created so far (a copy). */
    public static List<DeferredRegister<?>> all() {
        synchronized (ALL) {
            return Collections.unmodifiableList(new ArrayList<>(ALL));
        }
    }

    @SuppressWarnings("unchecked")
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        if (this.registered) throw new IllegalStateException("Cannot register new entries to DeferredRegister after it has been registered: " + name);
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.namespace, name);
        DeferredHolder<T, I> holder = this.createHolder(ResourceKey.create((ResourceKey<? extends Registry<T>>) this.registryKey, id));
        if (this.entries.putIfAbsent(holder, supplier) != null) throw new IllegalArgumentException("Duplicate registration " + name);
        return holder;
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<T> key) {
        return DeferredHolder.create(key);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.registryKey;
    }

    public String getNamespace() {
        return this.namespace;
    }

    /** The entries in registration order. */
    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableSet(this.entries.keySet());
    }

    /**
     * Called by the loader code once, at the moment this registry accepts entries: creates every value (in order) and
     * hands it to {@code sink} (which puts it into the game registry).
     */
    public void registerAll(BiConsumer<ResourceLocation, T> sink) {
        if (this.registered) return;
        this.registered = true;
        for (Map.Entry<DeferredHolder<T, ? extends T>, Supplier<? extends T>> e : this.entries.entrySet()) {
            com.prehistoricreborn.platform.version.VersionCompat.REGISTERING.set(e.getKey().getId());   // (block / item ids, 1.21.2+)
            try {
                sink.accept(e.getKey().getId(), e.getValue().get());
            } finally {
                com.prehistoricreborn.platform.version.VersionCompat.REGISTERING.remove();
            }
        }
    }

    /** Blocks: register returns a {@link DeferredBlock}. */
    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Registries.BLOCK, namespace);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> supplier) {
            return (DeferredBlock<B>) super.register(name, supplier);
        }

        @Override
        protected <I extends Block> DeferredHolder<Block, I> createHolder(ResourceKey<Block> key) {
            return DeferredBlock.createBlock(key);
        }
    }

    /** Items: register returns a {@link DeferredItem}. */
    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(Registries.ITEM, namespace);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> supplier) {
            return (DeferredItem<I>) super.register(name, supplier);
        }

        @Override
        protected <I extends Item> DeferredHolder<Item, I> createHolder(ResourceKey<Item> key) {
            return DeferredItem.createItem(key);
        }
    }
}
