package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

public class AutoGappleModule {

    public static boolean enabled = false;
    private static int prevSlot = -1;
    private static boolean eating = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled) {
            stopEating(client);
        }
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("AutoGapple (HVH): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null || client.interactionManager == null) {
            stopEating(client);
            return;
        }

        if (!KillauraModule.isHvhActive()) {
            stopEating(client);
            return;
        }

        ModConfig cfg = ModConfig.get();
        float currentHealth = client.player.getHealth() + client.player.getAbsorptionAmount();

        if (currentHealth > cfg.autoGappleHealth) {
            stopEating(client);
            return;
        }

        if (client.player.getOffHandStack().isOf(Items.GOLDEN_APPLE) || client.player.getOffHandStack().isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            eating = true;
            client.options.useKey.setPressed(true);
            client.interactionManager.interactItem(client.player, Hand.OFF_HAND);
            return;
        }

        int gappleSlot = findGappleSlot(client);
        if (gappleSlot == -1) {
            stopEating(client);
            return;
        }

        if (prevSlot == -1) {
            prevSlot = client.player.getInventory().selectedSlot;
        }

        client.player.getInventory().selectedSlot = gappleSlot;
        eating = true;
        client.options.useKey.setPressed(true);
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
    }

    private static int findGappleSlot(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.GOLDEN_APPLE) || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                return i;
            }
        }
        return -1;
    }

    private static void stopEating(MinecraftClient client) {
        if (eating && client != null) {
            client.options.useKey.setPressed(false);
            if (client.player != null && prevSlot != -1) {
                client.player.getInventory().selectedSlot = prevSlot;
            }
        }
        eating = false;
        prevSlot = -1;
    }
}
