package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 400;
    private static final int ROW_HEIGHT = 23;

    public SettingsScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2 + 12;
        int top = 76;
        int buttonWidth = 184;
        ClientModules.Module[] modules = ClientModules.Module.values();
        for (int i = 0; i < modules.length; i++) {
            ClientModules.Module module = modules[i];
            int column = i % 2;
            int row = i / 2;
            int x = left + column * (buttonWidth + 8);
            int y = top + row * ROW_HEIGHT;
            addRenderableWidget(Button.builder(message(module), button -> {
                ClientModules.toggle(module);
                button.setMessage(message(module));
            }).bounds(x, y, buttonWidth, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - 50, height - 34, 100, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - PANEL_WIDTH) / 2;
        int top = 28;
        int bottom = Math.min(height - 22, 88 + ((ClientModules.Module.values().length + 1) / 2) * ROW_HEIGHT);
        graphics.fill(left, top, left + PANEL_WIDTH, bottom, 0xF20B1020);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF43D9D0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, "67 CLIENT", width / 2, 39, 0xFF43D9D0);
        graphics.drawCenteredString(font, "HUD  |  VISUALS  |  UTILITIES", width / 2, 54, 0xFFB9C7D8);
        graphics.drawCenteredString(font, "Right Shift: menu     C: zoom     V: freelook toggle",
                width / 2, height - 48, 0xFFB9C7D8);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component message(ClientModules.Module module) {
        boolean enabled = ClientModules.enabled(module);
        return Component.literal((enabled ? "[ON] " : "[OFF] ") + module.label());
    }
}
