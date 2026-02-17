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

        if (killed != null && killer != null && killer.getType().equals(EntityType.PLAYER)) {
            states.killsHistory.forEach((kr, kd) -> {
                if(killed.getUniqueId().toString().equals(kr) && killer.getUniqueId().toString().equals(kd)) {
                    isRevenge.set(true);
                    states.killsHistory.updateLastKill(kr, "");
                    //killer.sendMessage(kr, kd, states.killsHistory.getLastKill(killer), killed.getUniqueId().toString());
                }
            });

            logger.info(String.format("Revenge : %s, Same kill: %s", isRevenge.get(), !states.killsHistory.getLastKill(killer.getUniqueId().toString()).equals(killed.getUniqueId().toString())));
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

                    Utilities.setScore(killed, 0);
                }
            } else {
                killer.sendRichMessage("[SMP4] <gold>You've killed this player too recently.</gold>");
            }

            states.killsHistory.updateLastKill(killer.getUniqueId().toString(), killed.getUniqueId().toString());

            this.logger.info(states.killsHistory.toString());
        }
    }


//    @EventHandler(priority = EventPriority.HIGHEST)
//    public void onPlayerDeath(PlayerDeathEvent event) {
//        Player killed = event.getEntity().getPlayer();
//        Player killer = event.getEntity().getKiller();
//
//        if (killed != null && killer != null && killer.getType().equals(EntityType.PLAYER)) {
//            logger.log(Level.INFO, String.format("%s killed %s", killer, killed));
//
//            int killedRanking = states.rankings.getPlayerRanking(killed);
//            int killerRanking = states.rankings.getPlayerRanking(killer);
//
//            int[] newRankings = ELO.EloRating(killedRanking, killerRanking, 200, 0);
//
//            states.rankings.setPlayerRanking(killed, newRankings[0]);
//            states.rankings.setPlayerRanking(killer, newRankings[1]);
//
//            MiniMessage mm = MiniMessage.miniMessage();
//
//            Component msg = mm.deserialize(String.format("""
//                            <yellow><white>[</white><dark_red>ELO</dark_red><white>]</white> <u>Updated rankings:</u>
//                            %s's ranking increased by %s (%s->%s)
//                            %s's ranking decreased by %s (%s->%s)</yellow>""",
//                    killer.getName(), newRankings[1] - killerRanking, killerRanking, newRankings[1], killed.getName(), killedRanking - newRankings[0], killedRanking, newRankings[0]));
//
//            Utilities.setScore(killed, newRankings[0]);
//            Utilities.setScore(killer, newRankings[1]);
//
//            Utilities.announce(msg);
//
//            List<String> commands = config.getStringList("killCommands");
//            Map<String, String> toFill = new HashMap<String, String>();
//            toFill.put("<killer>", killer.getName());
//            toFill.put("<killed>", killed.getName());
//            Utilities.runCommands(commands, toFill);
//
//            if (Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
//                this.pointsAPI = PlayerPoints.getInstance().getAPI();
//
//                if (this.pointsAPI != null) {
//                    // Take money
//                    double money = pointsAPI.look(killed.getUniqueId());
//                    double newMoney = money * ((double) (100 - config.getInt("percentOfMoneyToTakeOnKills")) / 100);
//                    pointsAPI.set(killed.getUniqueId(), (int) newMoney);
//
//                    killed.sendRichMessage(String.format("[SMP4] <dark_purple>You lost %s points by getting killed by %s (%s->%s).</dark_purple>", money - newMoney, killed.getName(), money, newMoney));
//
//                    // Give money
//                    int moneyGain = newRankings[1] - killerRanking;
//                    int multiplier = config.getInt("moneyMultiplier");
//                    pointsAPI.give(killer.getUniqueId(), moneyGain*multiplier);
//
//                    killer.sendRichMessage(String.format("[SMP4] <dark_purple>You received %s points for killing %s.</dark_purple>", moneyGain*multiplier, killed.getName()));
//                }
//            }
//
//        }
//    }
}
