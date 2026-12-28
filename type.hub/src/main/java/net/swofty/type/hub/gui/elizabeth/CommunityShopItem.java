package net.swofty.type.hub.gui.elizabeth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIBitsConfirmBuy;
import net.swofty.type.skyblockgeneric.community.CommunityShop;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public class CommunityShopItem {
    private ItemType itemType;
    private int price;
    private int amount;

    /**
     * Stacking enchants are listed as items of their own but sold as books that can be applied.
     */
    public SkyBlockItem createItem() {
        SkyBlockItem item = Arrays.stream(EnchantmentType.values())
                .filter(enchantment -> enchantment.name().equals(itemType.name()))
                .findFirst()
                .map(enchantment -> {
                    SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
                    book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment, 1));
                    return book;
                })
                .orElseGet(() -> new SkyBlockItem(itemType));
        item.setAmount(amount);
        return item;
    }

    public ItemStack.Builder display() {
        return ItemStacks.appendLore(new NonPlayerItemUpdater(createItem()).getUpdatedItem().amount(amount), """
                \s
                <7>Cost
                <b>{:,} Bits
                <r>\s
                <e>Click to trade!""", price);
    }

    public void click(SkyBlockPlayer player, HypixelInventoryGUI shop) {
        if (player.getBits() < price) {
            player.sendMessage("<c>You don't have enough Bits to buy that!");
            return;
        }
        if (player.getToggles().get(DatapointToggles.Toggles.ToggleType.PURCHASE_CONFIRMATION_BITS)) {
            new GUIBitsConfirmBuy(this).open(player);
            return;
        }
        buy(player);
        shop.open(player);
    }

    public void buy(SkyBlockPlayer player) {
        if (!CommunityShop.spendBits(player, price)) {
            player.sendMessage("<c>You don't have enough Bits to buy that!");
            return;
        }
        player.addAndUpdateItem(createItem());
    }
}
