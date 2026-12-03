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

public class HvnnerCounter implements ClientModInitializer {
    private static final Path SAVE = FabricLoader.getInstance().getConfigDir().resolve("hvnner-counter.txt");
    private static int count;
    private static boolean visible = true;

    @Override
    public void onInitializeClient() {
        load();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hvnner-counter.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                visible = !visible;
                save();
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("Hvnner counter " + (visible ? "ON" : "OFF")));
                }
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("counter"), (graphics, delta) -> {
            if (visible) {
                graphics.text(Minecraft.getInstance().font, "Hvnner placed: " + count, 5, 5, 0xFFFFFFFF, true);
            }
        });
    }

    public static void increment() {
        count++;
        save();
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("hvnner-counter", path);
    }

    // File format: "<count> <visible>"
    private static void load() {
        if (!Files.exists(SAVE)) return;
        try {
            String[] parts = Files.readString(SAVE).trim().split(" ");
            count = Integer.parseInt(parts[0]);
            visible = parts.length < 2 || Boolean.parseBoolean(parts[1]);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[hvnner-counter] Could not load: " + e);
        }
    }

    private static void save() {
        try {
            Files.writeString(SAVE, count + " " + visible);
        } catch (IOException e) {
            System.err.println("[hvnner-counter] Could not save: " + e);
        }
    }
}
