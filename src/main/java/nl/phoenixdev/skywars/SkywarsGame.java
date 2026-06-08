package nl.phoenixdev.skywars;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class SkywarsGame {

    private final InstanceContainer instance;
    private final List<Pos> spawnPoints;
    private final Map<Pos, Inventory> chestInventories;

    private final List<Player> players = new ArrayList<>();
    private final Map<Player, Pos> playerSpawns = new ConcurrentHashMap<>();

    private SkywarsState state = SkywarsState.WAITING;
    private int spawnIndex = 0;

    private static final int MIN_PLAYERS = 2;
    private static final int COUNTDOWN_SECONDS = 10;

    public SkywarsGame(InstanceContainer instance, List<Pos> spawnPoints, Map<Pos, Inventory> chestInventories) {
        this.instance = instance;
        this.spawnPoints = spawnPoints;
        this.chestInventories = chestInventories;
    }

    public void onPlayerJoin(Player player) {
        if (state != SkywarsState.WAITING) {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(Component.text("Het spel is al bezig. Je bent toeschouwer.", NamedTextColor.GRAY));
            return;
        }

        if (spawnIndex >= spawnPoints.size()) {
            player.sendMessage(Component.text("Het spel is vol!", NamedTextColor.RED));
            player.setGameMode(GameMode.SPECTATOR);
            return;
        }

        Pos spawn = spawnPoints.get(spawnIndex++);
        players.add(player);
        playerSpawns.put(player, spawn);
        player.setRespawnPoint(spawn);
        player.teleport(spawn);
        player.setGameMode(GameMode.SURVIVAL);

        player.sendMessage(Component.text("Je bent in het spel! Wacht op andere spelers.", NamedTextColor.YELLOW));
        instance.sendMessage(Component.text(player.getUsername() + " heeft zich aangemeld! ("
                + players.size() + "/" + spawnPoints.size() + ")", NamedTextColor.GRAY));

        if (players.size() >= MIN_PLAYERS) {
            startCountdown();
        }
    }

    public void onPlayerLeave(Player player) {
        players.remove(player);
        playerSpawns.remove(player);
        checkWinCondition();
    }

    public void onPlayerDeath(Player player) {
        if (!players.contains(player)) return;
        player.setGameMode(GameMode.SPECTATOR);
        instance.sendMessage(Component.text(player.getUsername() + " is geëlimineerd!", NamedTextColor.RED));
        checkWinCondition();
    }

    public void onVoidFall(Player player) {
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        instance.sendMessage(Component.text(player.getUsername() + " viel in de void!", NamedTextColor.DARK_GRAY));
        player.setHealth(0f);
    }

    public void forceStart() {
        if (state == SkywarsState.IN_GAME || state == SkywarsState.ENDED) return;
        startCountdown();
    }

    private void startCountdown() {
        if (state == SkywarsState.STARTING) return;
        state = SkywarsState.STARTING;

        AtomicInteger countdown = new AtomicInteger(COUNTDOWN_SECONDS);
        Task[] taskRef = new Task[1];

        taskRef[0] = MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            int remaining = countdown.getAndDecrement();
            if (remaining > 0) {
                instance.sendMessage(Component.text("Spel start over " + remaining + " seconden...", NamedTextColor.YELLOW));
            } else {
                taskRef[0].cancel();
                startGame();
            }
        }, TaskSchedule.seconds(1), TaskSchedule.seconds(1));
    }

    private void startGame() {
        state = SkywarsState.IN_GAME;
        instance.sendMessage(Component.text("Het spel is begonnen! Vecht om te overleven!", NamedTextColor.GREEN));

        for (Player player : players) {
            Pos spawn = playerSpawns.get(player);
            if (spawn != null) player.teleport(spawn);
            player.setGameMode(GameMode.SURVIVAL);
            player.setHealth(20f);
        }
    }

    private void checkWinCondition() {
        if (state != SkywarsState.IN_GAME) return;

        List<Player> alive = players.stream()
                .filter(p -> p.getGameMode() != GameMode.SPECTATOR)
                .toList();

        if (alive.size() == 1) {
            endGame(alive.get(0));
        } else if (alive.isEmpty()) {
            endGame(null);
        }
    }

    private void endGame(Player winner) {
        state = SkywarsState.ENDED;
        if (winner != null) {
            instance.sendMessage(Component.text(winner.getUsername() + " heeft gewonnen!", NamedTextColor.GOLD));
        } else {
            instance.sendMessage(Component.text("Gelijkspel! Niemand heeft gewonnen.", NamedTextColor.GRAY));
        }
    }

    public void openChest(Player player, Pos pos) {
        Inventory inv = chestInventories.get(pos);
        if (inv != null) {
            player.openInventory(inv);
        }
    }

    public boolean isChest(Pos pos) {
        return chestInventories.containsKey(pos);
    }

    public SkywarsState getState() { return state; }
}
