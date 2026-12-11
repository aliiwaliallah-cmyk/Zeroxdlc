package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

public class SafeWalkModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled && client != null && client.options != null) {
            client.options.sneakKey.setPressed(false);
        }
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("SafeWalk: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) return;
        if (!client.player.isOnGround()) {
            client.options.sneakKey.setPressed(false);
            return;
        }

        Box box = client.player.getBoundingBox().offset(
                client.player.getVelocity().x * 1.5,
                -0.6,
                client.player.getVelocity().z * 1.5
        ).contract(0.15, 0.0, 0.15);

        boolean atEdge = client.world.isSpaceEmpty(client.player, box);
        client.options.sneakKey.setPressed(atEdge);
    }
}
