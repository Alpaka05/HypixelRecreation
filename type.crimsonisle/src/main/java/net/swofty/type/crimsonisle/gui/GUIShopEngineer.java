package net.swofty.type.crimsonisle.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopEngineer extends ShopView {
    public GUIShopEngineer(String merchant) {
        super(merchant, SINGLE_SLOT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOODY_GRAPPLESHOT), 1, new CoinShopPrice(3_700_000)));
    }
}
