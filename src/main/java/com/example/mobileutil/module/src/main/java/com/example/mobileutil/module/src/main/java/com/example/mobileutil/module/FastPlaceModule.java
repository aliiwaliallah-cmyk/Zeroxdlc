package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public class FastPlaceModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("FastPlace: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.interactionManager == null) return;
        if (!client.options.useKey.isPressed() || client.currentScreen != null) return;

        if (client.player.getMainHandStack().getItem() instanceof BlockItem
                && client.crosshairTarget instanceof BlockHitResult hitResult) {
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hitResult);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
