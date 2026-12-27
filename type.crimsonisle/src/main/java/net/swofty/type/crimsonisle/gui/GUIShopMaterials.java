package net.swofty.type.crimsonisle.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopMaterials extends ShopView {
    private final ItemType townBlock;

    public GUIShopMaterials(String merchant, ItemType townBlock) {
        super(merchant, DEFAULT);
        this.townBlock = townBlock;
    }

    @Override
    public void initializeShopItems() {
        attach(townBlock, 20);
        attach(ItemType.BLAZE_ROD, 50);
        attach(ItemType.MAGMA_CREAM, 20);
        attach(ItemType.QUARTZ, 50);
        attach(ItemType.NETHER_WART, 25);
        attach(ItemType.GHAST_TEAR, 200);
    }

    private void attach(ItemType type, double coins) {
        attachItem(ShopItem.Stackable(new SkyBlockItem(type), 1, new CoinShopPrice(coins)));
    }
}
