package com.example.ticktweaks.mixin;

import com.example.ticktweaks.TickTweaksClient;

import net.minecraft.block.ObserverBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ObserverBlock.class)
public class ObserverBlockMixin {

    @Inject(
        method = "scheduleTick",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaks$disableObserverDetection(
        WorldAccess world,
        BlockPos pos,
        CallbackInfo ci
    ) {
        if (!TickTweaksClient.blockUpdatesEnabled) {
            ci.cancel();
        }
    }
}
