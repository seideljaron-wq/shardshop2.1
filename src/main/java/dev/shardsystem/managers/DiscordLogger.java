package dev.shardsystem.managers;

import dev.shardsystem.ShardSystem;
import org.bukkit.Bukkit;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class DiscordLogger {

    private final ShardSystem plugin;

    private static final int COLOR_GREEN  = 0x57F287;
    private static final int COLOR_RED    = 0xED4245;
    private static final int COLOR_BLUE   = 0x5865F2;
    private static final int COLOR_YELLOW = 0xFEE75C;

    public DiscordLogger(ShardSystem plugin) { this.plugin = plugin; }

    public void logShardsGiven(String giver, String target, int amount, int newBalance) {
        send(COLOR_GREEN, "Shards Given",
            "**" + giver + "** gave **" + amount + " Shards** to **" + target + "**",
            "New Balance", target + " now has **" + newBalance + " Shards**");
    }

    public void logPurchase(String player, String item, int price, int remaining) {
        send(COLOR_GREEN, "Shop Purchase",
            "**" + player + "** bought **" + item + "** for **" + price + " Shards**",
            "Remaining Balance", remaining + " Shards");
    }

    public void logItemAdded(String admin, String item, int price) {
        send(COLOR_YELLOW, "Shop Item Added",
            "**" + admin + "** added **" + item + "** to the shop",
            "Price", price + " Shards");
    }

    public void logItemRemoved(String admin, String item) {
        send(COLOR_RED, "Shop Item Removed",
            "**" + admin + "** removed **" + item + "** from the shop", null, null);
    }

    public void logAdminAdded(String executor, String target) {
        send(COLOR_BLUE, "Shard Admin Added",
            "**" + target + "** was granted Shard Admin by **" + executor + "**", null, null);
    }

    public void logAdminRemoved(String executor, String target) {
        send(COLOR_RED, "Shard Admin Removed",
            "**" + target + "**'s Shard Admin status was revoked by **" + executor + "**", null, null);
    }

    private void send(int color, String title, String desc, String fieldName, String fieldValue) {
        String url = plugin.getConfig().getString("discord-webhook-url", "");
        if (url.isEmpty() || url.equals("YOUR_WEBHOOK_URL_HERE")) return;

        String field = (fieldName != null)
            ? ",\"fields\":[{\"name\":\"" + esc(fieldName) + "\",\"value\":\"" + esc(fieldValue) + "\",\"inline\":false}]"
            : "";

        String json = "{\"embeds\":[{\"title\":\"" + esc(title) + "\","
            + "\"description\":\"" + esc(desc) + "\","
            + "\"color\":" + color + ","
            + "\"timestamp\":\"" + Instant.now() + "\","
            + "\"footer\":{\"text\":\"ShardSystem\"}" + field + "}]}";

        final String finalUrl  = url;
        final String finalJson = json;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(finalUrl).openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "ShardSystem");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(finalJson.getBytes(StandardCharsets.UTF_8));
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception e) {
                plugin.getLogger().warning("[Discord] " + e.getMessage());
            }
        });
    }

    private String esc(String s) {
        return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n");
    }
}
