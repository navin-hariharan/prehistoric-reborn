package com.prehistoricreborn.compat.jade;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import snownee.jade.api.ITooltip;

/**
 * The one layout every animal's Jade tooltip goes through (the 125 animals: the plugin's per-species blocks and the
 * newer animals' IndominusRex#jadeLines alike). Under Jade's own name and health bar:
 * <ul>
 *   <li><b>compact</b> (the default): the sex and age ("♀ Female · Baby ⌛4:20", with "Shift: +5" when more is
 *       hidden), who owns it (with its orders: "Tamed by Steve · Saddled"), and its one or two most pressing states
 *       (a hunt, a danger first);</li>
 *   <li><b>details</b> (Jade's detail key, Shift by default): every state, then the colours, genes, herd sizes, horns
 *       and the rest - short ones packed onto one row ("Colours: Ember · Herd of 5").</li>
 * </ul>
 * Where a line goes is decided by its lang key ({@link #OWNER}, {@link #ORDERS}, {@link #DETAIL}; every other key is a
 * state), so a new animal's lines need nothing more. Every row is wrapped at {@link #WRAP} GUI pixels (Jade does not
 * wrap text): measured with the widths of Minecraft's default font, without naming a client class (this plugin is also
 * loaded on a dedicated server). tools/qa/jade_audit.py reads these lists and checks every animal against them.
 */
public final class JadeLines {
    /** The widest a row may get (GUI pixels). */
    public static final int WRAP = 180;
    /** The most rows of the animal's own (under Jade's name and health) in detailed mode. */
    public static final int DETAIL_MAX = 8;
    /** The most rows of the animal's own in compact mode (a state that wraps can push a second one out). */
    public static final int COMPACT_MAX = 4;
    private static final String P = "jade.prehistoricreborn.";

    // the lang keys (after "jade.prehistoricreborn.": a whole key, or its last part; "x*": the last part starts with x)
    /** Who it belongs to (or trusts): the compact owner row. */
    static final String[] OWNER = {"tamed", "tamed_by", "tamed_unknown", "tamed_staying", "owner", "friend", "imprinted",
            "trust", "bond", "trusts"};
    /** Its orders and gear: on the owner row ("Tamed by Steve · Saddled · Staying"). */
    static final String[] ORDERS = {"saddled", "staying", "sitting", "stay", "mode.follow", "mode.sit", "mode.wander",
            "wandering", "paraceratherium.following"};
    /** Only with Jade's detail key: looks, kin, genes, records, roles and background. */
    static final String[] DETAIL = {"genes", "hunt.tactic", "colours", "coat", "skin", "hide", "plumage", "stamina", "breath", "hybrid",
            "archosaur", "crocodilian", "synapsid", "amphibian", "herd", "pack", "pack_bold", "pack_timid", "flock", "group",
            "clan", "pride", "family", "creche", "cohort", "content", "alone", "paired", "pair", "mate", "horns*", "horn_*",
            "tusks_*", "teeth", "scars", "marks", "territory", "repelled", "planted", "learners", "calls", "snatched",
            "survived", "fears_nothing", "biggest", "giant", "magical", "armoured", "base", "ballast", "desert", "riders",
            "trusted", "mixed_herd", "male", "female", "bull", "cow", "hatchling", "juvenile", "adult", "leader",
            "matriarch", "elder", "lookout", "sentinel", "sentry", "giants", "laying", "wild_likes", "bloodrage",
            "half_tooth", "cracked", "comb", "breeding", "in_colour", "warmed", "cold", "warm", "dimetrodon.hot",
            "mud_coat", "dust_coat", "sex.can_change"};
    /** Its colour scheme: the scheme's "(where it comes from)" is dropped. */
    private static final String[] SCHEME = {"colours", "coat", "skin", "hide", "plumage"};

    /** GUI-pixel advances of the default font for ' ' .. '~' (a glyph's width + 1; tools/lab_art/mcfont.py). */
    private static final String ASCII = "42466662444626266666666666225656766666666466666666666666666464663666665662653666666646666664247";

    private JadeLines() {
    }

    enum Tier { OWNER, ORDERS, STATUS, DETAIL }

    // =============================================================================================== the layout

