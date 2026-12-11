package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class AntiBotModule {
    public static boolean enabled = true;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("AntiBot: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static boolean isBot(MinecraftClient client, Entity entity) {
        if (!enabled || !(entity instanceof PlayerEntity target) || client == null) return false;
        if (target == client.player) return false;

        ModConfig cfg = ModConfig.get();
        if (cfg.antiBotCheckTab && client.getNetworkHandler() != null) {
            if (client.getNetworkHandler().getPlayerListEntry(target.getUuid()) == null) {
                return true;
            }
        }
        if (cfg.antiBotCheckMovement) {
            if (target.age < 15 && target.getVelocity().lengthSquared() == 0 && !target.isOnGround()) {
                return true;
            }
        }
        String rawName = target.getName().getString();
        return rawName.isEmpty() || rawName.contains(" ") || rawName.startsWith("§");
    }
}
