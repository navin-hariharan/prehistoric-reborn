package com.prehistoricreborn.config;

import com.prehistoricreborn.util.ModLog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * A config file in the game's config folder, holding one {@link ConfigSpec}: read when registered, written back
 * (with every setting, its comment and its range) whenever it is missing or has missing / invalid values, and read
 * again when it is edited while the game runs - like NeoForge's own config files, in the same TOML layout.
 * <p>
 * Reading handles the TOML that config files use (tables, dotted keys, booleans, integers, floats, strings, comments).
 * A value that is missing, of the wrong type or out of range goes back to its default (logged), and the file is
 * rewritten. Nothing here ever throws into the game: if the file can't be read or written, the defaults are used.
 */
public final class ConfigFile {
    private static final List<ConfigFile> FILES = new CopyOnWriteArrayList<>();
    private static volatile Thread watcher;

    private final ConfigSpec spec;
    private final Path file;
    private final Consumer<String> listener;
    /** What this class last wrote, so its own write doesn't count as an edit. */
    private volatile String lastWritten;

    private ConfigFile(ConfigSpec spec, Path file, Consumer<String> listener) {
        this.spec = spec;
        this.file = file;
        this.listener = listener;
    }

    /**
     * Reads (or creates) {@code <configDir>/<fileName>} for the spec, then keeps watching it for edits.
     *
     * @param listener told "loaded" now and "reloaded" after each edit (on the watcher thread, as NeoForge does)
     */
    public static void register(ConfigSpec spec, Path configDir, String fileName, Consumer<String> listener) {
        Objects.requireNonNull(spec);
        for (ConfigFile existing : FILES) {
            if (existing.spec == spec) return;                                // registered twice: keep the first
        }
        ConfigFile config = new ConfigFile(spec, configDir.resolve(fileName), listener);
        FILES.add(config);
        config.load(true);
        startWatcher(configDir);
    }

    public static void register(ConfigSpec spec, Path configDir, String fileName) {
        register(spec, configDir, fileName, what -> {});
    }

    // ---------------------------------------------------------------------------------------------- reading

    private synchronized void load(boolean first) {
        String text = null;
        if (Files.isRegularFile(this.file)) {
            try {
                text = Files.readString(this.file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                ModLog.warn("Couldn't read config {} ({}): using the defaults", this.file, e.toString());
            }
        }
        if (!first && text != null && text.equals(this.lastWritten)) return;  // our own write

        boolean rewrite = text == null;
        Map<String, Object> raw = new LinkedHashMap<>();
        if (text != null) {
            try {
                raw = parse(text);
            } catch (IllegalArgumentException e) {
                Path backup = this.file.resolveSibling(this.file.getFileName() + ".bak");
                ModLog.warn("Config {} is not valid TOML ({}): using the defaults; the broken file is kept as {}", this.file,
                        e.getMessage(), backup.getFileName());
                try {
                    Files.copy(this.file, backup, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException io) {
                    ModLog.warn("Couldn't back up {} ({})", this.file, io.toString());
                }
                rewrite = true;
            }
        }
        for (ConfigSpec.ConfigValue<?> value : this.spec.values()) {
            if (!apply(value, raw.get(value.id()))) rewrite = true;
        }
        if (rewrite) this.save();
        this.notifyListener(first ? "loaded" : "reloaded");
    }

    /** @return false if the value was missing or invalid (and so set to its default) */
    private <T> boolean apply(ConfigSpec.ConfigValue<T> value, Object raw) {
        if (raw == null) {
            value.reset();
            return false;
        }
        T parsed = value.parse(raw);
        if (parsed == null) {
            ModLog.warn("Config {}: {} = {} is not valid ({}): set back to {}", this.file.getFileName(), value.id(), raw,
                    value.rangeComment() != null ? value.rangeComment() : "true or false", value.getDefault());
            value.reset();
            return false;
        }
        value.setChecked(parsed);
        return true;
    }

    private void notifyListener(String what) {
        try {
            this.listener.accept(what);
        } catch (RuntimeException e) {
            ModLog.error("Config {} listener failed", this.file.getFileName(), e);
        }
    }

    /** The values of a TOML document by their dotted path ("table.key"): Boolean, Long, Double or String (arrays: their text). */
    static Map<String, Object> parse(String text) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (text.startsWith("﻿")) text = text.substring(1);
        String table = "";
        String[] lines = text.split("\r?\n", -1);
        for (int n = 0; n < lines.length; n++) {
            String line = stripComment(lines[n]).trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("[")) {
                boolean array = line.startsWith("[[");
                int end = line.lastIndexOf(array ? "]]" : "]");
                if (end < 0) throw new IllegalArgumentException("line " + (n + 1) + ": unclosed table header");
                String name = joinKey(splitKey(line.substring(array ? 2 : 1, end)));
                table = array ? "\u0000" + name : name;                        // arrays of tables: not used by this mod, skipped
                continue;
            }
            int eq = indexOutsideQuotes(line, '=');
            if (eq < 0) throw new IllegalArgumentException("line " + (n + 1) + ": expected key = value");
            String key = joinKey(splitKey(line.substring(0, eq)));
            String valueText = line.substring(eq + 1).trim();
            if (valueText.startsWith("[") && !valueText.endsWith("]")) {
                StringBuilder sb = new StringBuilder(valueText);             // a multi-line array
                while (++n < lines.length) {
                    String more = stripComment(lines[n]).trim();
                    sb.append(' ').append(more);
                    if (more.endsWith("]")) break;
                }
                valueText = sb.toString();
            }
            if (table.startsWith("\u0000")) continue;
            out.put(table.isEmpty() ? key : table + "." + key, parseValue(valueText, n + 1));
        }
        return out;
    }

