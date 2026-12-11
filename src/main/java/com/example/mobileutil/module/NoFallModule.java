package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;

public class NoFallModule {

    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("NoFall: " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.getNetworkHandler() == null) {
            return;
        }

        if (client.player.fallDistance > 2.5f && !client.player.isGliding()) {
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(
                    true,
                    client.player.horizontalCollision
            ));
            client.player.fallDistance = 0.0f;
        }
    }
}
