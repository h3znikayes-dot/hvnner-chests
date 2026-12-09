package com.example.hvnner;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class HvnnerCounter implements ClientModInitializer {
    private static final Path SAVE = FabricLoader.getInstance().getConfigDir().resolve("hvnner-counter.txt");
    private static int count;
    private static int broken;
    private static boolean visible = true;
    private static boolean brokenVisible = true;
    private static long resetArmedUntil;
    private static int corner; // 0 top left, 1 top right, 2 bottom right, 3 bottom left

    @Override
    public void onInitializeClient() {
        load();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hvnner-counter.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));
        KeyMapping toggleBroken = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hvnner-counter.toggle_broken", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
        KeyMapping reset = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hvnner-counter.reset_broken", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));
        KeyMapping move = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hvnner-counter.move", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (move.consumeClick()) {
                corner = (corner + 1) % 4;
                save();
            }
            while (toggle.consumeClick()) {
                visible = !visible;
                save();
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("hvnner counter " + (visible ? "ON" : "OFF")));
                }
            }
            while (reset.consumeClick()) {
                if (client.player == null) continue;
                long now = System.currentTimeMillis();
                if (now <= resetArmedUntil) {
                    broken = 0;
                    resetArmedUntil = 0;
                    save();
                    client.player.sendOverlayMessage(Component.literal("blocks broken reset to 0"));
                } else {
                    resetArmedUntil = now + 3000;
                    client.player.sendOverlayMessage(Component.literal("press again to reset blocks broken"));
                }
            }
            while (toggleBroken.consumeClick()) {
                brokenVisible = !brokenVisible;
                save();
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("broken counter " + (brokenVisible ? "ON" : "OFF")));
                }
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("counter"), (graphics, delta) -> {
            List<String> lines = new ArrayList<>();
            if (visible) lines.add("hvnner chests: " + count);
            if (brokenVisible) lines.add("blocks broken: " + broken);
            var font = Minecraft.getInstance().font;
            int lh = font.lineHeight + 2;
            int n = lines.size();
            for (int i = 0; i < n; i++) {
                String text = lines.get(i);
                int x = corner == 1 || corner == 2 ? graphics.guiWidth() - font.width(text) - 5 : 5;
                int y = corner >= 2 ? graphics.guiHeight() - 5 - (n - i) * lh + 2 : 5 + i * lh;
                graphics.text(font, text, x, y, 0xFFFFFFFF, true);
            }
        });
    }

    public static void increment() {
        count++;
        save();
    }

    public static void incrementBroken() {
        broken++;
        save();
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("hvnner-counter", path);
    }

    // File format: "<count> <visible> <corner> <broken> <brokenVisible>"
    private static void load() {
        if (!Files.exists(SAVE)) return;
        try {
            String[] parts = Files.readString(SAVE).trim().split(" ");
            count = Integer.parseInt(parts[0]);
            visible = parts.length < 2 || Boolean.parseBoolean(parts[1]);
            if (parts.length > 2) corner = Math.floorMod(Integer.parseInt(parts[2]), 4);
            if (parts.length > 3) broken = Integer.parseInt(parts[3]);
            brokenVisible = parts.length < 5 || Boolean.parseBoolean(parts[4]);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[hvnner-counter] Could not load: " + e);
        }
    }

    private static void save() {
        try {
            Files.writeString(SAVE, count + " " + visible + " " + corner + " " + broken + " " + brokenVisible);
        } catch (IOException e) {
            System.err.println("[hvnner-counter] Could not save: " + e);
        }
    }
}
