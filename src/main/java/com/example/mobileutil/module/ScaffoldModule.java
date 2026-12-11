package com.example.mobileutil.module;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ScaffoldModule {

    public static boolean enabled = false;
    private static boolean autoSneaking = false;
    private static int placeCooldown = 0;

    public static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled) {
            releaseAutoSneak(client);
        }
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("Scaffold: " + (enabled ? "ON (Legit)" : "OFF")),
                    true
            );
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled) {
            releaseAutoSneak(client);
            return;
        }

        if (client == null || client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        if (client.player.isSpectator() || !client.player.isAlive()) {
            disableAndNotify(client, "Scaffold OFF");
            return;
        }

        if (placeCooldown > 0) {
            placeCooldown--;
        }

        int blockSlot = findHotbarBlockSlot(client);
        if (blockSlot == -1) {
            disableAndNotify(client, "Scaffold OFF (No blocks left)");
            return;
        }

        BlockPos feetPos = client.player.getBlockPos();
        BlockPos targetPos = feetPos.down();
        BlockState targetState = client.world.getBlockState(targetPos);
        boolean needBlockBelow = !targetState.isSolidBlock(client.world, targetPos);

        // شيفت تلقائي عند حافة البلوكة وبشكل طبيعي (Legit)
        boolean nearEdge = isNearAirEdge(client, feetPos);
        if (needBlockBelow || nearEdge) {
            client.player.setSneaking(true);
            autoSneaking = true;
        } else if (autoSneaking) {
            releaseAutoSneak(client);
        }

        if (needBlockBelow && placeCooldown == 0) {
            int prevSlot = client.player.getInventory().selectedSlot;
            if (prevSlot != blockSlot) {
                client.player.getInventory().selectedSlot = blockSlot;
            }

            if (tryPlaceAgainstNeighbor(client, targetPos)) {
                placeCooldown = 2;
            }

            // إذا نفدت البلوكات بعد الوضع مباشرة، نطفئ الميزة
            if (findHotbarBlockSlot(client) == -1) {
                disableAndNotify(client, "Scaffold OFF (Out of blocks)");
            }
        }
    }

    private static boolean tryPlaceAgainstNeighbor(MinecraftClient client, BlockPos targetPos) {
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;

            BlockPos neighborPos = targetPos.offset(dir);
            BlockState neighborState = client.world.getBlockState(neighborPos);

            if (!neighborState.isAir() && neighborState.getFluidState().isEmpty() && neighborState.isSolidBlock(client.world, neighborPos)) {
                Direction hitSide = dir.getOpposite();
                Vec3d hitVec = Vec3d.ofCenter(neighborPos).add(
                        hitSide.getOffsetX() * 0.5,
                        hitSide.getOffsetY() * 0.5,
                        hitSide.getOffsetZ() * 0.5
                );

                BlockHitResult hitResult = new BlockHitResult(hitVec, hitSide, neighborPos, false);
                ActionResult res = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hitResult);
                if (res.isAccepted()) {
                    client.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isNearAirEdge(MinecraftClient client, BlockPos feetPos) {
        double x = client.player.getX();
        double z = client.player.getZ();
        double fracX = x - Math.floor(x);
        double fracZ = z - Math.floor(z);
        double margin = 0.28;

        if (fracX < margin && isAirOrFluid(client, feetPos.west().down())) return true;
        if (fracX > 1.0 - margin && isAirOrFluid(client, feetPos.east().down())) return true;
        if (fracZ < margin && isAirOrFluid(client, feetPos.north().down())) return true;
        if (fracZ > 1.0 - margin && isAirOrFluid(client, feetPos.south().down())) return true;
        return false;
    }

    private static boolean isAirOrFluid(MinecraftClient client, BlockPos pos) {
        BlockState state = client.world.getBlockState(pos);
        return state.isAir() || !state.getFluidState().isEmpty() || !state.isSolidBlock(client.world, pos);
    }

    private static int findHotbarBlockSlot(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                if (blockItem.getBlock().getDefaultState().isFullCube(client.world, client.player.getBlockPos())) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static void releaseAutoSneak(MinecraftClient client) {
        if (autoSneaking && client != null && client.player != null) {
            client.player.setSneaking(false);
        }
        autoSneaking = false;
    }

    private static void disableAndNotify(MinecraftClient client, String message) {
        enabled = false;
        releaseAutoSneak(client);
        if (client != null && client.player != null) {
            client.player.sendMessage(Text.literal(message), true);
        }
    }
}
