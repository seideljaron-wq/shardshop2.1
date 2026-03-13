package dev.shardsystem.managers;

import dev.shardsystem.ShardSystem;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

public class ShardManager {

    private static final String OBJECTIVE_NAME = "shards";
    private final ShardSystem plugin;
    private final Scoreboard scoreboard;
    private Objective objective;

    public ShardManager(ShardSystem plugin) {
        this.plugin = plugin;
        scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        objective  = scoreboard.getObjective(OBJECTIVE_NAME);
        if (objective == null) {
            objective = scoreboard.registerNewObjective(
                OBJECTIVE_NAME,
                Criteria.DUMMY,
                net.kyori.adventure.text.Component.text("Shards"),
                RenderType.INTEGER
            );
        }
    }

    public int getShards(OfflinePlayer player) {
        Score score = objective.getScore(player.getName());
        return score.isScoreSet() ? score.getScore() : 0;
    }

    public void setShards(OfflinePlayer player, int amount) {
        objective.getScore(player.getName()).setScore(Math.max(0, amount));
    }

    public void addShards(OfflinePlayer player, int amount) {
        setShards(player, getShards(player) + amount);
    }

    public boolean removeShards(OfflinePlayer player, int amount) {
        int current = getShards(player);
        if (current < amount) return false;
        setShards(player, current - amount);
        return true;
    }

    public boolean hasShards(OfflinePlayer player, int amount) {
        return getShards(player) >= amount;
    }
}
