package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

final class HudOverlay {
    private static final int ACCENT = 0xFF43D9D0;
    private static final int TEXT = 0xFFF1F5F9;
    private static final long SESSION_START = System.currentTimeMillis();

    private HudOverlay() {
    }

    static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) {
            return;
        }

        if (ClientModules.enabled(ClientModules.Module.CROSSHAIR)) {
            int centerX = client.getWindow().getGuiScaledWidth() / 2;
            int centerY = client.getWindow().getGuiScaledHeight() / 2;
            graphics.fill(centerX - 5, centerY, centerX - 2, centerY + 1, ACCENT);
            graphics.fill(centerX + 2, centerY, centerX + 5, centerY + 1, ACCENT);
            graphics.fill(centerX, centerY - 5, centerX + 1, centerY - 2, ACCENT);
            graphics.fill(centerX, centerY + 2, centerX + 1, centerY + 5, ACCENT);
        }

        List<String> lines = new ArrayList<>();
        var player = client.player;
        var modules = ClientModules.Module.values();
        for (ClientModules.Module module : modules) {
            if (!ClientModules.enabled(module)) {
                continue;
            }
            switch (module) {
                case KEYSTROKES -> lines.add("WASD  " + key(client.options.keyUp.isDown()) + " "
                        + key(client.options.keyLeft.isDown()) + " "
                        + key(client.options.keyDown.isDown()) + " "
                        + key(client.options.keyRight.isDown()) + "  SPACE "
                        + key(client.options.keyJump.isDown()));
                case CPS -> lines.add("CPS  " + ClientModules.cps());
                case COMBO -> lines.add("COMBO  " + ClientModules.combo());
                case REACH -> {
                    HitResult hit = client.hitResult;
                    if (hit instanceof EntityHitResult entityHit) {
                        lines.add(String.format("REACH  %.1fm", player.distanceTo(entityHit.getEntity())));
                    }
                }
                case ARMOR -> lines.add("ARMOR  " + armorSummary(armorItems(player)));
                case POTIONS -> lines.add("EFFECTS  " + player.getActiveEffects().size());
                case ARROWS -> lines.add("ARROWS  " + ClientModules.arrowCount(client));
                case BLOCKS -> lines.add("BLOCKS  " + ClientModules.blockCount(client));
                case COORDINATES -> lines.add(String.format("XYZ  %.1f  %.1f  %.1f",
                        player.getX(), player.getY(), player.getZ()));
                case FPS -> lines.add("FPS  " + client.getFps());
                case PING -> {
                    var info = client.getConnection() == null ? null
                            : client.getConnection().getPlayerInfo(player.getUUID());
                    lines.add("PING  " + (info == null ? "--" : info.getLatency() + "ms"));
                }
                case CLOCK -> lines.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                case DIRECTION -> lines.add("FACING  " + player.getDirection().getName().toUpperCase());
                case TARGET_HUD -> {
                    if (client.hitResult instanceof EntityHitResult entityHit) {
                        Entity target = entityHit.getEntity();
                        lines.add("TARGET  " + target.getDisplayName().getString());
                    }
                }
                case SPEED -> lines.add(String.format("SPEED  %.1fm/s",
                        player.getDeltaMovement().horizontalDistance() * 20.0));
                case BIOME -> lines.add("BIOME  " + player.level().getBiome(player.blockPosition())
                        .unwrapKey().map(Object::toString).orElse("unknown"));
                case ARMOR_DURABILITY -> lines.add("DURABILITY  " + durabilitySummary(armorItems(player)));
                case SESSION_TIME -> lines.add("SESSION  " + (System.currentTimeMillis() - SESSION_START) / 60_000 + "m");
                case COMPASS -> lines.add("COMPASS  " + player.getDirection().getName().toUpperCase());
                case MEMORY -> lines.add("MEMORY  " + (Runtime.getRuntime().totalMemory()
                        - Runtime.getRuntime().freeMemory()) / (1024 * 1024) + "MB");
                case HITBOXES -> lines.add("HITBOXES  F3+B");
                case TOGGLE_SPRINT -> lines.add("SPRINT  " + (player.isSprinting() ? "ON" : "OFF"));
                case ZOOM -> lines.add("ZOOM  " + (client.options.fov().get() <= 35 ? "ON" : "C"));
                case FREELOOK -> lines.add("FREELOOK  " + (ClientModules.enabled(module) ? "ON" : "OFF"));
                case FULLBRIGHT -> lines.add("FULLBRIGHT  " + (ClientModules.enabled(module) ? "ON" : "OFF"));
                case CROSSHAIR -> {
                }
            }
        }

        int x = 8;
        int y = 8;
        if (!lines.isEmpty()) {
            graphics.fill(x - 4, y - 4, x + 148, y + lines.size() * 11 + 4, 0x990B1020);
        }
        for (String line : lines) {
            graphics.drawString(client.font, line, x, y, TEXT, true);
            y += 11;
        }
    }

    private static String key(boolean down) {
        return down ? "X" : "-";
    }

    private static String armorSummary(Iterable<ItemStack> armor) {
        int equipped = 0;
        for (ItemStack stack : armor) {
            if (!stack.isEmpty()) {
                equipped++;
            }
        }
        return equipped + "/4";
    }

    private static List<ItemStack> armorItems(net.minecraft.client.player.LocalPlayer player) {
        return List.of(
                player.getItemBySlot(EquipmentSlot.HEAD),
                player.getItemBySlot(EquipmentSlot.CHEST),
                player.getItemBySlot(EquipmentSlot.LEGS),
                player.getItemBySlot(EquipmentSlot.FEET));
    }

    private static String durabilitySummary(Iterable<ItemStack> armor) {
        List<String> values = new ArrayList<>();
        for (ItemStack stack : armor) {
            if (!stack.isEmpty() && stack.isDamageableItem()) {
                values.add(Integer.toString(stack.getMaxDamage() - stack.getDamageValue()));
            }
        }
        return values.isEmpty() ? "none" : String.join(" / ", values);
    }
}