    private static Object parseValue(String s, int line) {
        if (s.isEmpty()) throw new IllegalArgumentException("line " + line + ": missing value");
        if (s.equals("true")) return Boolean.TRUE;
        if (s.equals("false")) return Boolean.FALSE;
        char c = s.charAt(0);
        if (c == '"' || c == '\'') return unquote(s, line);
        if (c == '[' || c == '{') return s;                                   // arrays / inline tables: kept as text
        String num = s.replace("_", "");
        switch (num) {
            case "inf", "+inf" -> {
                return Double.POSITIVE_INFINITY;
            }
            case "-inf" -> {
                return Double.NEGATIVE_INFINITY;
            }
            case "nan", "+nan", "-nan" -> {
                return Double.NaN;
            }
            default -> {
            }
        }
        try {
            if (num.startsWith("0x")) return Long.parseLong(num.substring(2), 16);
            if (num.startsWith("0o")) return Long.parseLong(num.substring(2), 8);
            if (num.startsWith("0b")) return Long.parseLong(num.substring(2), 2);
            if (num.contains(".") || num.contains("e") || num.contains("E")) return Double.parseDouble(num);
            return Long.parseLong(num);
        } catch (NumberFormatException e) {
            return s;                                                         // dates and the like: kept as text
        }
    }

