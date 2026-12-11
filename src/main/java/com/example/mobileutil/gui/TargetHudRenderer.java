package com.example.mobileutil.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Locale;

public class TargetHudRenderer {

    public static boolean enabled = true;

    private static PlayerEntity currentTarget = null;
    private static int visibleTicks = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled) {
            currentTarget = null;
            visibleTicks = 0;
        }
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("TargetHUD: " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void setTarget(PlayerEntity player) {
        if (player != null && player.isAlive() && !player.isRemoved()) {
            currentTarget = player;
            visibleTicks = 80;
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            currentTarget = null;
            visibleTicks = 0;
            return;
        }

        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isRemoved() || currentTarget.distanceTo(client.player) > 8.0) {
            if (client.targetedEntity instanceof PlayerEntity lookedPlayer && lookedPlayer != client.player) {
                currentTarget = lookedPlayer;
                visibleTicks = 50;
            }
        }

        if (visibleTicks > 0) {
            visibleTicks--;
            if (visibleTicks == 0) {
                currentTarget = null;
            }
        }
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (!enabled || currentTarget == null || visibleTicks <= 0 || client.textRenderer == null) {
            return;
        }

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        int boxW = 168;
        int boxH = 44;
        int x = screenW / 2 + 16;
        int y = screenH / 2 - boxH / 2;

        // خلفية وإطار أنيق
        context.fill(x, y, x + boxW, y + boxH, 0xCC121216);
        context.fill(x, y, x + boxW, y + 2, 0xFF64B5F6);

        // سكن اللاعب
        SkinTextures skinTextures = resolveSkinTextures(client, currentTarget);
        int headSize = 28;
        int headX = x + 8;
        int headY = y + 8;
        PlayerSkinDrawer.draw(context, skinTextures, headX, headY, headSize);

        int infoX = headX + headSize + 8;
        int infoW = boxW - (infoX - x) - 8;

        // اسم اللاعب
        String name = currentTarget.getName().getString();
        if (name.length() > 14) {
            name = name.substring(0, 14) + "...";
        }
        context.drawTextWithShadow(client.textRenderer, name, infoX, y + 6, 0xFFFFFF);

        // الدم (Health)
        float health = Math.max(0.0f, currentTarget.getHealth());
        float maxHealth = Math.max(1.0f, currentTarget.getMaxHealth());
        float hpRatio = Math.min(1.0f, health / maxHealth);

        int hpBarY = y + 18;
        int hpBarH = 6;
        context.fill(infoX, hpBarY, infoX + infoW, hpBarY + hpBarH, 0xFF2B2B33);
        int hpColor = hpRatio > 0.5f ? 0xFF2E7D32 : (hpRatio > 0.25f ? 0xFFF9A825 : 0xFFC62828);
        context.fill(infoX, hpBarY, infoX + (int) (infoW * hpRatio), hpBarY + hpBarH, hpColor);

        String hpText = String.format(Locale.US, "HP: %.1f / %.0f", health, maxHealth);
        context.drawTextWithShadow(client.textRenderer, hpText, infoX, hpBarY + 8, 0xE0E0E0);

        // الدروع (Armor)
        int armor = currentTarget.getArmor();
        float armorRatio = Math.min(1.0f, armor / 20.0f);
        int armorBarY = y + 34;
        int armorBarH = 4;
        context.fill(infoX, armorBarY, infoX + infoW, armorBarY + armorBarH, 0xFF222834);
        context.fill(infoX, armorBarY, infoX + (int) (infoW * armorRatio), armorBarY + armorBarH, 0xFF4FC3F7);
    }

    private static SkinTextures resolveSkinTextures(MinecraftClient client, PlayerEntity target) {
        if (target instanceof AbstractClientPlayerEntity clientPlayer) {
            return clientPlayer.getSkinTextures();
        }
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(target.getUuid());
            if (entry != null) {
                return entry.getSkinTextures();
            }
        }
        return new SkinTextures(
                DefaultSkinHelper.getTexture(),
                null,
                null,
                null,
                DefaultSkinHelper.getModel(target.getUuid()),
                false
        );
    }
}
