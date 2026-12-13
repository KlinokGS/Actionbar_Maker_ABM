package net.klinok.actionbar_maker.client;

import net.klinok.actionbar_maker.ActionbarMaker;
import net.klinok.actionbar_maker.data.AbmJson;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Client-only visual settings. This class is never synchronized with the server. */
public final class AbmStyleConfig {
    private static Settings settings = Settings.defaults();
    private static boolean loaded;

    private AbmStyleConfig() {
    }

    public static Settings get() {
        if (!loaded) load();
        return settings;
    }

    public static void set(Settings replacement) {
        if (!loaded) load();
        if (replacement != null) {
            replacement.normalize();
            settings = replacement;
        }
    }

    public static Path getFile() {
        return FMLPaths.CONFIGDIR.get().resolve("abm").resolve("style.json");
    }

    public static void load() {
        if (loaded) return;
        loaded = true;
        Path file = getFile();
        if (!Files.isRegularFile(file)) {
            settings = Settings.defaults();
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Settings loadedSettings = AbmJson.GSON.fromJson(reader, Settings.class);
            settings = loadedSettings == null ? Settings.defaults() : loadedSettings;
            settings.normalize();
        } catch (Exception exception) {
            settings = Settings.defaults();
            ActionbarMaker.LOGGER.error("Failed to read ABM client style settings from {}", file, exception);
        }
    }

    public static void save() {
        if (!loaded) load();
        settings.normalize();
        Path file = getFile();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                AbmJson.GSON.toJson(settings, writer);
            }
        } catch (Exception exception) {
            ActionbarMaker.LOGGER.error("Failed to save ABM client style settings to {}", file, exception);
        }
    }

    public static final class Settings {
        public String theme = "STANDARD";
        public int backgroundOpacity = 47;
        public int backgroundColor = 0x000000;
        public boolean borderEnabled = false;
        public int borderColor = 0x777777;
        public int borderThickness = 1;
        public int cornerRadius = 0;
        public int paddingX = 4;
        public int paddingY = 4;
        public String pattern = "NONE";
        public boolean glowEnabled = false;
        public int glowColor = 0xC6A65B;
        public int glowIntensity = 20;
        public boolean shadowEnabled = false;
        public int shadowIntensity = 35;

        public static Settings defaults() {
            return new Settings();
        }

        public Settings copy() {
            Settings copy = new Settings();
            copy.theme = theme;
            copy.backgroundOpacity = backgroundOpacity;
            copy.backgroundColor = backgroundColor;
            copy.borderEnabled = borderEnabled;
            copy.borderColor = borderColor;
            copy.borderThickness = borderThickness;
            copy.cornerRadius = cornerRadius;
            copy.paddingX = paddingX;
            copy.paddingY = paddingY;
            copy.pattern = pattern;
            copy.glowEnabled = glowEnabled;
            copy.glowColor = glowColor;
            copy.glowIntensity = glowIntensity;
            copy.shadowEnabled = shadowEnabled;
            copy.shadowIntensity = shadowIntensity;
            return copy;
        }

        public void applyPreset(String preset) {
            String normalized = preset == null ? "STANDARD" : preset.toUpperCase();
            theme = normalized;
            switch (normalized) {
                case "MINIMALIST" -> {
                    backgroundOpacity = 48;
                    backgroundColor = 0x101216;
                    borderEnabled = true;
                    borderColor = 0x737B86;
                    borderThickness = 1;
                    cornerRadius = 2;
                    paddingX = 8;
                    paddingY = 5;
                    pattern = "NONE";
                    glowEnabled = false;
                    glowColor = 0x9AA8BA;
                    glowIntensity = 12;
                    shadowEnabled = true;
                    shadowIntensity = 24;
                }
                case "RPG" -> {
                    backgroundOpacity = 84;
                    backgroundColor = 0x17110B;
                    borderEnabled = true;
                    borderColor = 0xC6A65B;
                    borderThickness = 2;
                    cornerRadius = 4;
                    paddingX = 12;
                    paddingY = 8;
                    pattern = "ORNATE";
                    glowEnabled = true;
                    glowColor = 0xD6A94E;
                    glowIntensity = 28;
                    shadowEnabled = true;
                    shadowIntensity = 48;
                }
                default -> {
                    theme = "STANDARD";
                    backgroundOpacity = 47;
                    backgroundColor = 0x000000;
                    borderEnabled = false;
                    borderColor = 0x777777;
                    borderThickness = 1;
                    cornerRadius = 0;
                    paddingX = 4;
                    paddingY = 4;
                    pattern = "NONE";
                    glowEnabled = false;
                    glowColor = 0xC6A65B;
                    glowIntensity = 20;
                    shadowEnabled = false;
                    shadowIntensity = 35;
                }
            }
            normalize();
        }

        public void normalize() {
            if (theme == null || !(theme.equals("STANDARD") || theme.equals("MINIMALIST") || theme.equals("RPG"))) {
                theme = "STANDARD";
            }
            if (pattern == null || !(pattern.equals("NONE") || pattern.equals("ORNATE") || pattern.equals("RUNES"))) {
                pattern = "NONE";
            }
            backgroundOpacity = clamp(backgroundOpacity, 0, 100);
            backgroundColor &= 0xFFFFFF;
            borderColor &= 0xFFFFFF;
            borderThickness = clamp(borderThickness, 0, 5);
            cornerRadius = clamp(cornerRadius, 0, 12);
            paddingX = clamp(paddingX, 0, 20);
            paddingY = clamp(paddingY, 0, 16);
            glowColor &= 0xFFFFFF;
            glowIntensity = clamp(glowIntensity, 0, 100);
            shadowIntensity = clamp(shadowIntensity, 0, 100);
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}
