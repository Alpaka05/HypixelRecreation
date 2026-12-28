package net.swofty.type.galatea.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIAgathaShop extends ShopView {
    private static final ShopPrice MOONGLADE_COUPONS = new ItemShopPrice(ItemType.AGATHA_COUPON, 30);

    public GUIAgathaShop() {
        super("Agatha's Shop", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOONGLADE_JEWEL), 1, new ItemShopPrice(ItemType.AGATHA_COUPON, 50)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOONGLADE_TALISMAN), 1, MOONGLADE_COUPONS));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOONGLADE_RING), 1, new CombinedShopPrice(List.of(
                MOONGLADE_COUPONS, new ItemShopPrice(ItemType.MOONGLADE_TALISMAN, 1)))));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MOONGLADE_ARTIFACT), 1, new CombinedShopPrice(List.of(
                MOONGLADE_COUPONS, new ItemShopPrice(ItemType.MOONGLADE_RING, 1)))));
    }
}
