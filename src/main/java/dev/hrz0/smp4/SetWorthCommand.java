package dev.hrz0.smp4;

import dev.hrz0.smp4.States.States;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@NullMarked
public class SetWorthCommand implements BasicCommand {
    States states;

    public SetWorthCommand(States states) {
        this.states = states;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (args.length < 2) {
            source.getSender().sendRichMessage("<red>Not enough arguments!");
            return;
        }

        UUID targetUUID = UUID.nameUUIDFromBytes(("OfflinePlayer:" + args[0]).getBytes(StandardCharsets.UTF_8));
        int worth = Integer.parseInt(args[1]);

        source.getSender().sendMessage(String.format("%s %s", targetUUID, worth));

        if (states.worths.containsKey(targetUUID.toString())) {
            states.worths.setPlayerWorth(targetUUID, worth);
            source.getSender().sendRichMessage("<green>Worth changed!");
        } else {
            source.getSender().sendRichMessage("<red>Player not found!");
        }
    }

    @Override
    public @Nullable String permission() {
        return "smp4.setworth";
    }
}