package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import com.example.mobileutil.gui.TargetHudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MaceKillModule {

    public static boolean enabled = false;
    private static int hitCooldown = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        hitCooldown = 0;
        if (client != null && client.player != null) {
            ModConfig cfg = ModConfig.get();
            String modeLabel = cfg.maceVulcanMode ? "Vulcan" : "Normal";
            client.player.sendMessage(
                    Text.literal("MaceKill (" + modeLabel + "): " + (enabled ? "ON" : "OFF")),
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

        if (hitCooldown > 0) {
            hitCooldown--;
            return;
        }

        ModConfig cfg = ModConfig.get();

        // التبديل التلقائي إلى Mace إذا كان مفعلاً
        if (!client.player.getMainHandStack().isOf(Items.MACE)) {
            if (!cfg.maceAutoSwitch) {
                return;
            }
            int maceSlot = findMaceSlot(client);
            if (maceSlot == -1) {
                return;
            }
            client.player.getInventory().selectedSlot = maceSlot;
        }

        // التحقق من حد السقوط الأدنى (Min Fall) أثناء السقوط
        if (cfg.maceMinFall > 0.0f && !client.player.isOnGround() && client.player.fallDistance < cfg.maceMinFall) {
            return;
        }

        // احترام شحن الضربة (أدق في وضع Vulcan لتفادي فحوصات السرعة والـ CPS)
        float requiredCooldown = cfg.maceVulcanMode ? 1.0f : 0.95f;
        if (client.player.getAttackCooldownProgress(0.5f) < requiredCooldown) {
            return;
        }

        double maxRange = cfg.maceVulcanMode ? Math.min(cfg.maceRange, 4.0) : cfg.maceRange;
        LivingEntity target = findTarget(client, maxRange, cfg.maceVulcanMode);
        if (target == null) {
            return;
        }

        if (cfg.maceVulcanMode) {
            float[] rotations = computeRotations(client.player, target);
            float smoothedYaw = stepAngle(client.player.getYaw(), rotations[0], 38.0f);
            float smoothedPitch = stepAngle(client.player.getPitch(), rotations[1], 28.0f);

            float prevYaw = client.player.getYaw();
            float prevPitch = client.player.getPitch();

            if (client.getNetworkHandler() != null) {
                client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                        smoothedYaw,
                        smoothedPitch,
                        client.player.isOnGround(),
                        client.player.horizontalCollision
                ));
            }

            if (target instanceof PlayerEntity targetPlayer) {
                TargetHudRenderer.setTarget(targetPlayer);
            }

            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);

            client.player.setYaw(prevYaw);
            client.player.setPitch(prevPitch);

            int jitter = ThreadLocalRandom.current().nextInt(0, 2);
            hitCooldown = Math.max(1, cfg.maceVulcanDelayTicks) + jitter;
        } else {
            if (target instanceof PlayerEntity targetPlayer) {
                TargetHudRenderer.setTarget(targetPlayer);
            }

            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
            hitCooldown = 2;
        }
    }

    private static int findMaceSlot(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }

    private static LivingEntity findTarget(MinecraftClient client, double maxRange, boolean requireLineOfSight) {
        PlayerEntity player = client.player;
        Vec3d eyePos = player.getEyePos();

        List<LivingEntity> list = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(maxRange),
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isRemoved()
                        && !entity.isSpectator()
                        && !entity.isInvulnerable()
                        && !(entity instanceof PlayerEntity p && p.isCreative())
                        && player.distanceTo(entity) <= maxRange
                        && (!requireLineOfSight || player.canSee(entity))
        );

        return list.stream()
                .min(Comparator.comparingDouble(e -> e.squaredDistanceTo(eyePos)))
                .orElse(null);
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

    private static float stepAngle(float current, float target, float maxStep) {
        float diff = MathHelper.wrapDegrees(target - current);
        if (Math.abs(diff) <= maxStep) {
            return current + diff;
        }
        return current + Math.copySign(maxStep, diff);
    }
}
