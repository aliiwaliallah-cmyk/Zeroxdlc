package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class AutoArmorModule {
    public static boolean enabled = false;
    private static int delay = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("AutoArmor: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (delay > 0) {
            delay--;
            return;
        }

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int s = 0; s < slots.length; s++) {
            EquipmentSlot eqSlot = slots[s];
            ItemStack equipped = client.player.getEquippedStack(eqSlot);
            int currentScore = getArmorScore(equipped);

            int bestInvSlot = -1;
            int bestScore = currentScore;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = client.player.getInventory().getStack(i);
                if (stack.isEmpty()) continue;

                EquipmentSlot stackSlot = getSlotForStack(stack);
                if (stackSlot == eqSlot) {
                    int score = getArmorScore(stack);
                    if (score > bestScore) {
                        bestScore = score;
                        bestInvSlot = i;
                    }
                }
            }

            if (bestInvSlot != -1) {
                int containerSlot = bestInvSlot < 9 ? bestInvSlot + 36 : bestInvSlot;
                int armorScreenSlot = 5 + s;
                int syncId = client.player.playerScreenHandler.syncId;

                if (!equipped.isEmpty()) {
                    client.interactionManager.clickSlot(syncId, armorScreenSlot, 0, SlotActionType.QUICK_MOVE, client.player);
                }
                client.interactionManager.clickSlot(syncId, containerSlot, 0, SlotActionType.QUICK_MOVE, client.player);
                delay = 3;
                return;
            }
        }
    }

    private static EquipmentSlot getSlotForStack(ItemStack stack) {
        EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        if (equippable != null) {
            return equippable.slot();
        }
        return null;
    }

    private static int getArmorScore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        Item item = stack.getItem();

        if (item == Items.NETHERITE_HELMET || item == Items.NETHERITE_CHESTPLATE
                || item == Items.NETHERITE_LEGGINGS || item == Items.NETHERITE_BOOTS) {
            return 600;
        }
        if (item == Items.DIAMOND_HELMET || item == Items.DIAMOND_CHESTPLATE
                || item == Items.DIAMOND_LEGGINGS || item == Items.DIAMOND_BOOTS) {
            return 500;
        }
        if (item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE
                || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS) {
            return 400;
        }
        if (item == Items.CHAINMAIL_HELMET || item == Items.CHAINMAIL_CHESTPLATE
                || item == Items.CHAINMAIL_LEGGINGS || item == Items.CHAINMAIL_BOOTS) {
            return 300;
        }
        if (item == Items.GOLDEN_HELMET || item == Items.GOLDEN_CHESTPLATE
                || item == Items.GOLDEN_LEGGINGS || item == Items.GOLDEN_BOOTS) {
            return 250;
        }
        if (item == Items.TURTLE_HELMET) {
            return 220;
        }
        if (item == Items.LEATHER_HELMET || item == Items.LEATHER_CHESTPLATE
                || item == Items.LEATHER_LEGGINGS || item == Items.LEATHER_BOOTS) {
            return 200;
        }

        EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        return equippable != null ? 100 : -1;
    }
}
