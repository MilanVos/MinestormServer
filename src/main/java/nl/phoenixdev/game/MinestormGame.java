package nl.phoenixdev.game;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.InstanceManager;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.TeamsPacket;
import nl.phoenixdev.listener.PlayerListener;

public class MinestormGame {

    private InstanceContainer instance;
    private static final Pos SPAWN = new Pos(0, 65, 0);

    public void setup() {
        InstanceManager instanceManager = MinecraftServer.getInstanceManager();

        instance = instanceManager.createInstanceContainer();
        instance.setChunkSupplier(LightingChunk::new);
        instance.setGenerator(unit -> {
            unit.modifier().fillHeight(0, 64, Block.GRASS_BLOCK);
            unit.modifier().fillHeight(1, 63, Block.DIRT);
            unit.modifier().fillHeight(0, 1, Block.BEDROCK);
        });

        GlobalEventHandler eventHandler = MinecraftServer.getGlobalEventHandler();

        eventHandler.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            event.setSpawningInstance(instance);
            event.getPlayer().setRespawnPoint(SPAWN);
        });

        eventHandler.addListener(PlayerSpawnEvent.class, event -> {
            event.getPlayer().setGameMode(GameMode.SURVIVAL);
        });

        new PlayerListener(instance).register(eventHandler);
    }

    public InstanceContainer getInstance() {
        return instance;
    }
}
