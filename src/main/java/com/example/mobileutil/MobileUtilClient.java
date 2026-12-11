package com.example.mobileutil;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MobileUtilClient implements ClientModInitializer {

    public static boolean fullbrightEnabled = true;
    public static boolean zoomActive = false;
    private static Double savedFov = null;

    private static KeyBinding toggleFullbrightKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        toggleFullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobileutil.fullbright",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.mobileutil.main"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobileutil.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.mobileutil.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleFullbrightKey.wasPressed()) {
                fullbrightEnabled = !fullbrightEnabled;
                client.player.sendMessage(
                        Text.literal("Fullbright: " + (fullbrightEnabled ? "ON" : "OFF")),
                        true
                );
            }

            handleZoom(client);
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void handleZoom(MinecraftClient client) {
        boolean pressed = zoomKey.isPressed();
        if (pressed && !zoomActive) {
            savedFov = client.options.getFov().getValue().doubleValue();
            client.options.getFov().setValue(30);
            zoomActive = true;
        } else if (!pressed && zoomActive) {
            if (savedFov != null) {
                client.options.getFov().setValue(savedFov.intValue());
            }
            zoomActive = false;
        }
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int fps = client.getCurrentFps();
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();

        String info = String.format("FPS: %d | XYZ: %.1f / %.1f / %.1f | FB: %s",
                fps, x, y, z, fullbrightEnabled ? "ON" : "OFF");

        context.drawTextWithShadow(client.textRenderer, Text.literal(info), 8, 8, 0xFFFFFF);
    }
}
