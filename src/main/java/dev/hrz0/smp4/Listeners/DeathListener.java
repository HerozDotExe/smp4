package dev.hrz0.smp4.Listeners;

import dev.hrz0.smp4.States.States;
import dev.hrz0.smp4.Utilities;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

public class DeathListener implements Listener {
    private final States states;
    private final FileConfiguration config;
    private final Logger logger;

    public DeathListener(States states, Logger logger, FileConfiguration config) {
        this.states = states;
        this.config = config;
        this.logger = logger;
    }

    /**
     * Modify the player death message if they are holding the egg when they die
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killed = event.getEntity().getPlayer();
        Player killer = event.getEntity().getKiller();

        AtomicBoolean isRevenge = new AtomicBoolean(false);

        if (killed != null && killer != null && killer.getType().equals(EntityType.PLAYER) && killed.getUniqueId() != killer.getUniqueId()) {
            states.killsHistory.forEach((kr, kd) -> {
                if(killed.getUniqueId().toString().equals(kr) && killer.getUniqueId().toString().equals(kd)) {
                    isRevenge.set(true);
                    states.killsHistory.updateLastKill(kr, "");
                    //killer.sendMessage(kr, kd, states.killsHistory.getLastKill(killer), killed.getUniqueId().toString());
                }
            });

            if (isRevenge.get() || !states.killsHistory.getLastKill(killer.getUniqueId().toString()).equals(killed.getUniqueId().toString())) {
                if (Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
                    PlayerPointsAPI pointsAPI = PlayerPoints.getInstance().getAPI();

                    int killedWorth = states.worths.getPlayerWorth(killed);
                    pointsAPI.give(killer.getUniqueId(), killedWorth);
                    killer.sendRichMessage(String.format("[SMP4] <gold>You got %s points from killing %s.</gold>", killedWorth, killed.getName()));
                    states.worths.setPlayerWorth(killed, 0);
                    killed.sendRichMessage("[SMP4] <gold>Your worth got reset to 0.</gold>");

                    // Take money
                    double money = pointsAPI.look(killed.getUniqueId());
                    double newMoney = money * ((double) (100 - config.getInt("percentOfMoneyToTakeOnKills")) / 100);
                    pointsAPI.set(killed.getUniqueId(), (int) newMoney);
                    killed.sendRichMessage(String.format("[SMP4] <gold>You lost %s%% points from dying to %s.</gold>", money - newMoney, killer));

                    states.kdr.increasePlayerDeaths(killed);
                    killed.sendRichMessage("[SMP4] <gold>Your kdr has been updated.</gold>");
                    states.kdr.increasePlayerKills(killer);
                    killer.sendRichMessage("[SMP4] <gold>Your kdr has been updated.</gold>");

                    logger.info(String.format("""
                            %s received %s points from bounty and %s lost %s points""", killer.getName(), killedWorth, killed.getName(), money - newMoney));

                    Utilities.setScore(killed, 0);
                }
            } else {
                killer.sendRichMessage("[SMP4] <gold>You've killed this player too recently.</gold>");
                logger.info(String.format("%s got killed by %s but %s's last kill is the same player.", killed.getName(), killer.getName(), killer.getName()));
            }

            states.killsHistory.updateLastKill(killer.getUniqueId().toString(), killed.getUniqueId().toString());

            this.logger.info(states.killsHistory.toString());
        }
    }
}
