package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class VelocityModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("Velocity: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null) return;
        if (client.player.hurtTime == 9) {
            ModConfig cfg = ModConfig.get();
            Vec3d vel = client.player.getVelocity();
            client.player.setVelocity(
                    vel.x * cfg.velocityHorizontal,
                    vel.y * cfg.velocityVertical,
                    vel.z * cfg.velocityHorizontal
            );
        }
    }
}
