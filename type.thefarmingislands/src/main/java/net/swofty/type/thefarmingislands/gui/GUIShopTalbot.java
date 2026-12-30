package net.swofty.type.thefarmingislands.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.PeltShopPrice;

public class GUIShopTalbot extends ShopView {
    public GUIShopTalbot() {
        super("Talbot's Shop", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.TALBOTS_THEODOLITE, 80);
        attach(ItemType.PELT_BELT, 250);
        attach(ItemType.TRAPPER_CREST, 340);
    }

    private void attach(ItemType item, int pelts) {
        attachItem(ShopItem.Single(new SkyBlockItem(item), 1, new PeltShopPrice(pelts)));
    }
}
