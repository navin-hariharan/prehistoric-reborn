package com.prehistoricreborn.client.guidebook;

import com.prehistoricreborn.client.guidebook.GuideData.Animal;
import com.prehistoricreborn.client.guidebook.GuideData.Drop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

import static com.prehistoricreborn.client.guidebook.GuideScreen.INK;
import static com.prehistoricreborn.client.guidebook.GuideScreen.LIGHT;
import static com.prehistoricreborn.client.guidebook.GuideScreen.LINK;
import static com.prehistoricreborn.client.guidebook.GuideScreen.MUTED;
import static com.prehistoricreborn.client.guidebook.GuideScreen.CREAM;
import static com.prehistoricreborn.client.guidebook.GuideScreen.P;
import static com.prehistoricreborn.client.guidebook.GuideScreen.tr;
import static com.prehistoricreborn.client.guidebook.GuideScreen.ui;

/** An animal's three spreads: the profile, its abilities with its skins and taming, its genetics (preview.py: profile(), abilities(), genetics()). */
final class GuidePages {
    private static final String NS = GuideData.NS;

    private GuidePages() {}

    private static String name(String id) {
        return tr("entity." + NS + "." + id);
    }

    private static String speedWord(double sp) {
        double[] lim = {0.22, 0.27, 0.32, 0.37};
        String[] w = {"slow", "steady", "quick", "fast"};
        for (int i = 0; i < lim.length; i++) if (sp < lim[i]) return ui("stat.speed." + w[i]);
        return ui("stat.speed.very_fast");
    }

