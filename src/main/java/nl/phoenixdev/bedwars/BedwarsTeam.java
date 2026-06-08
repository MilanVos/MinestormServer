package nl.phoenixdev.bedwars;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.block.Block;

import java.util.ArrayList;
import java.util.List;

public class BedwarsTeam {

    private final String name;
    private final NamedTextColor color;
    private final Block woolBlock;
    private final Block bedBlock;
    private final Pos spawnPos;
    private final Point bedHeadPos;
    private final Point bedFootPos;

    private boolean bedAlive = true;
    private final List<Player> players = new ArrayList<>();

    public BedwarsTeam(String name, NamedTextColor color, Block woolBlock, Block bedBlock,
                       Pos spawnPos, Point bedHeadPos, Point bedFootPos) {
        this.name = name;
        this.color = color;
        this.woolBlock = woolBlock;
        this.bedBlock = bedBlock;
        this.spawnPos = spawnPos;
        this.bedHeadPos = bedHeadPos;
        this.bedFootPos = bedFootPos;
    }

    public boolean isBedAt(Point point) {
        return (point.blockX() == bedHeadPos.blockX() && point.blockY() == bedHeadPos.blockY() && point.blockZ() == bedHeadPos.blockZ())
            || (point.blockX() == bedFootPos.blockX() && point.blockY() == bedFootPos.blockY() && point.blockZ() == bedFootPos.blockZ());
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    public boolean hasAlivePlayers() {
        return players.stream().anyMatch(p -> p.getGameMode() != net.minestom.server.entity.GameMode.SPECTATOR);
    }

    public boolean isEliminated() {
        return !bedAlive && !hasAlivePlayers();
    }

    public String getName() { return name; }
    public NamedTextColor getColor() { return color; }
    public Block getWoolBlock() { return woolBlock; }
    public Block getBedBlock() { return bedBlock; }
    public Pos getSpawnPos() { return spawnPos; }
    public Point getBedHeadPos() { return bedHeadPos; }
    public Point getBedFootPos() { return bedFootPos; }
    public boolean isBedAlive() { return bedAlive; }
    public void setBedAlive(boolean bedAlive) { this.bedAlive = bedAlive; }
    public List<Player> getPlayers() { return players; }
}
