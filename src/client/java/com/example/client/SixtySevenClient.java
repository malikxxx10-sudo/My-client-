package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SixtySevenClient implements ClientModInitializer {
    public static final String MOD_ID = "sixtyseven";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openSettingsKey;
    private static KeyMapping zoomKey;
    private static KeyMapping freelookKey;
    private static boolean zooming;
    private static boolean fullbright;
    private static double previousFov;
    private static double previousGamma;
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    @Override
    public void onInitializeClient() {
        ClientModules.load();
        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sixtyseven.open_settings", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KEY_CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sixtyseven.zoom", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C, KEY_CATEGORY));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sixtyseven.freelook", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V, KEY_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(SixtySevenClient::tick);
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> HudOverlay.render(graphics));
        LOGGER.info("67 Client initialized");
    }

    private static void tick(Minecraft client) {
        while (openSettingsKey.consumeClick()) {
            client.setScreen(new SettingsScreen(Component.literal("67 Client")));
        }
        while (freelookKey.consumeClick()) {
            ClientModules.toggle(ClientModules.Module.FREELOOK);
        }

        ClientModules.tick(client);
        boolean fullbrightEnabled = ClientModules.enabled(ClientModules.Module.FULLBRIGHT);
        if (fullbrightEnabled && !fullbright) {
            previousGamma = client.options.gamma().get();
        }
        if (fullbrightEnabled) {
            client.options.gamma().set(1.0D);
        } else if (fullbright) {
            client.options.gamma().set(previousGamma);
        }
        fullbright = fullbrightEnabled;

        boolean shouldZoom = ClientModules.enabled(ClientModules.Module.ZOOM) && zoomKey.isDown();
        if (shouldZoom && !zooming) {
            previousFov = client.options.fov().get();
            zooming = true;
        }
        if (shouldZoom) {
            client.options.fov().set(30);
        } else if (zooming) {
            client.options.fov().set((int) previousFov);
            zooming = false;
        }
    }
}
