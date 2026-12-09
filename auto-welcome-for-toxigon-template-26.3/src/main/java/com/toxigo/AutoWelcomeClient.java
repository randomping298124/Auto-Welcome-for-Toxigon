package com.toxigo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AutoWelcomeClient implements ClientModInitializer {
    private static final Pattern REAL_JOIN_PATTERN = Pattern.compile(
            "^▲\\s+([a-zA-Z0-9_]{1,16}) entered the world for the first time\\.\\s+Welcome them in chat for a reward\\.$"
    );
    private static final long COOLDOWN_MS = 1000;

    private long lastSentTime = 0;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;

            String plainText = message.getString().trim();

            if (plainText.contains("»")) return;

            Matcher matcher = REAL_JOIN_PATTERN.matcher(plainText);
            if (!matcher.matches()) return;

            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.getConnection() == null) return;

            String joinedPlayer = matcher.group(1);
            if (joinedPlayer.equalsIgnoreCase(client.player.getName().getString())) return;

            long now = System.currentTimeMillis();
            if (now - lastSentTime < COOLDOWN_MS) return;

            client.getConnection().sendChat("welcome");
            lastSentTime = now;
        });
    }
}
