package com.example.mobileutil.mixin;

import com.example.mobileutil.MobileUtilClient;
import com.example.mobileutil.module.XrayModule;
import net.minecraft.block.AbstractBlock;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class ClientMixins {

    @Mixin(AbstractBlock.AbstractBlockState.class)
    public static class XrayStateMixin {
        @Inject(method = "isOpaque", at = @At("HEAD"), cancellable = true)
        private void onIsOpaque(CallbackInfoReturnable<Boolean> cir) {
            if (XrayModule.enabled) {
                AbstractBlock.AbstractBlockState self = (AbstractBlock.AbstractBlockState) (Object) this;
                cir.setReturnValue(XrayModule.isTargetBlock(self.getBlock()));
            }
        }
    }

    @Mixin(AbstractClientPlayerEntity.class)
    public static class ZoomMultiplierMixin {
        @Inject(method = "getFovMultiplier", at = @At("RETURN"), cancellable = true)
        private void onGetFovMultiplier(boolean firstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
            if (MobileUtilClient.zoomActive) {
                cir.setReturnValue(cir.getReturnValue() * 0.25f);
            }
        }
    }
}
