package dev.hrz0.smp4.States;

import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.HashMap;

//public class KillsHistory extends HashMap<String, ArrayDeque<String>> {
//    public ArrayDeque<String> getLastKills(Player killer) {
//        if (containsKey(killer.getUniqueId().toString())) {
//            return get(killer.getUniqueId().toString());
//        } else {
//            ArrayDeque<String> empty = new ArrayDeque<>();
//            put(killer.getUniqueId().toString(), empty);
//            return empty;
//        }
//    }
//
//    public void pushKill(Player killer, Player killed) {
//        ArrayDeque<String> killsHistory = getLastKills(killer);
//        if (killsHistory.size() == 2) {
//            killsHistory.removeLast();
//        }
//        killsHistory.addFirst(killed.getUniqueId().toString());
//        put(killer.getUniqueId().toString(), killsHistory);
//        System.out.printf(killsHistory.toString());
//    }
//}

public class KillsHistory extends HashMap<String, String> {
    public String getLastKill(String killer) {
        if (containsKey(killer)) {
            return get(killer);
        } else {
            return "";
        }
    }

    public void updateLastKill(String killer, String killed) {
        put(killer, killed);
        System.out.printf(getLastKill(killer));
    }
}
