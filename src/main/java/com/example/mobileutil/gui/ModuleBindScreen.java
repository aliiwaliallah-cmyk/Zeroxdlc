package com.example.mobileutil.gui;

import com.example.mobileutil.keybind.KeybindManager;
import com.example.mobileutil.module.ModuleRegistry;
import com.example.mobileutil.module.ModuleRegistry.Category;
import com.example.mobileutil.module.ModuleRegistry.ModuleEntry;
import com.example.mobileutil.module.ModuleRegistry.SettingItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModuleBindScreen extends Screen {

    private static final int ROW_H = 22;
    private static final int SUB_H = 18;
    private static final int GAP = 4;

    private final Set<String> expandedModules = new HashSet<>();
    private float openProgress = 0.0f;

    public ModuleBindScreen() {
        super(Text.literal("Utility Menu"));
        ModuleRegistry.init();
    }

    @Override
    protected void init() {
        this.openProgress = 0.0f;
    }

    @Override
    public void tick() {
        super.tick();
        if (openProgress < 1.0f) {
            openProgress = Math.min(1.0f, openProgress + 0.18f);
        }
    }

    private float getEasedProgress(float delta) {
        float live = Math.min(1.0f, openProgress + (openProgress < 1.0f ? delta * 0.18f : 0.0f));
        float inv = 1.0f - live;
        return 1.0f - (inv * inv * inv);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float eased = getEasedProgress(delta);
        int yShift = (int) ((1.0f - eased) * 18);

        this.renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("LMB: Toggle | RMB: Settings Below | MMB: Bind"),
                this.width / 2,
                14 - yShift,
                0xFFFFFF
        );

        int colWidth = 148;
        int colGap = (int) (4 + eased * 6);
        Category[] categories = Category.values();
        int totalWidth = categories.length * colWidth + (categories.length - 1) * colGap;
        int startX = (this.width - totalWidth) / 2;
        int topY = 36 + yShift;

        for (int c = 0; c < categories.length; c++) {
            Category cat = categories[c];
            int x = startX + c * (colWidth + colGap);
            int y = topY;

            context.fill(x, y, x + colWidth, y + 18, 0xCC1565C0);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(cat.displayName), x + colWidth / 2, y + 5, 0xFFFFFF);
            y += 22;

            List<ModuleEntry> mods = ModuleRegistry.byCategory(cat);
            for (ModuleEntry mod : mods) {
                boolean hovered = mouseX >= x && mouseX <= x + colWidth && mouseY >= y && mouseY <= y + ROW_H;
                boolean listeningThis = mod.id.equals(KeybindManager.getListeningFeature());
                boolean isExpanded = expandedModules.contains(mod.id);

                int bgColor = listeningThis
                        ? 0xCC2E7D32
                        : (mod.isEnabled() ? (hovered ? 0xCC388E3C : 0xCC1B5E20) : (hovered ? 0xCC424242 : 0xCC1E1E1E));

                context.fill(x, y, x + colWidth, y + ROW_H, bgColor);

                String bindLabel = listeningThis
                        ? "..."
                        : "[" + KeybindManager.getBind(mod.id).getDisplayName() + "]";

                String titleText = mod.id + (mod.getSettings().isEmpty() ? "" : (isExpanded ? " v" : " >"));
                context.drawTextWithShadow(this.textRenderer, Text.literal(titleText), x + 5, y + 7, 0xFFFFFF);
                context.drawTextWithShadow(this.textRenderer, Text.literal(bindLabel), x + colWidth - 46, y + 7, 0xFFD54F);

                y += ROW_H + GAP;

                if (isExpanded) {
                    List<SettingItem> settings = mod.getSettings();
                    for (SettingItem setting : settings) {
                        boolean subHovered = mouseX >= x + 4 && mouseX <= x + colWidth && mouseY >= y && mouseY <= y + SUB_H;
                        int subBg = subHovered ? 0xCC3A3A3A : 0xCC141414;

                        context.fill(x + 4, y, x + colWidth, y + SUB_H, subBg);
                        context.fill(x + 4, y, x + 6, y + SUB_H, 0xFF64B5F6);
                        context.drawTextWithShadow(this.textRenderer, Text.literal(setting.label), x + 10, y + 5, 0xE0E0E0);

                        y += SUB_H + 2;
                    }
                    y += 2;
                }
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (KeybindManager.isListening()) {
            return KeybindManager.handleMousePress(button);
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int colWidth = 148;
        int colGap = 10;
        Category[] categories = Category.values();
        int totalWidth = categories.length * colWidth + (categories.length - 1) * colGap;
        int startX = (this.width - totalWidth) / 2;
        int topY = 36;

        for (int c = 0; c < categories.length; c++) {
            Category cat = categories[c];
            int x = startX + c * (colWidth + colGap);
            int y = topY + 22;

            List<ModuleEntry> mods = ModuleRegistry.byCategory(cat);
            for (ModuleEntry mod : mods) {
                if (mouseX >= x && mouseX <= x + colWidth && mouseY >= y && mouseY <= y + ROW_H) {
                    if (button == 0) {
                        mod.toggle(client);
                        return true;
                    } else if (button == 1) {
                        if (!mod.getSettings().isEmpty()) {
                            if (expandedModules.contains(mod.id)) {
                                expandedModules.remove(mod.id);
                            } else {
                                expandedModules.add(mod.id);
                            }
                        }
                        return true;
                    } else if (button == 2) {
                        KeybindManager.startListening(mod.id);
                        return true;
                    }
                }

                y += ROW_H + GAP;

                if (expandedModules.contains(mod.id)) {
                    List<SettingItem> settings = mod.getSettings();
                    for (SettingItem setting : settings) {
                        if (mouseX >= x + 4 && mouseX <= x + colWidth && mouseY >= y && mouseY <= y + SUB_H) {
                            if (button == 0 && setting.onLeftAdjust != null) {
                                setting.onLeftAdjust.run();
                                return true;
                            } else if (button == 1 && setting.onRightAdjust != null) {
                                setting.onRightAdjust.run();
                                return true;
                            }
                        }
                        y += SUB_H + 2;
                    }
                    y += 2;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (KeybindManager.isListening()) {
            return KeybindManager.handleKeyPress(keyCode);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
