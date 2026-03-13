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

public class ShardGiveCommand implements CommandExecutor, TabCompleter {

    private final ShardSystem plugin;
    public ShardGiveCommand(ShardSystem plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean isConsole    = !(sender instanceof Player);
        boolean isOp         = !isConsole && ((Player) sender).isOp();
        boolean hasPerm      = !isConsole && sender.hasPermission("shards.give");
        boolean isShardAdmin = !isConsole && plugin.getAdminManager().isAdmin(((Player) sender).getUniqueId());

        if (!isConsole && !isOp && !hasPerm && !isShardAdmin) {
            sender.sendMessage(Component.text("✗ No permission.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(Component.text("Usage: /shard-give <player> <amount>", NamedTextColor.YELLOW));
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage(Component.text("✗ Amount must be a positive integer.", NamedTextColor.RED));
            return true;
        }

        Player online = Bukkit.getPlayerExact(args[0]);
        OfflinePlayer target = online;
        if (target == null) {
            @SuppressWarnings("deprecation") OfflinePlayer op = Bukkit.getOfflinePlayer(args[0]);
            if (op.hasPlayedBefore()) target = op;
        }
        if (target == null) {
            sender.sendMessage(Component.text("✗ Player '" + args[0] + "' not found.", NamedTextColor.RED));
            return true;
        }

        String name   = target.getName() != null ? target.getName() : args[0];
        String giver  = isConsole ? "Console" : sender.getName();

        plugin.getShardManager().addShards(target, amount);
        int newBal = plugin.getShardManager().getShards(target);

        sender.sendMessage(
            Component.text("✔ Given ", NamedTextColor.GREEN)
                .append(Component.text(amount + " Shards", NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(" to ", NamedTextColor.GREEN))
                .append(Component.text(name, NamedTextColor.AQUA))
                .append(Component.text(" | New balance: ", NamedTextColor.GRAY))
                .append(Component.text(newBal + " Shards", NamedTextColor.LIGHT_PURPLE))
        );

        if (online != null) {
            online.sendMessage(
                Component.text("✔ You received ", NamedTextColor.GREEN)
                    .append(Component.text(String.valueOf(amount), NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(" Shards!", NamedTextColor.GREEN))
            );
        }

        plugin.getDiscordLogger().logShardsGiven(giver, name, amount, newBal);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            String pref = args[0].toLowerCase();
            Bukkit.getOnlinePlayers().forEach(p -> { if (p.getName().toLowerCase().startsWith(pref)) names.add(p.getName()); });
            return names;
        }
        if (args.length == 2) return List.of("10", "50", "100");
        return List.of();
    }
}
