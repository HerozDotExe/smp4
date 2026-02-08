package dev.hrz0.smp4;

import dev.hrz0.smp4.Listeners.DeathListener;
import dev.hrz0.smp4.Listeners.JoinListener;
import dev.hrz0.smp4.Listeners.WorldSaveListener;
import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.States.StatesParser;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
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

        registerCommand(
                "setranking",
                new SetRankingCommand(states)
        );

        registerCommand(
                "rankings",
                new LeaderboardCommand(states)
        );

        Utilities.initScore();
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
