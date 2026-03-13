package dev.shardsystem;

import dev.shardsystem.commands.ShardAdminCommand;
import dev.shardsystem.commands.ShardGiveCommand;
import dev.shardsystem.commands.ShardShopCommand;
import dev.shardsystem.listeners.GUIClickListener;
import dev.shardsystem.managers.AdminManager;
import dev.shardsystem.managers.DiscordLogger;
import dev.shardsystem.managers.ShardManager;
import dev.shardsystem.managers.ShopManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class ShardSystem extends JavaPlugin {

    private static ShardSystem instance;
    private ShardManager shardManager;
    private AdminManager adminManager;
    private ShopManager shopManager;
    private DiscordLogger discordLogger;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        shardManager  = new ShardManager(this);
        adminManager  = new AdminManager(this);
        shopManager   = new ShopManager(this);
        discordLogger = new DiscordLogger(this);

        getCommand("shard-admin").setExecutor(new ShardAdminCommand(this));
        getCommand("shard-give").setExecutor(new ShardGiveCommand(this));
        getCommand("shardshop").setExecutor(new ShardShopCommand(this));

        getServer().getPluginManager().registerEvents(new GUIClickListener(this), this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ShardsExpansion(this).register();
            getLogger().info("PlaceholderAPI hooked – %shards_amount% registered.");
        } else {
            getLogger().warning("PlaceholderAPI not found. %shards_amount% unavailable.");
        }

        getLogger().info("ShardSystem v2 enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ShardSystem disabled.");
    }

    public static ShardSystem getInstance()     { return instance; }
    public ShardManager getShardManager()       { return shardManager; }
    public AdminManager getAdminManager()       { return adminManager; }
    public ShopManager getShopManager()         { return shopManager; }
    public DiscordLogger getDiscordLogger()     { return discordLogger; }
}
