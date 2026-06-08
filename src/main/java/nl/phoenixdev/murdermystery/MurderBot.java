package nl.phoenixdev.murdermystery;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityProjectile;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.timer.TaskSchedule;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public class MurderBot extends EntityCreature {

    private static final Random RANDOM = new Random();
    private static final double ATTACK_RANGE = 2.5;
    private static final double DETECT_RANGE = 30.0;
    private static final double SHOOT_RANGE = 20.0;

    private final String botName;
    private Role role;
    private boolean alive = true;
    private int shootCooldown = 0;
    private Runnable onDeathCallback;

    private Supplier<List<LivingEntity>> nonMurderersSupplier;
    private Supplier<LivingEntity> murdererSupplier;

    @SuppressWarnings("deprecation")
    public MurderBot(String botName) {
        super(EntityType.ZOMBIE);
        this.botName = botName;
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(20f);
        setHealth(20f);
        getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.25);
        setCustomNameVisible(true);
    }

    public void assignRole(Role role) {
        this.role = role;
        NamedTextColor color = switch (role) {
            case MURDERER -> NamedTextColor.RED;
            case DETECTIVE -> NamedTextColor.AQUA;
            case INNOCENT -> NamedTextColor.GREEN;
        };
        setCustomName(Component.text("[BOT] " + botName, color));
    }

    public void setOnDeathCallback(Runnable callback) {
        this.onDeathCallback = callback;
    }

    public void startAI(Supplier<List<LivingEntity>> nonMurderersSupplier, Supplier<LivingEntity> murdererSupplier) {
        this.nonMurderersSupplier = nonMurderersSupplier;
        this.murdererSupplier = murdererSupplier;

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!isActive() || !alive || role == null) return;
            switch (role) {
                case MURDERER -> tickMurderer();
                case DETECTIVE -> tickDetective();
                case INNOCENT -> tickInnocent();
            }
        }, TaskSchedule.tick(20), TaskSchedule.tick(20));
    }

    private void tickMurderer() {
        List<LivingEntity> targets = nonMurderersSupplier.get();
        LivingEntity nearest = findNearest(targets, DETECT_RANGE);
        if (nearest == null) return;

        double dist = getPosition().distance(nearest.getPosition());
        if (dist <= ATTACK_RANGE) {
            getNavigator().setPathTo(getPosition());
            nearest.damage(Damage.fromEntity(this, 6f));
            applyKnockback(nearest);
        } else {
            getNavigator().setPathTo(nearest.getPosition());
        }
    }

    private void tickDetective() {
        LivingEntity murderer = murdererSupplier.get();
        if (murderer == null) {
            roamRandomly();
            return;
        }

        double dist = getPosition().distance(murderer.getPosition());

        if (dist <= SHOOT_RANGE) {
            shootCooldown--;
            if (shootCooldown <= 0) {
                shootAt(murderer);
                shootCooldown = 5;
            }
        } else {
            roamRandomly();
        }
    }

    private void tickInnocent() {
        LivingEntity murderer = murdererSupplier.get();
        if (murderer != null && getPosition().distance(murderer.getPosition()) < 15.0) {
            double dx = getPosition().x() - murderer.getPosition().x();
            double dz = getPosition().z() - murderer.getPosition().z();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > 0.01) {
                Pos flee = getPosition().add(dx / len * 8, 0, dz / len * 8);
                getNavigator().setPathTo(flee);
                return;
            }
        }
        roamRandomly();
    }

    private void shootAt(LivingEntity target) {
        if (getInstance() == null) return;
        EntityProjectile arrow = new EntityProjectile(this, EntityType.ARROW);
        arrow.setInstance(getInstance(), getPosition().add(0, getEyeHeight(), 0));
        arrow.shoot(target.getPosition().add(0, target.getEyeHeight(), 0), 2.0, 0.1);
    }

    private void roamRandomly() {
        Pos target = getPosition().add(
                RANDOM.nextInt(13) - 6,
                0,
                RANDOM.nextInt(13) - 6
        );
        getNavigator().setPathTo(target);
    }

    private LivingEntity findNearest(List<LivingEntity> entities, double maxRange) {
        LivingEntity nearest = null;
        double minDist = maxRange;
        for (LivingEntity e : entities) {
            if (e.getInstance() != getInstance()) continue;
            if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
            double d = getPosition().distance(e.getPosition());
            if (d < minDist) { minDist = d; nearest = e; }
        }
        return nearest;
    }

    private void applyKnockback(LivingEntity target) {
        double dx = target.getPosition().x() - getPosition().x();
        double dz = target.getPosition().z() - getPosition().z();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01) { dx = 1; dz = 0; len = 1; }
        target.setVelocity(new Vec(dx / len * 7.0, 4.0, dz / len * 7.0));
    }

    @Override
    public void kill() {
        alive = false;
        super.kill();
        if (onDeathCallback != null) onDeathCallback.run();
    }

    public boolean isAlive() { return alive; }
    public Role getRole() { return role; }
    public String getBotName() { return botName; }
}
