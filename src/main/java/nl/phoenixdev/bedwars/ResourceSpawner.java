package nl.phoenixdev.bedwars;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.ItemEntity;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.timer.TaskSchedule;

import java.time.Duration;
import java.util.List;

public class ResourceSpawner {

    public enum Type {
        IRON(Material.IRON_INGOT, 5),
        GOLD(Material.GOLD_INGOT, 20),
        DIAMOND(Material.DIAMOND, 30),
        EMERALD(Material.EMERALD, 60);

        final Material material;
        final int intervalSeconds;

        Type(Material material, int intervalSeconds) {
            this.material = material;
            this.intervalSeconds = intervalSeconds;
        }
    }

    private final InstanceContainer instance;
    private final Pos pos;
    private final Type type;

    public ResourceSpawner(InstanceContainer instance, Pos pos, Type type) {
        this.instance = instance;
        this.pos = pos;
        this.type = type;
    }

    public void start() {
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            ItemStack item = ItemStack.of(type.material);
            ItemEntity entity = new ItemEntity(item);
            entity.setPickupDelay(Duration.ofMillis(500));
            entity.setInstance(instance, pos.add(0, 0.5, 0));
        }, TaskSchedule.seconds(type.intervalSeconds), TaskSchedule.seconds(type.intervalSeconds));
    }

    public static void setupSpawners(InstanceContainer instance, List<BedwarsTeam> teams) {
        for (BedwarsTeam team : teams) {
            Pos spawn = team.getSpawnPos();
            new ResourceSpawner(instance, spawn, Type.IRON).start();
            new ResourceSpawner(instance, spawn, Type.GOLD).start();
        }

        new ResourceSpawner(instance, new Pos(0, 65, -35), Type.DIAMOND).start();
        new ResourceSpawner(instance, new Pos(35, 65, 0),  Type.DIAMOND).start();
        new ResourceSpawner(instance, new Pos(0, 65, 35),  Type.DIAMOND).start();
        new ResourceSpawner(instance, new Pos(-35, 65, 0), Type.DIAMOND).start();

        new ResourceSpawner(instance, new Pos(0, 66, 0), Type.EMERALD).start();
    }
}
