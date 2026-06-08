package nl.phoenixdev;

import net.minestom.server.MinecraftServer;
import nl.phoenixdev.game.MinestormGame;

public class Main {

    public static void main(String[] args) {
        MinecraftServer minecraftServer = MinecraftServer.init();

        MinestormGame game = new MinestormGame();
        game.setup();

        minecraftServer.start("0.0.0.0", 25565);
    }
}
