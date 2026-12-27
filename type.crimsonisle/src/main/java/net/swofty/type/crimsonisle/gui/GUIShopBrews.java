package net.swofty.type.crimsonisle.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopBrews extends ShopView {
    public GUIShopBrews(String merchant) {
        super(merchant, DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.BLACK_COFFEE), 1, new CoinShopPrice(50_000)));
    }
}
