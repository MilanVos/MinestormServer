package nl.phoenixdev.network;

import nl.phoenixdev.game.GameManager;
import nl.phoenixdev.game.Player;
import nl.phoenixdev.game.PlayerConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.UUID;

public class ClientHandler implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);
    private static final int HANDSHAKE_TIMEOUT_MS = 5000;

    private final Socket socket;
    private final GameManager gameManager;
    private Player player;
    private UUID playerUuid;

    public ClientHandler(Socket socket, GameManager gameManager) {
        this.socket = socket;
        this.gameManager = gameManager;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            socket.setSoTimeout(HANDSHAKE_TIMEOUT_MS);

            if (!performHandshake(reader)) {
                logger.warn("Handshake mislukt voor {}", socket.getInetAddress().getHostAddress());
                socket.close();
                return;
            }

            socket.setSoTimeout(0);

            String line;
            while ((line = reader.readLine()) != null) {
                handleLine(line);
            }

        } catch (IOException e) {
            if (!socket.isClosed()) {
                logger.warn("Verbinding verbroken: {}", e.getMessage());
            }
        } finally {
            cleanup();
        }
    }

    private boolean performHandshake(BufferedReader reader) throws IOException {
        PlayerConnection connection = new PlayerConnection(socket);

        Packet handshakeRequest = new Packet(PacketType.HANDSHAKE);
        handshakeRequest.set("version", "1.0");
        handshakeRequest.set("message", "Welkom bij Minestorm!");
        connection.sendPacket(handshakeRequest);

        String line = reader.readLine();
        if (line == null) return false;

        Packet loginPacket = Packet.fromJson(line);
        if (loginPacket.getType() != PacketType.LOGIN) return false;

        String username = loginPacket.getString("username");
        if (username == null || username.isBlank() || username.length() > 16) {
            Packet failure = new Packet(PacketType.LOGIN_FAILURE);
            failure.set("reason", "Ongeldige gebruikersnaam.");
            connection.sendPacket(failure);
            return false;
        }

        this.player = new Player(username, connection);
        this.playerUuid = player.getUuid();

        if (!gameManager.addPlayer(player)) {
            Packet failure = new Packet(PacketType.LOGIN_FAILURE);
            failure.set("reason", "Server is vol.");
            connection.sendPacket(failure);
            return false;
        }

        Packet success = new Packet(PacketType.LOGIN_SUCCESS);
        success.set("uuid", playerUuid.toString());
        success.set("username", username);
        success.set("playerCount", gameManager.getPlayerCount());
        success.set("maxPlayers", gameManager.getMaxPlayers());
        player.sendPacket(success);

        logger.info("{} ({}) succesvol ingelogd", username, playerUuid);
        return true;
    }

    private void handleLine(String line) {
        try {
            Packet packet = Packet.fromJson(line);
            switch (packet.getType()) {
                case PING -> {
                    Packet pong = new Packet(PacketType.PONG);
                    player.sendPacket(pong);
                }
                case PLAYER_MOVE -> {
                    double x = packet.getDouble("x");
                    double y = packet.getDouble("y");
                    gameManager.handlePlayerMove(playerUuid, x, y);
                }
                case PLAYER_ACTION -> {
                    String action = packet.getString("action");
                    if (action != null) {
                        gameManager.handlePlayerAction(playerUuid, action);
                    }
                }
                case CHAT -> {
                    String message = packet.getString("message");
                    if (message != null && !message.isBlank()) {
                        gameManager.broadcastChat(player.getUsername(), message);
                    }
                }
                case DISCONNECT -> cleanup();
                default -> logger.warn("Onbekend packet type ontvangen: {}", packet.getType());
            }
        } catch (Exception e) {
            logger.warn("Fout bij verwerken van packet: {}", e.getMessage());
        }
    }

    private void cleanup() {
        if (playerUuid != null) {
            gameManager.removePlayer(playerUuid);
            playerUuid = null;
        }
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.error("Fout bij sluiten socket", e);
        }
    }
}
