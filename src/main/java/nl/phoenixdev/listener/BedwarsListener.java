package nl.phoenixdev.listener;

import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerDeathEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import nl.phoenixdev.bedwars.BedwarsGame;
import nl.phoenixdev.bedwars.BedwarsState;

public class BedwarsListener {

    private final BedwarsGame game;

    public BedwarsListener(BedwarsGame game) {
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

        handler.addListener(PlayerBlockBreakEvent.class, event -> {
            if (game.getState() != BedwarsState.IN_GAME) return;
            game.onBedBreak(event.getPlayer(), event.getBlockPosition());
        });

        handler.addListener(EntityAttackEvent.class, event -> {
            if (!(event.getEntity() instanceof Player attacker)) return;
            if (!(event.getTarget() instanceof Player target)) return;
            if (game.getState() != BedwarsState.IN_GAME) return;

            var attackerTeam = game.getTeamOf(attacker);
            var targetTeam = game.getTeamOf(target);
            if (attackerTeam != null && attackerTeam == targetTeam) return;

            target.damage(Damage.fromPlayer(attacker, 4f));
        });
    }
}
