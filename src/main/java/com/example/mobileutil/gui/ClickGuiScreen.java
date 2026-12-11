package com.example.mobileutil.gui;

import com.example.mobileutil.keybind.KeybindManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.Map;

public class ModuleBindScreen extends Screen {

    private final Screen parent;
    private final String moduleName;
    private boolean listeningForKey = false;

    public ModuleBindScreen() {
        this(null, "FULLBRIGHT");
    }

    public ModuleBindScreen(Screen parent, String moduleName) {
        super(Text.literal("Bind: " + (moduleName != null && !moduleName.isEmpty() ? moduleName : "FULLBRIGHT")));
        this.parent = parent;
        this.moduleName = (moduleName != null && !moduleName.isEmpty()) ? moduleName : "FULLBRIGHT";
    }

    private String getCurrentBindLabel() {
        try {
            KeybindManager.BoundInput bind = KeybindManager.getBind(this.moduleName);
            if (bind != null && bind.getDisplayName() != null && !bind.getDisplayName().isEmpty()) {
                return bind.getDisplayName();
            }
        } catch (Exception ignored) {
        }
        return "NONE";
    }

    private void clearCurrentBind() {
        try {
            Field f = KeybindManager.class.getDeclaredField("bindings");
            f.setAccessible(true);
            Object mapObj = f.get(null);
            if (mapObj instanceof Map<?, ?> map) {
                map.remove(this.moduleName);
            }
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

        context.fill(0, 0, this.width, this.height, 0x99000000);

        int boxW = Math.min(this.width - 32, 260);
        int boxH = Math.min(this.height - 32, 150);
        int boxX = (this.width - boxW) / 2;
        int boxY = (this.height - boxH) / 2;

        context.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xEE14171F);
        context.drawBorder(boxX, boxY, boxW, boxH, 0xFF3A7BD5);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Keybind: " + this.moduleName),
                boxX + boxW / 2,
                boxY + 14,
                0xFFFFFF
        );

        String statusText = this.listeningForKey
                ? "Listening for key/click..."
                : "Current Bind: " + getCurrentBindLabel();

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(statusText),
                boxX + boxW / 2,
                boxY + 42,
                this.listeningForKey ? 0x68D391 : 0xA0AEC0
        );

        int btnX = boxX + 20;
        int btnW = boxW - 40;
        int setBtnY = boxY + 66;
        int btnH = 22;

        context.fill(btnX, setBtnY, btnX + btnW, setBtnY + btnH, this.listeningForKey ? 0xFF2F855A : 0xFF2B6CB0);
        context.drawBorder(btnX, setBtnY, btnW, btnH, 0xFF63B3ED);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(this.listeningForKey ? "Cancel" : "Set Bind"),
                btnX + btnW / 2,
                setBtnY + 7,
                0xFFFFFF
        );

        int clearBtnY = boxY + 94;
        int clearW = (btnW / 2) - 4;
        context.fill(btnX, clearBtnY, btnX + clearW, clearBtnY + 22, 0xFF742A2A);
        context.drawBorder(btnX, clearBtnY, clearW, 22, 0xFFFC8181);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Clear"),
                btnX + clearW / 2,
                clearBtnY + 7,
                0xFFFFFF
        );

        int backBtnX = btnX + (btnW / 2) + 4;
        int backBtnW = (btnW / 2) - 4;
        context.fill(backBtnX, clearBtnY, backBtnX + backBtnW, clearBtnY + 22, 0xFF2D3748);
        context.drawBorder(backBtnX, clearBtnY, backBtnW, 22, 0xFF718096);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Back"),
                backBtnX + backBtnW / 2,
                clearBtnY + 7,
                0xFFFFFF
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int boxW = Math.min(this.width - 32, 260);
        int boxH = Math.min(this.height - 32, 150);
        int boxX = (this.width - boxW) / 2;
        int boxY = (this.height - boxH) / 2;

        int btnX = boxX + 20;
        int btnW = boxW - 40;
        int setBtnY = boxY + 66;
        int clearBtnY = boxY + 94;
        int btnH = 22;

        if (this.listeningForKey) {
            KeybindManager.setBind(this.moduleName, KeybindManager.InputType.MOUSE, button);
            this.listeningForKey = false;
            return true;
        }

        if (button == 0) {
            if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= setBtnY && mouseY <= setBtnY + btnH) {
                this.listeningForKey = !this.listeningForKey;
                return true;
            }

            int clearW = (btnW / 2) - 4;
            if (mouseX >= btnX && mouseX <= btnX + clearW && mouseY >= clearBtnY && mouseY <= clearBtnY + btnH) {
                clearCurrentBind();
                return true;
            }

            int backX = btnX + (btnW / 2) + 4;
            int backW = (btnW / 2) - 4;
            if (mouseX >= backX && mouseX <= backX + backW && mouseY >= clearBtnY && mouseY <= clearBtnY + btnH) {
                closeScreen();
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.listeningForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.listeningForKey = false;
                return true;
            }
            KeybindManager.setBind(this.moduleName, KeybindManager.InputType.KEY, keyCode);
            this.listeningForKey = false;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            closeScreen();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void closeScreen() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