    /**
     * Adds an animal's rows to Jade's tooltip.
     *
     * @param head    the sex and age row
     * @param lines   everything else the animal has to say, in its own order
     * @param details whether Jade's detail key is held
     */
    public static void emit(ITooltip tooltip, MutableComponent head, List<Component> lines, boolean details) {
        List<Component> owner = new ArrayList<>(), orders = new ArrayList<>(), status = new ArrayList<>(), detail = new ArrayList<>();
        for (Component line : lines) {
            switch (tier(line)) {
                case OWNER -> owner.add(line);
                case ORDERS -> orders.add(line);
                case STATUS -> status.add(line);
                case DETAIL -> detail.add(scheme(line));
            }
        }
        status.sort(java.util.Comparator.comparingInt(JadeLines::priority));   // (stable: same rank keeps its order)
        // the owner row: "Tamed by Steve · Saddled · Staying" (the orders on a row of their own if that is too wide)
        List<Component> ownerRows = new ArrayList<>();
        if (!owner.isEmpty()) {
            List<Component> row = new ArrayList<>();
            row.add(owner.get(0));
            row.addAll(orders);
            Component joined = join(row);
            if (orders.isEmpty() || width(joined) <= WRAP) {
                ownerRows.addAll(wrap(joined));
            } else {
                ownerRows.addAll(wrap(owner.get(0)));
                ownerRows.addAll(wrap(join(orders)));
            }
            detail.addAll(0, owner.subList(1, owner.size()));
        } else if (!orders.isEmpty()) {
            status.add(0, join(orders));
        }
        List<Component> rows = new ArrayList<>();
        if (!details) {
            // the one or two most pressing states, as long as the whole stays within COMPACT_MAX rows
            List<Component> top = new ArrayList<>(status.subList(0, Math.min(ownerRows.isEmpty() ? 2 : 1, status.size())));
            List<Component> statusRows;
            while (true) {
                statusRows = new ArrayList<>();
                for (Component c : pack(top)) statusRows.addAll(wrap(c));
                if (top.size() <= 1 || 1 + ownerRows.size() + statusRows.size() <= COMPACT_MAX) break;
                top.remove(top.size() - 1);
            }
            int hidden = status.size() - top.size() + detail.size();
            if (hidden > 0) head = Component.empty().append(head).append(sep())
                    .append(Component.translatable(P + "more", hidden).withStyle(ChatFormatting.DARK_GRAY));
            rows.addAll(wrap(head));
            rows.addAll(ownerRows);
            rows.addAll(statusRows);
        } else {
            // every state, then the details; too many: the least pressing states make room for the details first
            List<Component> detailRows = new ArrayList<>();
            for (Component c : pack(detail)) detailRows.addAll(wrap(c));
            List<Component> kept = new ArrayList<>(status);
            List<Component> statusRows;
            while (true) {
                statusRows = new ArrayList<>();
                for (Component c : kept) statusRows.addAll(wrap(c));
                if (kept.size() <= 2 || 1 + ownerRows.size() + statusRows.size() + detailRows.size() <= DETAIL_MAX) break;
                kept.remove(kept.size() - 1);
            }
            rows.addAll(wrap(head));
            rows.addAll(ownerRows);
            rows.addAll(statusRows);
            rows.addAll(detailRows);
            if (rows.size() > DETAIL_MAX) {
                rows = new ArrayList<>(rows.subList(0, DETAIL_MAX));
                rows.set(DETAIL_MAX - 1, Component.literal("\u2026").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        rows.forEach(tooltip::add);
    }

    /** Adds rows to a block's tooltip, each wrapped. */
    public static void addWrapped(ITooltip tooltip, Component line) {
        wrap(line).forEach(tooltip::add);
    }

    static Tier tier(Component line) {
        String key = keyOf(line);
        if (key == null) return Tier.STATUS;
        String rest = key.startsWith(P) ? key.substring(P.length()) : key;
        if (listed(rest, OWNER)) return Tier.OWNER;
        if (listed(rest, ORDERS)) return Tier.ORDERS;
        if (listed(rest, DETAIL)) return Tier.DETAIL;
        return Tier.STATUS;
    }

    private static boolean listed(String rest, String[] list) {
        String last = rest.substring(rest.lastIndexOf('.') + 1);
        for (String e : list) {
            if (e.endsWith("*")) {
                String p = e.substring(0, e.length() - 1);
                if (rest.startsWith(p) || last.startsWith(p)) return true;
            } else if (rest.equals(e) || rest.endsWith("." + e)) {
                return true;
            }
        }
        return false;
    }

    private static String keyOf(Component line) {
        return line.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }

    /** 0 the hunt, 1 a danger (red), 2 a warning or display (gold, yellow, purple), 3 the rest. */
    private static int priority(Component line) {
        String key = keyOf(line);
        if (key != null && key.startsWith(P + "hunt.")) return 0;
        TextColor colour = line.getStyle().getColor();
        if (colour == null) return 3;
        int v = colour.getValue();
        if (v == rgb(ChatFormatting.RED) || v == rgb(ChatFormatting.DARK_RED)) return 1;
        if (v == rgb(ChatFormatting.GOLD) || v == rgb(ChatFormatting.YELLOW) || v == rgb(ChatFormatting.LIGHT_PURPLE)) return 2;
        return 3;
    }

    private static int rgb(ChatFormatting f) {
        net.minecraft.network.chat.TextColor c = net.minecraft.network.chat.TextColor.fromLegacyFormat(f);
        return c == null ? -1 : c.getValue();
    }

    private static Component sep() {
        return Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY);
    }

    private static Component join(List<Component> parts) {
        MutableComponent out = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) out.append(sep());
            out.append(parts.get(i));
        }
        return out;
    }

