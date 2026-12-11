package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class StepModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("Step: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null) return;
        if (client.player.isOnGround() && client.player.horizontalCollision && !client.player.isSneaking()) {
            double boost = Math.min(0.42 + (ModConfig.get().stepHeight - 1.0f) * 0.25, 0.75);
            client.player.setVelocity(client.player.getVelocity().x, boost, client.player.getVelocity().z);
        }
    }
}
