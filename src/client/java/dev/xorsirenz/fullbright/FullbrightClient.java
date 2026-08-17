package dev.xorsirenz.fullbright;

import com.mojang.blaze3d.platform.InputConstants;
import dev.xorsirenz.fullbright.mixin.OptionInstanceAccessor;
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
    private static final double FULLBRIGHT_GAMMA = 16.0;

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "fullbright"));

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fullbright.toggle",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_B,
                    CATEGORY));

    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("fullbright.properties");

    private static boolean enabled = false;
    private static double previousGamma = 1.0;

    @Override
    public void onInitializeClient() {
        loadConfig();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (enabled) {
                applyFullbright(client);
            }

            while (TOGGLE_KEY.consumeClick()) {
                toggle(client);
            }
        });
    }

    private static void toggle(Minecraft client) {
        var gamma = client.options.gamma();

        if (!enabled) {
            previousGamma = gamma.get();
            setGamma(gamma, FULLBRIGHT_GAMMA);
            enabled = true;
            saveConfig();
            client.options.save();

            if (client.player != null) {
                client.player.sendOverlayMessage(
                        Component.literal("Fullbright: ON"));
            }

        } else {
            setGamma(gamma, previousGamma);
            enabled = false;
            saveConfig();
            client.options.save();

            if (client.player != null) {
                client.player.sendOverlayMessage(
                        Component.literal("Fullbright: OFF"));
            }
        }
    }

    private static void applyFullbright(Minecraft client) {
        setGamma(client.options.gamma(), FULLBRIGHT_GAMMA);
    }

    private static void setGamma(
            net.minecraft.client.OptionInstance<Double> gamma,
            double value) {
        ((OptionInstanceAccessor<Double>) (Object) gamma)
                .fullbright$setValue(value);
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG_FILE)) {
            return;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {

            properties.load(input);

            enabled = Boolean.parseBoolean(
                    properties.getProperty("enabled", "false"));

            previousGamma = Double.parseDouble(
                    properties.getProperty("previousGamma", "1.0"));

        } catch (IOException | NumberFormatException e) {

            System.err.println(
                    "[" + MOD_ID + "] Failed to load config: "
                            + e.getMessage());

            enabled = false;
            previousGamma = 1.0;
        }
    }

    private static void saveConfig() {
        Properties properties = new Properties();

        properties.setProperty(
                "enabled",
                Boolean.toString(enabled));

        properties.setProperty(
                "previousGamma",
                Double.toString(previousGamma));

        try {
            Files.createDirectories(CONFIG_FILE.getParent());

            try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                properties.store(
                        output,
                        "Fullbright configuration");
            }

        } catch (IOException e) {
            System.err.println(
                    "[" + MOD_ID + "] Failed to save config: "
                            + e.getMessage());
        }
    }
}
