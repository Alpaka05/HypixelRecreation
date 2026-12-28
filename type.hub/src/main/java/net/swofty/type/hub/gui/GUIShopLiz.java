package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

public class GUIShopLiz extends ShopView {
    public GUIShopLiz() {
        super("Liz", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.GOLDEN_BOUNTY), 1, stonks(20)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.AVARICIOUS_CHALICE), 1, stonks(50)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.GOLDEN_FRAGMENT), 1, stonks(3)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.FRESHLY_MINTED_COINS), 1, stonks(1)));
    }

    private static ItemShopPrice stonks(int amount) {
        return new ItemShopPrice(ItemType.STOCK_OF_STONKS, amount);
    }
}
