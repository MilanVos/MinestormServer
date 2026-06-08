package nl.phoenixdev.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.entity.Player;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

public class ShopInventory {

    private static final ShopItem[] ITEMS = ShopItem.values();

    public static void open(Player player) {
        Inventory inv = new Inventory(InventoryType.CHEST_6_ROW,
                Component.text("✦ Bedwars Shop ✦", NamedTextColor.GOLD));

        fillBackground(inv);
        addSectionLabel(inv, 0,  Material.IRON_INGOT,  "IJzer items");
        addSectionLabel(inv, 18, Material.GOLD_INGOT,  "Goud items");
        addSectionLabel(inv, 27, Material.DIAMOND,     "Diamant items");
        addSectionLabel(inv, 45, Material.EMERALD,     "Smaragd items");

        int ironSlot    = 1;
        int goldSlot    = 19;
        int diamondSlot = 28;
        int emeraldSlot = 46;

        for (ShopItem shopItem : ITEMS) {
            int slot;
            if      (shopItem.costMaterial == Material.IRON_INGOT) slot = ironSlot++;
            else if (shopItem.costMaterial == Material.GOLD_INGOT)  slot = goldSlot++;
            else if (shopItem.costMaterial == Material.DIAMOND)      slot = diamondSlot++;
            else                                                      slot = emeraldSlot++;

            inv.setItemStack(slot, buildDisplayItem(shopItem));
        }

        inv.addInventoryCondition((p, slot, clickType, result) -> {
            result.setCancel(true);
            ItemStack clicked = inv.getItemStack(slot);
            if (clicked.isAir()) return;

            ShopItem shopItem = findBySlot(inv, slot);
            if (shopItem == null) return;

            tryPurchase(p, shopItem);
        });

        player.openInventory(inv);
    }

    private static ItemStack buildDisplayItem(ShopItem shopItem) {
        String costName = friendlyName(shopItem.costMaterial);
        return ItemStack.builder(shopItem.rewardMaterial)
                .amount(shopItem.rewardAmount)
                .customName(Component.text(friendlyName(shopItem.rewardMaterial), NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false))
                .lore(Component.text("Kosten: " + shopItem.costAmount + "x " + costName,
                        NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .build();
    }

    private static void tryPurchase(Player player, ShopItem shopItem) {
        int inInventory = countMaterial(player, shopItem.costMaterial);
        if (inInventory < shopItem.costAmount) {
            player.sendMessage(Component.text(
                    "Niet genoeg " + friendlyName(shopItem.costMaterial) +
                    "! Je hebt " + inInventory + "/" + shopItem.costAmount + ".",
                    NamedTextColor.RED));
            return;
        }

        removeMaterial(player, shopItem.costMaterial, shopItem.costAmount);
        player.getInventory().addItemStack(
                ItemStack.of(shopItem.rewardMaterial, shopItem.rewardAmount));
        player.sendMessage(Component.text(
                "Gekocht: " + friendlyName(shopItem.rewardMaterial) + "!", NamedTextColor.GREEN));
    }

    private static int countMaterial(Player player, Material material) {
        int count = 0;
        for (ItemStack item : player.getInventory().getItemStacks()) {
            if (item.material() == material) count += item.amount();
        }
        return count;
    }

    private static void removeMaterial(Player player, Material material, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getItemStacks();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (item.material() != material) continue;
            int remove = Math.min(item.amount(), remaining);
            remaining -= remove;
            player.getInventory().setItemStack(i,
                    item.amount() == remove ? ItemStack.AIR : item.withAmount(item.amount() - remove));
        }
    }

    private static ShopItem findBySlot(Inventory inv, int slot) {
        int ironSlot    = 1;
        int goldSlot    = 19;
        int diamondSlot = 28;
        int emeraldSlot = 46;

        for (ShopItem shopItem : ITEMS) {
            int s;
            if      (shopItem.costMaterial == Material.IRON_INGOT) s = ironSlot++;
            else if (shopItem.costMaterial == Material.GOLD_INGOT)  s = goldSlot++;
            else if (shopItem.costMaterial == Material.DIAMOND)      s = diamondSlot++;
            else                                                      s = emeraldSlot++;

            if (s == slot) return shopItem;
        }
        return null;
    }

    private static void fillBackground(Inventory inv) {
        ItemStack filler = ItemStack.builder(Material.GRAY_STAINED_GLASS_PANE)
                .customName(Component.text(" ").decoration(TextDecoration.ITALIC, false))
                .build();
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItemStack(i, filler);
        }
    }

    private static void addSectionLabel(Inventory inv, int slot, Material material, String label) {
        inv.setItemStack(slot, ItemStack.builder(material)
                .customName(Component.text("── " + label + " ──", NamedTextColor.WHITE)
                        .decoration(TextDecoration.ITALIC, false)
                        .decoration(TextDecoration.BOLD, true))
                .build());
    }

    private static String friendlyName(Material material) {
        String raw = material.name().toLowerCase().replace("_", " ");
        return Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
    }
}
