package nl.phoenixdev.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;

import java.util.List;

public class ShopEntity extends EntityCreature {

    @SuppressWarnings("deprecation")
    public ShopEntity() {
        super(EntityType.WITCH);
        setCustomName(Component.text("✦ Shop ✦", NamedTextColor.AQUA));
        setCustomNameVisible(true);
        setAiGroups(List.of());
    }

    @Override
    public boolean damage(Damage damage) {
        return false;
    }

    public void spawn(Instance instance, Pos pos) {
        setInstance(instance, pos);
    }

    public static boolean isShop(Object entity) {
        return entity instanceof ShopEntity;
    }
}
