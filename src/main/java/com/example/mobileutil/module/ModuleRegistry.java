package com.example.mobileutil.module;

import com.example.mobileutil.MobileUtilClient;
import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.gui.NotificationManager;
import com.example.mobileutil.gui.TargetHudRenderer;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModuleRegistry {

    public enum Category {
        COMBAT("COMBAT"),
        MOVEMENT("MOVEMENT"),
        VISUAL("VISUAL");

        public final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }
    }

    public static class SettingItem {
        public final String label;
        public final Runnable onLeftAdjust;
        public final Runnable onRightAdjust;

        public SettingItem(String label, Runnable onLeftAdjust, Runnable onRightAdjust) {
            this.label = label;
            this.onLeftAdjust = onLeftAdjust;
            this.onRightAdjust = onRightAdjust;
        }
    }

    public static class ModuleEntry {
        public final String id;
        public final Category category;
        public final BooleanSupplier enabledSupplier;
        public final Consumer<MinecraftClient> toggleAction;
        public final Supplier<List<SettingItem>> settingsSupplier;

        public ModuleEntry(
                String id,
                Category category,
                BooleanSupplier enabledSupplier,
                Consumer<MinecraftClient> toggleAction,
                Supplier<List<SettingItem>> settingsSupplier
        ) {
            this.id = id;
            this.category = category;
            this.enabledSupplier = enabledSupplier;
            this.toggleAction = toggleAction;
            this.settingsSupplier = settingsSupplier;
        }

        public boolean isEnabled() {
            return enabledSupplier.getAsBoolean();
        }

        public void toggle(MinecraftClient client) {
            toggleAction.accept(client);
            NotificationManager.push(this.id, this.isEnabled());
        }

        public List<SettingItem> getSettings() {
            return settingsSupplier.get();
        }
    }

    private static final List<ModuleEntry> MODULES = new ArrayList<>();
    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;

        MODULES.add(new ModuleEntry(
                "KILLAURA",
                Category.COMBAT,
                () -> KillauraModule.enabled,
                KillauraModule::toggle,
                ModuleRegistry::buildKillauraSettings
        ));

        MODULES.add(new ModuleEntry(
                "SPEED",
                Category.MOVEMENT,
                () -> SpeedModule.enabled,
                SpeedModule::toggle,
                ModuleRegistry::buildSpeedSettings
        ));

        MODULES.add(new ModuleEntry(
                "SCAFFOLD",
                Category.MOVEMENT,
                () -> ScaffoldModule.enabled,
                ScaffoldModule::toggle,
                List::of
        ));

        MODULES.add(new ModuleEntry(
                "FULLBRIGHT",
                Category.VISUAL,
                () -> FullbrightModule.enabled,
                FullbrightModule::toggle,
                List::of
        ));

        MODULES.add(new ModuleEntry(
                "XRAY",
                Category.VISUAL,
                () -> XrayModule.enabled,
                XrayModule::toggle,
                List::of
        ));

        MODULES.add(new ModuleEntry(
                "ZOOM",
                Category.VISUAL,
                () -> MobileUtilClient.zoomActive,
                client -> MobileUtilClient.zoomActive = !MobileUtilClient.zoomActive,
                List::of
        ));

        MODULES.add(new ModuleEntry(
                "TARGETHUD",
                Category.VISUAL,
                () -> TargetHudRenderer.enabled,
                TargetHudRenderer::toggle,
                List::of
        ));
    }

    public static List<ModuleEntry> getAll() {
        init();
        return MODULES;
    }

    public static List<ModuleEntry> byCategory(Category category) {
        init();
        List<ModuleEntry> result = new ArrayList<>();
        for (ModuleEntry m : MODULES) {
            if (m.category == category) {
                result.add(m);
            }
        }
        return result;
    }

    public static ModuleEntry findById(String id) {
        for (ModuleEntry m : getAll()) {
            if (m.id.equalsIgnoreCase(id)) {
                return m;
            }
        }
        return null;
    }

    private static List<SettingItem> buildKillauraSettings() {
        ModConfig cfg = ModConfig.get();
        List<SettingItem> list = new ArrayList<>();

        list.add(new SettingItem(
                String.format(Locale.US, "Range: %.1f", cfg.kaRange),
                () -> { cfg.kaRange -= 0.2; cfg.sanitize(); cfg.save(); },
                () -> { cfg.kaRange += 0.2; cfg.sanitize(); cfg.save(); }
        ));

        list.add(new SettingItem(
                String.format(Locale.US, "Max Angle: %.0f°", cfg.kaMaxAngle),
                () -> { cfg.kaMaxAngle -= 10f; cfg.sanitize(); cfg.save(); },
                () -> { cfg.kaMaxAngle += 10f; cfg.sanitize(); cfg.save(); }
        ));

        list.add(new SettingItem(
                "Server Look: " + (cfg.kaServerLook ? "ON" : "OFF"),
                () -> { cfg.kaServerLook = !cfg.kaServerLook; cfg.save(); },
                () -> { cfg.kaServerLook = !cfg.kaServerLook; cfg.save(); }
        ));

        list.add(new SettingItem(
                "Delay Ticks: " + cfg.kaExtraDelayTicks,
                () -> { cfg.kaExtraDelayTicks -= 1; cfg.sanitize(); cfg.save(); },
                () -> { cfg.kaExtraDelayTicks += 1; cfg.sanitize(); cfg.save(); }
        ));

        return list;
    }

    private static List<SettingItem> buildSpeedSettings() {
        ModConfig cfg = ModConfig.get();
        List<SettingItem> list = new ArrayList<>();

        list.add(new SettingItem(
                "Mode: " + cfg.speedMode.name(),
                () -> {
                    cfg.speedMode = (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY)
                            ? ModConfig.SpeedMode.VANILLA
                            : ModConfig.SpeedMode.GRIM_ENTITY;
                    cfg.sanitize();
                    cfg.save();
                },
                () -> {
                    cfg.speedMode = (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY)
                            ? ModConfig.SpeedMode.VANILLA
                            : ModConfig.SpeedMode.GRIM_ENTITY;
                    cfg.sanitize();
                    cfg.save();
                }
        ));

        if (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY) {
            list.add(new SettingItem(
                    String.format(Locale.US, "Grim Boost: %.2f", cfg.grimEntityBoost),
                    () -> { cfg.grimEntityBoost -= 0.01; cfg.sanitize(); cfg.save(); },
                    () -> { cfg.grimEntityBoost += 0.01; cfg.sanitize(); cfg.save(); }
            ));
        } else {
            list.add(new SettingItem(
                    String.format(Locale.US, "Vanilla Mult: %.2fx", cfg.vanillaSpeedMultiplier),
                    () -> { cfg.vanillaSpeedMultiplier -= 0.05; cfg.sanitize(); cfg.save(); },
                    () -> { cfg.vanillaSpeedMultiplier += 0.05; cfg.sanitize(); cfg.save(); }
            ));
        }

        return list;
    }
}
