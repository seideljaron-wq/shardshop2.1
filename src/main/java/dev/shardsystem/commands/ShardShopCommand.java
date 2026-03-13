package dev.shardsystem.commands;

import dev.shardsystem.ShardSystem;
import dev.shardsystem.gui.ShopGUI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ShardShopCommand implements CommandExecutor, TabCompleter {

    private final ShardSystem plugin;
    public ShardShopCommand(ShardSystem plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is player-only.");
            return true;
        }

        if (args.length == 0) {
            player.openInventory(new ShopGUI(plugin).buildShopGUI());
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "sell"   -> handleSell(player, args);
            case "delete" -> handleDelete(player);
            default       -> player.sendMessage(Component.text("Usage: /shardshop [sell <price>|delete]", NamedTextColor.YELLOW));
        }
        return true;
    }

    private void handleSell(Player player, String[] args) {
        if (!isShopAdmin(player)) {
            player.sendMessage(Component.text("✗ No permission to manage the shop.", NamedTextColor.RED));
            return;
        }
        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /shardshop sell <price>", NamedTextColor.YELLOW));
            return;
        }

        int price;
        try {
            price = Integer.parseInt(args[1]);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            player.sendMessage(Component.text("✗ Price must be a positive integer.", NamedTextColor.RED));
            return;
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) {
            player.sendMessage(Component.text("✗ Hold an item to add it to the shop.", NamedTextColor.RED));
            return;
        }

        ItemStack shopItem = hand.clone();
        shopItem.setAmount(1);

        // Add price lore to the stored item (shown in shop GUI, stripped on purchase)
        ItemMeta meta = shopItem.getItemMeta();
        if (meta != null) {
            List<Component> lore = new ArrayList<>();
            if (meta.lore() != null) {
                meta.lore().forEach(line -> {
                    String plain = PlainTextComponentSerializer.plainText().serialize(line);
                    if (!plain.startsWith("Price:")) lore.add(line);
                });
            }
            lore.add(Component.text("Price: ", NamedTextColor.GRAY)
                .append(Component.text(price + " Shards", NamedTextColor.LIGHT_PURPLE)));
            meta.lore(lore);
            shopItem.setItemMeta(meta);
        }

        int slot = plugin.getShopManager().addItem(shopItem, price);
        if (slot == -1) {
            player.sendMessage(Component.text("✗ The shop is full (15/15 items).", NamedTextColor.RED));
            return;
        }

        String itemName = ShopGUI.getDisplayName(shopItem);
        player.sendMessage(
            Component.text("✔ ", NamedTextColor.GREEN)
                .append(Component.text(itemName, NamedTextColor.AQUA))
                .append(Component.text(" added to the shop for ", NamedTextColor.GREEN))
                .append(Component.text(price + " Shards", NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(".", NamedTextColor.GREEN))
        );
        plugin.getDiscordLogger().logItemAdded(player.getName(), itemName, price);
    }

    private void handleDelete(Player player) {
        if (!isShopAdmin(player)) {
            player.sendMessage(Component.text("✗ No permission to manage the shop.", NamedTextColor.RED));
            return;
        }
        if (plugin.getShopManager().getShopItems().isEmpty()) {
            player.sendMessage(Component.text("⚠ The shop has no items to remove.", NamedTextColor.YELLOW));
            return;
        }
        player.openInventory(new ShopGUI(plugin).buildDeleteGUI());
        player.sendMessage(Component.text("Click an item to remove it from the shop.", NamedTextColor.YELLOW));
    }

    private boolean isShopAdmin(Player p) {
        return p.isOp() || p.hasPermission("shards.shop.manage")
            || plugin.getAdminManager().isAdmin(p.getUniqueId());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return List.of("sell", "delete");
        if (args.length == 2 && args[0].equalsIgnoreCase("sell")) return List.of("10", "50", "100");
        return List.of();
    }
}
