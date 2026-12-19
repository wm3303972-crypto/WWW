package de.nxy.nixie;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        load();
    }

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nixie-client.properties");
    }

    public static void load() {
        Path f = file();
        if (Files.exists(f)) {
            try (InputStream in = Files.newInputStream(f)) {
                PROPS.load(in);
            } catch (IOException ignored) {
            }
        }
    }

    public static void save() {
        try (OutputStream out = Files.newOutputStream(file())) {
            PROPS.store(out, "Nixie Client");
        } catch (IOException ignored) {
        }
    }

    public static boolean getBool(String key, boolean def) {
        return Boolean.parseBoolean(PROPS.getProperty(key, String.valueOf(def)));
    }

    public static int getInt(String key, int def) {
        try {
            return Integer.parseInt(PROPS.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static void set(String key, String value) {
        PROPS.setProperty(key, value);
    }
}
