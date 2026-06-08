package nl.phoenixdev.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.entity.Player;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.PlayerChatEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.InstanceContainer;

public class PlayerListener {

    private final InstanceContainer instance;

    public PlayerListener(InstanceContainer instance) {
        this.instance = instance;
    }

    public void register(GlobalEventHandler handler) {
        handler.addListener(PlayerSpawnEvent.class, this::onJoin);
        handler.addListener(PlayerDisconnectEvent.class, this::onLeave);
        handler.addListener(PlayerChatEvent.class, this::onChat);
    }

    private void onJoin(PlayerSpawnEvent event) {
        Player player = event.getPlayer();
        Component message = Component.text(player.getUsername() + " heeft het spel betreden!", NamedTextColor.YELLOW);
        instance.sendMessage(message);
        player.sendMessage(Component.text("Welkom op Minestorm!", NamedTextColor.GOLD));
    }

    private void onLeave(PlayerDisconnectEvent event) {
        Component message = Component.text(event.getPlayer().getUsername() + " heeft het spel verlaten.", NamedTextColor.YELLOW);
        instance.sendMessage(message);
    }

    private void onChat(PlayerChatEvent event) {
        event.setCancelled(true);
        Component message = Component.text("[" + event.getPlayer().getUsername() + "] " + event.getMessage(), NamedTextColor.WHITE);
        instance.sendMessage(message);
    }
}
