package dev.hrz0.smp4;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.*;

public class Utilities {
    static ScoreboardManager sm = Bukkit.getScoreboardManager();
    static Scoreboard s = sm.getMainScoreboard();
    static Objective elo = s.getObjective("worth");

    public static void announce(Component message) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());

        for (Player player : players) {
            player.sendMessage(message);
        }
    }

    public static void initScore() {
        if (elo == null) {
            s.registerNewObjective("worth", Criteria.DUMMY, Component.text("worth"), RenderType.INTEGER);
            elo = s.getObjective("worth");
        }

        elo.setDisplaySlot(DisplaySlot.BELOW_NAME);
    }

    public static void setScore(Player player, int value) {
        Score score = elo.getScore(player);
        score.setScore(value);
    }

    public static void runCommands(List<String> commands, Map<String, String> toFill) {
        commands = commands.stream().map(s -> {
            for (Map.Entry<String, String> filler : toFill.entrySet()) {
                String key = filler.getKey();
                String value = filler.getValue();

                s = s.replaceAll(key, value);
            }
            return s;
        }).toList();

        for (String command : commands) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }
}
