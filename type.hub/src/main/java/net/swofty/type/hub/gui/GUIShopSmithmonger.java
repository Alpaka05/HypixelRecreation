package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopSmithmonger extends ShopView {

    public GUIShopSmithmonger() {
        super("Smithmonger", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOIL_LOG), 1, new CoinShopPrice(50_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DIRT_BOTTLE), 1, new CoinShopPrice(100_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.TOIL_LOG), 1, new CoinShopPrice(1_000_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.REFINED_AMBER), 1, new CoinShopPrice(1_000_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.BLESSED_FRUIT), 1, new CoinShopPrice(1_000_000)));
    }
}
