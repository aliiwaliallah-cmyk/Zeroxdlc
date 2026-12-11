package com.example.mobileutil;

import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.gui.ArrayListWatermarkRenderer;
import com.example.mobileutil.gui.ModuleBindScreen;
import com.example.mobileutil.gui.NotificationManager;
import com.example.mobileutil.gui.TargetHudRenderer;
import com.example.mobileutil.keybind.KeybindManager;
import com.example.mobileutil.module.AutoGappleModule;
import com.example.mobileutil.module.BacktrackModule;
import com.example.mobileutil.module.FlyModule;
import com.example.mobileutil.module.FullbrightModule;
import com.example.mobileutil.module.GlideModule;
import com.example.mobileutil.module.KillauraModule;
import com.example.mobileutil.module.ModuleRegistry;
import com.example.mobileutil.module.NoFallModule;
import com.example.mobileutil.module.ScaffoldModule;
import com.example.mobileutil.module.SpeedModule;
import com.example.mobileutil.module.UltraBounceModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class MobileUtilClient implements ClientModInitializer {

    public static boolean zoomActive = false;

    private static KeyBinding openMenuKey;
    private static final Map<String, Boolean> prevPressedMap = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ModConfig.get();
        ModuleRegistry.init();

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

            ArrayListWatermarkRenderer.render(drawContext, client);
            TargetHudRenderer.render(drawContext, client);
            NotificationManager.render(drawContext, client);
        });
    }

    private void onClientTick(MinecraftClient client) {
        NotificationManager.tick();
        TargetHudRenderer.tick(client);
        FullbrightModule.tick(client);

        if (client.player == null || client.world == null) {
            prevPressedMap.clear();
            zoomActive = false;
            return;
        }

        while (openMenuKey.wasPressed()) {
            client.setScreen(new ModuleBindScreen());
        }

        long window = client.getWindow().getHandle();
        if (client.currentScreen == null) {
            for (ModuleRegistry.ModuleEntry mod : ModuleRegistry.getAll()) {
                if ("ZOOM".equals(mod.id)) {
                    zoomActive = KeybindManager.isHeld(window, "ZOOM");
                    continue;
                }

                boolean pressed = KeybindManager.isHeld(window, mod.id);
                boolean wasPressed = prevPressedMap.getOrDefault(mod.id, false);
                if (pressed && !wasPressed) {
                    mod.toggle(client);
                }
                prevPressedMap.put(mod.id, pressed);
            }
        } else {
            zoomActive = false;
            prevPressedMap.clear();
        }

        ScaffoldModule.tick(client);
        NoFallModule.tick(client);
        GlideModule.tick(client);
        FlyModule.tick(client);
        SpeedModule.tick(client);
        UltraBounceModule.tick(client);
        BacktrackModule.tick(client);
        KillauraModule.tick(client);
        AutoGappleModule.tick(client);
    }
}
