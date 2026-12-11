package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class SpeedModule {

    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            ModConfig cfg = ModConfig.get();
            client.player.sendMessage(
                    Text.literal("Speed (" + cfg.speedMode.name() + "): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }
        if (client.player.isSpectator() || client.player.isSneaking() || client.player.isUsingItem()) {
            return;
        }

        float forward = client.player.input.movementForward;
        float strafe = client.player.input.movementSideways;
        if (Math.abs(forward) < 0.01f && Math.abs(strafe) < 0.01f) {
            return;
        }

        ModConfig cfg = ModConfig.get();
        Vec3d vel = client.player.getVelocity();
        double yawRad = Math.toRadians(client.player.getYaw());

        double sin = -Math.sin(yawRad);
        double cos = Math.cos(yawRad);

        double moveX = forward * sin + strafe * cos;
        double moveZ = forward * cos - strafe * sin;
        double len = Math.sqrt(moveX * moveX + moveZ * moveZ);
        if (len < 1e-5) return;
        moveX /= len;
        moveZ /= len;

        switch (cfg.speedMode) {
            case GRIM_ENTITY -> {
                double boost = client.player.isOnGround() ? cfg.grimEntityBoost : cfg.grimEntityBoost * 0.65;
                client.player.setVelocity(
                        vel.x + moveX * boost,
                        vel.y,
                        vel.z + moveZ * boost
                );
                client.player.setSprinting(true);
            }
            case NCP -> {
                double boost = client.player.isOnGround() ? cfg.ncpSpeedBoost : cfg.ncpSpeedBoost * 0.70;
                client.player.setVelocity(
                        vel.x + moveX * boost,
                        vel.y,
                        vel.z + moveZ * boost
                );
                client.player.setSprinting(true);
            }
            case VANILLA -> {
                double mult = cfg.vanillaSpeedMultiplier;
                client.player.setVelocity(vel.x * mult, vel.y, vel.z * mult);
                client.player.setSprinting(true);
            }
            case STRAFE_HOP -> {
                double speed = cfg.customSpeedPower;
                double nextY = vel.y;
                if (client.player.isOnGround()) {
                    nextY = 0.42;
                    client.player.setOnGround(false);
                }
                client.player.setVelocity(moveX * speed, nextY, moveZ * speed);
                client.player.setSprinting(true);
            }
            case LOW_HOP -> {
                double speed = cfg.customSpeedPower;
                double nextY = vel.y;
                if (client.player.isOnGround()) {
                    nextY = 0.24;
                    client.player.setOnGround(false);
                } else if (nextY < -0.18) {
                    nextY = -0.18;
                }
                client.player.setVelocity(moveX * speed, nextY, moveZ * speed);
                client.player.setSprinting(true);
            }
            case BOOST -> {
                double boost = cfg.customSpeedPower * 1.45;
                client.player.setVelocity(
                        vel.x + moveX * boost,
                        vel.y,
                        vel.z + moveZ * boost
                );
                client.player.setSprinting(true);
            }
        }
    }
}
