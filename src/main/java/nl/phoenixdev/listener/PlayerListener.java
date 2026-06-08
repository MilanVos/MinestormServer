package nl.phoenixdev.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.ItemEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.item.ItemDropEvent;
import net.minestom.server.event.player.PlayerChatEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.EntityTracker;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.timer.TaskSchedule;

import java.time.Duration;

public class PlayerListener {

    private final InstanceContainer instance;

    public PlayerListener(InstanceContainer instance) {
        this.instance = instance;
    }

    public void register(GlobalEventHandler handler) {
        handler.addListener(PlayerSpawnEvent.class, this::onJoin);
        handler.addListener(PlayerDisconnectEvent.class, this::onLeave);
        handler.addListener(PlayerChatEvent.class, this::onChat);

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            for (Player p : instance.getPlayers()) {
                if (p.getGameMode() == GameMode.SPECTATOR) continue;
                instance.getEntityTracker().nearbyEntities(p.getPosition(), 1.5,
                        EntityTracker.Target.ITEMS, item -> {
                            if (!(item instanceof ItemEntity itemEntity)) return;
                            if (!itemEntity.isPickable()) return;
                            boolean added = p.getInventory().addItemStack(itemEntity.getItemStack());
                            if (added) itemEntity.remove();
                        });
            }
        }, TaskSchedule.tick(2), TaskSchedule.tick(2));

        handler.addListener(ItemDropEvent.class, event -> {
            Player player = event.getPlayer();
            if (player.getInstance() == null) return;
            ItemEntity itemEntity = new ItemEntity(event.getItemStack());
            itemEntity.setPickupDelay(Duration.ofMillis(500));
            double yaw = Math.toRadians(player.getPosition().yaw());
            double vx = -Math.sin(yaw) * 5.0;
            double vz = Math.cos(yaw) * 5.0;
            itemEntity.setInstance(player.getInstance(), player.getPosition().add(0, 1.3, 0));
            itemEntity.setVelocity(new Vec(vx, 4.0, vz));
        });
    }

    private void onJoin(PlayerSpawnEvent event) {
        Player player = event.getPlayer();
        instance.sendMessage(Component.text(player.getUsername() + " heeft het spel betreden!", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("Welkom op Minestorm!", NamedTextColor.GOLD));
    }

    private void onLeave(PlayerDisconnectEvent event) {
        instance.sendMessage(Component.text(event.getPlayer().getUsername() + " heeft het spel verlaten.", NamedTextColor.YELLOW));
    }

    private void onChat(PlayerChatEvent event) {
        event.setCancelled(true);
        Component message = Component.text("[" + event.getPlayer().getUsername() + "] " + event.getRawMessage(), NamedTextColor.WHITE);
        instance.sendMessage(message);
    }
}
