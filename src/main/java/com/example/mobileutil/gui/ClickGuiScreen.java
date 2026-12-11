package com.example.mobileutil.gui;

import com.example.mobileutil.module.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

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
        final Supplier<Boolean> isEnabled;
        final Consumer<MinecraftClient> onToggle;

        ModuleEntry(String name, Category category, Supplier<Boolean> isEnabled, Consumer<MinecraftClient> onToggle) {
            this.name = name;
            this.category = category;
            this.isEnabled = isEnabled;
            this.onToggle = onToggle;
        }
    }

    private Category selectedCategory = Category.COMBAT;
    private final List<ModuleEntry> modules = new ArrayList<>();
    private int scrollOffset = 0;

    public ClickGuiScreen() {
        super(Text.literal("ZEROXDLC GUI"));
        initModules();
    }

    private void initModules() {
        // Combat
        modules.add(new ModuleEntry("KillAura", Category.COMBAT, () -> KillauraModule.enabled, KillauraModule::toggle));
        modules.add(new ModuleEntry("Criticals", Category.COMBAT, () -> CriticalsModule.enabled, CriticalsModule::toggle));
        modules.add(new ModuleEntry("AutoArmor", Category.COMBAT, () -> AutoArmorModule.enabled, AutoArmorModule::toggle));
        modules.add(new ModuleEntry("Velocity", Category.COMBAT, () -> VelocityModule.enabled, VelocityModule::toggle));

        // Movement
        modules.add(new ModuleEntry("Sprint", Category.MOVEMENT, () -> SprintModule.enabled, SprintModule::toggle));
        modules.add(new ModuleEntry("Step", Category.MOVEMENT, () -> StepModule.enabled, StepModule::toggle));
        modules.add(new ModuleEntry("SafeWalk", Category.MOVEMENT, () -> SafeWalkModule.enabled, SafeWalkModule::toggle));
        modules.add(new ModuleEntry("FastPlace", Category.MOVEMENT, () -> FastPlaceModule.enabled, FastPlaceModule::toggle));

        // Visuals
        modules.add(new ModuleEntry("Xray", Category.VISUALS, () -> XrayModule.enabled, XrayModule::toggle));
        modules.add(new ModuleEntry("ESP", Category.VISUALS, () -> EspModule.enabled, EspModule::toggle));
        modules.add(new ModuleEntry("Keystrokes", Category.VISUALS, () -> KeystrokesModule.enabled, KeystrokesModule::toggle));
        modules.add(new ModuleEntry("ArmorHUD", Category.VISUALS, () -> ArmorHudModule.enabled, ArmorHudModule::toggle));

        // Player
        modules.add(new ModuleEntry("AutoGapple", Category.PLAYER, () -> AutoGappleModule.enabled, AutoGappleModule::toggle));
        modules.add(new ModuleEntry("AutoTotem", Category.PLAYER, () -> AutoTotemModule.enabled, AutoTotemModule::toggle));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || this.textRenderer == null) return;

        // خلفية شفافة داكنة
        context.fill(0, 0, this.width, this.height, 0x88000000);

        int panelWidth = Math.min(this.width - 24, 340);
        int panelHeight = Math.min(this.height - 24, 230);
        int panelX = (this.width - panelWidth) / 2;
        int panelY = (this.height - panelHeight) / 2;

        // الإطار الرئيسي للقائمة
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xE614171F);
        context.drawBorder(panelX, panelY, panelWidth, panelHeight, 0xFF3A7BD5);

        // شريط العنوان
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 22, 0xFF1C2230);
        context.drawTextWithShadow(this.textRenderer, Text.literal("ZEROXDLC"), panelX + 10, panelY + 7, 0xFFFFFF);

        // أزرار التصنيفات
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

        // قائمة الميزات للتصنيف المختار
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
                boolean on = false;
                try {
                    Boolean state = mod.isEnabled.get();
                    on = state != null && state;
                } catch (Exception ignored) {
                }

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

            // فحص النقر على التصنيفات
            Category[] cats = Category.values();
            int tabWidth = (panelWidth - 16) / cats.length;
            int tabY = panelY + 26;
            int tabHeight = 18;

            for (int i = 0; i < cats.length; i++) {
                int tx = panelX + 8 + (i * tabWidth);
                if (mouseX >= tx && mouseX <= tx + tabWidth - 4 && mouseY >= tabY && mouseY <= tabY + tabHeight) {
                    selectedCategory = cats[i];
                    scrollOffset = 0;
                    return true;
                }
            }

            // فحص النقر على الميزات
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
                        try {
                            mod.onToggle.accept(this.client);
                        } catch (Exception ignored) {
                        }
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
