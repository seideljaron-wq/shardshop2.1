package dev.shardsystem.managers;

import dev.shardsystem.ShardSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminManager {

    private final ShardSystem plugin;
    private final List<UUID> admins = new ArrayList<>();

    public AdminManager(ShardSystem plugin) {
        this.plugin = plugin;
        loadAdmins();
    }

    private void loadAdmins() {
        admins.clear();
        for (String s : plugin.getConfig().getStringList("admins")) {
            try { admins.add(UUID.fromString(s)); }
            catch (IllegalArgumentException ignored) {}
        }
    }

    public boolean isAdmin(UUID uuid) { return admins.contains(uuid); }

    public void addAdmin(UUID uuid) {
        if (!admins.contains(uuid)) { admins.add(uuid); saveAdmins(); }
    }

    public boolean removeAdmin(UUID uuid) {
        boolean removed = admins.remove(uuid);
        if (removed) saveAdmins();
        return removed;
    }

    private void saveAdmins() {
        List<String> list = new ArrayList<>();
        admins.forEach(u -> list.add(u.toString()));
        plugin.getConfig().set("admins", list);
        plugin.saveConfig();
    }
}
