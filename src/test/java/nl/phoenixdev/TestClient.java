package nl.phoenixdev;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TestClient {

    private static final Gson GSON = new Gson();

    public static void main(String[] args) throws IOException {
        String host = "localhost";
        int port = 25565;
        String username = "TestSpeler";

        System.out.println("Verbinden met " + host + ":" + port + "...");

        try (Socket socket = new Socket(host, port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Verbonden!");

            Thread listenerThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        JsonObject packet = GSON.fromJson(line, JsonObject.class);
                        String type = packet.get("type").getAsString();
                        JsonObject data = packet.getAsJsonObject("data");
                        System.out.println("[ONTVANGEN] " + type + " -> " + data);
                    }
                } catch (IOException e) {
                    System.out.println("Verbinding verbroken.");
                }
            });
            listenerThread.setDaemon(true);
            listenerThread.start();

            Thread.sleep(500);

            writer.println(buildPacket("LOGIN", "username", username));
            System.out.println("Ingelogd als: " + username);
            System.out.println("Commando's: chat <bericht> | move <x> <y> | action <actie> | ping | quit");
            System.out.println("---");

            while (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) continue;

                String[] parts = input.split(" ", 3);
                String cmd = parts[0].toLowerCase();

                switch (cmd) {
                    case "chat" -> {
                        if (parts.length < 2) { System.out.println("Gebruik: chat <bericht>"); continue; }
                        writer.println(buildPacket("CHAT", "message", parts[1] + (parts.length > 2 ? " " + parts[2] : "")));
                    }
                    case "move" -> {
                        if (parts.length < 3) { System.out.println("Gebruik: move <x> <y>"); continue; }
                        JsonObject data = new JsonObject();
                        data.addProperty("x", Double.parseDouble(parts[1]));
                        data.addProperty("y", Double.parseDouble(parts[2]));
                        writer.println(buildPacketRaw("PLAYER_MOVE", data));
                    }
                    case "action" -> {
                        if (parts.length < 2) { System.out.println("Gebruik: action <actie>"); continue; }
                        writer.println(buildPacket("PLAYER_ACTION", "action", parts[1]));
                    }
                    case "ping" -> writer.println(buildPacket("PING"));
                    case "quit" -> {
                        writer.println(buildPacket("DISCONNECT"));
                        System.out.println("Verbinding verbroken.");
                        return;
                    }
                    default -> System.out.println("Onbekend commando: " + cmd);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String buildPacket(String type) {
        JsonObject packet = new JsonObject();
        packet.addProperty("type", type);
        packet.add("data", new JsonObject());
        return GSON.toJson(packet);
    }

    private static String buildPacket(String type, String key, String value) {
        JsonObject data = new JsonObject();
        data.addProperty(key, value);
        return buildPacketRaw(type, data);
    }

    private static String buildPacketRaw(String type, JsonObject data) {
        JsonObject packet = new JsonObject();
        packet.addProperty("type", type);
        packet.add("data", data);
        return GSON.toJson(packet);
    }
}
