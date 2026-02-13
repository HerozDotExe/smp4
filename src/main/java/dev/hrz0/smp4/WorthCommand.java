package dev.hrz0.smp4;

import dev.hrz0.smp4.States.States;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class WorthCommand implements BasicCommand {
    States states;

    public WorthCommand(States states) {
        this.states = states;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        Player runner = (Player) source.getExecutor();

        if (runner != null) {
            runner.sendRichMessage(String.format("[SMP4] <yellow>You are currently worth %s.</yellow>", states.worths.getPlayerWorth(runner)));
        }
    }

    @Override
    public @Nullable String permission() {
        return "smp4.worth";
    }
}