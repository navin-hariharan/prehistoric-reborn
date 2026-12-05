package com.prehistoricreborn.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * The mod's own config definition: a list of typed values, each with a path (table + key), a comment and a default.
 * The same builder calls as NeoForge's ModConfigSpec (push / pop / comment / define / defineInRange / build), so the
 * config classes read the same - but it is the mod's own code, identical on NeoForge, Forge and Fabric, with nothing
 * else to install. The values live in a TOML file in the game's config folder ({@link ConfigFile}), in the same layout
 * NeoForge used for this mod, so existing config files keep working.
 * <p>
 * {@link ConfigValue#get()} never throws: until the file is read it answers the default.
 */
public final class ConfigSpec {
    private final List<ConfigValue<?>> values;

    private ConfigSpec(List<ConfigValue<?>> values) {
        this.values = Collections.unmodifiableList(values);
    }

    /** Every value, in definition order (the order they are written to the file in). */
    public List<ConfigValue<?>> values() {
        return this.values;
    }

    /** Sets every value back to its default (before the file is read, or when it can't be). */
    void resetToDefaults() {
        for (ConfigValue<?> value : this.values) value.reset();
    }

    public static final class Builder {
        private final List<ConfigValue<?>> values = new ArrayList<>();
        private final List<String> path = new ArrayList<>();
        private String[] comment = new String[0];

        /** Opens a table: the following values go into [current.name]. */
        public Builder push(String name) {
            this.path.addAll(Arrays.asList(name.split("\\.")));
            return this;
        }

        /** Closes the last opened table. */
        public Builder pop() {
            if (this.path.isEmpty()) throw new IllegalStateException("pop() without push()");
            this.path.remove(this.path.size() - 1);
            return this;
        }

        /** The comment of the next value (one string per line). */
        public Builder comment(String... lines) {
            this.comment = lines.clone();
            return this;
        }

        public BooleanValue define(String key, boolean defaultValue) {
            return this.add(new BooleanValue(this.next(key), this.takeComment(), defaultValue));
        }

        public IntValue defineInRange(String key, int defaultValue, int min, int max) {
            check(defaultValue >= min && defaultValue <= max, key);
            return this.add(new IntValue(this.next(key), this.takeComment(), defaultValue, min, max));
        }

        public DoubleValue defineInRange(String key, double defaultValue, double min, double max) {
            check(defaultValue >= min && defaultValue <= max, key);
            return this.add(new DoubleValue(this.next(key), this.takeComment(), defaultValue, min, max));
        }

        public ConfigSpec build() {
            return new ConfigSpec(new ArrayList<>(this.values));
        }

        private List<String> next(String key) {
            List<String> full = new ArrayList<>(this.path);
            full.add(key);
            for (ConfigValue<?> v : this.values) {
                if (v.path.equals(full)) throw new IllegalArgumentException("Config value defined twice: " + String.join(".", full));
            }
            return List.copyOf(full);
        }

        private String[] takeComment() {
            String[] c = this.comment;
            this.comment = new String[0];
            return c;
        }

        private <V extends ConfigValue<?>> V add(V value) {
            this.values.add(value);
            return value;
        }

        private static void check(boolean ok, String key) {
            if (!ok) throw new IllegalArgumentException("Default of " + key + " is out of its range");
        }
    }

    /** One setting. */
    public abstract static class ConfigValue<T> implements Supplier<T> {
        final List<String> path;
        final String[] comment;
        final T defaultValue;
        private volatile T value;

        ConfigValue(List<String> path, String[] comment, T defaultValue) {
            this.path = path;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        @Override
        public T get() {
            return this.value;
        }

        public T getDefault() {
            return this.defaultValue;
        }

        /** The dotted path, e.g. "indominus_rex.maxHealth". */
        public String id() {
            return String.join(".", this.path);
        }

        void reset() {
            this.value = this.defaultValue;
        }

        void setChecked(T value) {
            this.value = value;
        }

        /** The value read from the file (Boolean, Long, Double or String), or null if it isn't valid for this setting. */
        abstract T parse(Object raw);

        /** The extra comment line describing the allowed values (null: none). */
        String rangeComment() {
            return null;
        }

        /** The value as TOML. */
        String write(T value) {
            return String.valueOf(value);
        }
    }

    public static final class BooleanValue extends ConfigValue<Boolean> {
        BooleanValue(List<String> path, String[] comment, boolean defaultValue) {
            super(path, comment, defaultValue);
        }

        @Override
        Boolean parse(Object raw) {
            return raw instanceof Boolean b ? b : null;
        }

        public boolean getAsBoolean() {
            return this.get();
        }
    }

    public static final class IntValue extends ConfigValue<Integer> {
        final int min, max;

        IntValue(List<String> path, String[] comment, int defaultValue, int min, int max) {
            super(path, comment, defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        Integer parse(Object raw) {
            long v;
            if (raw instanceof Long l) {
                v = l;
            } else if (raw instanceof Double d && d == Math.rint(d) && !d.isInfinite()) {
                v = d.longValue();
            } else {
                return null;
            }
            return v >= this.min && v <= this.max ? (int) v : null;
        }

        @Override
        String rangeComment() {
            return "Range: " + this.min + " ~ " + this.max;
        }

        public int getAsInt() {
            return this.get();
        }
    }

    public static final class DoubleValue extends ConfigValue<Double> {
        final double min, max;

        DoubleValue(List<String> path, String[] comment, double defaultValue, double min, double max) {
            super(path, comment, defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        Double parse(Object raw) {
            double v;
            if (raw instanceof Double d) {
                v = d;
            } else if (raw instanceof Long l) {
                v = l;
            } else {
                return null;
            }
            return !Double.isNaN(v) && v >= this.min && v <= this.max ? v : null;
        }

        @Override
        String rangeComment() {
            return "Range: " + this.min + " ~ " + this.max;
        }

        @Override
        String write(Double value) {
            // TOML wants a decimal point or an exponent on a float: Double.toString always gives one ("150.0", "1.0E-4")
            return Double.toString(value);
        }

        public double getAsDouble() {
            return this.get();
        }
    }
}
