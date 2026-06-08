package nl.phoenixdev.bedwars;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.timer.TaskSchedule;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BedwarsGame {

    private final InstanceContainer instance;
    private final List<BedwarsTeam> teams;
    private final Map<Player, BedwarsTeam> playerTeamMap = new ConcurrentHashMap<>();
    private BedwarsState state = BedwarsState.WAITING;

    private static final int MIN_PLAYERS = 2;
    private static final int COUNTDOWN_SECONDS = 10;

    public BedwarsGame(InstanceContainer instance, List<BedwarsTeam> teams) {
        this.instance = instance;
        this.teams = teams;
    }

    public void onPlayerJoin(Player player) {
        if (state != BedwarsState.WAITING) {
            player.setGameMode(GameMode.SPECTATOR);
            return;
        }

        BedwarsTeam team = getSmallestTeam();
        team.addPlayer(player);
        playerTeamMap.put(player, team);

        player.sendMessage(Component.text("Je bent in team ", NamedTextColor.YELLOW)
                .append(Component.text(team.getName(), team.getColor())));
        instance.sendMessage(Component.text(player.getUsername() + " heeft zich aangemeld! (" +
                getTotalPlayers() + "/" + (teams.size() * 2) + ")", NamedTextColor.GRAY));

        if (getTotalPlayers() >= MIN_PLAYERS && state == BedwarsState.WAITING) {
            startCountdown();
        }
    }

    public void onPlayerLeave(Player player) {
        BedwarsTeam team = playerTeamMap.remove(player);
        if (team != null) team.removePlayer(player);
        checkWinCondition();
    }

    public void onPlayerDeath(Player player) {
        BedwarsTeam team = playerTeamMap.get(player);
        if (team == null) return;

        if (team.isBedAlive()) {
            player.sendMessage(Component.text("Je bed is nog intact! Je respawnt over 5 seconden.", NamedTextColor.GREEN));
            player.setGameMode(GameMode.SPECTATOR);
            MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                player.setGameMode(GameMode.SURVIVAL);
                player.setHealth(20f);
                player.teleport(team.getSpawnPos());
            }, TaskSchedule.seconds(5), TaskSchedule.stop());
        } else {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(Component.text("Je bed is vernietigd! Je bent geëlimineerd.", NamedTextColor.RED));
            instance.sendMessage(Component.text(player.getUsername() + " (" + team.getName() + ") is geëlimineerd!", team.getColor()));
            checkWinCondition();
        }
    }

    public void onBedBreak(Player breaker, Point pos) {
        for (BedwarsTeam team : teams) {
            if (!team.isBedAt(pos)) continue;

            BedwarsTeam breakerTeam = playerTeamMap.get(breaker);
            if (breakerTeam != null && breakerTeam == team) {
                breaker.sendMessage(Component.text("Je kunt je eigen bed niet breken!", NamedTextColor.RED));
                instance.setBlock(pos, team.getBedBlock().withProperty("part",
                        pos.equals(team.getBedHeadPos()) ? "head" : "foot"));
                return;
            }

            team.setBedAlive(false);
            instance.sendMessage(Component.text("Het bed van team ", NamedTextColor.WHITE)
                    .append(Component.text(team.getName(), team.getColor()))
                    .append(Component.text(" is vernietigd door ", NamedTextColor.WHITE))
                    .append(Component.text(breaker.getUsername(), NamedTextColor.YELLOW))
                    .append(Component.text("!", NamedTextColor.WHITE)));

            team.getPlayers().forEach(p ->
                    p.sendMessage(Component.text("Je bed is vernietigd! Je kunt niet meer respawnen!", NamedTextColor.RED)));
            return;
        }
    }

    private void startCountdown() {
        state = BedwarsState.STARTING;
        AtomicInteger countdown = new AtomicInteger(COUNTDOWN_SECONDS);

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            int remaining = countdown.getAndDecrement();
            if (remaining > 0) {
                instance.sendMessage(Component.text("Spel start over " + remaining + " seconden...", NamedTextColor.YELLOW));
            } else {
                startGame();
                return TaskSchedule.stop();
            }
            return TaskSchedule.seconds(1);
        }, TaskSchedule.seconds(1), TaskSchedule.seconds(1));
    }

    private void startGame() {
        state = BedwarsState.IN_GAME;
        instance.sendMessage(Component.text("Het spel is begonnen! Bescherm je bed!", NamedTextColor.GREEN));

        for (BedwarsTeam team : teams) {
            for (Player player : team.getPlayers()) {
                player.teleport(team.getSpawnPos());
                player.setGameMode(GameMode.SURVIVAL);
                player.setHealth(20f);
            }
        }

        ResourceSpawner.setupSpawners(instance, teams);
    }

    private void checkWinCondition() {
        if (state != BedwarsState.IN_GAME) return;

        List<BedwarsTeam> alive = teams.stream()
                .filter(t -> !t.isEliminated() && !t.getPlayers().isEmpty())
                .toList();

        if (alive.size() == 1) {
            endGame(alive.get(0));
        } else if (alive.isEmpty()) {
            endGame(null);
        }
    }

    private void endGame(BedwarsTeam winner) {
        state = BedwarsState.ENDED;
        if (winner != null) {
            instance.sendMessage(Component.text("Team ", NamedTextColor.GOLD)
                    .append(Component.text(winner.getName(), winner.getColor()))
                    .append(Component.text(" heeft gewonnen!", NamedTextColor.GOLD)));
        } else {
            instance.sendMessage(Component.text("Gelijkspel! Niemand heeft gewonnen.", NamedTextColor.GRAY));
        }
    }

    private BedwarsTeam getSmallestTeam() {
        return teams.stream()
                .min((a, b) -> Integer.compare(a.getPlayers().size(), b.getPlayers().size()))
                .orElse(teams.get(0));
    }

    private int getTotalPlayers() {
        return teams.stream().mapToInt(t -> t.getPlayers().size()).sum();
    }

    public BedwarsTeam getTeamOf(Player player) {
        return playerTeamMap.get(player);
    }

    public BedwarsState getState() { return state; }
    public List<BedwarsTeam> getTeams() { return teams; }
}
