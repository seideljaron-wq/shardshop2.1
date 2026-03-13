package dev.shardsystem.gui;

import dev.shardsystem.ShardSystem;
import dev.shardsystem.managers.ShopManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShopGUI {

    public static final String SHOP_TITLE    = "✦ RuneMC Shard Shop ✦";
    public static final String CONFIRM_TITLE = "✦ Confirm Purchase ✦";
    public static final String DELETE_TITLE  = "✦ Remove Item ✦";

    private final ShardSystem plugin;

    public ShopGUI(ShardSystem plugin) { this.plugin = plugin; }

    // ── Main shop ────────────────────────────────────────────────────────────

    public Inventory buildShopGUI() {
        Inventory inv = Bukkit.createInventory(null, 27,
            Component.text(SHOP_TITLE, NamedTextColor.GOLD).decorate(TextDecoration.BOLD));

        fillBorders(inv);

        for (Map.Entry<Integer, ShopManager.ShopItem> e : plugin.getShopManager().getShopItems().entrySet()) {
            inv.setItem(e.getKey(), withPriceLore(e.getValue().getItem().clone(), e.getValue().getPrice()));
        }
        return inv;
    }

    // ── Delete GUI ───────────────────────────────────────────────────────────

    public Inventory buildDeleteGUI() {
        Inventory inv = Bukkit.createInventory(null, 27,
            Component.text(DELETE_TITLE, NamedTextColor.RED).decorate(TextDecoration.BOLD));

        fillBorders(inv);

        for (Map.Entry<Integer, ShopManager.ShopItem> e : plugin.getShopManager().getShopItems().entrySet()) {
            inv.setItem(e.getKey(), withPriceLore(e.getValue().getItem().clone(), e.getValue().getPrice()));
        }
        return inv;
    }

    // ── Confirm GUI ──────────────────────────────────────────────────────────

    public Inventory buildConfirmGUI(ItemStack shopItem, int price) {
        Inventory inv = Bukkit.createInventory(null, 27,
            Component.text(CONFIRM_TITLE, NamedTextColor.GOLD).decorate(TextDecoration.BOLD));

        ItemStack cancel  = coloredPane(Material.RED_STAINED_GLASS_PANE,
            Component.text("✗ Cancel", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        ItemStack confirm = coloredPane(Material.GREEN_STAINED_GLASS_PANE,
            Component.text("✔ Confirm", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));

        // Left side = cancel (columns 0-3)
        for (int slot : new int[]{0, 1, 2, 9, 10, 11, 18, 19, 20}) inv.setItem(slot, cancel);
        // Right side = confirm (columns 5-8)
        for (int slot : new int[]{6, 7, 8, 15, 16, 17, 24, 25, 26}) inv.setItem(slot, confirm);

        // Item in center (slot 13) – WITHOUT price lore
        inv.setItem(13, stripPriceLore(shopItem.clone()));
        return inv;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Fill all border slots with a silent gray glass pane. */
    private void fillBorders(Inventory inv) {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta  = pane.getItemMeta();
        meta.displayName(Component.empty());
        pane.setItemMeta(meta);
        for (int i = 0; i < 27; i++) {
            if (plugin.getShopManager().isBorderSlot(i)) inv.setItem(i, pane);
        }
    }

    /** Returns a clone with "Price: X Shards" appended to lore (used in shop display). */
    public ItemStack withPriceLore(ItemStack item, int price) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        List<Component> lore = new ArrayList<>();
        if (meta.lore() != null) {
            for (Component line : meta.lore()) {
                String plain = PlainTextComponentSerializer.plainText().serialize(line);
                if (!plain.startsWith("Price:")) lore.add(line);
            }
        }
        lore.add(Component.text("Price: ", NamedTextColor.GRAY)
            .append(Component.text(price + " Shards", NamedTextColor.LIGHT_PURPLE))
            .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    /** Removes any "Price: X Shards" lore line – used for item given to player. */
    public static ItemStack stripPriceLore(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.lore() == null) return item;
        List<Component> cleaned = new ArrayList<>();
        for (Component line : meta.lore()) {
            String plain = PlainTextComponentSerializer.plainText().serialize(line);
            if (!plain.startsWith("Price:")) cleaned.add(line);
        }
        meta.lore(cleaned);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack coloredPane(Material mat, Component name) {
        ItemStack pane = new ItemStack(mat);
        ItemMeta meta  = pane.getItemMeta();
        meta.displayName(name);
        pane.setItemMeta(meta);
        return pane;
    }

    public static String getDisplayName(ItemStack item) {
        if (item == null) return "Unknown";
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasDisplayName() && meta.displayName() != null)
            return PlainTextComponentSerializer.plainText().serialize(meta.displayName());
        String raw = item.getType().name().replace('_', ' ');
        StringBuilder sb = new StringBuilder();
        for (String w : raw.split(" "))
            if (!w.isEmpty()) sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1).toLowerCase()).append(" ");
        return sb.toString().trim();
    }
}
