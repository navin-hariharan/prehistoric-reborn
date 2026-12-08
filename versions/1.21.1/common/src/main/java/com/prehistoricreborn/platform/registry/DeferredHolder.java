package com.prehistoricreborn.platform.registry;

import com.mojang.datafixers.util.Either;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

/**
 * A registry entry that is registered later (on NeoForge / Forge in their registry event, on Fabric during mod init).
 * Loader-neutral twin of NeoForge's DeferredHolder: same use - {@code get()} / {@code value()} once registered.
 * It is deliberately NOT a {@link Holder} itself: Forge patches Holder to extend Supplier of the registry type, which
 * clashes with Supplier of the entry type here. Wherever vanilla wants a Holder (mob effects, sounds, attributes...),
 * pass {@link #delegate()} - the registry's own Holder.Reference, which is also what vanilla compares by identity.
 */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    protected final ResourceKey<R> key;
    @Nullable
    private Holder<R> holder;

    protected DeferredHolder(ResourceKey<R> key) {
        this.key = Objects.requireNonNull(key);
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
        return new DeferredHolder<>(key);
    }

    @SuppressWarnings("unchecked")
    @Nullable
    protected Registry<R> registry() {
        return (Registry<R>) BuiltInRegistries.REGISTRY.get(this.key.registry());
    }

    private void bind(boolean throwOnMissingRegistry) {
        if (this.holder != null) return;
        Registry<R> registry = this.registry();
        if (registry != null) {
            this.holder = registry.getHolder(this.key).orElse(null);
        } else if (throwOnMissingRegistry) {
            throw new IllegalStateException("Registry not present for " + this + ": " + this.key.registry());
        }
    }

    @SuppressWarnings("unchecked")
    public T value() {
        this.bind(true);
        if (this.holder == null) throw new NullPointerException("Trying to access unbound value: " + this.key);
        return (T) this.holder.value();
    }

    @Override
    public T get() {
        return this.value();
    }

    /** The registry's own holder (a Holder.Reference): use it wherever vanilla keeps or compares holders. */
    public Holder<R> delegate() {
        this.bind(true);
        if (this.holder == null) throw new NullPointerException("Trying to access unbound value: " + this.key);
        return this.holder;
    }

    public ResourceLocation getId() {
        return this.key.location();
    }

    public ResourceKey<R> getKey() {
        return this.key;
    }

    public Optional<T> asOptional() {
        return this.isBound() ? Optional.of(this.value()) : Optional.empty();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return obj instanceof Holder<?> h && h.kind() == Holder.Kind.REFERENCE && h.unwrapKey().map(k -> k == this.key).orElse(false);
    }

    @Override
    public int hashCode() {
        return this.key.hashCode();
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "DeferredHolder{%s}", this.key);
    }

    public boolean isBound() {
        this.bind(false);
        return this.holder != null && this.holder.isBound();
    }

    public boolean is(ResourceLocation id) {
        return id.equals(this.key.location());
    }

    public boolean is(ResourceKey<R> key) {
        return key == this.key;
    }

    public boolean is(Predicate<ResourceKey<R>> filter) {
        return filter.test(this.key);
    }

    public boolean is(TagKey<R> tag) {
        this.bind(false);
        return this.holder != null && this.holder.is(tag);
    }

    public boolean is(Holder<R> other) {
        this.bind(false);
        //#if MC >= 12005
        return this.holder != null && this.holder.is(other);
        //#else
        //$$ return this.holder != null && (this.holder == other || other.unwrapKey().map(this.holder::is).orElse(false));
        //#endif
    }

    public Stream<TagKey<R>> tags() {
        this.bind(false);
        return this.holder != null ? this.holder.tags() : Stream.empty();
    }

    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(this.key);
    }

    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(this.key);
    }

    public Holder.Kind kind() {
        return Holder.Kind.REFERENCE;
    }

    public boolean canSerializeIn(HolderOwner<R> owner) {
        this.bind(false);
        return this.holder != null && this.holder.canSerializeIn(owner);
    }
}
