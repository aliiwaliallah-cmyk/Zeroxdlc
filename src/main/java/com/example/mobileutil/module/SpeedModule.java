package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class SpeedModule {

    public static boolean enabled = false;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client != null && client.player != null) {
            ModConfig cfg = ModConfig.get();
            client.player.sendMessage(
                    Text.literal("Speed: " + (enabled ? "ON [" + cfg.speedMode.name() + "]" : "OFF")),
                    true
            );
        }
    }

    public static void cycleMode(MinecraftClient client) {
        ModConfig cfg = ModConfig.get();
        cfg.speedMode = (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY)
                ? ModConfig.SpeedMode.VANILLA
                : ModConfig.SpeedMode.GRIM_ENTITY;
        cfg.save();
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("Speed Mode: " + cfg.speedMode.name()),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }

        if (client.player.isSpectator() || client.player.isClimbing()) {
            return;
        }

        boolean moving = client.player.input.movementForward != 0.0f || client.player.input.movementSideways != 0.0f;
        if (!moving) {
            return;
        }

        ModConfig cfg = ModConfig.get();
        Vec3d vel = client.player.getVelocity();

        if (cfg.speedMode == ModConfig.SpeedMode.GRIM_ENTITY) {
            List<LivingEntity> nearbyEntities = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    client.player.getBoundingBox().expand(1.2),
                    entity -> entity != client.player && entity.isAlive() && !entity.isSpectator()
            );

            if (!nearbyEntities.isEmpty()) {
                Vec3d forward = Vec3d.fromPolar(0.0f, client.player.getYaw());
                Vec3d strafe = Vec3d.fromPolar(0.0f, client.player.getYaw() - 90.0f);

                Vec3d moveDir = forward.multiply(client.player.input.movementForward)
                        .add(strafe.multiply(client.player.input.movementSideways));

                if (moveDir.lengthSquared() > 1.0e-5) {
                    moveDir = moveDir.normalize().multiply(cfg.grimEntityBoost);
                    client.player.setVelocity(vel.x + moveDir.x, vel.y, vel.z + moveDir.z);
                }
            }
        } else if (cfg.speedMode == ModConfig.SpeedMode.VANILLA) {
            double mult = cfg.vanillaSpeedMultiplier;
            client.player.setVelocity(vel.x * mult, vel.y, vel.z * mult);
        }
    }
}
