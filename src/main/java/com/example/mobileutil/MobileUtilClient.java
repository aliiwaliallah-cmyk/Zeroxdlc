package com.example.mobileutil;

import com.example.mobileutil.gui.ModuleBindScreen;
import com.example.mobileutil.keybind.KeybindManager;
import com.example.mobileutil.module.XrayModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MobileUtilClient implements ClientModInitializer {

    public static boolean fullbrightEnabled = false;
    public static boolean zoomActive = false;

    private static KeyBinding openMenuKey;
    private static boolean prevFullbrightPressed = false;
    private static boolean prevXrayPressed = false;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobileutil.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mobileutil.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            int fps = client.getCurrentFps();
            double x = client.player.getX();
            double y = client.player.getY();
            double z = client.player.getZ();

            String hudText = String.format("FPS: %d | XYZ: %.1f, %.1f, %.1f", fps, x, y, z);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(hudText), 8, 8, 0xFFFFFF);
        });
    }

    private void onClientTick(MinecraftClient client) {
        if (client.player == null) return;

        while (openMenuKey.wasPressed()) {
            client.setScreen(new ModuleBindScreen());
        }

        long window = client.getWindow().getHandle();
        if (client.currentScreen == null) {
            boolean fbPressed = KeybindManager.isHeld(window, "FULLBRIGHT");
            if (fbPressed && !prevFullbrightPressed) {
                fullbrightEnabled = !fullbrightEnabled;
                applyFullbright(client);
                client.player.sendMessage(
                        Text.literal("Fullbright: " + (fullbrightEnabled ? "ON" : "OFF")),
                        true
                );
            }
            prevFullbrightPressed = fbPressed;

            boolean xrayPressed = KeybindManager.isHeld(window, "XRAY");
            if (xrayPressed && !prevXrayPressed) {
                XrayModule.toggle(client);
            }
            prevXrayPressed = xrayPressed;

            zoomActive = KeybindManager.isHeld(window, "ZOOM");
        } else {
            zoomActive = false;
            prevFullbrightPressed = false;
            prevXrayPressed = false;
        }
    }

    public static void applyFullbright(MinecraftClient client) {
        if (client.player == null) return;
        if (fullbrightEnabled) {
            client.player.addStatusEffect(
                    new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false)
            );
        } else {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
