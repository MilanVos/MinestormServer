package nl.phoenixdev.shop;

import net.minestom.server.item.Material;

public enum ShopItem {

    WOODEN_SWORD  (Material.IRON_INGOT,   4,  Material.WOODEN_SWORD,   1),
    STONE_SWORD   (Material.IRON_INGOT,  10,  Material.STONE_SWORD,    1),
    BOW           (Material.IRON_INGOT,  12,  Material.BOW,            1),
    ARROW_8       (Material.IRON_INGOT,   4,  Material.ARROW,          8),
    CHAIN_BOOTS   (Material.IRON_INGOT,   6,  Material.CHAINMAIL_BOOTS,    1),
    CHAIN_LEGS    (Material.IRON_INGOT,  10,  Material.CHAINMAIL_LEGGINGS, 1),
    CHAIN_CHEST   (Material.IRON_INGOT,  14,  Material.CHAINMAIL_CHESTPLATE, 1),

    IRON_SWORD    (Material.GOLD_INGOT,   3,  Material.IRON_SWORD,     1),
    IRON_BOOTS    (Material.GOLD_INGOT,   4,  Material.IRON_BOOTS,     1),
    IRON_LEGS     (Material.GOLD_INGOT,   6,  Material.IRON_LEGGINGS,  1),
    IRON_CHEST    (Material.GOLD_INGOT,   9,  Material.IRON_CHESTPLATE, 1),
    GOLDEN_APPLE  (Material.GOLD_INGOT,   4,  Material.GOLDEN_APPLE,   1),

    DIAMOND_SWORD (Material.DIAMOND,      2,  Material.DIAMOND_SWORD,  1),
    DIAMOND_BOOTS (Material.DIAMOND,      3,  Material.DIAMOND_BOOTS,  1),
    DIAMOND_LEGS  (Material.DIAMOND,      4,  Material.DIAMOND_LEGGINGS, 1),
    DIAMOND_CHEST (Material.DIAMOND,      6,  Material.DIAMOND_CHESTPLATE, 1),

    ENC_GOLDEN_APPLE(Material.EMERALD,    1,  Material.ENCHANTED_GOLDEN_APPLE, 1),
    SPEED_POTION  (Material.EMERALD,      2,  Material.POTION,         1),
    ENDER_PEARL   (Material.EMERALD,      4,  Material.ENDER_PEARL,    1);

    public final Material costMaterial;
    public final int costAmount;
    public final Material rewardMaterial;
    public final int rewardAmount;

    ShopItem(Material costMaterial, int costAmount, Material rewardMaterial, int rewardAmount) {
        this.costMaterial = costMaterial;
        this.costAmount = costAmount;
        this.rewardMaterial = rewardMaterial;
        this.rewardAmount = rewardAmount;
    }
}
