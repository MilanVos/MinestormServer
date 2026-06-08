package nl.phoenixdev.bedwars;

import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;

public class GuardianAnimal extends EntityCreature {

    private static final float MAX_HEALTH = 60f;

    private Runnable onDeathCallback;

    public GuardianAnimal(EntityType type) {
        super(type);
        getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(MAX_HEALTH);
        setHealth(MAX_HEALTH);
    }

    @Override
    public boolean damage(Damage damage) {
        if (!(damage.getAttacker() instanceof net.minestom.server.entity.Player)) {
            return false;
        }
        return super.damage(damage);
    }

    @Override
    public void kill() {
        super.kill();
        if (onDeathCallback != null) {
            onDeathCallback.run();
        }
    }

    public void setOnDeathCallback(Runnable callback) {
        this.onDeathCallback = callback;
    }

    public float getMaxHealth() {
        return MAX_HEALTH;
    }
}
