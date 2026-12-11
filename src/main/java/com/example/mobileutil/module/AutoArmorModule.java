package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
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
        if (stack.getItem() instanceof ArmorItem armorItem) {
            return armorItem.getType().getEquipmentSlot();
        }
        return null;
    }

    private static int getArmorScore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        if (stack.getItem() instanceof ArmorItem armorItem) {
            var material = armorItem.getMaterial();
            int baseDef = material.defense().getOrDefault(armorItem.getType(), 0);
            int toughnessScore = Math.round(material.toughness() * 10.0f);
            int kbResScore = Math.round(material.knockbackResistance() * 100.0f);
            return baseDef * 100 + toughnessScore + kbResScore;
        }
        EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        return equippable != null ? 1 : -1;
    }
}
