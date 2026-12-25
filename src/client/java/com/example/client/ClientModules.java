package com.example.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

public final class ClientModules {
    public enum Module {
        KEYSTROKES("Keystrokes", true),
        CPS("CPS", true),
        COMBO("Combo", true),
        REACH("Reach", true),
        ARMOR("Armor status", true),
        POTIONS("Potion effects", true),
        ARROWS("Arrow count", true),
        BLOCKS("Block count", true),
        CROSSHAIR("Custom crosshair", true),
        HITBOXES("Hitbox hint (F3+B)", false),
        TOGGLE_SPRINT("Toggle sprint", false),
        ZOOM("Zoom", false),
        FREELOOK("Freelook indicator", false),
        FULLBRIGHT("Fullbright", false),
        COORDINATES("Coordinates", true),
        FPS("FPS", true),
        PING("Ping", true),
        CLOCK("Clock", true),
        DIRECTION("Direction", false),
        TARGET_HUD("Target HUD", false),
        SPEED("Speed", false),
        BIOME("Biome", false),
        ARMOR_DURABILITY("Armor durability", false),
        SESSION_TIME("Session time", false),
        COMPASS("Compass", false),
        MEMORY("Memory", false);

        private final String label;
        private final boolean defaultEnabled;

        Module(String label, boolean defaultEnabled) {
            this.label = label;
            this.defaultEnabled = defaultEnabled;
        }

        public String label() {
            return label;
        }
    }

    private static final Map<Module, Boolean> ENABLED = new EnumMap<>(Module.class);
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("67-client.properties");
    private static boolean leftDown;
    private static boolean rightDown;
    private static int combo;
    private static long lastComboClick;

    private ClientModules() {
    }

    public static void load() {
        Properties properties = new Properties();
        if (Files.exists(CONFIG)) {
            try (var input = Files.newInputStream(CONFIG)) {
                properties.load(input);
            } catch (IOException exception) {
                SixtySevenClient.LOGGER.error("Could not read 67 Client settings", exception);
            }
        }
        for (Module module : Module.values()) {
            ENABLED.put(module, Boolean.parseBoolean(
                    properties.getProperty(module.name(), Boolean.toString(module.defaultEnabled))));
        }
    }

    public static boolean enabled(Module module) {
        return ENABLED.getOrDefault(module, module.defaultEnabled);
    }

    public static void toggle(Module module) {
        ENABLED.put(module, !enabled(module));
        save();
    }

    public static int cps() {
        return CLICKS.size();
    }

    public static int combo() {
        return combo;
    }

    public static void tick(Minecraft client) {
        long now = System.currentTimeMillis();
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) {
            CLICKS.removeFirst();
        }
        if (client.player == null) {
            leftDown = false;
            rightDown = false;
            combo = 0;
            return;
        }

        boolean attackDown = client.options.keyAttack.isDown();
        if (attackDown && !leftDown) {
            CLICKS.addLast(now);
            combo = now - lastComboClick <= 1000L ? combo + 1 : 1;
            lastComboClick = now;
        }
        leftDown = attackDown;

        boolean useDown = client.options.keyUse.isDown();
        if (useDown && !rightDown) {
            CLICKS.addLast(now);
        }
        rightDown = useDown;

        if (now - lastComboClick > 1000L) {
            combo = 0;
        }
        if (enabled(Module.TOGGLE_SPRINT)) {
            boolean movingForward = client.options.keyUp.isDown();
            client.player.setSprinting(movingForward && !client.options.keyShift.isDown());
        }
    }

    public static int arrowCount(Minecraft client) {
        return client.player == null ? 0 : client.player.getInventory().countItem(Items.ARROW);
    }

    public static int blockCount(Minecraft client) {
        if (client.player == null) {
            return 0;
        }
        int count = 0;
        var inventory = client.player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof BlockItem) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void save() {
        Properties properties = new Properties();
        for (Module module : Module.values()) {
            properties.setProperty(module.name(), Boolean.toString(enabled(module)));
        }
        try {
            Files.createDirectories(CONFIG.getParent());
            try (var output = Files.newOutputStream(CONFIG)) {
                properties.store(output, "67 Client module settings");
            }
        } catch (IOException exception) {
            SixtySevenClient.LOGGER.error("Could not save 67 Client settings", exception);
        }
    }
}
