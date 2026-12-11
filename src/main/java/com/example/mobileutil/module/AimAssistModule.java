package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;

public class AimAssistModule {
    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal("AimAssist: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) return;
        if (client.currentScreen != null) return;

        ModConfig cfg = ModConfig.get();
        double range = cfg.kaRange + 0.5;
        Vec3d eyes = client.player.getEyePos();

        LivingEntity target = client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(range),
                e -> e != client.player && e.isAlive() && !e.isSpectator()
                        && !AntiBotModule.isBot(client, e)
                        && client.player.canSee(e)
                        && client.player.distanceTo(e) <= range
        ).stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(eyes))).orElse(null);

        if (target == null) return;

        Vec3d aim = target.getBoundingBox().getCenter();
        double dx = aim.x - eyes.x;
        double dz = aim.z - eyes.z;
        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float diff = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());

        if (Math.abs(diff) <= cfg.aimAssistFov && Math.abs(diff) > 1.2f) {
            float step = MathHelper.clamp(diff * 0.25f, -cfg.aimAssistSpeed, cfg.aimAssistSpeed);
            client.player.setYaw(client.player.getYaw() + step);
        }
    }
}
