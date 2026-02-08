package dev.hrz0.smp4.Listeners;

import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.Utilities;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.logging.Logger;


public class JoinListener implements Listener {
    private final States states;
    private final Logger logger;

    public JoinListener(States states, Logger logger) {
        this.states = states;
        this.logger = logger;
    }

    /**
     * Modify the player death message if they are holding the egg when they die
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Integer rank = states.rankings.getPlayerRanking(player);

        if (rank == null) {
            this.states.rankings.setPlayerRanking(player, 1000);
            rank = 1000;
        } else {
            logger.info(String.format("%s has a ranking of %s", player.getName(), rank));
        }

        Utilities.setScore(player, rank);
        states.usernameCache.cachePlayerUsername(player.getUniqueId(), player.getName());
    }
}
