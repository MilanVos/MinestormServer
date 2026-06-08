package nl.phoenixdev.murdermystery;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;

import java.util.ArrayList;
import java.util.List;

public class MurderMap {

    private static final int GROUND_Y = 64;
    private static final int HALF = 20;

    private final InstanceContainer instance;
    private final List<Pos> spawnPoints = new ArrayList<>();
    private final List<Pos> coinSpawnPoints = new ArrayList<>();

    public MurderMap(InstanceContainer instance) {
        this.instance = instance;
    }

    public void generate() {
        buildFloor();
        buildWalls();
        buildPillars();
        generateSpawnPoints();
        generateCoinSpawnPoints();
    }

    private void buildFloor() {
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {
                boolean isEdge = Math.abs(x) == HALF || Math.abs(z) == HALF;
                instance.setBlock(x, GROUND_Y, z, isEdge ? Block.STONE_BRICK_SLAB : Block.STONE_BRICKS);
            }
        }
    }

    private void buildWalls() {
        for (int i = -HALF; i <= HALF; i++) {
            placeWall(i, GROUND_Y + 1, -HALF);
            placeWall(i, GROUND_Y + 2, -HALF);
            placeWall(i, GROUND_Y + 1,  HALF);
            placeWall(i, GROUND_Y + 2,  HALF);
            placeWall(-HALF, GROUND_Y + 1, i);
            placeWall(-HALF, GROUND_Y + 2, i);
            placeWall( HALF, GROUND_Y + 1, i);
            placeWall( HALF, GROUND_Y + 2, i);
        }
    }

    private void placeWall(int x, int y, int z) {
        instance.setBlock(x, y, z, Block.STONE_BRICKS);
    }

    private void buildPillars() {
        int[][] pillars = {
            {-12, -12}, {0, -12}, {12, -12},
            {-12,   0},           {12,   0},
            {-12,  12}, {0,  12}, {12,  12},
            { -6,  -6}, {6,  -6}, {-6,   6}, {6,   6}
        };
        for (int[] p : pillars) {
            for (int h = 1; h <= 4; h++) {
                instance.setBlock(p[0], GROUND_Y + h, p[1], Block.OAK_LOG);
            }
            instance.setBlock(p[0] - 1, GROUND_Y + 4, p[1], Block.OAK_PLANKS);
            instance.setBlock(p[0] + 1, GROUND_Y + 4, p[1], Block.OAK_PLANKS);
            instance.setBlock(p[0], GROUND_Y + 4, p[1] - 1, Block.OAK_PLANKS);
            instance.setBlock(p[0], GROUND_Y + 4, p[1] + 1, Block.OAK_PLANKS);
        }
    }

    private void generateSpawnPoints() {
        int[][] offsets = {
            {-16, -16}, {-8, -16}, {0, -16}, {8, -16}, {16, -16},
            {-16,   0},                        {16,   0},
            {-16,  16}, {-8,  16}, {0,  16}, {8,  16}, {16,  16}
        };
        for (int[] o : offsets) {
            spawnPoints.add(new Pos(o[0], GROUND_Y + 1, o[1]));
        }
    }

    private void generateCoinSpawnPoints() {
        for (int x = -15; x <= 15; x += 5) {
            for (int z = -15; z <= 15; z += 5) {
                coinSpawnPoints.add(new Pos(x, GROUND_Y + 1, z));
            }
        }
    }

    public List<Pos> getSpawnPoints() { return spawnPoints; }
    public List<Pos> getCoinSpawnPoints() { return coinSpawnPoints; }
    public static int getGroundY() { return GROUND_Y; }
}
