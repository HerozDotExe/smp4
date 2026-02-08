package dev.hrz0.smp4.States;

import org.bukkit.entity.Player;

import java.util.HashMap;

public class Rankings extends HashMap<String, Integer> {
    public Integer getPlayerRanking(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            return get(player.getUniqueId().toString());
        } else {
            put(player.getUniqueId().toString(), 1000);
            return 1000;
        }
    }

    public void setPlayerRanking(Player player, int ranking) {
        put(player.getUniqueId().toString(), ranking);
    }
}
