package dev.shardsystem.managers;

import dev.shardsystem.ShardSystem;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ShopManager {

    private final ShardSystem plugin;
    private final Map<Integer, ShopItem> shopItems = new LinkedHashMap<>();

    /**
     * SLOT LAYOUT (27 slots, 3x9):
     *
     *  Row 1 (0-8):  [B][B][P3][P3][P3][P3][P3][B][B]   slots 2-6
     *  Row 2 (9-17): [B][B][P1][P1][P1][P1][P1][B][B]   slots 11-15  ← first
     *  Row 3 (18-26):[B][B][P2][P2][P2][P2][P2][B][B]   slots 20-24
     *
     * Fill order: 11,12,13,14,15 → 20,21,22,23,24 → 2,3,4,5,6
     */
    static final int[] CONTENT_SLOT_ORDER = {
        11, 12, 13, 14, 15,
        20, 21, 22, 23, 24,
         2,  3,  4,  5,  6
    };

    static final Set<Integer> BORDER_SLOTS = Set.of(
        0, 1, 7, 8,
        9, 10, 16, 17,
        18, 19, 25, 26
    );

    public ShopManager(ShardSystem plugin) {
        this.plugin = plugin;
        loadShopItems();
    }

    public static class ShopItem {
        private final ItemStack item;
        private final int price;
        public ShopItem(ItemStack item, int price) { this.item = item; this.price = price; }
        public ItemStack getItem()  { return item; }
        public int getPrice()       { return price; }
    }

    public Map<Integer, ShopItem> getShopItems() { return shopItems; }
    public boolean isBorderSlot(int slot)         { return BORDER_SLOTS.contains(slot); }

    public int addItem(ItemStack item, int price) {
        for (int slot : CONTENT_SLOT_ORDER) {
            if (!shopItems.containsKey(slot)) {
                shopItems.put(slot, new ShopItem(item, price));
                saveShopItems();
                return slot;
            }
        }
        return -1;
    }

    public boolean removeItemAtSlot(int slot) {
        if (shopItems.remove(slot) != null) {
            saveShopItems();
            return true;
        }
        return false;
    }

    private void loadShopItems() {
        shopItems.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("shop.items");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try {
                int slot = Integer.parseInt(key);
                if (isBorderSlot(slot)) continue;
                ItemStack item = section.getItemStack(key + ".item");
                int price      = section.getInt(key + ".price");
                if (item != null) shopItems.put(slot, new ShopItem(item, price));
            } catch (NumberFormatException ignored) {}
        }
    }

    public void saveShopItems() {
        plugin.getConfig().set("shop.items", null);
        for (Map.Entry<Integer, ShopItem> e : shopItems.entrySet()) {
            String path = "shop.items." + e.getKey();
            plugin.getConfig().set(path + ".item",  e.getValue().getItem());
            plugin.getConfig().set(path + ".price", e.getValue().getPrice());
        }
        plugin.saveConfig();
    }
}
