package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.ArgumentWord;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import nl.phoenixdev.manager.OpManager;

public class GamemodeCommand extends Command {

    public GamemodeCommand(String name, GameMode fixedMode) {
        super(name);
        ArgumentWord targetArg = ArgumentType.Word("target");

        addSyntax((sender, ctx) -> execute(sender, ctx, fixedMode, null), targetArg);
        addSyntax((sender, ctx) -> execute(sender, ctx, fixedMode, null));
    }

    public GamemodeCommand() {
        super("gamemode", "gm");
        ArgumentWord modeArg = ArgumentType.Word("mode").from("survival", "creative", "adventure", "spectator", "s", "c", "a", "sp", "0", "1", "2", "3");
        ArgumentWord targetArg = ArgumentType.Word("target");

        addSyntax((sender, ctx) -> execute(sender, ctx, parseMode(ctx.get("mode")), ctx.get("target")), modeArg, targetArg);
        addSyntax((sender, ctx) -> execute(sender, ctx, parseMode(ctx.get("mode")), null), modeArg);
    }

    private void execute(CommandSender sender, CommandContext ctx, GameMode mode, String targetName) {
        if (!(sender instanceof Player senderPlayer)) {
            sender.sendMessage(Component.text("Alleen spelers kunnen dit commando gebruiken.", NamedTextColor.RED));
            return;
        }

        if (!OpManager.isOp(senderPlayer.getUsername())) {
            senderPlayer.sendMessage(Component.text("Je hebt geen toestemming.", NamedTextColor.RED));
            return;
        }

        if (mode == null) {
            senderPlayer.sendMessage(Component.text("Ongeldige gamemode. Gebruik: survival, creative, adventure, spectator", NamedTextColor.RED));
            return;
        }

        Player target = senderPlayer;
        if (targetName != null) {
            target = MinecraftServer.getConnectionManager().getOnlinePlayers().stream()
                    .filter(p -> p.getUsername().equalsIgnoreCase(targetName))
                    .findFirst().orElse(null);

            if (target == null) {
                senderPlayer.sendMessage(Component.text("Speler '" + targetName + "' niet gevonden.", NamedTextColor.RED));
                return;
            }
        }

        target.setGameMode(mode);
        String modeName = mode.name().toLowerCase();

        if (target == senderPlayer) {
            senderPlayer.sendMessage(Component.text("Gamemode ingesteld op " + modeName + ".", NamedTextColor.GREEN));
        } else {
            senderPlayer.sendMessage(Component.text("Gamemode van " + target.getUsername() + " ingesteld op " + modeName + ".", NamedTextColor.GREEN));
            target.sendMessage(Component.text("Jouw gamemode is ingesteld op " + modeName + " door " + senderPlayer.getUsername() + ".", NamedTextColor.YELLOW));
        }
    }

    private static GameMode parseMode(String input) {
        return switch (input.toLowerCase()) {
            case "survival", "s", "0" -> GameMode.SURVIVAL;
            case "creative", "c", "1" -> GameMode.CREATIVE;
            case "adventure", "a", "2" -> GameMode.ADVENTURE;
            case "spectator", "sp", "3" -> GameMode.SPECTATOR;
            default -> null;
        };
    }
}
