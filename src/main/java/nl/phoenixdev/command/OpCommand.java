package nl.phoenixdev.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.ArgumentWord;
import net.minestom.server.entity.Player;
import nl.phoenixdev.manager.OpManager;

public class OpCommand extends Command {

    public OpCommand() {
        super("op");

        ArgumentWord targetArg = ArgumentType.Word("target");

        addSyntax(this::executeSelf);
        addSyntax(this::executeTarget, targetArg);
    }

    private void executeSelf(CommandSender sender, CommandContext context) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Gebruik: /op <speler>", NamedTextColor.RED));
            return;
        }

        if (!OpManager.isOp(player.getUsername())) {
            OpManager.addOp(player.getUsername());
            player.sendMessage(Component.text("Je bent nu operator!", NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("Je bent al operator.", NamedTextColor.YELLOW));
        }
    }

    private void executeTarget(CommandSender sender, CommandContext context) {
        if (sender instanceof Player player && !OpManager.isOp(player.getUsername())) {
            player.sendMessage(Component.text("Je hebt geen toestemming om dit te doen.", NamedTextColor.RED));
            return;
        }

        String targetName = context.get("target");
        if (OpManager.isOp(targetName)) {
            sender.sendMessage(Component.text(targetName + " is al operator.", NamedTextColor.YELLOW));
            return;
        }

        OpManager.addOp(targetName);
        sender.sendMessage(Component.text(targetName + " is nu operator!", NamedTextColor.GREEN));
    }
}
