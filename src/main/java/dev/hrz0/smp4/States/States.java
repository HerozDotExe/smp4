package dev.hrz0.smp4.States;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class States {

    public UsernameCache usernameCache;
    public KDR kdr;
    public Worths worths;
    public KillsHistory killsHistory;

    public States(JavaPlugin plugin, Logger logger) throws IOException {
        Path statesPath = StatesParser.getStatesPath(plugin);

        this.usernameCache = new UsernameCache();
        this.kdr = new KDR();
        this.worths = new Worths();
        this.killsHistory = new KillsHistory();

        logger.log(Level.INFO, "Saving empty states");
        StatesParser.save(statesPath, this);
    }

    public static States init(JavaPlugin plugin, Logger logger) throws IOException {
        Path statesPath = StatesParser.getStatesPath(plugin);

        if (!Files.exists(statesPath)) {
            if (!Files.exists(statesPath.getParent())) {
                Files.createDirectory(statesPath.getParent());
            }

            return new States(plugin, logger);
        } else {
            logger.log(Level.INFO, "Loading states from disk");
            return StatesParser.deserialize(StatesParser.load(statesPath));
        }
    }
}
