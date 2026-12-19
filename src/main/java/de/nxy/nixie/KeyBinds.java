package de.nxy.nixie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Tasten pro Modul: erkennt Tastendrücke und lässt im Menü Tasten zuweisen. */
public final class KeyBinds {
    /** Modul, dem gerade eine Taste zugewiesen wird (null = niemand). */
    public static Feature listening;

    private static final boolean[] DOWN = new boolean[GLFW.GLFW_KEY_LAST + 1];

    private KeyBinds() {}

    public static void tick(MinecraftClient mc) {
        long window = mc.getWindow().getHandle();
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            boolean now = GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS;
            if (now && !DOWN[k]) onPress(mc, k);
            DOWN[k] = now;
        }
    }

    public static boolean isHeld(MinecraftClient mc, int key) {
        return key > 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
    }

    private static void onPress(MinecraftClient mc, int k) {
        if (listening != null) {
            Feature f = listening;
            if (k == GLFW.GLFW_KEY_ESCAPE) {
                listening = null;
            } else if (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) {
                f.setKey(0);
                listening = null;
            } else if (k != GLFW.GLFW_KEY_RIGHT_SHIFT) {
                f.setKey(k);
                listening = null;
            }
            return;
        }
        if (mc.currentScreen != null) return;
        for (Feature f : Modules.ALL) {
            if (f.getKey() != k) continue;
            if (f.isAction()) {
                f.runAction();
            } else if (f.keyMode == Feature.KeyMode.PRESS) {
                if (f.pressAction != null) f.pressAction.run();
            } else if (f.keyMode == Feature.KeyMode.TOGGLE) {
                f.toggle();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("[Nixie] " + f.name + ": " + (f.isEnabled() ? "AN" : "AUS")), true);
                }
            }
        }
    }

    public static String keyName(int k) {
        if (k <= 0) return "keine";
        if (k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z) return String.valueOf((char) k);
        if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) return String.valueOf((char) k);
        if (k >= GLFW.GLFW_KEY_F1 && k <= GLFW.GLFW_KEY_F25) return "F" + (k - GLFW.GLFW_KEY_F1 + 1);
        if (k >= GLFW.GLFW_KEY_KP_0 && k <= GLFW.GLFW_KEY_KP_9) return "Num " + (k - GLFW.GLFW_KEY_KP_0);
        return switch (k) {
            case GLFW.GLFW_KEY_SPACE -> "Leertaste";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            case GLFW.GLFW_KEY_ENTER -> "Enter";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "Linke Shift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "Linke Strg";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "Rechte Strg";
            case GLFW.GLFW_KEY_LEFT_ALT -> "Linke Alt";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "Alt Gr";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "Feststell";
            case GLFW.GLFW_KEY_UP -> "Pfeil hoch";
            case GLFW.GLFW_KEY_DOWN -> "Pfeil runter";
            case GLFW.GLFW_KEY_LEFT -> "Pfeil links";
            case GLFW.GLFW_KEY_RIGHT -> "Pfeil rechts";
            case GLFW.GLFW_KEY_INSERT -> "Einfg";
            case GLFW.GLFW_KEY_HOME -> "Pos1";
            case GLFW.GLFW_KEY_END -> "Ende";
            case GLFW.GLFW_KEY_PAGE_UP -> "Bild hoch";
            case GLFW.GLFW_KEY_PAGE_DOWN -> "Bild runter";
            case GLFW.GLFW_KEY_COMMA -> ",";
            case GLFW.GLFW_KEY_PERIOD -> ".";
            case GLFW.GLFW_KEY_MINUS -> "-";
            case GLFW.GLFW_KEY_SLASH -> "/";
            case GLFW.GLFW_KEY_SEMICOLON -> ";";
            case GLFW.GLFW_KEY_APOSTROPHE -> "'";
            case GLFW.GLFW_KEY_LEFT_BRACKET -> "[";
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> "]";
            case GLFW.GLFW_KEY_BACKSLASH -> "\\";
            case GLFW.GLFW_KEY_EQUAL -> "=";
            default -> "Taste " + k;
        };
    }
}