    static void profile(GuideScreen s, GuiGraphics g, Animal a) {
        GuideData d = s.data();
        String aid = a.id();
        s.ribbonFor(g, name(aid), a.group());
        float x = d.f("profile.diet", 0), y = d.f("profile.diet", 1);
        s.spriteAt(g, "glyph_diet_" + (a.diet().equals("insectivore") ? "carnivore" : a.diet()), x, y);
        s.text(g, ui("diet." + a.diet()), x + 13, y + 1, INK, 1, 0, -1);
        x = d.f("profile.era_label", 0);
        y = d.f("profile.era_label", 1);
        s.spriteAt(g, "glyph_era", x, y);
        s.text(g, ui("label.era"), x + 13, y + 1, INK, 1, 0, -1);
        // the photo: click it for the big picture
        x = d.f("profile.polaroid", 0);
        y = d.f("profile.polaroid", 1);
        float w = d.f("profile.polaroid", 2), h = d.f("profile.polaroid", 3);
        s.spriteAt(g, "polaroid", x, y);
        s.hoverOutline(g, "polaroid", x, y, w, h);
        s.sheetPart(g, aid, "photo", d.f("profile.photo", 0), d.f("profile.photo", 1), 0, 0);
        s.spriteAt(g, "paperclip", d.f("profile.clip", 0), d.f("profile.clip", 1));
        s.hotspot(x, y, w, h, s::showPopup, Component.literal(ui("photo.tip")));
        float tx = d.f("profile.temper", 0), ty = d.f("profile.temper", 1);
        s.spriteAt(g, "temper_" + a.temper(), tx, ty);
        s.hotspot(tx, ty, 13, 13, null, Component.literal(ui("temper." + a.temper())));
        // the era card
        x = d.f("profile.era_card", 0);
        y = d.f("profile.era_card", 1);
        w = d.f("profile.era_card", 2);
        s.spriteAt(g, "era_card", x, y);
        s.spriteAt(g, "era_" + a.scene(), d.f("profile.era_scene", 0), d.f("profile.era_scene", 1));
        s.fitted(g, tr(P + aid + ".era"), d.f("profile.era_name", 0), d.f("profile.era_name", 1), w - 6, MUTED, 0.7F, true, -1, 0.45F);
        s.fitted(g, tr(P + aid + ".when"), d.f("profile.era_when", 0), d.f("profile.era_when", 1), w - 6, LIGHT, 0.6F, true, -1, 0.4F);
        s.hotspot(x, y, w, d.f("profile.era_card", 3), null, Component.literal(tr(P + aid + ".era")), Component.literal(tr(P + aid + ".when")),
                Component.literal(tr(P + aid + ".where")));
        float wx = d.f("profile.where", 0), wy = d.f("profile.where", 1), ww = d.f("profile.where", 2);
        s.para(g, tr(P + aid + ".where"), wx + 1, wy, ww - 2, MUTED, 0.7F, 2);
        // the stats
        x = d.f("profile.stats", 0);
        y = d.f("profile.stats", 1);
        String[] icons = {"heart", "sword", "shield", "boot"};
        int[] gauges = {a.gHealth(), a.gAttack(), a.gArmor(), a.gSpeed()};
        String[] vals = {GuideScreen.fmt(a.health() / 2), GuideScreen.fmt(a.attack()), GuideScreen.fmt(a.armor()), speedWord(a.speed())};
        Component[] tips = {Component.literal(ui("stat.health", GuideScreen.fmt(a.health()), GuideScreen.fmt(a.health() / 2))),
                Component.literal(ui("stat.attack", GuideScreen.fmt(a.attack()))), Component.literal(ui("stat.armor", GuideScreen.fmt(a.armor()))),
                Component.literal(ui("stat.speed", speedWord(a.speed())))};
        float step = d.f("profile.stat_step");
        for (int i = 0; i < 4; i++) {
            float yy = y + i * step;
            for (int k = 0; k < 10; k++) {
                boolean full = gauges[i] >= (k + 1) * 2, half = gauges[i] == k * 2 + 1;
                String sp = full ? icons[i] : !half ? icons[i] + "_empty" : icons[i].equals("heart") ? "heart_half" : icons[i];
                s.spriteAt(g, sp, x + k * 9, yy);
            }
            s.text(g, vals[i], d.f("profile.stat_value_x"), yy + 1, MUTED, 0.7F, 0, -1);
            s.hotspot(x, yy, d.f("profile.stat_value_x") + 20 - x, step, null, tips[i]);
        }
        // drops
        x = d.f("profile.drops_label", 0);
        y = d.f("profile.drops_label", 1);
        s.spriteAt(g, "glyph_drops", x, y);
        s.text(g, ui("label.drops"), x + 13, y + 1, INK, 1, 0, -1);
        x = d.f("profile.drops_card", 0);
        y = d.f("profile.drops_card", 1);
        w = d.f("profile.drops_card", 2);
        h = d.f("profile.drops_card", 3);
        s.spriteAt(g, "drops_card", x, y);
        List<Drop> drops = a.drops().subList(0, Math.min(6, a.drops().size()));
        if (drops.isEmpty()) s.text(g, ui("label.nothing"), x + w / 2, y + h / 2 - 3, LIGHT, 0.8F, 1, -1);
        for (int i = 0; i < drops.size(); i++) {
            Drop dr = drops.get(i);
            float ix = x + 5 + (i % 3) * 22, iy = y + 2 + (i / 3) * 21;
            s.itemAt(g, dr.item(), ix, iy, 1, true);
            String cnt = dr.min() == dr.max() ? String.valueOf(dr.max()) : dr.min() + "-" + dr.max();
            s.text(g, cnt, ix + 8, iy + 16, MUTED, 0.5F, 1, -1);
        }
        s.spriteAt(g, "divider", d.f("profile.divider", 0), d.f("profile.divider", 1));
        s.para(g, tr(P + aid + ".summary"), d.f("profile.summary", 0), d.f("profile.summary", 1), d.f("profile.summary", 2), INK, 1,
                d.i("profile.summary", 3));
        // the right page: facts, the sketch, the flavour line
        x = d.f("profile.facts", 0);
        y = d.f("profile.facts", 1);
        w = d.f("profile.facts", 2);
        for (int i = 1; i <= a.facts() + 1; i++) {
            String f = i <= a.facts() ? tr(P + aid + ".fact." + i) : ui("tame." + a.tame());
            s.spriteAt(g, "bullet", x, y + 2);
            y += s.para(g, f, x + 9, y, w - 9, INK, 1, 2) + d.f("profile.fact_gap");
        }
        s.sheetPart(g, aid, "sketch", d.f("profile.sketch", 0), d.f("profile.sketch", 1), 0, 0);
        s.text(g, ui("size", GuideScreen.fmt(a.length()), GuideScreen.fmt(a.height())), d.f("profile.size_caption", 0),
                d.f("profile.size_caption", 1), LIGHT, 0.7F, 1, -1);
        s.hotspot(d.f("profile.sketch", 0), d.f("profile.sketch", 1), d.f("profile.sketch", 2), d.f("profile.sketch", 3), null,
                Component.literal(ui("size.scale")));
        s.para(g, tr(P + aid + ".flavour"), d.f("profile.flavour", 0), d.f("profile.flavour", 1), d.f("profile.flavour", 2), MUTED, 1,
                d.i("profile.flavour", 3));
    }

