package dev.hrz0.smp4.Listeners;

import dev.hrz0.smp4.ELO;
import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.Utilities;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DeathListener implements Listener {
    private final States states;
    private final Logger logger;
    private final FileConfiguration config;

    public DeathListener(States states, Logger logger, FileConfiguration config) {
        this.states = states;
        this.logger = logger;
        this.config = config;
    }

    /**
     * Modify the player death message if they are holding the egg when they die
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killed = event.getEntity().getPlayer();
        Player killer = event.getEntity().getKiller();

        if (killed != null && killer != null && killer.getType().equals(EntityType.PLAYER)) {
            logger.log(Level.INFO, String.format("%s killed %s", killer, killed));

            int killedRanking = states.rankings.getPlayerRanking(killed);
            int killerRanking = states.rankings.getPlayerRanking(killer);
            int newKilledRanking = states.rankings.getPlayerRanking(killed);
            int newKillerRanking = states.rankings.getPlayerRanking(killer);

            int[] results = ELO.EloRating(newKilledRanking, newKillerRanking, 200, 0);

            states.rankings.setPlayerRanking(killed, results[0]);
            states.rankings.setPlayerRanking(killer, results[1]);

            MiniMessage mm = MiniMessage.miniMessage();

            Component msg = mm.deserialize(String.format("""
                            <yellow><white>[</white><dark_red>ELO</dark_red><white>]</white> <u>Updated rankings:</u>
                            %s's ranking increased by %s (%s->%s)
                            %s's ranking decreased by %s (%s->%s)</yellow>""",
                    killer.getName(), results[1] - killerRanking, killerRanking, results[1], killed.getName(), killedRanking - results[0], killedRanking, results[0]));

            Utilities.setScore(killed, results[0]);
            Utilities.setScore(killer, results[1]);

            Utilities.announce(msg);

            List<String> commands = config.getStringList("kill-commands");
            commands = commands.stream().map(s -> {
                return s.replaceAll("<killer>", killer.getName()).replaceAll("<killed>", killed.getName());
            }).toList();

            for (String command : commands) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
        }
    }
}
