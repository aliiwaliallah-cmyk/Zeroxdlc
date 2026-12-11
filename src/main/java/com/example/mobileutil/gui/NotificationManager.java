package com.example.mobileutil.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationManager {

    public static class Notification {
        public final String title;
        public final boolean enabled;
        public final int maxAgeTicks;
        public int ageTicks = 0;

        public Notification(String title, boolean enabled, int maxAgeTicks) {
            this.title = title;
            this.enabled = enabled;
            this.maxAgeTicks = maxAgeTicks;
        }

        public float getProgress() {
            if (ageTicks < 6) {
                return ageTicks / 6.0f;
            }
            int remaining = maxAgeTicks - ageTicks;
            if (remaining < 8) {
                return Math.max(0.0f, remaining / 8.0f);
            }
            return 1.0f;
        }
    }

    private static final List<Notification> NOTIFICATIONS = new ArrayList<>();
    private static final int MAX_VISIBLE = 4;

    public static void push(String moduleName, boolean enabled) {
        String stateText = enabled ? "ENABLED" : "DISABLED";
        NOTIFICATIONS.add(new Notification(moduleName + " [" + stateText + "]", enabled, 45));
        while (NOTIFICATIONS.size() > MAX_VISIBLE) {
            NOTIFICATIONS.remove(0);
        }
    }

    public static void tick() {
        Iterator<Notification> it = NOTIFICATIONS.iterator();
        while (it.hasNext()) {
            Notification n = it.next();
            n.ageTicks++;
            if (n.ageTicks >= n.maxAgeTicks) {
                it.remove();
            }
        }
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (NOTIFICATIONS.isEmpty() || client == null || client.textRenderer == null) {
            return;
        }

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        int boxW = 145;
        int boxH = 20;
        int gap = 5;
        int baseY = screenH - 28;

        int index = 0;
        for (int i = NOTIFICATIONS.size() - 1; i >= 0; i--) {
            Notification n = NOTIFICATIONS.get(i);
            float anim = easeOutCubic(n.getProgress());

            int slideOffset = (int) ((1.0f - anim) * (boxW + 16));
            int x = screenW - boxW - 10 + slideOffset;
            int y = baseY - (index * (boxH + gap));

            int alpha = Math.max(0, Math.min(220, (int) (anim * 220)));
            int bgColor = (alpha << 24) | 0x181818;
            int accentColor = (Math.min(255, (int) (anim * 255)) << 24) | (n.enabled ? 0x2E7D32 : 0xC62828);
            int textColor = (Math.min(255, (int) (anim * 255)) << 24) | 0xFFFFFF;

            context.fill(x, y, x + boxW, y + boxH, bgColor);
            context.fill(x, y, x + 3, y + boxH, accentColor);
            context.drawTextWithShadow(client.textRenderer, n.title, x + 8, y + 6, textColor);

            index++;
        }
    }

    private static float easeOutCubic(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        float inv = 1.0f - clamped;
        return 1.0f - (inv * inv * inv);
    }
}