    static String skinCaption(String s) {
        int i = s.indexOf(" (");
        return i > 0 ? s.substring(0, i) : s;
    }

    static void abilities(GuideScreen s, GuiGraphics g, Animal a) {
        GuideData d = s.data();
        String aid = a.id();
        s.ribbonFor(g, ui("page.abilities"), a.group());
        float y = d.f("abilities.top"), sc = d.f("abilities.text_scale"), tw = d.f("abilities.text_w");
        for (int i = 1; i <= a.abilities().size(); i++) {
            s.spriteAt(g, "ability_" + a.abilities().get(i - 1), d.f("abilities.icon_x"), y);
            s.fitted(g, tr(P + aid + ".ability." + i + ".name"), d.f("abilities.name_x"), y + 1, tw, INK, 1, false, -1, 0.5F);
            y += 11 + s.para(g, tr(P + aid + ".ability." + i + ".text"), d.f("abilities.name_x"), y + 11, tw, MUTED, sc, 3);
            y += d.f("abilities.gap");
        }
        // skins
        s.bannerFor(g, "right", ui("page.skins"), a.group());
        int n = a.variants().size(), per = d.i("skins.per_row");
        float fw = d.f("skins.frame", 0), fh = d.f("skins.frame", 1), stepX = d.f("skins.step_x"), stepY = d.f("skins.step_y");
        for (int i = 0; i < n; i++) {
            int row = i / per, col = i % per, inRow = Math.min(per, n - row * per);
            float x0 = 410 - (inRow * stepX - (stepX - fw)) / 2;
            float x = Math.round(x0 + col * stepX), yy = d.f("skins.top") + row * stepY;
            s.spriteAt(g, "variant_frame", x, yy);
            s.skin(g, aid, i, x + 2, yy + 2);
            String nm = tr(a.variants().get(i).nameKey());
            s.fitted(g, skinCaption(nm), x + fw / 2, yy + fh + 3, fw + 2, MUTED, 0.6F, true, -1, 0.4F);
            s.hotspot(x, yy, fw, fh, null, Component.literal(nm));
        }
        // taming
        y = d.f("skins.top") + ((n + per - 1) / per) * stepY + d.f("taming.gap") - 4;
        s.spriteAt(g, "banner_" + a.group(), 350, y);
        s.fitted(g, ui("page.taming"), 410, y + 4, 98, CREAM, 1, true, 0x2A1A0A, 0.6F);
        y += 22;
        String icon = switch (a.tame()) {
            case "imprint" -> "ability_baby";
            case "partly" -> "ability_egg";
            case "yes" -> "ability_tame";
            case "ride", "carry" -> "ability_ride";
            default -> "ability_bite";
        };
        s.spriteAt(g, icon, 304, y);
        s.para(g, ui("tame." + a.tame()), 328, y + 6, 188, INK, 1, 2);
        y += 26;
        float tsc = d.f("taming.text_scale");
        int lh = (int) Math.floor(10 * tsc + 0.5);
        s.para(g, tr(P + aid + ".taming"), 306, y, d.f("taming.text_w") - 4, MUTED, tsc, (int) ((278 - y) / lh));
    }

