package com.example.ticktweaks.mixin;

import com.example.ticktweaks.TickTweaksClient;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {

    @Inject(
        method = "updateNeighbor(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaks$disableNeighborUpdate(
        BlockPos pos,
        Block sourceBlock,
        BlockPos sourcePos,
        CallbackInfo ci
    ) {
        if (!TickTweaksClient.blockUpdatesEnabled) {
            ci.cancel();
        }
    }

    @Inject(
        method = "updateNeighbor(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;Z)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaks$disableStateNeighborUpdate(
        BlockState state,
        BlockPos pos,
        Block sourceBlock,
        BlockPos sourcePos,
        boolean notify,
        CallbackInfo ci
    ) {
        if (!TickTweaksClient.blockUpdatesEnabled) {
            ci.cancel();
        }
    }

    @Inject(
        method = "updateNeighborsAlways(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaks$disableNeighborsAlways(
        BlockPos pos,
        Block sourceBlock,
        CallbackInfo ci
    ) {
        if (!TickTweaksClient.blockUpdatesEnabled) {
            ci.cancel();
        }
    }

    @Inject(
        method = "updateNeighborsExcept(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/Direction;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaks$disableNeighborsExcept(
        BlockPos pos,
        Block sourceBlock,
        Direction direction,
        CallbackInfo ci
    ) {
        if (!TickTweaksClient.blockUpdatesEnabled) {
            ci.cancel();
        }
    }
}
