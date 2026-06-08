package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.entity.Player;
import nl.phoenixdev.bedwars.BedwarsGame;
import nl.phoenixdev.bedwars.BedwarsState;
import nl.phoenixdev.manager.OpManager;

public class StartBedwarsCommand extends Command {

    private final BedwarsGame game;

    public StartBedwarsCommand(BedwarsGame game) {
        super("startbedwars", "startgame");
        this.game = game;
        addSyntax(this::execute);
    }

    private void execute(CommandSender sender, CommandContext ctx) {
        if (sender instanceof Player player && !OpManager.isOp(player.getUsername())) {
            sender.sendMessage(Component.text("Je hebt geen toestemming.", NamedTextColor.RED));
            return;
        }

        if (game.getState() == BedwarsState.IN_GAME) {
            sender.sendMessage(Component.text("Het spel is al bezig.", NamedTextColor.RED));
            return;
        }

        if (game.getState() == BedwarsState.ENDED) {
            sender.sendMessage(Component.text("Het spel is al afgelopen.", NamedTextColor.RED));
            return;
        }

        if (game.getState() == BedwarsState.STARTING) {
            sender.sendMessage(Component.text("Het spel start al.", NamedTextColor.YELLOW));
            return;
        }

        game.forceStart();
        sender.sendMessage(Component.text("Bedwars forceer-gestart!", NamedTextColor.GREEN));
    }
}