    static void genetics(GuideScreen s, GuiGraphics g, Animal a) {
        GuideData d = s.data();
        String aid = a.id();
        s.ribbonFor(g, ui("page.formula"), a.group());
        String tier = a.tier().toLowerCase(Locale.ROOT);
        float x = d.f("genetics.tier", 0), y = d.f("genetics.tier", 1);
        s.spriteAt(g, "tier_" + tier, x, y);
        int tc = tier.equals("stage_1") ? 0x3F7A3A : tier.equals("stage_2") ? 0x2F6C9C : 0x9A2A10;
        s.fitted(g, ui("tier." + tier).toUpperCase(Locale.ROOT), x + 20, y + 16, 30, tc, 0.7F, true, -1, 0.4F);
        s.hotspot(x, y, 40, 40, null, Component.literal(ui("tier." + tier + ".text")));
        s.para(g, ui("formula.discs"), d.f("genetics.intro", 0), d.f("genetics.intro", 1), d.f("genetics.intro", 2), MUTED, 0.75F, 2);
        x = d.f("genetics.rows", 0);
        y = d.f("genetics.rows", 1);
        float step = d.f("genetics.row_step");
        List<String> parents = a.parents();
        for (int i = 0; i < parents.size(); i++) {
            String par = parents.get(i);
            float yy = y + i * step;
            s.spriteAt(g, "formula_slot", x, yy);
            s.itemAt(g, par + "_spawn_egg", x + 2, yy + 2, 1, false);
            boolean ours = par.startsWith(NS + ":");
            String pid = par.substring(par.indexOf(':') + 1);
            String nm = tr("entity." + (ours ? NS : "minecraft") + "." + pid);
            boolean hover = ours && s.isOver(x, yy, 150, 20);
            s.fitted(g, nm, x + 26, yy + 6, 120, ours ? (hover ? 0xC4432A : LINK) : INK, 1, false, -1, 0.5F);
            if (ours) s.hotspot(x, yy, 150, 20, () -> s.open(pid, "genetics"), Component.literal(nm));
            if (i < parents.size() - 1) s.spriteAt(g, "plus", x + 8, yy + 20);
        }
        float yy = y + parents.size() * step + 2;
        s.spriteAt(g, "formula_slot", x, yy + 6);
        s.itemAt(g, NS + ":" + aid + "_egg", x + 2, yy + 8, 1, true);
        s.fitted(g, tr("block." + NS + "." + aid + "_egg"), x + 26, yy + 12, 150, INK, 1, false, -1, 0.5F);
        s.spriteAt(g, "divider", d.f("profile.divider", 0), 196);
        x = d.f("genetics.why", 0);
        y = d.f("genetics.why", 1);
        float w = d.f("genetics.why", 2), sc = d.f("genetics.why", 3);
        String why = a.why() ? tr(P + aid + ".why") : ui("tier." + tier + ".text");
        if (a.why()) {
            s.text(g, ui("formula.why"), x, y, INK, 0.85F, 0, -1);
            y += 10;
        }
        s.para(g, why, x, y, w, MUTED, sc, (int) ((278 - y) / Math.floor(10 * sc + 0.5)));
        // reproduction, the egg, what its DNA makes
        s.bannerFor(g, "right", ui("page.reproduction"), a.group());
        x = d.f("genetics.repro", 0);
        y = d.f("genetics.repro", 1);
        s.spriteAt(g, "sex", x, y + 1);
        s.para(g, ui("repro." + a.reproduction().toLowerCase(Locale.ROOT)), x + 14, y, d.f("genetics.repro", 2) - 14, INK, d.f("genetics.repro", 3), 4);
        x = d.f("genetics.egg", 0);
        y = d.f("genetics.egg", 1);
        s.spriteAt(g, "formula_slot", x, y);
        s.itemAt(g, NS + ":" + aid + "_egg", x + 2, y + 2, 1, true);
        s.para(g, tr(P + aid + ".egg"), d.f("genetics.egg_text", 0), d.f("genetics.egg_text", 1), d.f("genetics.egg_text", 2), MUTED,
                d.f("genetics.egg_text", 3), 5);
        s.text(g, ui("used_in"), d.f("genetics.used_label", 0), d.f("genetics.used_label", 1), INK, 0.85F, 0, -1);
        x = d.f("genetics.used", 0);
        y = d.f("genetics.used", 1);
        float cw = d.f("genetics.used", 2), rh = d.f("genetics.used", 3);
        if (a.usedIn().isEmpty()) s.text(g, ui("used_in.none"), x, y + 2, LIGHT, 0.75F, 0, -1);
        for (int i = 0; i < Math.min(14, a.usedIn().size()); i++) {
            String r = a.usedIn().get(i);
            float cx = x + (i % 2) * cw, cy = y + (i / 2) * rh;
            s.itemAt(g, NS + ":" + r + "_egg", cx, cy, 0.75F, false);
            boolean hover = s.isOver(cx, cy, cw - 4, rh);
            s.fitted(g, name(r), cx + 14, cy + 3, cw - 18, hover ? 0xC4432A : LINK, 0.75F, false, -1, 0.5F);
            s.hotspot(cx, cy, cw - 4, rh, () -> s.open(r, "genetics"), Component.literal(name(r)));
        }
    }
}
