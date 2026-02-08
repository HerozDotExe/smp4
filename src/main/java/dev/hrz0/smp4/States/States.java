package dev.hrz0.smp4.States;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class States {

    public Rankings rankings;
    public UsernameCache usernameCache;

    public States(JavaPlugin plugin, Logger logger) throws IOException {
        Path statesPath = StatesParser.getStatesPath(plugin);

        this.rankings = new Rankings();
        this.usernameCache = new UsernameCache();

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
