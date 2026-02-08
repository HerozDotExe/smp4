package dev.hrz0.smp4;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.ArrayList;
import java.util.List;

public class Utilities {
    static ScoreboardManager sm = Bukkit.getScoreboardManager();
    static Scoreboard s = sm.getMainScoreboard();
    static Objective elo = s.getObjective("elo");

    public static void announce(Component message) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());

        for (Player player : players) {
            player.sendMessage(message);
        }
    }

    public static void initScore() {
        if (elo == null) {
            s.registerNewObjective("elo", Criteria.DUMMY, Component.text("ELO"), RenderType.INTEGER);
            elo = s.getObjective("elo");
        }

        elo.setDisplaySlot(DisplaySlot.BELOW_NAME);
    }

    public static void setScore(Player player, int value) {
        Score score = elo.getScore(player);
        score.setScore(value);
    }
}
