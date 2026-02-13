package dev.hrz0.smp4.States;

import org.bukkit.entity.Player;

import java.util.HashMap;

// Counters starts at 1 to prevent dividing by 0
public class KDR extends HashMap<String, KDRValues> {
    public float getPlayerKDR(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            KDRValues kdrValues = getPlayerKDRValues(player);

            return (float) kdrValues.kills / kdrValues.deaths;
        } else {
            KDRValues kdrValues = new KDRValues(1, 1);
            put(player.getUniqueId().toString(), kdrValues);
            return 1;
        }
    }

    public KDRValues getPlayerKDRValues(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            return get(player.getUniqueId().toString());
        } else {
            KDRValues kdrValues = new KDRValues(1, 1);
            put(player.getUniqueId().toString(), kdrValues);
            return kdrValues;
        }
    }

    public int getPlayerKills(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            return get(player.getUniqueId().toString()).kills;
        } else {
            KDRValues kdrValues = new KDRValues(1, 1);
            put(player.getUniqueId().toString(), kdrValues);
            return 0;
        }
    }

    public void increasePlayerKills(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            KDRValues kdrValue = getPlayerKDRValues(player);
            kdrValue.kills += 1;

            put(player.getUniqueId().toString(), kdrValue);
        } else {
            KDRValues kdrValues = new KDRValues(1, 2);
            put(player.getUniqueId().toString(), kdrValues);
        }
    }

    public int getPlayerDeaths(Player player) {
        if (this.containsKey(player.getUniqueId().toString())) {
            return get(player.getUniqueId().toString()).deaths;
        } else {
            KDRValues kdrValues = new KDRValues(1, 1);
            put(player.getUniqueId().toString(), kdrValues);
            return 0;
        }
    }

    public void increasePlayerDeaths(Player player) {
        if (this.containsKey((player.getUniqueId().toString()))) {
            KDRValues kdrValue = getPlayerKDRValues(player);
            kdrValue.deaths += 1;

            put(player.getUniqueId().toString(), kdrValue);
        } else {
            KDRValues kdrValues = new KDRValues(2, 1);
            put(player.getUniqueId().toString(), kdrValues);
        }
    }
}
