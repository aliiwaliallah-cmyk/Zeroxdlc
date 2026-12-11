package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;

public class FlyModule {

    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            ModConfig cfg = ModConfig.get();
            if (!enabled && !client.player.getAbilities().creativeMode) {
                client.player.getAbilities().flying = false;
            }
            client.player.sendMessage(
                    Text.literal("Fly (" + cfg.flyMode.name() + "): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }

        ModConfig cfg = ModConfig.get();
        double vertical = 0.0;
        if (client.options.jumpKey.isPressed()) vertical += cfg.flySpeed * 0.65;
        if (client.options.sneakKey.isPressed()) vertical -= cfg.flySpeed * 0.65;

        float forward = client.player.input.movementForward;
        float strafe = client.player.input.movementSideways;
        double yawRad = Math.toRadians(client.player.getYaw());

        double sin = -Math.sin(yawRad);
        double cos = Math.cos(yawRad);
        double moveX = forward * sin + strafe * cos;
        double moveZ = forward * cos - strafe * sin;
        double len = Math.sqrt(moveX * moveX + moveZ * moveZ);
        if (len > 1e-5) {
            moveX = (moveX / len) * cfg.flySpeed;
            moveZ = (moveZ / len) * cfg.flySpeed;
        } else {
            moveX = 0.0;
            moveZ = 0.0;
        }

        if (cfg.flyMode == ModConfig.FlyMode.VANILLA) {
            client.player.setVelocity(moveX, vertical, moveZ);
        } else if (cfg.flyMode == ModConfig.FlyMode.GRIM) {
            double grimY = vertical != 0.0 ? vertical * 0.55 : -0.03;
            client.player.setVelocity(moveX * 0.72, grimY, moveZ * 0.72);
            client.player.fallDistance = 0.0f;
        } else if (cfg.flyMode == ModConfig.FlyMode.VULCAN) {
            double vulcanY = vertical != 0.0 ? vertical * 0.5 : (client.player.age % 2 == 0 ? -0.04 : 0.02);
            client.player.setVelocity(moveX * 0.78, vulcanY, moveZ * 0.78);
            client.player.fallDistance = 0.0f;
            if (client.getNetworkHandler() != null && client.player.age % 4 == 0) {
                client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(
                        true,
                        client.player.horizontalCollision
                ));
            }
        }
    }
}