    /** Short lines joined with " · " while the row stays within {@link #WRAP}. */
    static List<Component> pack(List<Component> lines) {
        List<Component> out = new ArrayList<>();
        int w = 0;
        for (Component line : lines) {
            int lw = width(line);
            if (!out.isEmpty() && w + width(" · ") + lw <= WRAP) {
                out.set(out.size() - 1, Component.empty().append(out.get(out.size() - 1)).append(sep()).append(line));
                w += width(" · ") + lw;
            } else {
                out.add(line);
                w = lw;
            }
        }
        return out;
    }

    /** A colour-scheme line without the scheme's "(the park game)" and the like. */
    private static Component scheme(Component line) {
        String key = keyOf(line);
        if (key == null || !listed(key.substring(key.startsWith(P) ? P.length() : 0), SCHEME)) return line;
        MutableComponent out = Component.empty();
        for (Run r : runs(line)) out.append(Component.literal(r.text.replaceAll("\\s*\\([^)]*\\)", "")).setStyle(r.style));
        return out;
    }

    // =============================================================================================== the text

    private record Run(Style style, String text) {
    }

    /** The line as plain runs of text, each with its style (translations resolved). */
    private static List<Run> runs(Component line) {
        List<Run> out = new ArrayList<>();
        line.visit((style, text) -> {
            if (!text.isEmpty()) out.add(new Run(style, text));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    /** The width of a character in the default font (GUI pixels; bold one more). */
    static int advance(char c, boolean bold) {
        int a;
        if (c >= ' ' && c <= '~') a = ASCII.charAt(c - ' ') - '0';
        else if (c == '\u00b7') a = 2;
        else if (c == '\u2022') a = 3;
        else if (c == '\u2640') a = 4;
        else if (Character.isLetterOrDigit(c) && c < 0x0530) a = 6;      // Latin, Greek, Cyrillic
        else a = 8;                                                       // symbols, CJK (unifont): wide, to be safe
        return a + (bold ? 1 : 0);
    }

    static int width(String s) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += advance(s.charAt(i), false);
        return w;
    }

    static int width(Component line) {
        int w = 0;
        for (Run r : runs(line)) {
            for (int i = 0; i < r.text.length(); i++) w += advance(r.text.charAt(i), r.style.isBold());
        }
        return w;
    }

    /**
     * The line in rows no wider than {@link #WRAP}: broken after the last space that fits (like vanilla's
     * StringSplitter), a word wider than a whole row broken inside; styles kept.
     */
    static List<Component> wrap(Component line) {
        List<Run> runs = runs(line);
        int total = 0;
        for (Run r : runs) for (int i = 0; i < r.text.length(); i++) total += advance(r.text.charAt(i), r.style.isBold());
        if (total <= WRAP) return List.of(line);
        // every character with its style; then the break points
        StringBuilder all = new StringBuilder();
        List<Style> styles = new ArrayList<>();
        for (Run r : runs) {
            all.append(r.text);
            for (int i = 0; i < r.text.length(); i++) styles.add(r.style);
        }
        List<Component> rows = new ArrayList<>();
        int start = 0, n = all.length();
        while (start < n) {
            int w = 0, lastSpace = -1, end = start;
            while (end < n) {
                char c = all.charAt(end);
                int a = advance(c, styles.get(end).isBold());
                if (c == ' ') lastSpace = end;
                if (w + a > WRAP && end > start) break;
                w += a;
                end++;
            }
            int cut = end >= n ? n : lastSpace > start ? lastSpace : end;
            rows.add(row(all, styles, start, cut));
            start = cut;
            while (start < n && all.charAt(start) == ' ') start++;
        }
        return rows;
    }

    private static Component row(StringBuilder all, List<Style> styles, int from, int to) {
        MutableComponent out = Component.empty();
        int i = from;
        while (i < to) {
            int j = i;
            while (j < to && styles.get(j).equals(styles.get(i))) j++;
            out.append(Component.literal(all.substring(i, j)).setStyle(styles.get(i)));
            i = j;
        }
        return out;
    }
}
