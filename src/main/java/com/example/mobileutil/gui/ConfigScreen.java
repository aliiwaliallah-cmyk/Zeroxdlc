package com.example.mobileutil.gui;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Locale;

public class ConfigScreen extends Screen {

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Client Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int centerX = this.width / 2;
        int startY = 38;
        int step = 28;

        // 1. KA Range
        addRowControls(centerX, startY, step * 0,
                () -> String.format(Locale.US, "KA Range: %.1f", cfg.kaRange),
                () -> { cfg.kaRange -= 0.2; cfg.sanitize(); },
                () -> { cfg.kaRange += 0.2; cfg.sanitize(); }
        );

        // 2. KA Max Angle
        addRowControls(centerX, startY, step * 1,
                () -> String.format(Locale.US, "KA Max Angle: %.0f°", cfg.kaMaxAngle),
                () -> { cfg.kaMaxAngle -= 10f; cfg.sanitize(); },
                () -> { cfg.kaMaxAngle += 10f; cfg.sanitize(); }
        );

        // 3. KA Server Look toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("KA Server Look: " + (cfg.kaServerLook ? "ON" : "OFF")),
                btn -> {
                    cfg.kaServerLook = !cfg.kaServerLook;
                    btn.setMessage(Text.literal("KA Server Look: " + (cfg.kaServerLook ? "ON" : "OFF")));
                }
        ).dimensions(centerX - 110, startY + step * 2, 220, 20).build());

        // 4. Speed Mode toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Speed Mode: " + cfg.speedMode.name()),
                btn -> {
                    cfg.speedMode = (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY)
                            ? ModConfig.SpeedMode.VANILLA
                            : ModConfig.SpeedMode.GRIM_ENTITY;
                    btn.setMessage(Text.literal("Speed Mode: " + cfg.speedMode.name()));
                    this.clearAndInit();
                }
        ).dimensions(centerX - 110, startY + step * 3, 220, 20).build());

        // 5. Speed Value adjust
        addRowControls(centerX, startY, step * 4,
                () -> cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY
                        ? String.format(Locale.US, "Grim Entity Boost: %.2f", cfg.grimEntityBoost)
                        : String.format(Locale.US, "Vanilla Speed Mult: %.2fx", cfg.vanillaSpeedMultiplier),
                () -> {
                    if (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY) {
                        cfg.grimEntityBoost -= 0.01;
                    } else {
                        cfg.vanillaSpeedMultiplier -= 0.05;
                    }
                    cfg.sanitize();
                },
                () -> {
                    if (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY) {
                        cfg.grimEntityBoost += 0.01;
                    } else {
                        cfg.vanillaSpeedMultiplier += 0.05;
                    }
                    cfg.sanitize();
                }
        );

        // Save & Back
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save & Back"),
                btn -> {
                    cfg.save();
                    if (this.client != null) {
                        this.client.setScreen(parent);
                    }
                }
        ).dimensions(centerX - 110, startY + step * 5 + 6, 220, 20).build());
    }

    private void addRowControls(int centerX, int startY, int yOffset,
                                java.util.function.Supplier<String> labelSupplier,
                                Runnable onDec,
                                Runnable onInc) {
        int y = startY + yOffset;
        ButtonWidget[] labelBtnHolder = new ButtonWidget[1];

        labelBtnHolder[0] = this.addDrawableChild(ButtonWidget.builder(
                Text.literal(labelSupplier.get()),
                b -> {}
        ).dimensions(centerX - 110, y, 166, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("-"),
                b -> {
                    onDec.run();
                    labelBtnHolder[0].setMessage(Text.literal(labelSupplier.get()));
                }
        ).dimensions(centerX + 60, y, 22, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("+"),
                b -> {
                    onInc.run();
                    labelBtnHolder[0].setMessage(Text.literal(labelSupplier.get()));
                }
        ).dimensions(centerX + 88, y, 22, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 16, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
