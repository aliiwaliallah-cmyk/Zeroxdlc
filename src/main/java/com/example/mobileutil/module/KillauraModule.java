package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.gui.TargetHudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class KillauraModule {

    public static boolean enabled = false;
    private static int cooldownWaitTicks = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        cooldownWaitTicks = 0;
        if (client != null && client.player != null) {
            ModConfig cfg = ModConfig.get();
            client.player.sendMessage(
                    Text.literal("KillAura (" + cfg.kaMode.name() + "): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static boolean isHvhActive() {
        return enabled && ModConfig.get().kaMode == ModConfig.KillAuraMode.HVH;
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        if (client.player.isSpectator() || !client.player.isAlive()) {
            return;
        }

        ModConfig cfg = ModConfig.get();
        ModConfig.KillAuraMode mode = cfg.kaMode;

        if (cooldownWaitTicks > 0) {
            cooldownWaitTicks--;
            return;
        }

        float minCooldown = switch (mode) {
            case LEGIT -> 1.0f;
            case GRIM -> 0.96f;
            case VULCAN -> 0.92f;
            case NCP -> 0.90f;
            case HVH -> 0.80f;
        };

        if (client.player.getAttackCooldownProgress(0.5f) < minCooldown) {
            return;
        }

        double effectiveRange = switch (mode) {
            case LEGIT -> Math.min(cfg.kaRange, 3.4);
            case GRIM -> Math.min(Math.max(cfg.kaRange, 3.5), 3.9);
            case VULCAN -> Math.min(Math.max(cfg.kaRange, 3.6), 4.1);
            case NCP -> Math.min(Math.max(cfg.kaRange, 3.7), 4.2);
            case HVH -> Math.max(cfg.kaRange, 4.5);
        };

        float effectiveAngle = switch (mode) {
            case LEGIT -> Math.min(cfg.kaMaxAngle, 65.0f);
            case GRIM -> Math.min(Math.max(cfg.kaMaxAngle, 80.0f), 115.0f);
            case VULCAN -> Math.min(Math.max(cfg.kaMaxAngle, 95.0f), 140.0f);
            case NCP -> Math.min(Math.max(cfg.kaMaxAngle, 100.0f), 150.0f);
            case HVH -> 180.0f;
        };

        boolean allowThroughWalls = (mode == ModConfig.KillAuraMode.HVH);
        boolean useSilentRotations = cfg.kaServerLook || (mode != ModConfig.KillAuraMode.LEGIT);

        LivingEntity target = findClosestTarget(client, effectiveRange, allowThroughWalls);
        if (target == null) {
            return;
        }

        float[] rotations = computeRotations(client.player, target);
        float targetYaw = rotations[0];
        float targetPitch = rotations[1];

        if (mode != ModConfig.KillAuraMode.HVH &&
                !isWithinAngle(client.player.getYaw(), client.player.getPitch(), targetYaw, targetPitch, effectiveAngle)) {
            return;
        }

        float prevYaw = client.player.getYaw();
        float prevPitch = client.player.getPitch();

        if (useSilentRotations) {
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    targetYaw,
                    targetPitch,
                    client.player.isOnGround(),
                    client.player.horizontalCollision
            ));
        } else {
            client.player.setYaw(targetYaw);
            client.player.setPitch(targetPitch);
        }

        if (target instanceof PlayerEntity targetPlayer) {
            TargetHudRenderer.setTarget(targetPlayer);
        }

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);

        if (useSilentRotations) {
            client.player.setYaw(prevYaw);
            client.player.setPitch(prevPitch);
        }

        int baseDelay = switch (mode) {
            case LEGIT -> Math.max(cfg.kaExtraDelayTicks, 1);
            case GRIM -> 1;
            case VULCAN, NCP -> 1;
            case HVH -> 0;
        };

        int jitterBound = (mode == ModConfig.KillAuraMode.HVH) ? 1 : 2;
        int randomJitter = ThreadLocalRandom.current().nextInt(0, jitterBound);
        cooldownWaitTicks = baseDelay + randomJitter;
    }

    private static LivingEntity findClosestTarget(MinecraftClient client, double maxRange, boolean allowThroughWalls) {
        PlayerEntity player = client.player;
        Vec3d eyePos = player.getEyePos();

        List<LivingEntity> candidates = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(maxRange),
                entity -> isValidTarget(player, entity, maxRange) && (allowThroughWalls || player.canSee(entity))
        );

        return candidates.stream()
                .min(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(eyePos)))
                .orElse(null);
    }

    private static boolean isValidTarget(PlayerEntity player, LivingEntity entity, double maxRange) {
        if (entity == null || entity == player) return false;
        if (!entity.isAlive() || entity.isRemoved() || entity.isSpectator()) return false;
        if (entity.isInvulnerable()) return false;
        if (entity instanceof PlayerEntity targetPlayer && targetPlayer.isCreative()) return false;
        return player.distanceTo(entity) <= maxRange;
    }

    private static float[] computeRotations(PlayerEntity player, Entity target) {
        Vec3d playerEyes = player.getEyePos();
        Vec3d aimPoint = target.getBoundingBox().getCenter();

        double dx = aimPoint.x - playerEyes.x;
        double dy = aimPoint.y - playerEyes.y;
        double dz = aimPoint.z - playerEyes.z;

        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(dy, horizontalDist) * (180.0 / Math.PI)));

        return new float[]{yaw, MathHelper.clamp(pitch, -90.0f, 90.0f)};
    }

    private static boolean isWithinAngle(float currentYaw, float currentPitch, float targetYaw, float targetPitch, float maxAngle) {
        float yawDiff = Math.abs(MathHelper.wrapDegrees(targetYaw - currentYaw));
        float pitchDiff = Math.abs(MathHelper.wrapDegrees(targetPitch - currentPitch));
        double totalDiff = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
        return totalDiff <= maxAngle;
    }
}
