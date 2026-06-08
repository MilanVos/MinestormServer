package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.builder.Command;
import net.minestom.server.entity.Player;
import nl.phoenixdev.manager.OpManager;
import nl.phoenixdev.murdermystery.MurderMysteryGame;

public class StartMurderCommand extends Command {

    public StartMurderCommand(MurderMysteryGame game) {
        super("startmurder");

        setDefaultExecutor((sender, context) -> {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Alleen spelers kunnen dit commando gebruiken.", NamedTextColor.RED));
                return;
            }
            if (!OpManager.isOp(player.getUsername())) {
                player.sendMessage(Component.text("Je hebt geen toestemming.", NamedTextColor.RED));
                return;
            }
            game.forceStart();
            player.sendMessage(Component.text("Murder Mystery wordt gestart!", NamedTextColor.GREEN));
        });
    }
}
