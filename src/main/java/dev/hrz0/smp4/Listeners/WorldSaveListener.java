package dev.hrz0.smp4.Listeners;

import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.States.StatesParser;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldSaveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;

public class WorldSaveListener implements Listener {
    States states;
    JavaPlugin plugin;

    public WorldSaveListener(JavaPlugin plugin, States states) {
        this.states = states;
        this.plugin = plugin;
    }

    @EventHandler
    public void onAutoSave(WorldSaveEvent event) throws IOException {
        StatesParser.save(StatesParser.getStatesPath(plugin), states);
    }
}
