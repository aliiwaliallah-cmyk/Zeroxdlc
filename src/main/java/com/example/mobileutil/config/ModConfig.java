package com.example.mobileutil.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {

    public enum SpeedMode {
        GRIM_ENTITY,
        VANILLA
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mobileutil.json");

    // KillAura settings
    public double kaRange = 3.8;
    public float kaMaxAngle = 85.0f;
    public boolean kaServerLook = true;
    public int kaExtraDelayTicks = 1;

    // Speed settings
    public SpeedMode speedMode = SpeedMode.GRIM_ENTITY;
    public double grimEntityBoost = 0.08;
    public double vanillaSpeedMultiplier = 1.25;

    private static ModConfig instance;

    public static ModConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                ModConfig loaded = GSON.fromJson(json, ModConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        ModConfig cfg = new ModConfig();
        cfg.sanitize();
        cfg.save();
        return cfg;
    }

    public void save() {
        sanitize();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }

    public void sanitize() {
        kaRange = clamp(kaRange, 2.5, 6.0);
        kaMaxAngle = (float) clamp(kaMaxAngle, 15.0, 180.0);
        kaExtraDelayTicks = (int) clamp(kaExtraDelayTicks, 0, 8);
        grimEntityBoost = clamp(grimEntityBoost, 0.01, 0.25);
        vanillaSpeedMultiplier = clamp(vanillaSpeedMultiplier, 0.8, 2.5);
        if (speedMode == null) {
            speedMode = SpeedMode.GRIM_ENTITY;
        }
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }
}
