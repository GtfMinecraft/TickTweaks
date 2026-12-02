package com.example.ticktweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.WorldSavePath;

import org.lwjgl.glfw.GLFW;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Properties;

public class TickTweaksClient implements ClientModInitializer {

    public static boolean blockUpdatesEnabled = true;

    private static double tickRate = 20.0;
    private static final int TICK_STEP_HOLD_TOLERANCE_TICKS = 6;

    private static KeyBinding toggleBlockUpdates;
    private static KeyBinding toggleFreeze;
    private static KeyBinding tickStep;
    private static int tickStepHoldTicks = 0;

    private static boolean pendingJoinCommand = false;
    private static boolean pendingTickRateSync = false;

    private static Path settingsFile;

    @Override
    public void onInitializeClient() {

        toggleBlockUpdates = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.ticktweaks.toggle_updates",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.ticktweaks"
            )
        );

        toggleFreeze = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.ticktweaks.toggle_freeze",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "category.ticktweaks"
            )
        );

        tickStep = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.ticktweaks.tick_step",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_0,
                "category.ticktweaks"
            )
        );

        ClientPlayConnectionEvents.JOIN.register(
            (handler, sender, client) -> {

                // Every time a world is joined.
                pendingJoinCommand = true;
                pendingTickRateSync = true;

                TweakerooCompat.toggleGammaTwice();

                // Load this world's individual setting.
                loadWorldSettings(client);
            }
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
            (handler, client) -> {
                pendingJoinCommand = false;
                pendingTickRateSync = false;
                settingsFile = null;
            }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null) {
                return;
            }

            if (pendingTickRateSync) {
                pendingTickRateSync = false;
                client.player.networkHandler.sendChatCommand(
                    "tick rate " + getTickRateCommandValue()
                );
            }

            if (client.currentScreen == null && tickStep.isPressed()) {
                tickStepHoldTicks++;

                if (tickStepHoldTicks == 1
                    || tickStepHoldTicks > TICK_STEP_HOLD_TOLERANCE_TICKS) {
                    client.player.networkHandler.sendChatCommand("tick step");
                }
            } else {
                tickStepHoldTicks = 0;
            }

            // Run WorldEdit command on every world join.
            if (pendingJoinCommand) {

                pendingJoinCommand = false;

                ChatScreen chat = new ChatScreen("");

                client.setScreen(chat);

                chat.sendMessage(
                    "//perf neighbors off",
                    false
                );

                // Close chat immediately.
                client.setScreen(null);
            }

            // G toggles neighbor updates.
            while (toggleBlockUpdates.wasPressed()) {

                blockUpdatesEnabled = !blockUpdatesEnabled;

                saveWorldSettings();

                client.player.sendMessage(
                    blockUpdatesEnabled
                        ? Text.literal("Neighbor Updates ")
                            .append(Text.literal("ON").formatted(Formatting.GREEN))
                        : Text.literal("Neighbor Updates ")
                            .append(Text.literal("OFF").formatted(Formatting.RED)),
                    true
                );
            }

            while (toggleFreeze.wasPressed()) {
                client.player.networkHandler.sendChatCommand("tick freeze");
            }
        });
    }

    public static double getTickRate() {
        return tickRate;
    }

    public static void setTickRate(double tickRate) {
        TickTweaksClient.tickRate = tickRate;
    }

    private static String getTickRateCommandValue() {
        return String.format(Locale.US, "%.1f", tickRate);
    }

    private static void loadWorldSettings(MinecraftClient client) {

        try {

            if (client.getServer() == null) {
                settingsFile = null;
                blockUpdatesEnabled = true;
                return;
            }

            Path worldPath = client.getServer()
                .getSavePath(WorldSavePath.ROOT)
                .toAbsolutePath()
                .normalize();

            String worldId = sha256(worldPath.toString());

            settingsFile = client.runDirectory.toPath()
                .resolve("config")
                .resolve("ticktweaks")
                .resolve("worlds")
                .resolve(worldId + ".properties");

            Properties properties = new Properties();

            if (Files.exists(settingsFile)) {

                try (InputStream input =
                    Files.newInputStream(settingsFile)) {

                    properties.load(input);
                }

                blockUpdatesEnabled = Boolean.parseBoolean(
                    properties.getProperty(
                        "blockUpdatesEnabled",
                        "true"
                    )
                );

            } else {

                blockUpdatesEnabled = true;
                saveWorldSettings();
            }

        } catch (Exception e) {

            settingsFile = null;
            blockUpdatesEnabled = true;
            e.printStackTrace();
        }
    }

    private static void saveWorldSettings() {

        if (settingsFile == null) {
            return;
        }

        try {

            Files.createDirectories(settingsFile.getParent());

            Properties properties = new Properties();

            properties.setProperty(
                "blockUpdatesEnabled",
                Boolean.toString(blockUpdatesEnabled)
            );

            try (OutputStream output =
                Files.newOutputStream(settingsFile)) {

                properties.store(
                    output,
                    "TickTweaks world settings"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String sha256(String input) throws Exception {

        MessageDigest digest =
            MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
            input.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        StringBuilder result = new StringBuilder();

        for (byte b : hash) {
            result.append(String.format("%02x", b));
        }

        return result.toString();
    }
}
