package dev.xorsirenz.fullbright;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class FullbrightClient implements ClientModInitializer {

    public static final String MOD_ID = "fullbright";

    private static final String CONFIG_ENABLED = "enabled";

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(
                    MOD_ID,
                    "fullbright"));

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fullbright.toggle",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_B,
                    CATEGORY));

    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("fullbright.properties");

    private static boolean enabled;

    @Override
    public void onInitializeClient() {
        loadConfig();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                toggle(client);
            }
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }

    private static void toggle(Minecraft client) {
        enabled = !enabled;
        saveConfig();

        if (client.player != null) {
            client.player.sendOverlayMessage(
                    Component.literal("Fullbright: " + (enabled ? "ON" : "OFF")));
        }
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG_FILE)) {
            return;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(
                    properties.getProperty(CONFIG_ENABLED, "false"));
        } catch (IOException | RuntimeException e) {
            System.err.println(
                    "[" + MOD_ID + "] Failed to load config: "
                            + e.getMessage());

            enabled = false;
        }
    }

    private static void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty(CONFIG_ENABLED, Boolean.toString(enabled));

        try {
            Files.createDirectories(CONFIG_FILE.getParent());

            try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                properties.store(output, "Fullbright configuration");
            }
        } catch (IOException e) {
            System.err.println(
                    "[" + MOD_ID + "] Failed to save config: "
                            + e.getMessage());
        }
    }
}
