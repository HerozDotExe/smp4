package dev.hrz0.smp4.States;

import org.bukkit.entity.Player;

import java.util.HashMap;

public class Worths extends HashMap<String, Integer> {
    public Integer getPlayerWorth(Object player) {
        if (player instanceof Player p) {
            if (this.containsKey(p.getUniqueId().toString())) {
                return get(p.getUniqueId().toString());
            } else {
                put(p.getUniqueId().toString(), 0);
                return 0;
            }
        } else {
            String p = (String) player;
            if (this.containsKey(p)) {
                return get(p);
            } else {
                put(p, 0);
                return 0;
            }
        }
    }

    public void setPlayerWorth(Object player, int worth) {
        if (player instanceof Player p) {
            put(p.getUniqueId().toString(), worth);
        } else if (player instanceof String p) {
            put(p, worth);
        }
    }

    public void addToPlayerWorth(Player player, int worthIncrease) {
        int currentWorth = getPlayerWorth(player);
        setPlayerWorth(player, currentWorth + worthIncrease);
    }
}
