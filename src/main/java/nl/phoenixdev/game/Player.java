package nl.phoenixdev.game;

import nl.phoenixdev.network.Packet;

import java.util.UUID;

public class Player {

    private final UUID uuid;
    private final String username;
    private double x;
    private double y;
    private int health;
    private int score;
    private boolean alive;
    private final PlayerConnection connection;

    public Player(String username, PlayerConnection connection) {
        this.uuid = UUID.randomUUID();
        this.username = username;
        this.connection = connection;
        this.x = 0;
        this.y = 0;
        this.health = 100;
        this.score = 0;
        this.alive = true;
    }

    public void sendPacket(Packet packet) {
        connection.sendPacket(packet);
    }

    public void disconnect() {
        connection.close();
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getUsername() {
        return username;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(100, health));
        if (this.health == 0) {
            this.alive = false;
        }
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    @Override
    public String toString() {
        return "Player{username='" + username + "', uuid=" + uuid + "}";
    }
}
