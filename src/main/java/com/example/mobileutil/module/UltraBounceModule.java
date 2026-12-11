package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class UltraBounceModule {

    public static boolean enabled = false;
    private static int bounceCooldown = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        bounceCooldown = 0;
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("UltraBounce: " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }

        if (bounceCooldown > 0) {
            bounceCooldown--;
            return;
        }

        if (client.player.isOnGround() && (client.options.jumpKey.isPressed() || client.player.fallDistance > 0.5f)) {
            Vec3d vel = client.player.getVelocity();
            double bounceY = ModConfig.get().ultraBounceMotionY;
            client.player.setVelocity(vel.x, bounceY, vel.z);
            client.player.setOnGround(false);
            client.player.fallDistance = 0.0f;
            bounceCooldown = 6;
        }
    }
}