    private static String unquote(String s, int line) {
        char q = s.charAt(0);
        if (s.length() < 2 || s.charAt(s.length() - 1) != q) throw new IllegalArgumentException("line " + line + ": unclosed string");
        String body = s.substring(1, s.length() - 1);
        if (q == '\'') return body;                                           // literal string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < body.length(); i++) {
            char ch = body.charAt(i);
            if (ch != '\\' || i + 1 >= body.length()) {
                sb.append(ch);
                continue;
            }
            char e = body.charAt(++i);
            switch (e) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case 'r' -> sb.append('\r');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'u', 'U' -> {
                    int len = e == 'u' ? 4 : 8;
                    if (i + len < body.length()) {
                        try {
                            sb.appendCodePoint(Integer.parseInt(body.substring(i + 1, i + 1 + len), 16));
                            i += len;
                        } catch (RuntimeException ex) {
                            sb.append('\\').append(e);
                        }
                    }
                }
                default -> sb.append(e);
            }
        }
        return sb.toString();
    }

    /** The line without its # comment (a # inside a string stays). */
    private static String stripComment(String line) {
        int i = indexOutsideQuotes(line, '#');
        return i < 0 ? line : line.substring(0, i);
    }

    private static int indexOutsideQuotes(String s, char target) {
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\' && quote == '"') {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == target) {
                return i;
            }
        }
        return -1;
    }

    /** A (possibly dotted, possibly quoted) key or table name, split into its parts. */
    private static List<String> splitKey(String key) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        char quote = 0;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (quote != 0) {
                if (c == quote) {
                    quote = 0;
                } else {
                    cur.append(c);
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '.') {
                parts.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString().trim());
        return parts;
    }

    private static String joinKey(List<String> parts) {
        return String.join(".", parts);
    }

    // ---------------------------------------------------------------------------------------------- writing

    private synchronized void save() {
        String text = this.write();
        try {
            Files.createDirectories(this.file.getParent());
            Path tmp = this.file.resolveSibling(this.file.getFileName() + ".tmp");
            Files.writeString(tmp, text, StandardCharsets.UTF_8);
            this.lastWritten = text;
            try {
                Files.move(tmp, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, this.file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            ModLog.warn("Couldn't write config {} ({})", this.file, e.toString());
        }
    }

    /** The whole file: every value under its table, with its comment and range, in definition order (NeoForge's layout). */
    String write() {
        StringBuilder sb = new StringBuilder();
        List<String> table = null;
        for (ConfigSpec.ConfigValue<?> value : this.spec.values()) {
            List<String> t = value.path.subList(0, value.path.size() - 1);
            String indent = "\t".repeat(t.size());
            if (!t.equals(table)) {
                if (!t.isEmpty()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append("\t".repeat(t.size() - 1)).append('[');
                    for (int i = 0; i < t.size(); i++) {
                        if (i > 0) sb.append('.');
                        sb.append(bareOrQuoted(t.get(i)));
                    }
                    sb.append("]\n");
                }
                table = t;
            }
            for (String line : value.comment) {
                for (String part : line.split("\n", -1)) sb.append(indent).append('#').append(part).append('\n');
            }
            if (value.rangeComment() != null) sb.append(indent).append('#').append(value.rangeComment()).append('\n');
            sb.append(indent).append(bareOrQuoted(value.path.get(value.path.size() - 1))).append(" = ").append(writeValue(value)).append('\n');
        }
        return sb.toString();
    }

    private static <T> String writeValue(ConfigSpec.ConfigValue<T> value) {
        return value.write(value.get());
    }

    private static String bareOrQuoted(String key) {
        return key.matches("[A-Za-z0-9_-]+") ? key : "\"" + key.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    // ---------------------------------------------------------------------------------------------- watching

    private static synchronized void startWatcher(Path configDir) {
        if (watcher != null) return;
        WatchService service;
        try {
            Files.createDirectories(configDir);
            service = configDir.getFileSystem().newWatchService();
            configDir.register(service, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
        } catch (IOException | RuntimeException e) {
            ModLog.warn("Config files won't reload while the game runs ({})", e.toString());
            return;
        }
        Thread t = new Thread(() -> watch(service, configDir), "Prehistoric Reborn config watcher");
        t.setDaemon(true);
        watcher = t;
        t.start();
    }

    private static void watch(WatchService service, Path configDir) {
        try {
            while (true) {
                WatchKey key = service.take();
                Thread.sleep(300);                                            // let the editor finish writing
                List<Path> changed = new ArrayList<>();
                for (WatchEvent<?> event : key.pollEvents()) {
                    if (event.context() instanceof Path p) changed.add(configDir.resolve(p));
                }
                key.reset();
                for (ConfigFile config : FILES) {
                    if (changed.contains(config.file)) {
                        try {
                            config.load(false);
                        } catch (RuntimeException e) {
                            ModLog.error("Reloading config {} failed", config.file, e);
                        }
                    }
                }
            }
        } catch (InterruptedException | ClosedWatchServiceException e) {
            // the game is closing
        }
    }
}
