package com.example.mobileutil;

import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.gui.ModuleBindScreen;
import com.example.mobileutil.keybind.KeybindManager;
import com.example.mobileutil.module.FullbrightModule;
import com.example.mobileutil.module.KillauraModule;
import com.example.mobileutil.module.SpeedModule;
import com.example.mobileutil.module.XrayModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MobileUtilClient implements ClientModInitializer {

    public static boolean zoomActive = false;

    private static KeyBinding openMenuKey;
    private static boolean prevFullbrightPressed = false;
    private static boolean prevXrayPressed = false;
    private static boolean prevKillauraPressed = false;
    private static boolean prevSpeedPressed = false;

    @Override
    public void onInitializeClient() {
        ModConfig.get();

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
        FullbrightModule.tick(client);

        if (client.player == null || client.world == null) {
            prevFullbrightPressed = false;
            prevXrayPressed = false;
            prevKillauraPressed = false;
            prevSpeedPressed = false;
            zoomActive = false;
            return;
        }

        while (openMenuKey.wasPressed()) {
            client.setScreen(new ModuleBindScreen());
        }

        long window = client.getWindow().getHandle();
        if (client.currentScreen == null) {
            boolean fbPressed = KeybindManager.isHeld(window, "FULLBRIGHT");
            if (fbPressed && !prevFullbrightPressed) {
                FullbrightModule.toggle(client);
            }
            prevFullbrightPressed = fbPressed;

            boolean xrayPressed = KeybindManager.isHeld(window, "XRAY");
            if (xrayPressed && !prevXrayPressed) {
                XrayModule.toggle(client);
            }
            prevXrayPressed = xrayPressed;

            boolean kaPressed = KeybindManager.isHeld(window, "KILLAURA");
            if (kaPressed && !prevKillauraPressed) {
                KillauraModule.toggle(client);
            }
            prevKillauraPressed = kaPressed;

            boolean spPressed = KeybindManager.isHeld(window, "SPEED");
            if (spPressed && !prevSpeedPressed) {
                SpeedModule.toggle(client);
            }
            prevSpeedPressed = spPressed;

            zoomActive = KeybindManager.isHeld(window, "ZOOM");
        } else {
            zoomActive = false;
            prevFullbrightPressed = false;
            prevXrayPressed = false;
            prevKillauraPressed = false;
            prevSpeedPressed = false;
        }

        KillauraModule.tick(client);
        SpeedModule.tick(client);
    }
}
