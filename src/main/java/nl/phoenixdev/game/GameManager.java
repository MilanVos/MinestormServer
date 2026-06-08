package nl.phoenixdev.game;

import nl.phoenixdev.network.Packet;
import nl.phoenixdev.network.PacketType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameManager {

    private static final Logger logger = LoggerFactory.getLogger(GameManager.class);
    private static final int TICK_RATE_MS = 50;

    private final int maxPlayers;
    private final Map<UUID, Player> players = new ConcurrentHashMap<>();
    private final ScheduledExecutorService tickScheduler;
    private GameState gameState = GameState.WAITING;

    public GameManager(int maxPlayers) {
        this.maxPlayers = maxPlayers;
        this.tickScheduler = Executors.newSingleThreadScheduledExecutor();
        tickScheduler.scheduleAtFixedRate(this::tick, 0, TICK_RATE_MS, TimeUnit.MILLISECONDS);
        logger.info("GameManager geïnitialiseerd (max {} spelers, {} tick/s)", maxPlayers, 1000 / TICK_RATE_MS);
    }

    private void tick() {
        if (gameState == GameState.IN_GAME) {
            broadcastGameState();
        }
    }

    public boolean addPlayer(Player player) {
        if (players.size() >= maxPlayers) return false;
        players.put(player.getUuid(), player);
        logger.info("{} heeft het spel betreden ({}/{})", player.getUsername(), players.size(), maxPlayers);

        Packet joinPacket = new Packet(PacketType.PLAYER_JOIN);
        joinPacket.set("username", player.getUsername());
        joinPacket.set("uuid", player.getUuid().toString());
        broadcast(joinPacket, player.getUuid());

        if (players.size() >= 2 && gameState == GameState.WAITING) {
            startGame();
        }
        return true;
    }

    public void removePlayer(UUID uuid) {
        Player player = players.remove(uuid);
        if (player == null) return;

        logger.info("{} heeft het spel verlaten ({}/{})", player.getUsername(), players.size(), maxPlayers);

        Packet leavePacket = new Packet(PacketType.PLAYER_LEAVE);
        leavePacket.set("username", player.getUsername());
        leavePacket.set("uuid", uuid.toString());
        broadcast(leavePacket);

        if (players.isEmpty() && gameState == GameState.IN_GAME) {
            endGame();
        }
    }

    public void handlePlayerMove(UUID uuid, double x, double y) {
        Player player = players.get(uuid);
        if (player == null || !player.isAlive()) return;

        player.setX(x);
        player.setY(y);

        Packet movePacket = new Packet(PacketType.PLAYER_MOVE);
        movePacket.set("uuid", uuid.toString());
        movePacket.set("x", x);
        movePacket.set("y", y);
        broadcast(movePacket, uuid);
    }

    public void handlePlayerAction(UUID uuid, String action) {
        Player player = players.get(uuid);
        if (player == null || !player.isAlive()) return;

        Packet actionPacket = new Packet(PacketType.PLAYER_ACTION);
        actionPacket.set("uuid", uuid.toString());
        actionPacket.set("action", action);
        broadcast(actionPacket, uuid);
    }

    public void broadcastChat(String senderName, String message) {
        Packet chatPacket = new Packet(PacketType.CHAT);
        chatPacket.set("sender", senderName);
        chatPacket.set("message", message);
        broadcast(chatPacket);
        logger.info("[CHAT] {}: {}", senderName, message);
    }

    private void startGame() {
        gameState = GameState.IN_GAME;
        logger.info("Spel gestart met {} spelers!", players.size());

        Packet statePacket = new Packet(PacketType.GAME_STATE);
        statePacket.set("state", gameState.name());
        broadcast(statePacket);
    }

    private void endGame() {
        gameState = GameState.ENDED;
        logger.info("Spel beëindigd.");

        Packet statePacket = new Packet(PacketType.GAME_STATE);
        statePacket.set("state", gameState.name());
        broadcast(statePacket);

        gameState = GameState.WAITING;
    }

    private void broadcastGameState() {
        Packet statePacket = new Packet(PacketType.GAME_STATE);
        statePacket.set("state", gameState.name());
        statePacket.set("playerCount", players.size());
        broadcast(statePacket);
    }

    public void broadcast(Packet packet) {
        players.values().forEach(p -> p.sendPacket(packet));
    }

    public void broadcast(Packet packet, UUID excludeUuid) {
        players.values().stream()
                .filter(p -> !p.getUuid().equals(excludeUuid))
                .forEach(p -> p.sendPacket(packet));
    }

    public Player getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public Collection<Player> getAllPlayers() {
        return players.values();
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void shutdown() {
        tickScheduler.shutdownNow();
    }
}
