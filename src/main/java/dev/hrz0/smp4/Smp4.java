package dev.hrz0.smp4;

import dev.hrz0.smp4.Listeners.DeathListener;
import dev.hrz0.smp4.Listeners.JoinListener;
import dev.hrz0.smp4.Listeners.VaultChangeStateListener;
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

        if (config.getBoolean("disableVaultLoot")) {
            VaultChangeStateListener vaultChangeStateListener = new VaultChangeStateListener();
            manager.registerEvents(vaultChangeStateListener, this);
        }

        registerCommand(
                "setranking",
                new SetRankingCommand(states)
        );

        registerCommand(
                "rankings",
                new LeaderboardCommand(states)
        );

        Utilities.initScore();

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
                    Map<String, String> toFill = new HashMap<String, String>();

                    toFill.put("<owner>", eggOwner.getName());
                    Utilities.runCommands(commands, toFill);

                    int eloGain = config.getInt("eloGainWhenHoldingEgg");
                    int currentElo = states.rankings.getPlayerRanking(eggOwner);
                    states.rankings.setPlayerRanking(eggOwner, currentElo + eloGain);


                    PlayerPointsAPI pointsAPI = PlayerPoints.getInstance().getAPI();
                    if (pointsAPI != null) {
                        int moneyGain = config.getInt("moneyGainWhenHoldingEgg");
                        pointsAPI.give(eggOwner.getUniqueId(), moneyGain);

                        eggOwner.sendRichMessage(String.format("[SMP4] <dark_purple>You received %s ELO and %s points for holding the egg.</dark_purple>", eloGain, moneyGain));
                    }
                }
            }
        }.runTaskTimer(this, 0L, config.getInt("eggOwnerCommandInterval") * 20L);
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
