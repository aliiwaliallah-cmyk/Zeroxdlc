package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;

public class CriticalsModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("Criticals: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void onAttack(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.getNetworkHandler() == null) return;
        if (!client.player.isOnGround() || client.player.isTouchingWater() || client.player.isClimbing()) return;

        ModConfig cfg = ModConfig.get();
        if (cfg.critMode == ModConfig.CritMode.VANILLA) {
            client.player.setVelocity(client.player.getVelocity().x, 0.22, client.player.getVelocity().z);
            client.player.setOnGround(false);
        } else {
            double x = client.player.getX();
            double y = client.player.getY();
            double z = client.player.getZ();
            boolean hCol = client.player.horizontalCollision;

            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, hCol));
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, hCol));
        }
    }
}
