package com.example.mobileutil.gui;

import com.example.mobileutil.keybind.KeybindManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ModuleBindScreen extends Screen {

    private final Screen parent;
    private final String moduleName;
    private boolean listeningForKey = false;

    public ModuleBindScreen(Screen parent, String moduleName) {
        super(Text.literal("Bind: " + (moduleName != null ? moduleName : "Module")));
        this.parent = parent;
        this.moduleName = moduleName != null ? moduleName : "Unknown";
    }

    private String getCurrentBindLabel() {
        try {
            var bind = KeybindManager.getBind(this.moduleName);
            if (bind != null && bind.getDisplayName() != null && !bind.getDisplayName().isEmpty()) {
                return bind.getDisplayName();
            }
        } catch (Exception ignored) {
        }
        return "NONE";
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

        // الإطار والخلفية
        context.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xEE14171F);
        context.drawBorder(boxX, boxY, boxW, boxH, 0xFF3A7BD5);

        // العنوان
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Keybind: " + this.moduleName),
                boxX + boxW / 2,
                boxY + 14,
                0xFFFFFF
        );

        // عرض الزر الحالي بأمان بدون NullPointerException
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

        // زر التعيين / الاستماع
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

        // زر مسح الربط والرجوع
        int clearBtnY = boxY + 94;
        context.fill(btnX, clearBtnY, btnX + (btnW / 2) - 4, clearBtnY + 22, 0xFF742A2A);
        context.drawBorder(btnX, clearBtnY, (btnW / 2) - 4, 22, 0xFFFC8181);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Clear"),
                btnX + ((btnW / 2) - 4) / 2,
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

        // إذا كان بوضع الاستماع وضغط زر ماوس
        if (this.listeningForKey) {
            try {
                KeybindManager.setMouseBind(this.moduleName, button);
            } catch (Exception ignored) {
            }
            this.listeningForKey = false;
            return true;
        }

        if (button == 0) {
            // زر Set Bind / Cancel
            if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= setBtnY && mouseY <= setBtnY + btnH) {
                this.listeningForKey = !this.listeningForKey;
                return true;
            }

            // زر Clear
            int clearW = (btnW / 2) - 4;
            if (mouseX >= btnX && mouseX <= btnX + clearW && mouseY >= clearBtnY && mouseY <= clearBtnY + btnH) {
                try {
                    KeybindManager.clearBind(this.moduleName);
                } catch (Exception ignored) {
                }
                return true;
            }

            // زر Back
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
            try {
                KeybindManager.setKeyBind(this.moduleName, keyCode, scanCode);
            } catch (Exception ignored) {
            }
            this.listeningForKey = false;
            return true;
        }

        if (keyCode == 256) { // ESC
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
