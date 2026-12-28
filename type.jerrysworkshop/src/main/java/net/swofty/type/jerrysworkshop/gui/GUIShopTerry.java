package net.swofty.type.jerrysworkshop.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIShopTerry extends ShopView {

    public GUIShopTerry() {
        super("Terry", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.SALT_CUBE), 1, new ItemShopPrice(ItemType.ICE_HUNK, 64)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.RUSTY_ANCHOR), 1, new ItemShopPrice(ItemType.BLUE_ICE_HUNK, 64)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.TERRY_SNOWGLOBE), 1, new CombinedShopPrice(List.of(
                new ItemShopPrice(ItemType.ICE_HUNK, 32), new ItemShopPrice(ItemType.BLUE_ICE_HUNK, 8)))));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.FROZEN_BAUBLE), 1, new CombinedShopPrice(List.of(
                new ItemShopPrice(ItemType.ICE_HUNK, 64), new ItemShopPrice(ItemType.BLUE_ICE_HUNK, 32)))));
    }
}
