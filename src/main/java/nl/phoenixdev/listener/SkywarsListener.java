package nl.phoenixdev.listener;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerDeathEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import nl.phoenixdev.skywars.SkywarsGame;
import nl.phoenixdev.skywars.SkywarsState;

public class SkywarsListener {

    private final SkywarsGame game;

    public SkywarsListener(SkywarsGame game) {
        this.game = game;
    }

    public void register(GlobalEventHandler handler) {
        handler.addListener(PlayerSpawnEvent.class, event -> {
            if (event.isFirstSpawn()) {
                game.onPlayerJoin(event.getPlayer());
            }
        });

        handler.addListener(PlayerDisconnectEvent.class, event ->
                game.onPlayerLeave(event.getPlayer()));

        handler.addListener(PlayerDeathEvent.class, event ->
                game.onPlayerDeath(event.getPlayer()));

        handler.addListener(EntityAttackEvent.class, event -> {
            if (!(event.getEntity() instanceof Player attacker)) return;
            if (game.getState() != SkywarsState.IN_GAME) return;
            if (!(event.getTarget() instanceof Player target)) return;
            if (target.getGameMode() == net.minestom.server.entity.GameMode.SPECTATOR) return;
            target.damage(Damage.fromPlayer(attacker, 4f));
            applyKnockback(attacker, target);
        });

        handler.addListener(PlayerBlockInteractEvent.class, event -> {
            Player player = event.getPlayer();
            Pos blockPos = new Pos(
                    event.getBlockPosition().blockX(),
                    event.getBlockPosition().blockY(),
                    event.getBlockPosition().blockZ()
            );
            if (game.isChest(blockPos)) {
                event.setCancelled(true);
                game.openChest(player, blockPos);
            }
        });
    }

    private static void applyKnockback(Entity attacker, LivingEntity target) {
        double dx = target.getPosition().x() - attacker.getPosition().x();
        double dz = target.getPosition().z() - attacker.getPosition().z();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01) { dx = 1; dz = 0; len = 1; }
        target.setVelocity(new Vec(dx / len * 8.0, 5.0, dz / len * 8.0));
    }
}
