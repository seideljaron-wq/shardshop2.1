package dev.shardsystem.listeners;

import dev.shardsystem.ShardSystem;
import dev.shardsystem.gui.ShopGUI;
import dev.shardsystem.managers.ShopManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class GUIClickListener implements Listener {

    private final ShardSystem plugin;

    public GUIClickListener(ShardSystem plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String title = PlainTextComponentSerializer.plainText()
            .serialize(event.getView().title());

        if (title.equals(ShopGUI.SHOP_TITLE)) {
            event.setCancelled(true);
            handleShopClick(player, event.getRawSlot(), event.getCurrentItem());

        } else if (title.equals(ShopGUI.CONFIRM_TITLE)) {
            event.setCancelled(true);
            handleConfirmClick(player, event.getRawSlot(), event.getInventory());

        } else if (title.equals(ShopGUI.DELETE_TITLE)) {
            event.setCancelled(true);
            handleDeleteClick(player, event.getRawSlot(), event.getCurrentItem());
        }
    }

    // ── Main shop click ──────────────────────────────────────────────────────

    private void handleShopClick(Player player, int slot, ItemStack clicked) {
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        ShopManager.ShopItem shopItem = plugin.getShopManager().getShopItems().get(slot);
        if (shopItem == null) return;

        player.setMetadata("shard_confirm_slot",
            new org.bukkit.metadata.FixedMetadataValue(plugin, slot));

        ShopGUI gui = new ShopGUI(plugin);
        player.openInventory(gui.buildConfirmGUI(shopItem.getItem(), shopItem.getPrice()));
    }

    // ── Confirm click ────────────────────────────────────────────────────────

    private void handleConfirmClick(Player player, int slot, Inventory inv) {
        ItemStack clicked = inv.getItem(slot);
        if (clicked == null) return;

        if (clicked.getType() == Material.GREEN_STAINED_GLASS_PANE) {
            // ── Confirm purchase ──
            if (!player.hasMetadata("shard_confirm_slot")) {
                reopenShop(player);
                return;
            }

            int shopSlot = (int) player.getMetadata("shard_confirm_slot").get(0).value();
            player.removeMetadata("shard_confirm_slot", plugin);

            ShopManager.ShopItem shopItem = plugin.getShopManager().getShopItems().get(shopSlot);
            if (shopItem == null) {
                reopenShop(player);
                return;
            }

            if (!plugin.getShardManager().hasShards(player, shopItem.getPrice())) {
                player.sendMessage(Component.text("✗ You don't have enough shards.", NamedTextColor.RED));
                // Still return to shop, not close
                reopenShop(player);
                return;
            }

            plugin.getShardManager().removeShards(player, shopItem.getPrice());
            int remaining = plugin.getShardManager().getShards(player);

            // Give item WITHOUT price lore
            player.getInventory().addItem(ShopGUI.stripPriceLore(shopItem.getItem().clone()));

            player.sendMessage(
                Component.text("✔ Purchase successful! ", NamedTextColor.GREEN)
                    .append(Component.text("You spent ", NamedTextColor.GRAY))
                    .append(Component.text(shopItem.getPrice() + " Shards", NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(" | Balance: ", NamedTextColor.GRAY))
                    .append(Component.text(remaining + " Shards", NamedTextColor.LIGHT_PURPLE))
            );

            // Discord log
            String itemName = ShopGUI.getDisplayName(shopItem.getItem());
            plugin.getDiscordLogger().logPurchase(player.getName(), itemName, shopItem.getPrice(), remaining);

            // ← Return to shop instead of closing!
            reopenShop(player);

        } else if (clicked.getType() == Material.RED_STAINED_GLASS_PANE) {
            // ── Cancel → back to shop ──
            player.removeMetadata("shard_confirm_slot", plugin);
            reopenShop(player);
        }
    }

    // ── Delete click ─────────────────────────────────────────────────────────

    private void handleDeleteClick(Player player, int slot, ItemStack clicked) {
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        String itemName = ShopGUI.getDisplayName(clicked);

        if (plugin.getShopManager().removeItemAtSlot(slot)) {
            player.sendMessage(Component.text("✔ Item removed from the shard shop.", NamedTextColor.GREEN));
            plugin.getDiscordLogger().logItemRemoved(player.getName(), itemName);
            // Refresh delete GUI
            player.openInventory(new ShopGUI(plugin).buildDeleteGUI());
        }
    }

    // ── Helper: reopen main shop on next tick (avoids inventory flicker) ─────

    private void reopenShop(Player player) {
        ShopGUI gui = new ShopGUI(plugin);
        // Schedule 1-tick delay so the current click event fully resolves first
        plugin.getServer().getScheduler().runTask(plugin,
            () -> player.openInventory(gui.buildShopGUI()));
    }
}
