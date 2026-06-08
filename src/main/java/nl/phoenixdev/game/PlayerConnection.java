package nl.phoenixdev.game;

import nl.phoenixdev.network.Packet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class PlayerConnection {

    private static final Logger logger = LoggerFactory.getLogger(PlayerConnection.class);

    private final Socket socket;
    private final PrintWriter writer;

    public PlayerConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.writer = new PrintWriter(socket.getOutputStream(), true);
    }

    public synchronized void sendPacket(Packet packet) {
        if (socket.isClosed()) return;
        writer.println(packet.toJson());
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            logger.error("Fout bij sluiten van verbinding", e);
        }
    }

    public boolean isConnected() {
        return !socket.isClosed() && socket.isConnected();
    }

    public String getAddress() {
        return socket.getInetAddress().getHostAddress();
    }
}
