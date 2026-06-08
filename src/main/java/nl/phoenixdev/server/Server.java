package nl.phoenixdev.server;

import nl.phoenixdev.game.GameManager;
import nl.phoenixdev.network.ClientHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class Server {

    private static final Logger logger = LoggerFactory.getLogger(Server.class);

    private final int port;
    private final int maxPlayers;
    private final ServerSocket serverSocket;
    private final ExecutorService threadPool;
    private final GameManager gameManager;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public Server(int port, int maxPlayers) throws IOException {
        this.port = port;
        this.maxPlayers = maxPlayers;
        this.serverSocket = new ServerSocket(port);
        this.threadPool = Executors.newCachedThreadPool();
        this.gameManager = new GameManager(maxPlayers);
    }

    public void start() {
        running.set(true);
        logger.info("Minestorm Server gestart op poort {}", port);
        logger.info("Max spelers: {}", maxPlayers);

        Runtime.getRuntime().addShutdownHook(new Thread(this::stop));

        while (running.get()) {
            try {
                Socket clientSocket = serverSocket.accept();

                if (gameManager.getPlayerCount() >= maxPlayers) {
                    logger.warn("Verbinding geweigerd: server vol ({}/{})", gameManager.getPlayerCount(), maxPlayers);
                    clientSocket.close();
                    continue;
                }

                logger.info("Nieuwe verbinding van: {}", clientSocket.getInetAddress().getHostAddress());
                ClientHandler handler = new ClientHandler(clientSocket, gameManager);
                threadPool.submit(handler);

            } catch (IOException e) {
                if (running.get()) {
                    logger.error("Fout bij accepteren van verbinding", e);
                }
            }
        }
    }

    public void stop() {
        if (!running.compareAndSet(true, false)) return;

        logger.info("Server wordt afgesloten...");
        try {
            serverSocket.close();
        } catch (IOException e) {
            logger.error("Fout bij sluiten van server socket", e);
        }
        threadPool.shutdownNow();
        gameManager.shutdown();
        logger.info("Server afgesloten.");
    }

    public boolean isRunning() {
        return running.get();
    }

    public int getPort() {
        return port;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}
