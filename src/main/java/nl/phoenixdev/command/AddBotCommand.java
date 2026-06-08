package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.ArgumentWord;
import net.minestom.server.entity.Player;
import nl.phoenixdev.bedwars.BedwarsGame;
import nl.phoenixdev.bedwars.BedwarsState;
import nl.phoenixdev.bedwars.BedwarsTeam;
import nl.phoenixdev.manager.OpManager;

import java.util.List;

public class AddBotCommand extends Command {

    private final BedwarsGame game;

    public AddBotCommand(BedwarsGame game) {
        super("addbot");
        this.game = game;

        ArgumentWord teamArg = ArgumentType.Word("team").from("rood", "blauw", "groen", "geel");
        ArgumentWord nameArg = ArgumentType.Word("name");

        addSyntax(this::execute, teamArg, nameArg);
        addSyntax(this::executeAutoName, teamArg);
    }

    private void execute(CommandSender sender, CommandContext ctx) {
        if (!checkOp(sender)) return;
        String teamName = ctx.get("team");
        String botName = ctx.get("name");
        addBot(sender, teamName, botName);
    }

    private void executeAutoName(CommandSender sender, CommandContext ctx) {
        if (!checkOp(sender)) return;
        String teamName = ctx.get("team");
        int count = game.getTeams().stream()
                .mapToInt(t -> t.getBots().size())
                .sum();
        addBot(sender, teamName, "Bot" + (count + 1));
    }

    private void addBot(CommandSender sender, String teamName, String botName) {
        if (game.getState() != BedwarsState.WAITING && game.getState() != BedwarsState.IN_GAME) {
            sender.sendMessage(Component.text("Kan geen bot toevoegen — spel is niet actief.", NamedTextColor.RED));
            return;
        }

        BedwarsTeam target = game.getTeams().stream()
                .filter(t -> t.getName().equalsIgnoreCase(teamName))
                .findFirst().orElse(null);

        if (target == null) {
            sender.sendMessage(Component.text("Team '" + teamName + "' niet gevonden. Kies: rood, blauw, groen, geel", NamedTextColor.RED));
            return;
        }

        game.addBot(target, botName);
        sender.sendMessage(Component.text("Bot '" + botName + "' toegevoegd aan team " + target.getName() + ".", target.getColor()));
    }

    private boolean checkOp(CommandSender sender) {
        if (sender instanceof Player player && !OpManager.isOp(player.getUsername())) {
            sender.sendMessage(Component.text("Je hebt geen toestemming.", NamedTextColor.RED));
            return false;
        }
        return true;
    }
}
