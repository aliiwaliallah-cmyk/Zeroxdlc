package com.example.mobileutil.mixin;

import com.example.mobileutil.MobileUtilClient;
import com.example.mobileutil.module.XrayModule;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class ClientMixins {

    @Mixin(net.minecraft.block.Block.class)
    public static class XrayBlockMixin {
        @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
        private static void onShouldDrawSide(
                BlockState state,
                BlockView world,
                BlockPos pos,
                Direction side,
                BlockPos otherPos,
                CallbackInfoReturnable<Boolean> cir
        ) {
            if (XrayModule.enabled) {
                cir.setReturnValue(XrayModule.isTargetBlock(state.getBlock()));
            }
        }
    }

    @Mixin(GameRenderer.class)
    public static class ZoomFovMixin {
        @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
        private void onGetFov(
                net.minecraft.client.render.Camera camera,
                float tickDelta,
                boolean changingFov,
                CallbackInfoReturnable<Float> cir
        ) {
            if (MobileUtilClient.zoomActive) {
                cir.setReturnValue(cir.getReturnValue() * 0.35f);
            }
        }
    }
}
