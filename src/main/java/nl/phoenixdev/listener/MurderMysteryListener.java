package nl.phoenixdev.listener;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityProjectile;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.entity.projectile.ProjectileCollideWithEntityEvent;
import net.minestom.server.event.player.PlayerDeathEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import nl.phoenixdev.murdermystery.MurderMysteryGame;
import nl.phoenixdev.murdermystery.MurderMysteryState;
import nl.phoenixdev.murdermystery.Role;

public class MurderMysteryListener {

    private final MurderMysteryGame game;

    public MurderMysteryListener(MurderMysteryGame game) {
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
            if (game.getState() != MurderMysteryState.IN_GAME) return;
            if (!(event.getEntity() instanceof Player attacker)) return;
            if (!(event.getTarget() instanceof LivingEntity target)) return;

            Role role = game.getPlayerRole(attacker);
            if (role != Role.MURDERER) return;

            target.damage(Damage.fromPlayer(attacker, 6f));
            applyKnockback(attacker, target);
        });

        handler.addListener(ProjectileCollideWithEntityEvent.class, event -> {
            if (game.getState() != MurderMysteryState.IN_GAME) return;
            if (!(event.getEntity() instanceof EntityProjectile projectile)) return;
            if (!(event.getTarget() instanceof LivingEntity target)) return;

            Entity shooter = projectile.getShooter();
            if (shooter == null) return;

            boolean shooterIsMurderer = game.isMurderer(shooter);
            boolean targetIsMurderer = game.isMurderer(target);

            if (!shooterIsMurderer && targetIsMurderer) {
                target.damage(Damage.fromEntity(projectile, 1000f));
            } else if (!shooterIsMurderer && !targetIsMurderer) {
                target.damage(Damage.fromEntity(projectile, 6f));
            }

            projectile.remove();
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
