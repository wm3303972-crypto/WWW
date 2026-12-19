package de.nxy.nixie;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class Settings {
    public static final String[] THEME_NAMES = {"Violett", "Blau", "Cyan", "Grün", "Rot", "Gold", "Pink"};
    private static final int[] THEME = {0xFF9B5CF6, 0xFF4C8DFF, 0xFF22D3EE, 0xFF34D399, 0xFFF87171, 0xFFFBBF24, 0xFFF472B6};
    public static final String[] TRAIL_NAMES = {"Flamme", "Herzen", "End-Rod", "Seelenfeuer", "Noten", "Magie", "Funken"};
    public static final String[] WING_NAMES = {"Drache", "Engel", "Phönix", "Schatten"};
    public static final String[] PET_NAMES = {"Baby-Drache", "Fuchs", "Katze", "Axolotl"};
    public static final String[] HIT_NAMES = {"Krit", "Magie", "Herzen", "Flamme"};
    public static final String[] TEXTS = {"gg", "gf", "Danke!", "Komm auf smp.penguhost.com", "bin gleich zurück"};

    private Settings() {}

    private static int idx(String key, int len) {
        return Math.floorMod(Config.getInt(key, 0), len);
    }

    private static void cycle(String key, int len) {
        Config.set(key, String.valueOf((idx(key, len) + 1) % len));
        Config.save();
    }

    // Theme
    public static String themeName() { return THEME_NAMES[idx("theme", THEME_NAMES.length)]; }
    public static void cycleTheme() { cycle("theme", THEME_NAMES.length); }

    // Trail
    public static String trailName() { return TRAIL_NAMES[idx("trail", TRAIL_NAMES.length)]; }
    public static void cycleTrail() { cycle("trail", TRAIL_NAMES.length); }

    public static ParticleEffect trailParticle() {
        return switch (idx("trail", TRAIL_NAMES.length)) {
            case 1 -> ParticleTypes.HEART;
            case 2 -> ParticleTypes.END_ROD;
            case 3 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 4 -> ParticleTypes.NOTE;
            case 5 -> ParticleTypes.ENCHANT;
            case 6 -> ParticleTypes.FIREWORK;
            default -> ParticleTypes.FLAME;
        };
    }

    // Wings / pet customization
    public static String wingName() { return WING_NAMES[idx("wings", WING_NAMES.length)]; }
    public static void cycleWings() { cycle("wings", WING_NAMES.length); }
    public static String petName() { return PET_NAMES[idx("pet_type", PET_NAMES.length)]; }
    public static void cyclePet() { cycle("pet_type", PET_NAMES.length); }
    public static int petAge() { return Math.max(0, Config.getInt("pet_age", 0)); }
    public static int petBond() { return Math.max(0, Math.min(100, Config.getInt("pet_bond", 0))); }
    public static void growPet() { Config.set("pet_age", String.valueOf(petAge() + 1)); Config.set("pet_bond", String.valueOf(Math.min(100, petBond() + 1))); Config.save(); }
    public static boolean payAlerts() { return Config.getBool("streamer_pay_alerts", true); }
    public static void togglePayAlerts() { Config.set("streamer_pay_alerts", String.valueOf(!payAlerts())); Config.save(); }

    // Hit effect
    public static String hitName() { return HIT_NAMES[idx("hit", HIT_NAMES.length)]; }
    public static void cycleHit() { cycle("hit", HIT_NAMES.length); }

    public static ParticleEffect hitParticle() {
        return switch (idx("hit", HIT_NAMES.length)) {
            case 1 -> ParticleTypes.ENCHANTED_HIT;
            case 2 -> ParticleTypes.HEART;
            case 3 -> ParticleTypes.FLAME;
            default -> ParticleTypes.CRIT;
        };
    }

    // AutoText
    public static String autoText() { return TEXTS[idx("autotext", TEXTS.length)]; }
    public static void cycleAutoText() { cycle("autotext", TEXTS.length); }

    // Farben
    public static int accent() {
        if (Modules.RAINBOW.isEnabled()) {
            return hsv((System.currentTimeMillis() % 5000L) / 5000f, 0.55f, 1f);
        }
        return THEME[idx("theme", THEME.length)];
    }

    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    public static int hsv(float h, float s, float v) {
        int i = (int) (h * 6f);
        float f = h * 6f - i;
        float p = v * (1f - s);
        float q = v * (1f - f * s);
        float t = v * (1f - (1f - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
