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

    public enum SpeedMode { GRIM_ENTITY, VANILLA, NCP, STRAFE_HOP, LOW_HOP, BOOST }
    public enum KillAuraMode { LEGIT, GRIM, VULCAN, NCP, HVH }
    public enum FlyMode { VANILLA, GRIM, VULCAN }
    public enum CritMode { VANILLA, PACKET }
    public enum AccentColor {
        CYAN("Cyan", 0xFF00E5FF),
        PURPLE("Purple", 0xFFD500F9),
        RED("Crimson", 0xFFFF1744),
        GREEN("Emerald", 0xFF00E676),
        GOLD("Gold", 0xFFFFC400);

        public final String label;
        public final int hex;

        AccentColor(String label, int hex) {
            this.label = label;
            this.hex = hex;
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mobileutil.json");

    private static ModConfig instance;

    // Theme / Accent
    public AccentColor accentColor = AccentColor.CYAN;

    // KillAura & Combat
    public KillAuraMode kaMode = KillAuraMode.LEGIT;
    public double kaRange = 3.6;
    public float kaMaxAngle = 75.0f;
    public boolean kaServerLook = true;
    public int kaExtraDelayTicks = 1;

    public CritMode critMode = CritMode.VANILLA;
    public float aimAssistSpeed = 4.5f;
    public float aimAssistFov = 55.0f;
    public boolean antiBotCheckTab = true;
    public boolean antiBotCheckMovement = true;

    public boolean autoGappleEnabled = false;
    public float autoGappleHealth = 12.0f;
    public float autoTotemHealth = 14.0f;
    public boolean autoTotemAlways = true;

    public int oneHitBurst = 1;
    public double maceRange = 3.8;
    public boolean maceAutoSwitch = true;
    public float maceMinFall = 1.5f;
    public boolean maceVulcanMode = true;
    public int maceVulcanDelayTicks = 2;

    // Movement
    public SpeedMode speedMode = SpeedMode.GRIM_ENTITY;
    public double grimEntityBoost = 0.14;
    public double vanillaSpeedMultiplier = 1.65;
    public double ncpSpeedBoost = 0.16;
    public double customSpeedPower = 0.24;

    public FlyMode flyMode = FlyMode.GRIM;
    public double flySpeed = 0.65;
    public int backtrackDelayMs = 90;
    public double backtrackMaxRange = 6.0;
    public double ultraBounceMotionY = 0.92;

    public double velocityHorizontal = 0.0;
    public double velocityVertical = 1.0;
    public float stepHeight = 1.0f;
    public int fastPlaceDelay = 0;

    // Visuals
    public boolean espPlayers = true;
    public boolean espTracers = true;

    public static ModConfig get() {
        if (instance == null) instance = load();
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
            } catch (IOException ignored) {}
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
        } catch (IOException ignored) {}
    }

    public void sanitize() {
        if (accentColor == null) accentColor = AccentColor.CYAN;
        if (kaMode == null) kaMode = KillAuraMode.LEGIT;
        if (speedMode == null) speedMode = SpeedMode.GRIM_ENTITY;
        if (flyMode == null) flyMode = FlyMode.GRIM;
        if (critMode == null) critMode = CritMode.VANILLA;

        kaRange = MathHelper.clamp(kaRange, 2.5, 6.0);
        kaMaxAngle = MathHelper.clamp(kaMaxAngle, 15.0f, 180.0f);
        kaExtraDelayTicks = MathHelper.clamp(kaExtraDelayTicks, 0, 10);

        aimAssistSpeed = MathHelper.clamp(aimAssistSpeed, 1.0f, 15.0f);
        aimAssistFov = MathHelper.clamp(aimAssistFov, 15.0f, 180.0f);

        autoGappleHealth = MathHelper.clamp(autoGappleHealth, 2.0f, 19.0f);
        autoTotemHealth = MathHelper.clamp(autoTotemHealth, 4.0f, 20.0f);
        oneHitBurst = MathHelper.clamp(oneHitBurst, 1, 5);

        maceRange = MathHelper.clamp(maceRange, 2.5, 4.5);
        maceMinFall = MathHelper.clamp(maceMinFall, 0.0f, 10.0f);
        maceVulcanDelayTicks = MathHelper.clamp(maceVulcanDelayTicks, 1, 8);

        grimEntityBoost = MathHelper.clamp(grimEntityBoost, 0.0, 0.60);
        vanillaSpeedMultiplier = MathHelper.clamp(vanillaSpeedMultiplier, 1.0, 3.5);
        ncpSpeedBoost = MathHelper.clamp(ncpSpeedBoost, 0.0, 0.65);
        customSpeedPower = MathHelper.clamp(customSpeedPower, 0.05, 1.20);

        flySpeed = MathHelper.clamp(flySpeed, 0.2, 2.5);
        backtrackDelayMs = MathHelper.clamp(backtrackDelayMs, 20, 300);
        backtrackMaxRange = MathHelper.clamp(backtrackMaxRange, 3.0, 10.0);
        ultraBounceMotionY = MathHelper.clamp(ultraBounceMotionY, 0.45, 1.60);

        velocityHorizontal = MathHelper.clamp(velocityHorizontal, 0.0, 1.0);
        velocityVertical = MathHelper.clamp(velocityVertical, 0.0, 1.0);
        stepHeight = MathHelper.clamp(stepHeight, 0.6f, 2.5f);
        fastPlaceDelay = MathHelper.clamp(fastPlaceDelay, 0, 4);
    }
}
