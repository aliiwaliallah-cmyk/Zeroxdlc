package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class GlideModule {

    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("Glide (Grim): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }

        if (client.player.isOnGround() || client.player.isTouchingWater() || client.player.isClimbing()) {
            return;
        }

        Vec3d vel = client.player.getVelocity();
        if (vel.y < -0.06) {
            double targetY = Math.max(vel.y * 0.65, -0.085);
            client.player.setVelocity(vel.x, targetY, vel.z);
            client.player.fallDistance = 0.0f;
        }
    }
}
