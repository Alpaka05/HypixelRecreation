package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopShifty extends ShopView {

    public GUIShopShifty() {
        super("Shifty", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.TUTTI_FRUTTI_POISON), 1, new CoinShopPrice(1000)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.DR_PAPER), 1, new CoinShopPrice(4000)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.SLAYER_ENERGY_DRINK), 1, new CoinShopPrice(10000)));
    }
}
