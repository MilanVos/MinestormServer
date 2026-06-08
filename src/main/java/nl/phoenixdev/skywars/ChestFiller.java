package nl.phoenixdev.skywars;

import net.kyori.adventure.text.Component;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class ChestFiller {

    public enum Tier { NORMAL, CENTER }

    private static final Random RANDOM = new Random();

    public static Inventory createInventory(Tier tier) {
        Inventory inv = new Inventory(InventoryType.CHEST_3_ROW, Component.text("Chest"));
        List<ItemStack> loot = tier == Tier.CENTER ? centerLoot() : normalLoot();

        Set<Integer> usedSlots = new HashSet<>();
        for (ItemStack item : loot) {
            int slot;
            do { slot = RANDOM.nextInt(27); } while (usedSlots.contains(slot));
            usedSlots.add(slot);
            inv.setItemStack(slot, item);
        }
        return inv;
    }

    private static List<ItemStack> normalLoot() {
        List<ItemStack> items = new ArrayList<>();
        items.add(ItemStack.of(Material.BREAD, 3 + RANDOM.nextInt(5)));
        items.add(ItemStack.of(Material.OAK_PLANKS, 8 + RANDOM.nextInt(8)));
        items.add(pick(Material.WOODEN_SWORD, Material.STONE_SWORD));
        items.add(pick(Material.LEATHER_HELMET, Material.CHAINMAIL_HELMET));
        items.add(pick(Material.LEATHER_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE));
        items.add(ItemStack.of(Material.ARROW, 4 + RANDOM.nextInt(6)));
        if (RANDOM.nextBoolean()) items.add(ItemStack.of(Material.BOW, 1));
        if (RANDOM.nextBoolean()) items.add(ItemStack.of(Material.COBBLESTONE, 16));
        if (RANDOM.nextBoolean()) items.add(ItemStack.of(Material.GOLDEN_APPLE, 1));
        return items;
    }

    private static List<ItemStack> centerLoot() {
        List<ItemStack> items = new ArrayList<>();
        items.add(pick(Material.IRON_SWORD, Material.DIAMOND_SWORD));
        items.add(pick(Material.IRON_CHESTPLATE, Material.DIAMOND_CHESTPLATE));
        items.add(pick(Material.IRON_HELMET, Material.DIAMOND_HELMET));
        items.add(pick(Material.IRON_LEGGINGS, Material.DIAMOND_LEGGINGS));
        items.add(pick(Material.IRON_BOOTS, Material.DIAMOND_BOOTS));
        items.add(ItemStack.of(Material.GOLDEN_APPLE, 1 + RANDOM.nextInt(3)));
        items.add(ItemStack.of(Material.ARROW, 16 + RANDOM.nextInt(16)));
        items.add(ItemStack.of(Material.BOW, 1));
        items.add(ItemStack.of(Material.ENDER_PEARL, 2 + RANDOM.nextInt(3)));
        items.add(ItemStack.of(Material.COBBLESTONE, 32));
        return items;
    }

    private static ItemStack pick(Material... materials) {
        return ItemStack.of(materials[RANDOM.nextInt(materials.length)], 1);
    }
}
