package com.example.mobileutil.gui;

import com.example.mobileutil.keybind.KeybindManager;
import com.example.mobileutil.module.FullbrightModule;
import com.example.mobileutil.module.KillauraModule;
import com.example.mobileutil.module.SpeedModule;
import com.example.mobileutil.module.XrayModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ModuleBindScreen extends Screen {

    private static final List<String> FEATURES = List.of("FULLBRIGHT", "XRAY", "ZOOM", "KILLAURA", "SPEED");

    public ModuleBindScreen() {
        super(Text.literal("Utility Bind Menu"));
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Open Config"),
                btn -> {
                    if (this.client != null) {
                        this.client.setScreen(new ConfigScreen(this));
                    }
                }
        ).dimensions(this.width / 2 - 60, this.height - 32, 120, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Left Click: Toggle | Middle Click: Bind Key"),
                this.width / 2,
                20,
                0xFFFFFF
        );

        int startY = 55;
        int rowHeight = 28;

        for (int i = 0; i < FEATURES.size(); i++) {
            String feature = FEATURES.get(i);
            int y = startY + (i * rowHeight);
            int x = this.width / 2 - 110;
            int w = 220;
            int h = 22;

            boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            boolean listeningThis = feature.equals(KeybindManager.getListeningFeature());

            int bgColor = listeningThis ? 0xAA2E7D32 : (hovered ? 0xAA444444 : 0xAA1E1E1E);
            context.fill(x, y, x + w, y + h, bgColor);

            String bindText = listeningThis
                    ? "Press any key/button..."
                    : "[" + KeybindManager.getBind(feature).getDisplayName() + "]";

            context.drawTextWithShadow(this.textRenderer, Text.literal(feature), x + 8, y + 7, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal(bindText), x + w - 85, y + 7, 0xFFD54F);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (KeybindManager.isListening()) {
            return KeybindManager.handleMousePress(button);
        }

        int startY = 55;
        int rowHeight = 28;

        for (int i = 0; i < FEATURES.size(); i++) {
            String feature = FEATURES.get(i);
            int y = startY + (i * rowHeight);
            int x = this.width / 2 - 110;
            int w = 220;
            int h = 22;

            boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            if (hovered) {
                if (button == 2) {
                    KeybindManager.startListening(feature);
                    return true;
                } else if (button == 0) {
                    toggleFeature(feature);
                    return true;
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

    private void toggleFeature(String feature) {
        MinecraftClient client = MinecraftClient.getInstance();
        if ("XRAY".equals(feature)) {
            XrayModule.toggle(client);
        } else if ("FULLBRIGHT".equals(feature)) {
            FullbrightModule.toggle(client);
        } else if ("KILLAURA".equals(feature)) {
            KillauraModule.toggle(client);
        } else if ("SPEED".equals(feature)) {
            SpeedModule.toggle(client);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
