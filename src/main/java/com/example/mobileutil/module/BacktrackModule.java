package com.example.mobileutil.module;

import com.example.mobileutil.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BacktrackModule {

    public static boolean enabled = false;

    private static final class Snapshot {
        final Vec3d pos;
        final long timeMs;

        Snapshot(Vec3d pos, long timeMs) {
            this.pos = pos;
            this.timeMs = timeMs;
        }
    }

    private static final Map<UUID, Deque<Snapshot>> HISTORY = new HashMap<>();

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled) {
            HISTORY.clear();
        }
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("Backtrack (Grim/Vulcan): " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client == null || client.player == null || client.world == null) {
            return;
        }

        long now = System.currentTimeMillis();
        long delay = ModConfig.get().backtrackDelayMs;
        double maxRange = ModConfig.get().backtrackMaxRange;

        for (PlayerEntity other : client.world.getPlayers()) {
            if (other == client.player || !other.isAlive()) continue;
            if (other.distanceTo(client.player) > maxRange) continue;

            Deque<Snapshot> deque = HISTORY.computeIfAbsent(other.getUuid(), k -> new ArrayDeque<>());
            deque.addLast(new Snapshot(other.getPos(), now));

            while (!deque.isEmpty() && (now - deque.peekFirst().timeMs) > delay) {
                deque.pollFirst();
            }
        }
    }

    public static Vec3d getBacktrackedPos(PlayerEntity target) {
        if (!enabled || target == null) return null;
        Deque<Snapshot> deque = HISTORY.get(target.getUuid());
        if (deque == null || deque.isEmpty()) return null;
        return deque.peekFirst().pos;
    }
}
