package com.example.mobileutil.module;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Set;

public class XrayModule {

    public static boolean enabled = false;

    private static final Set<Block> XRAY_BLOCKS = Set.of(
            Blocks.COAL_ORE,
            Blocks.DEEPSLATE_COAL_ORE,
            Blocks.IRON_ORE,
            Blocks.DEEPSLATE_IRON_ORE,
            Blocks.COPPER_ORE,
            Blocks.DEEPSLATE_COPPER_ORE,
            Blocks.GOLD_ORE,
            Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.REDSTONE_ORE,
            Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.LAPIS_ORE,
            Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.DIAMOND_ORE,
            Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.EMERALD_ORE,
            Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.ANCIENT_DEBRIS,
            Blocks.CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.SPAWNER
    );

    public static boolean isTargetBlock(Block block) {
        return XRAY_BLOCKS.contains(block);
    }

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client.worldRenderer != null) {
            client.worldRenderer.reload();
        }
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("X-Ray: " + (enabled ? "ON" : "OFF")),
                    true
            );
        }
    }
}
