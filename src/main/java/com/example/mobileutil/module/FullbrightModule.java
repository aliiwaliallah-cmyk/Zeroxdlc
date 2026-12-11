package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class FullbrightModule {

    public static boolean enabled = false;
    private static double savedGamma = 0.5;
    private static boolean hasSavedGamma = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        apply(client);
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Fullbright: " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void apply(MinecraftClient client) {
        if (client == null || client.options == null) return;

        var gammaOption = client.options.getGamma();
        if (enabled) {
            if (!hasSavedGamma) {
                double current = gammaOption.getValue();
                savedGamma = (current > 1.0) ? 0.5 : current;
                hasSavedGamma = true;
            }
            gammaOption.setValue(1.0);
        } else {
            if (hasSavedGamma) {
                gammaOption.setValue(savedGamma);
                hasSavedGamma = false;
            }
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.options == null) return;
        var gammaOption = client.options.getGamma();
        if (gammaOption.getValue() < 1.0) {
            gammaOption.setValue(1.0);
        }
    }
}
