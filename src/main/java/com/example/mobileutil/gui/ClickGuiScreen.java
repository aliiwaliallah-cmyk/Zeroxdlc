package com.example.mobileutil.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {

    private enum Category {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        VISUALS("Visuals"),
        PLAYER("Player");

        final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private static class ModuleEntry {
        final String name;
        final Category category;

        ModuleEntry(String name, Category category) {
            this.name = name;
            this.category = category;
        }
    }

    private static final Map<String, Boolean> STATES = new LinkedHashMap<>();

    private Category selectedCategory = Category.COMBAT;
    private final List<ModuleEntry> modules = new ArrayList<>();
    private int scrollOffset = 0;

    public ClickGuiScreen() {
        super(Text.literal("ZEROXDLC GUI"));
        initModules();
    }

    private void initModules() {
        // Combat
        register("KillAura", Category.COMBAT);
        register("Criticals", Category.COMBAT);
        register("Velocity", Category.COMBAT);
        register("AutoArmor", Category.COMBAT);

        // Movement
        register("Sprint", Category.MOVEMENT);
        register("Step", Category.MOVEMENT);
        register("SafeWalk", Category.MOVEMENT);
        register("FastPlace", Category.MOVEMENT);

        // Visuals
        register("Xray", Category.VISUALS);
        register("ESP", Category.VISUALS);
        register("Keystrokes", Category.VISUALS);
        register("ArmorHUD", Category.VISUALS);

        // Player
        register("AutoGapple", Category.PLAYER);
        register("AutoTotem", Category.PLAYER);
    }

    private void register(String name, Category category) {
        modules.add(new ModuleEntry(name, category));
        STATES.putIfAbsent(name, false);
    }

    public static boolean isModuleEnabled(String name) {
        return Boolean.TRUE.equals(STATES.get(name));
    }

    private void playToggleSound(boolean enabled) {
        MinecraftClient mc = this.client != null ? this.client : MinecraftClient.getInstance();
        if (mc == null || mc.getSoundManager() == null) return;

        try {
            SoundEvent event = enabled
                    ? SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP
                    : SoundEvents.UI_BUTTON_CLICK.value();
            float pitch = enabled ? 1.25f : 0.85f;
            mc.getSoundManager().play(PositionedSoundInstance.master(event, pitch, 0.6f));
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || this.textRenderer == null) return;

        context.fill(0, 0, this.width, this.height, 0x88000000);

        int panelWidth = Math.min(this.width - 24, 340);
        int panelHeight = Math.min(this.height - 24, 230);
        int panelX = (this.width - panelWidth) / 2;
        int panelY = (this.height - panelHeight) / 2;

        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xE614171F);
        context.drawBorder(panelX, panelY, panelWidth, panelHeight, 0xFF3A7BD5);

        context.fill(panelX, panelY, panelX + panelWidth, panelY + 22, 0xFF1C2230);
        context.drawTextWithShadow(this.textRenderer, Text.literal("ZEROXDLC"), panelX + 10, panelY + 7, 0xFFFFFF);

        Category[] cats = Category.values();
        int tabWidth = (panelWidth - 16) / cats.length;
        int tabY = panelY + 26;
        int tabHeight = 18;

        for (int i = 0; i < cats.length; i++) {
            int tx = panelX + 8 + (i * tabWidth);
            boolean active = (cats[i] == selectedCategory);
            int bg = active ? 0xFF2B6CB0 : 0xFF222836;
            context.fill(tx, tabY, tx + tabWidth - 4, tabY + tabHeight, bg);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(cats[i].label),
                    tx + (tabWidth - 4) / 2, tabY + 5, active ? 0xFFFFFF : 0xB0B8C8);
        }

        List<ModuleEntry> filtered = new ArrayList<>();
        for (ModuleEntry m : modules) {
            if (m.category == selectedCategory) {
                filtered.add(m);
            }
        }

        int listTop = tabY + tabHeight + 8;
        int listBottom = panelY + panelHeight - 8;
        int rowHeight = 24;
        int gap = 4;

        int y = listTop - scrollOffset;
        for (ModuleEntry mod : filtered) {
            if (y + rowHeight >= listTop && y <= listBottom) {
                boolean on = isModuleEnabled(mod.name);

                int rowBg = on ? 0xFF1F4E3D : 0xFF232938;
                int border = on ? 0xFF38A169 : 0xFF363E52;

                context.fill(panelX + 10, y, panelX + panelWidth - 10, y + rowHeight, rowBg);
                context.drawBorder(panelX + 10, y, panelWidth - 20, rowHeight, border);

                context.drawTextWithShadow(this.textRenderer, Text.literal(mod.name),
                        panelX + 18, y + 8, 0xFFFFFF);

                String statusText = on ? "ON" : "OFF";
                int statusColor = on ? 0x68D391 : 0xA0AEC0;
                context.drawTextWithShadow(this.textRenderer, Text.literal(statusText),
                        panelX + panelWidth - 36, y + 8, statusColor);
            }
            y += rowHeight + gap;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelWidth = Math.min(this.width - 24, 340);
            int panelHeight = Math.min(this.height - 24, 230);
            int panelX = (this.width - panelWidth) / 2;
            int panelY = (this.height - panelHeight) / 2;

            Category[] cats = Category.values();
            int tabWidth = (panelWidth - 16) / cats.length;
            int tabY = panelY + 26;
            int tabHeight = 18;

            for (int i = 0; i < cats.length; i++) {
                int tx = panelX + 8 + (i * tabWidth);
                if (mouseX >= tx && mouseX <= tx + tabWidth - 4 && mouseY >= tabY && mouseY <= tabY + tabHeight) {
                    selectedCategory = cats[i];
                    scrollOffset = 0;
                    playToggleSound(true);
                    return true;
                }
            }

            List<ModuleEntry> filtered = new ArrayList<>();
            for (ModuleEntry m : modules) {
                if (m.category == selectedCategory) {
                    filtered.add(m);
                }
            }

            int listTop = tabY + tabHeight + 8;
            int listBottom = panelY + panelHeight - 8;
            int rowHeight = 24;
            int gap = 4;

            int y = listTop - scrollOffset;
            for (ModuleEntry mod : filtered) {
                if (y + rowHeight >= listTop && y <= listBottom) {
                    if (mouseX >= panelX + 10 && mouseX <= panelX + panelWidth - 10
                            && mouseY >= y && mouseY <= y + rowHeight) {
                        boolean newState = !isModuleEnabled(mod.name);
                        STATES.put(mod.name, newState);
                        playToggleSound(newState);
                        return true;
                    }
                }
                y += rowHeight + gap;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.max(0, scrollOffset - (int) (verticalAmount * 14));
        return true;
    }
}
