package dev.shardsystem.commands;

import dev.shardsystem.ShardSystem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShardAdminCommand implements CommandExecutor, TabCompleter {

    private final ShardSystem plugin;
    public ShardAdminCommand(ShardSystem plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean isConsole = !(sender instanceof Player);
        boolean isOp      = !isConsole && ((Player) sender).isOp();
        boolean hasPerm   = !isConsole && sender.hasPermission("shards.admin");

        if (!isConsole && !isOp && !hasPerm) {
            sender.sendMessage(Component.text("✗ No permission.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(Component.text("Usage: /shard-admin <add|remove> <player>", NamedTextColor.YELLOW));
            return true;
        }

        String action   = args[0].toLowerCase();
        String executor = isConsole ? "Console" : sender.getName();

        Player online = Bukkit.getPlayerExact(args[1]);
        @SuppressWarnings("deprecation")
        OfflinePlayer target = online != null ? online : Bukkit.getOfflinePlayer(args[1]);

        if (!target.hasPlayedBefore() && online == null) {
            sender.sendMessage(Component.text("✗ Player '" + args[1] + "' not found.", NamedTextColor.RED));
            return true;
        }

        UUID   uuid = target.getUniqueId();
        String name = target.getName() != null ? target.getName() : args[1];

        switch (action) {
            case "add" -> {
                if (plugin.getAdminManager().isAdmin(uuid)) {
                    sender.sendMessage(Component.text("⚠ " + name + " is already a Shard Admin.", NamedTextColor.YELLOW));
                    return true;
                }
                plugin.getAdminManager().addAdmin(uuid);
                sender.sendMessage(Component.text("✔ ", NamedTextColor.GREEN)
                    .append(Component.text(name, NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(" added as Shard Admin.", NamedTextColor.GREEN)));
                Player onlineTarget = Bukkit.getPlayer(uuid);
                if (onlineTarget != null)
                    onlineTarget.sendMessage(Component.text("✔ You have been granted ", NamedTextColor.GREEN)
                        .append(Component.text("Shard Admin", NamedTextColor.LIGHT_PURPLE))
                        .append(Component.text(" status.", NamedTextColor.GREEN)));
                plugin.getDiscordLogger().logAdminAdded(executor, name);
            }
            case "remove" -> {
                if (!plugin.getAdminManager().isAdmin(uuid)) {
                    sender.sendMessage(Component.text("⚠ " + name + " is not a Shard Admin.", NamedTextColor.YELLOW));
                    return true;
                }
                plugin.getAdminManager().removeAdmin(uuid);
                sender.sendMessage(Component.text("✔ ", NamedTextColor.GREEN)
                    .append(Component.text(name, NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(" removed from Shard Admins.", NamedTextColor.GREEN)));
                Player onlineTarget = Bukkit.getPlayer(uuid);
                if (onlineTarget != null)
                    onlineTarget.sendMessage(Component.text("✗ Your ", NamedTextColor.RED)
                        .append(Component.text("Shard Admin", NamedTextColor.LIGHT_PURPLE))
                        .append(Component.text(" status was revoked.", NamedTextColor.RED)));
                plugin.getDiscordLogger().logAdminRemoved(executor, name);
            }
            default -> sender.sendMessage(Component.text("Usage: /shard-admin <add|remove> <player>", NamedTextColor.YELLOW));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return List.of("add", "remove");
        if (args.length == 2) {
            List<String> names = new ArrayList<>();
            String pref = args[1].toLowerCase();
            Bukkit.getOnlinePlayers().forEach(p -> { if (p.getName().toLowerCase().startsWith(pref)) names.add(p.getName()); });
            return names;
        }
        return List.of();
    }
}
