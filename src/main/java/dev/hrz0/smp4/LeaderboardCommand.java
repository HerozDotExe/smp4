package dev.hrz0.smp4;

import dev.hrz0.smp4.States.States;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.*;

@NullMarked
public class LeaderboardCommand implements BasicCommand {
    States states;

    public LeaderboardCommand(States states) {
        this.states = states;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        MiniMessage mm = MiniMessage.miniMessage();

        StringBuilder leaderboard = new StringBuilder("<yellow><white>[</white><dark_red>ELO</dark_red><white>]</white> <u>ELO Leaderboards:</u>\n");

        ArrayList<Map.Entry<String, Integer>> players = new ArrayList<>(states.rankings.entrySet());

        players.sort(Collections.reverseOrder(Map.Entry.comparingByValue()));

        int index = 0;
        for (Map.Entry<String, Integer> player : players) {
            String key = player.getKey();
            Object value = player.getValue();
            index++;

            leaderboard.append(String.format("%s. %s (%s) \n", index, states.usernameCache.getPlayerUsername(UUID.fromString(key)), value));
        }

        Component msg = mm.deserialize(leaderboard.toString());

        source.getSender().sendMessage(msg);
    }

    @Override
    public @Nullable String permission() {
        return "smp4.rankings";
    }
}