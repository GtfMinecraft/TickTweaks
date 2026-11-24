package com.example.ticktweaks.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(net.minecraft.client.Mouse.class)
public class MouseMixin {

    @Unique
    private static double tickRate = 20.0;

    @Inject(
        method = "onMouseScroll",
        at = @At("HEAD"),
        cancellable = true
    )
    private void tickTweaksScroll(
        long window,
        double horizontal,
        double vertical,
        CallbackInfo ci
    ) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.currentScreen != null) {
            return;
        }

        boolean ctrl =
            GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                == GLFW.GLFW_PRESS ||
            GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL)
                == GLFW.GLFW_PRESS;

        if (!ctrl || vertical == 0) {
            return;
        }

        if (vertical > 0) {

            if (tickRate < 1.0) {
                tickRate = 1.0;
            } else {
                tickRate = Math.min(
                    500.0,
                    Math.floor(tickRate) + 1.0
                );
            }

        } else {

            if (tickRate <= 1.0) {
                tickRate = 0.1;
            } else {
                tickRate = Math.floor(tickRate) - 1.0;
            }
        }

        String rate = String.format(
            Locale.US,
            "%.1f",
            tickRate
        );

        client.player.networkHandler.sendChatCommand(
            "tick rate " + rate
        );

        Formatting color = Math.abs(tickRate - 20.0) < 0.0001
            ? Formatting.GREEN
            : Formatting.WHITE;

        client.player.sendMessage(
            Text.literal("Tick Rate: " + rate + " TPS")
                .formatted(color),
            true
        );

        ci.cancel();
    }
}
