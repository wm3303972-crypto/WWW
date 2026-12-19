package de.nxy.nixie;

import de.nxy.nixie.Feature.Category;

import java.util.ArrayList;
import java.util.List;

/** Liste aller Module des Nixie Clients. */
public final class Modules {
    public static final List<Feature> ALL = new ArrayList<>();

    private static Feature add(Feature f) {
        ALL.add(f);
        return f;
    }

    // ---------- HUD ----------
    public static final Feature WATERMARK = add(new Feature("watermark", "Wasserzeichen", "Zeigt NIXIE CLIENT oben links", Category.HUD, true));
    public static final Feature FPS = add(new Feature("fps", "FPS-Anzeige", "Aktuelle Bilder pro Sekunde", Category.HUD, true));
    public static final Feature PING = add(new Feature("ping", "Ping-Anzeige", "Deine Latenz zum Server", Category.HUD, true));
    public static final Feature CPS = add(new Feature("cps", "CPS-Anzeige", "Klicks pro Sekunde (links | rechts)", Category.HUD, true));
    public static final Feature COORDS = add(new Feature("coords", "Koordinaten", "X / Y / Z deiner Position", Category.HUD, true));
    public static final Feature DIRECTION = add(new Feature("direction", "Richtung", "Blickrichtung als Himmelsrichtung", Category.HUD, true));
    public static final Feature CLOCK = add(new Feature("clock", "Uhrzeit", "Echte Uhrzeit auf dem HUD", Category.HUD, false));
    public static final Feature SPEED = add(new Feature("speed", "Geschwindigkeit", "Bewegung in Blöcken pro Sekunde", Category.HUD, false));
    public static final Feature MEMORY = add(new Feature("memory", "Speicher", "Genutzter Arbeitsspeicher", Category.HUD, false));
    public static final Feature SERVERIP = add(new Feature("serverip", "Server-IP", "Zeigt NXY SMP und die Server-IP", Category.HUD, true));

    // ---------- PvP ----------
    public static final Feature KEYSTROKES = add(new Feature("keystrokes", "Keystrokes", "WASD, Leertaste und Mausklicks live", Category.PVP, true));
    public static final Feature ARMOR = add(new Feature("armor", "Rüstungs-HUD", "Rüstung mit Haltbarkeit in Prozent", Category.PVP, true));
    public static final Feature POTIONS = add(new Feature("potions", "Trank-HUD", "Aktive Effekte mit Restzeit", Category.PVP, true));
    public static final Feature ITEMS = add(new Feature("items", "Item-Zähler", "Totems, Perlen, Kristalle, Äpfel, XP-Flaschen", Category.PVP, true));
    public static final Feature COMBO = add(new Feature("combo", "Combo-Zähler", "Treffer in Folge ohne selbst getroffen zu werden", Category.PVP, true));
    public static final Feature TARGET = add(new Feature("target", "Target-HUD", "Name und Leben des anvisierten Gegners", Category.PVP, true));

    // ---------- Visual ----------
    public static final Feature ZOOM = add(new Feature("zoom", "Zoom", "Zoom-Taste gedrückt halten (Standard C)", Category.VISUAL, true)
            .defaultKey(org.lwjgl.glfw.GLFW.GLFW_KEY_C).keyHold());
    public static final Feature FULLBRIGHT = add(new Feature("fullbright", "Fullbright", "Alles hell, auch in Höhlen und Nacht", Category.VISUAL, false));
    public static final Feature ARMORWARN = add(new Feature("armorwarn", "Rüstungs-Warnung", "Warnt, wenn Rüstung unter 10 % Haltbarkeit fällt", Category.VISUAL, true));

    // ---------- Utility ----------
    public static final Feature SPRINT = add(new Feature("sprint", "Auto-Sprint", "Sprintet automatisch, sobald du läufst", Category.UTILITY, false));
    public static final Feature AUTOTOOL = add(new Feature("autotool", "AutoTool", "Wählt beim Abbauen das schnellste Werkzeug aus der Hotbar", Category.UTILITY, false));
    public static final Feature AUTOTEXT = add(new Feature("autotext", "AutoText", "Sendet den gewählten Text per Taste in den Chat (Standard G)", Category.UTILITY, false)
            .setting(Settings::autoText, Settings::cycleAutoText)
            .defaultKey(org.lwjgl.glfw.GLFW.GLFW_KEY_G)
            .keyPress(() -> Logic.sendAutoText(net.minecraft.client.MinecraftClient.getInstance())));
    public static final Feature DEATHCOORDS = add(new Feature("deathcoords", "Todes-Koordinaten", "Schreibt deine Todesposition in den Chat", Category.UTILITY, true));

    // ---------- Cosmetics (nur für dich sichtbar) ----------
    public static final Feature TRAIL = add(new Feature("trail", "Partikel-Trail", "Partikel-Spur hinter dir (nur du siehst sie)", Category.COSMETICS, false)
            .setting(Settings::trailName, Settings::cycleTrail));
    public static final Feature HITFX = add(new Feature("hitfx", "Treffer-Effekt", "Partikel bei jedem Treffer (nur du siehst sie)", Category.COSMETICS, false)
            .setting(Settings::hitName, Settings::cycleHit));
    public static final Feature RAINBOW = add(new Feature("rainbow", "Regenbogen-HUD", "Farbwechsel für HUD und Menü, rechts Farbe wählen", Category.COSMETICS, false)
            .setting(Settings::themeName, Settings::cycleTheme));

    // ---------- Haustier (rein clientseitig) ----------
    public static final Feature PET = add(new Feature("pet", "Haustier anzeigen", "Dein persönlicher Begleiter wächst lokal mit deiner Spielzeit", Category.PET, true)
            .setting(Settings::petName, Settings::cyclePet));
    public static final Feature WINGS = add(new Feature("wings", "Flügel-Cosmetic", "Dekorative Flügel-Vorschau mit wechselndem Stil", Category.COSMETICS, false)
            .setting(Settings::wingName, Settings::cycleWings));

    // ---------- Streamer / Market ----------
    public static final Feature STREAMER = add(new Feature("streamer", "Streamer-Modus", "Reduziert private HUD-Infos; Pay-Hinweise konfigurierbar", Category.STREAMER, false)
            .setting(() -> Settings.payAlerts() ? "Pay-Hinweise: AN" : "Pay-Hinweise: AUS", Settings::togglePayAlerts));
    public static final Feature AUCTION = add(new Feature("auction", "Auction-House Hinweis", "Zeigt den Server-Befehl /ah; echte Angebote kommen vom Server", Category.MARKET, false));
    public static final Feature RANK = add(new Feature("rank", "Ranglisten-Hinweis", "Lokale Anzeige; Server-Ranglisten benötigen eine Server-API", Category.MARKET, false));

    // ---------- Tools ----------
    public static final Feature FPSTEST = add(new Feature("fpstest", "FPS-Test", "10 Sekunden messen: Ø, Min, Max und 1 % Low", Category.TOOLS, false)
            .action(Logic::startFpsTest, true));
    public static final Feature COPYCOORDS = add(new Feature("copycoords", "Koords kopieren", "Kopiert deine Position in die Zwischenablage", Category.TOOLS, false)
            .action(Logic::copyCoords, true));

    private Modules() {}

    public static List<Feature> in(Category category) {
        List<Feature> out = new ArrayList<>();
        for (Feature f : ALL) {
            if (f.category == category) out.add(f);
        }
        return out;
    }
}
