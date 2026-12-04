package com.woody.obscanon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple JSON config loaded from config/obs-canon.json
 */
public final class ObsCanonConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("obs-canon.json");

    public static Data CONFIG = new Data();

    private ObsCanonConfig() {}

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                Data loaded = GSON.fromJson(reader, Data.class);
                if (loaded != null) {
                    CONFIG = loaded;
                    CONFIG.clamp();
                }
                ObsCanonMod.LOGGER.info("Loaded config from {}", CONFIG_PATH);
            } catch (Exception e) {
                ObsCanonMod.LOGGER.error("Failed to load config, using defaults", e);
                CONFIG = new Data();
            }
        } else {
            CONFIG = new Data();
            save();
            ObsCanonMod.LOGGER.info("Created default config at {}", CONFIG_PATH);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(CONFIG, writer);
            }
        } catch (IOException e) {
            ObsCanonMod.LOGGER.error("Failed to save config", e);
        }
    }

    public static class Data {
        public double maxRange = 200.0;
        public boolean rodsBreak = true;

        public int tier2Multiplier = 3;
        public int tier3Multiplier = 9;

        public int nukeRingCount = 6;

        public int witherBaseLayers = 5;
        public int witherMaxSkullsPerRing = 220;
        /** Hard lag cap for a single wither cannon shot */
        public int maxWitherSkulls = 2000;

        public int arrowBaseCount = 120;
        public int bossBaseCount = 2;
        public int wolfBaseCount = 18;

        /** Max creakings per boss cannon shot */
        public int maxCreakings = 60;
        /** Max portals per portal storm */
        public int maxPortals = 24;

        public void clamp() {
            maxRange = Math.max(16.0, Math.min(512.0, maxRange));
            tier2Multiplier = Math.max(1, Math.min(20, tier2Multiplier));
            tier3Multiplier = Math.max(1, Math.min(50, tier3Multiplier));
            nukeRingCount = Math.max(1, Math.min(12, nukeRingCount));
            witherBaseLayers = Math.max(1, Math.min(12, witherBaseLayers));
            witherMaxSkullsPerRing = Math.max(20, Math.min(400, witherMaxSkullsPerRing));
            maxWitherSkulls = Math.max(50, Math.min(5000, maxWitherSkulls));
            arrowBaseCount = Math.max(10, Math.min(500, arrowBaseCount));
            bossBaseCount = Math.max(1, Math.min(10, bossBaseCount));
            wolfBaseCount = Math.max(1, Math.min(100, wolfBaseCount));
            maxCreakings = Math.max(0, Math.min(200, maxCreakings));
            maxPortals = Math.max(1, Math.min(48, maxPortals));
        }

        public int factorForTier(int tier) {
            return switch (Math.max(1, Math.min(3, tier))) {
                case 2 -> tier2Multiplier;
                case 3 -> tier3Multiplier;
                default -> 1;
            };
        }
    }
}
