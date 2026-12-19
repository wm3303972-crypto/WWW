package de.nxy.nixie;

import java.util.function.Supplier;

/** Ein Modul des Nixie Clients (Toggle oder Aktion). */
public final class Feature {
    public enum Category {
        HUD("HUD"), PVP("PvP"), VISUAL("Visual"), UTILITY("Utility"), COSMETICS("Cosmetics"), PET("Haustier"), STREAMER("Streamer"), MARKET("Market"), TOOLS("Tools");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    /** Was die zugewiesene Taste macht. */
    public enum KeyMode { TOGGLE, PRESS, HOLD }

    public final String id;
    public final String name;
    public final String description;
    public final Category category;

    private boolean enabled;
    private int key;
    public KeyMode keyMode = KeyMode.TOGGLE;
    public Runnable pressAction;
    public Supplier<String> valueLabel;
    public Runnable cycle;
    public Runnable action;
    public boolean closesScreen;

    public Feature(String id, String name, String description, Category category, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = Config.getBool("module." + id, defaultEnabled);
        this.key = Config.getInt("key." + id, 0);
    }

    public Feature setting(Supplier<String> label, Runnable cycleAction) {
        this.valueLabel = label;
        this.cycle = cycleAction;
        return this;
    }

    public Feature action(Runnable run, boolean close) {
        this.action = run;
        this.closesScreen = close;
        return this;
    }

    /** Standardtaste (GLFW-Code), gilt nur wenn der Nutzer noch nichts gewählt hat. */
    public Feature defaultKey(int glfwKey) {
        this.key = Config.getInt("key." + id, glfwKey);
        return this;
    }

    /** Taste löst eine Aktion aus (z.B. AutoText senden). */
    public Feature keyPress(Runnable run) {
        this.keyMode = KeyMode.PRESS;
        this.pressAction = run;
        return this;
    }

    /** Taste muss gehalten werden (z.B. Zoom). */
    public Feature keyHold() {
        this.keyMode = KeyMode.HOLD;
        return this;
    }

    public boolean isAction() {
        return action != null;
    }

    public boolean isEnabled() {
        return !isAction() && enabled;
    }

    public void setEnabled(boolean value) {
        this.enabled = value;
        Config.set("module." + id, String.valueOf(value));
        Config.save();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void runAction() {
        if (action != null) action.run();
    }

    public int getKey() {
        return key;
    }

    public void setKey(int glfwKey) {
        this.key = glfwKey;
        Config.set("key." + id, String.valueOf(glfwKey));
        Config.save();
    }
}
