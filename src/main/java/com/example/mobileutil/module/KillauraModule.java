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
            client.player.sendMessage(
                    Text.literal("KillAura: " + (enabled ? "ON (Legit)" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        if (client.player.isSpectator() || !client.player.isAlive()) {
            return;
        }

        ModConfig cfg = ModConfig.get();

        if (cooldownWaitTicks > 0) {
            cooldownWaitTicks--;
            return;
        }

        // احترام شحن الضربة لضمان ضربة كاملة وشرعية أمام Grim/Vulcan
        if (client.player.getAttackCooldownProgress(0.5f) < 1.0f) {
            return;
        }

        LivingEntity target = findClosestTarget(client, cfg);
        if (target == null) {
            return;
        }

        float[] rotations = computeRotations(client.player, target);
        float targetYaw = rotations[0];
        float targetPitch = rotations[1];

        if (!isWithinAngle(client.player.getYaw(), client.player.getPitch(), targetYaw, targetPitch, cfg.kaMaxAngle)) {
            return;
        }

        float prevYaw = client.player.getYaw();
        float prevPitch = client.player.getPitch();

        if (cfg.kaServerLook) {
            // إرسال اتجاه الالتفات إلى السيرفر فقط دون تحريك كاميرا اللاعب المحلية (Client Look يبقى ثابتاً)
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

        if (cfg.kaServerLook) {
            // إرجاع الاتجاه إلى قيمته الأصلية كي لا تتغير زاوية الكاميرا على الشاشة
            client.player.setYaw(prevYaw);
            client.player.setPitch(prevPitch);
        }

        // تأخير بشري بسيط لتجنب الأنماط الثابتة (CPS / Timing patterns)
        int randomJitter = ThreadLocalRandom.current().nextInt(0, 2);
        cooldownWaitTicks = cfg.kaExtraDelayTicks + randomJitter;
    }

    private static LivingEntity findClosestTarget(MinecraftClient client, ModConfig cfg) {
        PlayerEntity player = client.player;
        Vec3d eyePos = player.getEyePos();

        List<LivingEntity> candidates = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(cfg.kaRange),
                entity -> isValidTarget(player, entity, cfg.kaRange) && player.canSee(entity)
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
