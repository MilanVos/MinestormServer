package nl.phoenixdev.skywars;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.inventory.Inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkyMap {

    public static final int ISLAND_Y = 80;
    public static final int ISLAND_RADIUS = 60;
    public static final int MAX_PLAYERS = 12;

    private final InstanceContainer instance;
    private final List<Pos> spawnPoints = new ArrayList<>();
    private final Map<Pos, Inventory> chestInventories = new HashMap<>();

    public SkyMap(InstanceContainer instance) {
        this.instance = instance;
    }

    public void generate() {
        buildCenterIsland();
        buildPlayerIslands();
    }

    private void buildCenterIsland() {
        Pos center = new Pos(0, ISLAND_Y, 0);
        buildIsland(center, 10, 7);

        for (int i = 0; i < 5; i++) {
            double angle = (2 * Math.PI / 5) * i;
            int cx = (int) Math.round(Math.cos(angle) * 5);
            int cz = (int) Math.round(Math.sin(angle) * 5);
            Pos chestPos = center.add(cx, 1, cz);
            placeChest(chestPos, ChestFiller.Tier.CENTER);
        }
    }

    private void buildPlayerIslands() {
        for (int i = 0; i < MAX_PLAYERS; i++) {
            double angle = (2 * Math.PI / MAX_PLAYERS) * i;
            int px = (int) Math.round(Math.cos(angle) * ISLAND_RADIUS);
            int pz = (int) Math.round(Math.sin(angle) * ISLAND_RADIUS);
            Pos islandCenter = new Pos(px, ISLAND_Y, pz);

            buildIsland(islandCenter, 5, 3);

            Pos spawnPos = islandCenter.add(0, 1, 0);
            spawnPoints.add(spawnPos);

            placeChest(islandCenter.add(2, 1, 0), ChestFiller.Tier.NORMAL);
            if (i % 2 == 0) {
                placeChest(islandCenter.add(-2, 1, 0), ChestFiller.Tier.NORMAL);
            }
        }
    }

    private void buildIsland(Pos center, int topRadius, int bottomRadius) {
        int cx = center.blockX();
        int cy = center.blockY();
        int cz = center.blockZ();

        placeCircle(cx, cy, cz, topRadius, Block.GRASS_BLOCK);
        placeCircle(cx, cy - 1, cz, topRadius - 1, Block.DIRT);
        placeCircle(cx, cy - 2, cz, topRadius - 2, Block.DIRT);
        placeCircle(cx, cy - 3, cz, bottomRadius, Block.STONE);
        placeCircle(cx, cy - 4, cz, bottomRadius - 1, Block.STONE);
        placeCircle(cx, cy - 5, cz, Math.max(1, bottomRadius - 2), Block.STONE);
    }

    private void placeCircle(int cx, int cy, int cz, int radius, Block block) {
        if (radius <= 0) return;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    instance.setBlock(cx + x, cy, cz + z, block);
                }
            }
        }
    }

    private void placeChest(Pos pos, ChestFiller.Tier tier) {
        instance.setBlock(pos.blockX(), pos.blockY(), pos.blockZ(), Block.CHEST);
        Pos key = new Pos(pos.blockX(), pos.blockY(), pos.blockZ());
        chestInventories.put(key, ChestFiller.createInventory(tier));
    }

    public List<Pos> getSpawnPoints() { return spawnPoints; }
    public Map<Pos, Inventory> getChestInventories() { return chestInventories; }
}
