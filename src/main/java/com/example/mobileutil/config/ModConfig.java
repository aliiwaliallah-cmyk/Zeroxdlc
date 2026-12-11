package com.example.mobileutil.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {

    public enum SpeedMode {
        GRIM_ENTITY,
        VANILLA,
        NCP,
        STRAFE_HOP,
        LOW_HOP,
        BOOST
    }

    public enum KillAuraMode {
        LEGIT,
        GRIM,
        VULCAN,
        NCP,
        HVH
    }

    public enum FlyMode {
        VANILLA,
        GRIM,
        VULCAN
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mobileutil.json");

    private static ModConfig instance;

    // KillAura settings
    public KillAuraMode kaMode = KillAuraMode.LEGIT;
    public double kaRange = 3.6;
    public float kaMaxAngle = 75.0f;
    public boolean kaServerLook = true;
    public int kaExtraDelayTicks = 1;

    // Speed settings
    public SpeedMode speedMode = SpeedMode.GRIM_ENTITY;
    public double grimEntityBoost = 0.14;
    public double vanillaSpeedMultiplier = 1.65;
    public double ncpSpeedBoost = 0.16;
    public double customSpeedPower = 0.24;

    // AutoGapple (tied to HVH)
    public boolean autoGappleEnabled = false;
    public float autoGappleHealth = 12.0f;

    // Fly settings
    public FlyMode flyMode = FlyMode.GRIM;
    public double flySpeed = 0.65;

    // Backtrack settings
    public int backtrackDelayMs = 90;
    public double backtrackMaxRange = 6.0;

    // UltraBounce settings
    public double ultraBounceMotionY = 0.92;

    public static ModConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
                ModConfig loaded = GSON.fromJson(json, ModConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    loaded.save();
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        ModConfig fresh = new ModConfig();
        fresh.sanitize();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public void sanitize() {
        if (kaMode == null) kaMode = KillAuraMode.LEGIT;
        if (speedMode == null) speedMode = SpeedMode.GRIM_ENTITY;
        if (flyMode == null) flyMode = FlyMode.GRIM;

        kaRange = MathHelper.clamp(kaRange, 2.5, 6.0);
        kaMaxAngle = MathHelper.clamp(kaMaxAngle, 15.0f, 180.0f);
        kaExtraDelayTicks = MathHelper.clamp(kaExtraDelayTicks, 0, 10);

        grimEntityBoost = MathHelper.clamp(grimEntityBoost, 0.0, 0.60);
        vanillaSpeedMultiplier = MathHelper.clamp(vanillaSpeedMultiplier, 1.0, 3.5);
        ncpSpeedBoost = MathHelper.clamp(ncpSpeedBoost, 0.0, 0.65);
        customSpeedPower = MathHelper.clamp(customSpeedPower, 0.05, 1.20);

        autoGappleHealth = MathHelper.clamp(autoGappleHealth, 2.0f, 19.0f);
        flySpeed = MathHelper.clamp(flySpeed, 0.2, 2.5);
        backtrackDelayMs = MathHelper.clamp(backtrackDelayMs, 20, 300);
        backtrackMaxRange = MathHelper.clamp(backtrackMaxRange, 3.0, 10.0);
        ultraBounceMotionY = MathHelper.clamp(ultraBounceMotionY, 0.45, 1.60);
    }
}
