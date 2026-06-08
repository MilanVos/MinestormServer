package nl.phoenixdev.bedwars;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;

import java.util.List;
import java.util.function.Supplier;

public class BotPlayer extends EntityCreature {

    private static final double ATTACK_RANGE = 2.5;
    private static final double DETECTION_RANGE = 30.0;
    private static final float BOT_DAMAGE = 4f;
    private static final float BOT_MAX_HEALTH = 20f;

    private final String botName;
    private BedwarsTeam team;
    private Supplier<List<Entity>> enemySupplier;
    private boolean alive = true;

    @SuppressWarnings("deprecation")
    public BotPlayer(String botName) {
        super(EntityType.ZOMBIE);
        this.botName = botName;
        setCustomName(Component.text("[BOT] " + botName, NamedTextColor.GRAY));
        setCustomNameVisible(true);
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(BOT_MAX_HEALTH);
        getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.28);
        setHealth(BOT_MAX_HEALTH);
    }

    public void startAI(BedwarsTeam team, Supplier<List<Entity>> enemySupplier) {
        this.team = team;
        this.enemySupplier = enemySupplier;

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!isActive() || !alive) return;
            tickAI();
        }, TaskSchedule.tick(15), TaskSchedule.tick(15));
    }

    private void tickAI() {
        if (enemySupplier == null || team == null) return;

        Entity target = findNearestEnemy();

        if (target == null) {
            getNavigator().setPathTo(team.getAnimalSpawnPos());
            return;
        }

        double dist = getPosition().distance(target.getPosition());

        if (dist <= ATTACK_RANGE) {
            getNavigator().setPathTo(getPosition());
            if (target instanceof Player player) {
                player.damage(Damage.fromEntity(this, BOT_DAMAGE));
            } else if (target instanceof GuardianAnimal animal) {
                animal.damage(Damage.fromEntity(this, BOT_DAMAGE));
            }
        } else {
            getNavigator().setPathTo(target.getPosition());
        }
    }

    private Entity findNearestEnemy() {
        List<Entity> enemies = enemySupplier.get();
        Entity nearest = null;
        double minDist = DETECTION_RANGE;

        for (Entity e : enemies) {
            if (e.getInstance() != getInstance()) continue;
            if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
            if (e instanceof GuardianAnimal a && !a.isActive()) continue;

            double dist = getPosition().distance(e.getPosition());
            if (dist < minDist) {
                minDist = dist;
                nearest = e;
            }
        }
        return nearest;
    }

    @Override
    public void kill() {
        Instance savedInstance = getInstance();
        alive = false;
        super.kill();

        if (team == null || savedInstance == null) return;

        if (team.isAnimalAlive()) {
            MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                if (!team.isAnimalAlive()) return;
                alive = true;
                setHealth(BOT_MAX_HEALTH);
                setInstance(savedInstance, team.getSpawnPos());
            }, TaskSchedule.seconds(5), TaskSchedule.stop());
        }
    }

    public String getBotName() { return botName; }
    public BedwarsTeam getTeam() { return team; }
    public boolean isAlive() { return alive; }
}
