package nl.phoenixdev.murdermystery;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.ItemEntity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.inventory.TransactionOption;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class MurderMysteryGame {

    private static final int BOT_FILL_TARGET = 6;
    private static final int COUNTDOWN_SECONDS = 15;
    private static final String[] BOT_NAMES = {"Alex", "Sam", "Jordan", "Taylor", "Morgan", "Casey", "Riley", "Blake"};

    private final InstanceContainer instance;
    private final List<Pos> spawnPoints;
    private final List<Pos> coinSpawnPoints;
    private final Random random = new Random();

    private final List<Player> players = new ArrayList<>();
    private final Map<Player, Role> playerRoles = new ConcurrentHashMap<>();
    private final List<MurderBot> bots = new ArrayList<>();

    private LivingEntity murdererEntity = null;
    private MurderMysteryState state = MurderMysteryState.WAITING;
    private boolean countdownStarted = false;

    public MurderMysteryGame(InstanceContainer instance, List<Pos> spawnPoints, List<Pos> coinSpawnPoints) {
        this.instance = instance;
        this.spawnPoints = spawnPoints;
        this.coinSpawnPoints = coinSpawnPoints;
    }

    public void onPlayerJoin(Player player) {
        if (state != MurderMysteryState.WAITING) {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(Component.text("Het spel is al bezig. Je kijkt mee als toeschouwer.", NamedTextColor.GRAY));
            return;
        }

        players.add(player);
        player.setGameMode(GameMode.ADVENTURE);
        player.setHealth(20f);
        player.teleport(spawnPoints.get(players.size() % spawnPoints.size()));

        instance.sendMessage(Component.text(player.getUsername() + " heeft zich aangemeld! ("
                + players.size() + " speler(s))", NamedTextColor.GRAY));

        if (!countdownStarted) {
            countdownStarted = true;
            startCountdown();
        }
    }

    public void onPlayerLeave(Player player) {
        players.remove(player);
        playerRoles.remove(player);
        checkWinCondition();
    }

    public void onPlayerDeath(Player player) {
        if (!players.contains(player)) return;

        Role role = playerRoles.getOrDefault(player, Role.INNOCENT);
        player.setGameMode(GameMode.SPECTATOR);

        if (role == Role.DETECTIVE) {
            dropBow(player.getPosition());
        }

        instance.sendMessage(Component.text(player.getUsername() + " is dood!",
                role == Role.MURDERER ? NamedTextColor.RED : NamedTextColor.GRAY));

        checkWinCondition();
    }

    public void onBotDeath(MurderBot bot) {
        if (bot.getRole() == Role.DETECTIVE) {
            dropBow(bot.getPosition());
        }
        instance.sendMessage(Component.text("[BOT] " + bot.getBotName() + " is dood!",
                bot.getRole() == Role.MURDERER ? NamedTextColor.RED : NamedTextColor.GRAY));
        checkWinCondition();
    }

    public void forceStart() {
        if (state == MurderMysteryState.IN_GAME || state == MurderMysteryState.ENDED) return;
        startGame();
    }

    private void startCountdown() {
        state = MurderMysteryState.STARTING;
        AtomicInteger countdown = new AtomicInteger(COUNTDOWN_SECONDS);
        Task[] taskRef = new Task[1];

        taskRef[0] = MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            int remaining = countdown.getAndDecrement();
            if (remaining > 0) {
                if (remaining <= 5 || remaining % 5 == 0) {
                    instance.sendMessage(Component.text("Spel start over " + remaining + " seconden...", NamedTextColor.YELLOW));
                }
            } else {
                taskRef[0].cancel();
                startGame();
            }
        }, TaskSchedule.seconds(1), TaskSchedule.seconds(1));
    }

    private void startGame() {
        state = MurderMysteryState.IN_GAME;

        List<LivingEntity> participants = new ArrayList<>(players);

        int botsNeeded = Math.max(0, BOT_FILL_TARGET - players.size());
        for (int i = 0; i < botsNeeded; i++) {
            MurderBot bot = new MurderBot(BOT_NAMES[i % BOT_NAMES.length]);
            bot.setOnDeathCallback(() -> onBotDeath(bot));
            bots.add(bot);
            participants.add(bot);
        }

        Collections.shuffle(participants);
        assignRoles(participants);

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            player.teleport(spawnPoints.get(i % spawnPoints.size()));
            player.setGameMode(GameMode.SURVIVAL);
            player.setHealth(20f);
        }

        int botIndex = players.size();
        for (MurderBot bot : bots) {
            bot.setInstance(instance, spawnPoints.get(botIndex % spawnPoints.size()));
            botIndex++;
            bot.startAI(this::getNonMurderers, this::getMurderer);
        }

        instance.sendMessage(Component.text("Murder Mystery is begonnen! Wie is de moordenaar?", NamedTextColor.DARK_RED));
        startCoinSpawning();
        startCoinConversion();
    }

    private void assignRoles(List<LivingEntity> shuffled) {
        for (int i = 0; i < shuffled.size(); i++) {
            Role role = i == 0 ? Role.MURDERER : (i == 1 ? Role.DETECTIVE : Role.INNOCENT);
            LivingEntity entity = shuffled.get(i);

            if (entity instanceof Player player) {
                playerRoles.put(player, role);
                switch (role) {
                    case MURDERER -> {
                        murdererEntity = player;
                        player.getInventory().setItemStack(0, ItemStack.of(Material.IRON_SWORD));
                        player.sendMessage(Component.text("Je bent de MOORDENAAR! Vermoord iedereen zonder ontdekt te worden!", NamedTextColor.RED));
                    }
                    case DETECTIVE -> {
                        player.getInventory().setItemStack(0, ItemStack.of(Material.BOW));
                        player.getInventory().setItemStack(1, ItemStack.of(Material.ARROW, 3));
                        player.sendMessage(Component.text("Je bent de DETECTIVE! Schiet de moordenaar neer!", NamedTextColor.AQUA));
                    }
                    case INNOCENT -> player.sendMessage(Component.text("Je bent ONSCHULDIG! Verzamel goud munten om een boog te krijgen.", NamedTextColor.GREEN));
                }
            } else if (entity instanceof MurderBot bot) {
                bot.assignRole(role);
                if (role == Role.MURDERER) murdererEntity = bot;
            }
        }
    }

    private void startCoinSpawning() {
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (state != MurderMysteryState.IN_GAME) return;
            Pos pos = coinSpawnPoints.get(random.nextInt(coinSpawnPoints.size()));
            ItemEntity coin = new ItemEntity(ItemStack.of(Material.GOLD_NUGGET));
            coin.setPickupDelay(Duration.ZERO);
            coin.setInstance(instance, pos);

            MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                if (coin.isActive()) coin.remove();
            }, TaskSchedule.seconds(12), TaskSchedule.stop());
        }, TaskSchedule.seconds(2), TaskSchedule.seconds(2));
    }

    private void startCoinConversion() {
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (state != MurderMysteryState.IN_GAME) return;
            for (Player player : players) {
                if (player.getGameMode() == GameMode.SPECTATOR) continue;
                if (playerRoles.getOrDefault(player, Role.INNOCENT) != Role.INNOCENT) continue;

                int gold = countItem(player, Material.GOLD_NUGGET);
                if (gold >= 10) {
                    player.getInventory().takeItemStack(ItemStack.of(Material.GOLD_NUGGET, 10), TransactionOption.ALL_OR_NOTHING);
                    player.getInventory().addItemStack(ItemStack.of(Material.ARROW, 1));
                    player.sendMessage(Component.text("+1 Pijl! (" + (countItem(player, Material.ARROW)) + " pijlen)", NamedTextColor.YELLOW));

                    if (!hasItem(player, Material.BOW) && countItem(player, Material.ARROW) >= 5) {
                        player.getInventory().addItemStack(ItemStack.of(Material.BOW));
                        player.sendMessage(Component.text("Je bent een HELD! Je hebt een boog gevonden, schiet de moordenaar!", NamedTextColor.GOLD));
                        instance.sendMessage(Component.text(player.getUsername() + " heeft een boog gevonden!", NamedTextColor.GOLD));
                    }
                }
            }
        }, TaskSchedule.seconds(1), TaskSchedule.seconds(1));
    }

    private void dropBow(Pos pos) {
        ItemEntity bow = new ItemEntity(ItemStack.of(Material.BOW));
        bow.setPickupDelay(Duration.ofMillis(500));
        bow.setInstance(instance, pos.add(0, 0.5, 0));

        ItemEntity arrows = new ItemEntity(ItemStack.of(Material.ARROW, 3));
        arrows.setPickupDelay(Duration.ofMillis(500));
        arrows.setInstance(instance, pos.add(0.3, 0.5, 0.3));

        instance.sendMessage(Component.text("De detective is dood! Zijn boog ligt op de grond - pak hem op!", NamedTextColor.GOLD));
    }

    private void checkWinCondition() {
        if (state != MurderMysteryState.IN_GAME) return;

        boolean murdererDead = isMurdererDead();

        if (murdererDead) {
            endGame(false);
            return;
        }

        long aliveNonMurderers = players.stream()
                .filter(p -> p.getGameMode() != GameMode.SPECTATOR)
                .filter(p -> playerRoles.getOrDefault(p, Role.INNOCENT) != Role.MURDERER)
                .count()
                + bots.stream()
                .filter(MurderBot::isAlive)
                .filter(b -> b.getRole() != Role.MURDERER)
                .count();

        if (aliveNonMurderers == 0) {
            endGame(true);
        }
    }

    private void endGame(boolean murdererWon) {
        state = MurderMysteryState.ENDED;
        if (murdererWon) {
            instance.sendMessage(Component.text("De MOORDENAAR heeft gewonnen! Alle onschuldigen zijn vermoord!", NamedTextColor.RED));
        } else {
            instance.sendMessage(Component.text("De ONSCHULDIGEN hebben gewonnen! De moordenaar is dood!", NamedTextColor.GREEN));
        }
    }

    private boolean isMurdererDead() {
        if (murdererEntity == null) return false;
        if (murdererEntity instanceof Player p) return p.getGameMode() == GameMode.SPECTATOR;
        if (murdererEntity instanceof MurderBot bot) return !bot.isAlive();
        return false;
    }

    private List<LivingEntity> getNonMurderers() {
        List<LivingEntity> targets = new ArrayList<>();
        for (Player p : players) {
            if (p.getGameMode() == GameMode.SPECTATOR) continue;
            if (playerRoles.getOrDefault(p, Role.INNOCENT) == Role.MURDERER) continue;
            targets.add(p);
        }
        for (MurderBot bot : bots) {
            if (!bot.isActive() || !bot.isAlive()) continue;
            if (bot.getRole() == Role.MURDERER) continue;
            targets.add(bot);
        }
        return targets;
    }

    private LivingEntity getMurderer() {
        if (isMurdererDead()) return null;
        return murdererEntity;
    }

    private int countItem(Player player, Material material) {
        int count = 0;
        for (ItemStack item : player.getInventory().getItemStacks()) {
            if (item.material() == material) count += item.amount();
        }
        return count;
    }

    private boolean hasItem(Player player, Material material) {
        for (ItemStack item : player.getInventory().getItemStacks()) {
            if (item.material() == material) return true;
        }
        return false;
    }

    public boolean isMurderer(Entity entity) {
        if (entity instanceof Player p) return playerRoles.getOrDefault(p, Role.INNOCENT) == Role.MURDERER;
        if (entity instanceof MurderBot bot) return bot.getRole() == Role.MURDERER;
        return false;
    }

    public Role getPlayerRole(Player player) {
        return playerRoles.getOrDefault(player, Role.INNOCENT);
    }

    public MurderMysteryState getState() { return state; }
}
