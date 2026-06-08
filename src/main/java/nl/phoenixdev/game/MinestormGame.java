package nl.phoenixdev.game;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.InstanceManager;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.block.Block;
import nl.phoenixdev.command.GamemodeCommand;
import nl.phoenixdev.command.OpCommand;
import nl.phoenixdev.command.StartMurderCommand;
import nl.phoenixdev.listener.MurderMysteryListener;
import nl.phoenixdev.listener.PlayerListener;
import nl.phoenixdev.murdermystery.MurderMap;
import nl.phoenixdev.murdermystery.MurderMysteryGame;

public class MinestormGame {

    private InstanceContainer instance;
    private static final Pos LOBBY_SPAWN = new Pos(0, MurderMap.getGroundY() + 1, 0);

    public void setup() {
        InstanceManager instanceManager = MinecraftServer.getInstanceManager();

        instance = instanceManager.createInstanceContainer();
        instance.setChunkSupplier(LightingChunk::new);
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 1, Block.BEDROCK));

        GlobalEventHandler eventHandler = MinecraftServer.getGlobalEventHandler();

        eventHandler.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            event.setSpawningInstance(instance);
            event.getPlayer().setRespawnPoint(LOBBY_SPAWN);
        });

        MurderMap map = new MurderMap(instance);
        map.generate();

        MurderMysteryGame murderGame = new MurderMysteryGame(instance, map.getSpawnPoints(), map.getCoinSpawnPoints());

        new PlayerListener(instance).register(eventHandler);
        new MurderMysteryListener(murderGame).register(eventHandler);

        MinecraftServer.getCommandManager().register(new OpCommand());
        MinecraftServer.getCommandManager().register(new StartMurderCommand(murderGame));
        MinecraftServer.getCommandManager().register(new GamemodeCommand());
        MinecraftServer.getCommandManager().register(new GamemodeCommand("gms", GameMode.SURVIVAL));
        MinecraftServer.getCommandManager().register(new GamemodeCommand("gmc", GameMode.CREATIVE));
        MinecraftServer.getCommandManager().register(new GamemodeCommand("gma", GameMode.ADVENTURE));
        MinecraftServer.getCommandManager().register(new GamemodeCommand("gmsp", GameMode.SPECTATOR));
    }

    public InstanceContainer getInstance() {
        return instance;
    }
}
