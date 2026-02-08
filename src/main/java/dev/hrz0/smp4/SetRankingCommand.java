package dev.hrz0.smp4;

import dev.hrz0.smp4.States.States;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class SetRankingCommand implements BasicCommand {
    States states;

    public SetRankingCommand(States states) {
        this.states = states;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (args.length < 2) {
            source.getSender().sendRichMessage("<red>Not enough arguments!");
            return;
        }

        Player target = Bukkit.getPlayer(args[0]);
        int ranking = Integer.parseInt(args[1]);

        if (target != null) {
            states.rankings.setPlayerRanking(target, ranking);
            source.getSender().sendRichMessage("<green> Ranking changed!");
        } else {
            source.getSender().sendRichMessage("<red>Player not found!");
        }
    }

    @Override
    public @Nullable String permission() {
        return "smp4.setranking";
    }
}