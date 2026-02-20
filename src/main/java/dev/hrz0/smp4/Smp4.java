package dev.hrz0.smp4;

import dev.hrz0.smp4.Listeners.DeathListener;
import dev.hrz0.smp4.Listeners.JoinListener;
import dev.hrz0.smp4.Listeners.BlockDispenseLootListener;
import dev.hrz0.smp4.Listeners.WorldSaveListener;
import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.States.StatesParser;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public final class Smp4 extends JavaPlugin {
    Logger logger;
    States states;
    FileConfiguration config;
    PlayerPointsAPI pointsAPI;

    @Override
    public void onEnable() {
        // Plugin startup logic
        logger = getLogger();
        PluginManager manager = getServer().getPluginManager();

        logger.info("Initializing SMP4 Plugin...");

        saveDefaultConfig();
        config = getConfig();

        try {
            states = States.init(this, logger);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        WorldSaveListener worldSaveListener = new WorldSaveListener(this, states);
        manager.registerEvents(worldSaveListener, this);
        DeathListener deathListener = new DeathListener(states, logger, config);
        manager.registerEvents(deathListener, this);
        JoinListener joinListener = new JoinListener(states, logger);
        manager.registerEvents(joinListener, this);

        if (config.getBoolean("preventMaceLoot")) {
            BlockDispenseLootListener blockDispenseLootListener = new BlockDispenseLootListener(logger);
            manager.registerEvents(blockDispenseLootListener, this);
        }

        registerCommand(
                "setworth",
                new SetWorthCommand(states)
        );

        registerCommand(
                "worths",
                new LeaderboardCommand(states)
        );

        registerCommand(
                "worth",
                new WorthCommand(states)
        );

        Utilities.initScore();

        pointsAPI = PlayerPoints.getInstance().getAPI();

        new BukkitRunnable() {
            @Override
            public void run() {
                Player eggOwner = null;

                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getScoreboardTags().contains("eggOwner")) {
                        eggOwner = player;
                        break;
                    }
                }

                if (eggOwner != null) {
                    List<String> commands = config.getStringList("eggOwnerCommands");
                    Map<String, String> toFill = new HashMap<>();

                    toFill.put("<owner>", eggOwner.getName());
                    Utilities.runCommands(commands, toFill);

                    int worthGain = config.getInt("worthGainWhenHoldingEgg");
                    int currentWorth = states.worths.getPlayerWorth(eggOwner);
                    states.worths.setPlayerWorth(eggOwner, currentWorth + worthGain);

                    if (pointsAPI != null) {
                        int moneyGain = config.getInt("moneyGainWhenHoldingEgg");
                        pointsAPI.give(eggOwner.getUniqueId(), moneyGain);

                        eggOwner.sendRichMessage(String.format("[SMP4] <dark_purple>You received %s worth and %s points for holding the egg.</dark_purple>", worthGain, moneyGain));
                    }

                    Utilities.setScore(eggOwner, states.worths.getPlayerWorth(eggOwner));
                }
            }
        }.runTaskTimer(this, 0L, config.getInt("eggOwnerCommandInterval") * 20L);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    float kdr = states.kdr.getPlayerKDR(p);
                    int maxKDR = config.getInt("maxKDR");
                    if (kdr > maxKDR) {
                        kdr = maxKDR;
                    }

                    int worthIncrease = (int) (config.getInt("startingWorthIncrease") *  kdr);
                    states.worths.addToPlayerWorth(p, worthIncrease);
                    p.sendRichMessage(String.format("[SMP4] <gold>Your worth increased by %s.</gold>", worthIncrease));

                    Utilities.setScore(p, states.worths.getPlayerWorth(p));
                }

            }
        }.runTaskTimer(this, 0L, config.getInt("worthUpdateInterval") * 20L);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    int worth = states.worths.getPlayerWorth(p);
                    int moneyGain = worth/50;
                    pointsAPI.give(p.getUniqueId(), moneyGain);

                    p.sendRichMessage(String.format("[SMP4] <gold>You got %s points from your worth.</gold>", moneyGain));
                }

            }
        }.runTaskTimer(this, 0L, 1800*20L); // Every half hour
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        try {
            StatesParser.save(StatesParser.getStatesPath(this), states);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
