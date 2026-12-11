package com.example.mobileutil.module;

import net.minecraft.client.MinecraftClient;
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
        if (delay > 0) { delay--; return; }

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int s = 0; s < slots.length; s++) {
            EquipmentSlot eqSlot = slots[s];
            ItemStack equipped = client.player.getEquippedStack(eqSlot);
            int currentProt = (equipped.getItem() instanceof ArmorItem a) ? a.getProtection() : -1;

            int bestInvSlot = -1;
            int bestProt = currentProt;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = client.player.getInventory().getStack(i);
                if (stack.getItem() instanceof ArmorItem armor && armor.getSlotType() == eqSlot) {
                    if (armor.getProtection() > bestProt) {
                        bestProt = armor.getProtection();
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
}
