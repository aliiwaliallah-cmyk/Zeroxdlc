package com.example.mobileutil.gui;

import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.module.ModuleRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListWatermarkRenderer {

    public static void render(DrawContext context, MinecraftClient client) {
        if (context == null || client == null || client.textRenderer == null) {
            return;
        }

        int screenW = client.getWindow().getScaledWidth();

        // Watermark ZEROXDLC في الزاوية العلوية اليسرى
        String watermark = "ZEROXDLC";
        int wmX = 8;
        int wmY = 8;
        int wmW = client.textRenderer.getWidth(watermark) + 12;
        int wmH = 16;

        context.fill(wmX, wmY, wmX + wmW, wmY + wmH, 0xD0101218);
        context.fill(wmX, wmY, wmX + wmW, wmY + 2, 0xFF00E5FF);
        context.drawTextWithShadow(client.textRenderer, watermark, wmX + 6, wmY + 4, 0xFFFFFF);

        // جمع الميزات المفعلة للـ ArrayList
        List<String> activeLabels = new ArrayList<>();
        ModConfig cfg = ModConfig.get();

        for (ModuleRegistry.ModuleEntry mod : ModuleRegistry.getAll()) {
            if (!mod.isEnabled()) continue;

            String label = switch (mod.id) {
                case "KILLAURA" -> "KILLAURA [" + cfg.kaMode.name() + "]";
                case "SPEED" -> "SPEED [" + cfg.speedMode.name() + "]";
                case "FLY" -> "FLY [" + cfg.flyMode.name() + "]";
                case "GLIDE" -> "GLIDE [GRIM]";
                case "BACKTRACK" -> "BACKTRACK [GRIM/VULCAN]";
                default -> mod.id;
            };
            activeLabels.add(label);
        }

        // ترتيب الميزات من الأطول للأقصر
        activeLabels.sort(Comparator.comparingInt((String s) -> client.textRenderer.getWidth(s)).reversed());

        int y = 8;
        int rowHeight = 13;
        for (String label : activeLabels) {
            int textW = client.textRenderer.getWidth(label);
            int boxW = textW + 10;
            int x = screenW - boxW - 6;

            context.fill(x, y, x + boxW, y + rowHeight, 0xB811131A);
            context.fill(x + boxW - 2, y, x + boxW, y + rowHeight, 0xFF00E5FF);
            context.drawTextWithShadow(client.textRenderer, label, x + 4, y + 2, 0xF5F7FA);

            y += rowHeight + 1;
        }
    }
}
