package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.builder.Command;
import net.minestom.server.entity.Player;
import nl.phoenixdev.manager.OpManager;
import nl.phoenixdev.skywars.SkywarsGame;

public class StartSkywarsCommand extends Command {

    public StartSkywarsCommand(SkywarsGame game) {
        super("startskywars");

        setDefaultExecutor((sender, context) -> {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Alleen spelers kunnen dit commando gebruiken.", NamedTextColor.RED));
                return;
            }
            if (!OpManager.isOp(player)) {
                player.sendMessage(Component.text("Je hebt geen toestemming.", NamedTextColor.RED));
                return;
            }
            game.forceStart();
            player.sendMessage(Component.text("Skywars wordt gestart!", NamedTextColor.GREEN));
        });
    }
}
