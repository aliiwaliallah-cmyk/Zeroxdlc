package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class SprintModule {
    public static boolean enabled = true;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("KeepSprint: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null) return;
        if (client.player.input.movementForward > 0.0f
                && !client.player.isSneaking()
                && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }
}
