package dev.xorsirenz.fullbright;

import com.mojang.blaze3d.platform.InputConstants;
import dev.xorsirenz.fullbright.mixin.OptionInstanceAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FullbrightClient implements ClientModInitializer {

    public static final String MOD_ID = "fullbright";
    private static final double FULLBRIGHT_GAMMA = 16.0;
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(
                            MOD_ID,
                            "fullbright"
                    )
            );

    private static final KeyMapping TOGGLE_KEY =
            KeyMappingHelper.registerKeyMapping(
                    new KeyMapping(
                            "key.fullbright.toggle",
                            InputConstants.Type.KEYSYM,
                            GLFW.GLFW_KEY_B,
                            CATEGORY
                    )
            );

    private static boolean enabled = false;
    private static double previousGamma = 1.0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                toggle(client);
            }
        });
    }

    private static void toggle(Minecraft client) {
        var gamma = client.options.gamma();

        if (!enabled) {
            previousGamma = gamma.get();
            ((OptionInstanceAccessor<Double>) (Object) gamma)
                    .fullbright$setValue(FULLBRIGHT_GAMMA);

            enabled = true;
            client.options.save();

            if (client.player != null) {
                client.player.sendOverlayMessage(
                        Component.literal("Fullbright: ON")
                );
            }
        } else {
            ((OptionInstanceAccessor<Double>) (Object) gamma)
                    .fullbright$setValue(previousGamma);

            enabled = false;
            client.options.save();

            if (client.player != null) {
                client.player.sendOverlayMessage(
                        Component.literal("Fullbright: OFF")
                );
            }
        }
    }
}
