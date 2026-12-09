package com.example.autowelcome;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class AutoWelcomeClient implements ClientModInitializer {
    private static final String TRIGGER_PHRASE = "welcome them in chat for a reward";
    private static final long COOLDOWN_MS = 1000; // Prevents double-sends without delaying the first reply

    private long lastSentTime = 0;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;

            String plainText = message.getString().toLowerCase(Locale.ROOT);
            if (!plainText.contains(TRIGGER_PHRASE)) return;

            long now = System.currentTimeMillis();
            if (now - lastSentTime < COOLDOWN_MS) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.getNetworkHandler() == null) return;

            client.getNetworkHandler().sendChatMessage("welcome");
            lastSentTime = now;
        });
    }
}
