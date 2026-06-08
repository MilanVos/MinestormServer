package nl.phoenixdev.bedwars;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;

import java.util.List;

public class MapGenerator {

    private final InstanceContainer instance;

    /*
     * Map layout (top-down, Y=64):
     *
     *          [RED]  (0, -70)
     *            |
     * [YELLOW]--CENTER--[BLUE]
     * (-70, 0)   |    (70, 0)
     *          [GREEN] (0, 70)
     */

    public MapGenerator(InstanceContainer instance) {
        this.instance = instance;
    }

    public List<BedwarsTeam> generate() {
        buildCenterIsland();

        BedwarsTeam red    = buildTeamIsland("Rood",   net.kyori.adventure.text.format.NamedTextColor.RED,    Block.RED_WOOL,    Block.RED_BED,     0,  -70, "north");
        BedwarsTeam blue   = buildTeamIsland("Blauw",  net.kyori.adventure.text.format.NamedTextColor.BLUE,   Block.BLUE_WOOL,   Block.BLUE_BED,   70,    0, "east");
        BedwarsTeam green  = buildTeamIsland("Groen",  net.kyori.adventure.text.format.NamedTextColor.GREEN,  Block.GREEN_WOOL,  Block.GREEN_BED,   0,   70, "south");
        BedwarsTeam yellow = buildTeamIsland("Geel",   net.kyori.adventure.text.format.NamedTextColor.YELLOW, Block.YELLOW_WOOL, Block.YELLOW_BED, -70,   0, "west");

        buildBridge(0, 64, -64, 0, 64, -13, true);
        buildBridge(7, 64, 0,   64, 64, 0,  false);
        buildBridge(0, 64, 7,   0,  64, 64, true);
        buildBridge(-64, 64, 0, -7, 64, 0,  false);

        buildDiamondIsland(0, 64, -35);
        buildDiamondIsland(35, 64, 0);
        buildDiamondIsland(0, 64, 35);
        buildDiamondIsland(-35, 64, 0);

        return List.of(red, blue, green, yellow);
    }

    private void buildCenterIsland() {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                instance.setBlock(x, 64, z, Block.STONE);
            }
        }
        instance.setBlock(0, 65, 0, Block.GOLD_BLOCK);
    }

    private void buildDiamondIsland(int cx, int y, int cz) {
        for (int x = cx - 3; x <= cx + 3; x++) {
            for (int z = cz - 3; z <= cz + 3; z++) {
                instance.setBlock(x, y, z, Block.STONE);
            }
        }
        instance.setBlock(cx, y + 1, cz, Block.DIAMOND_BLOCK);
    }

    private BedwarsTeam buildTeamIsland(String name, net.kyori.adventure.text.format.NamedTextColor color,
                                         Block wool, Block bed, int cx, int cz, String facing) {
        int y = 64;

        for (int x = cx - 5; x <= cx + 5; x++) {
            for (int z = cz - 5; z <= cz + 5; z++) {
                instance.setBlock(x, y, z, wool);
            }
        }

        instance.setBlock(cx, y + 1, cz, Block.IRON_BLOCK);

        Vec bedHeadPos;
        Vec bedFootPos;

        switch (facing) {
            case "north" -> {
                bedHeadPos = new Vec(cx, y + 1, cz - 3);
                bedFootPos = new Vec(cx, y + 1, cz - 2);
                instance.setBlock(cx, y + 1, cz - 3, bed.withProperty("facing", "north").withProperty("part", "head"));
                instance.setBlock(cx, y + 1, cz - 2, bed.withProperty("facing", "north").withProperty("part", "foot"));
            }
            case "east" -> {
                bedHeadPos = new Vec(cx + 3, y + 1, cz);
                bedFootPos = new Vec(cx + 2, y + 1, cz);
                instance.setBlock(cx + 3, y + 1, cz, bed.withProperty("facing", "east").withProperty("part", "head"));
                instance.setBlock(cx + 2, y + 1, cz, bed.withProperty("facing", "east").withProperty("part", "foot"));
            }
            case "south" -> {
                bedHeadPos = new Vec(cx, y + 1, cz + 3);
                bedFootPos = new Vec(cx, y + 1, cz + 2);
                instance.setBlock(cx, y + 1, cz + 3, bed.withProperty("facing", "south").withProperty("part", "head"));
                instance.setBlock(cx, y + 1, cz + 2, bed.withProperty("facing", "south").withProperty("part", "foot"));
            }
            default -> {
                bedHeadPos = new Vec(cx - 3, y + 1, cz);
                bedFootPos = new Vec(cx - 2, y + 1, cz);
                instance.setBlock(cx - 3, y + 1, cz, bed.withProperty("facing", "west").withProperty("part", "head"));
                instance.setBlock(cx - 2, y + 1, cz, bed.withProperty("facing", "west").withProperty("part", "foot"));
            }
        }

        net.minestom.server.coordinate.Pos spawnPos = new net.minestom.server.coordinate.Pos(cx, y + 2, cz);

        return new BedwarsTeam(name, color, wool, bed, spawnPos, bedHeadPos, bedFootPos);
    }

    private void buildBridge(int x1, int y, int z1, int x2, int y2, int z2, boolean alongZ) {
        if (alongZ) {
            int minZ = Math.min(z1, z2);
            int maxZ = Math.max(z1, z2);
            for (int z = minZ; z <= maxZ; z++) {
                for (int dx = -1; dx <= 1; dx++) {
                    instance.setBlock(x1 + dx, y, z, Block.GLASS);
                }
            }
        } else {
            int minX = Math.min(x1, x2);
            int maxX = Math.max(x1, x2);
            for (int x = minX; x <= maxX; x++) {
                for (int dz = -1; dz <= 1; dz++) {
                    instance.setBlock(x, y, z1 + dz, Block.GLASS);
                }
            }
        }
    }
}
