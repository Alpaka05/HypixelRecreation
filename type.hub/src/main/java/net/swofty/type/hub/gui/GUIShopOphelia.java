package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopOphelia extends ShopView {
    public GUIShopOphelia() {
        super("Ophelia", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DARK_GOGGLES), 1, new CoinShopPrice(80_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MENDER_HELMET), 1, new CoinShopPrice(80_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.STONE_CHESTPLATE), 1, new CoinShopPrice(80_000)));
    }
}
