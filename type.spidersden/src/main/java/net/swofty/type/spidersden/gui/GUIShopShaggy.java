package net.swofty.type.spidersden.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIShopShaggy extends ShopView {
    public GUIShopShaggy() {
        super("Shaggy", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.ARACHNE_CRYSTAL), 1, new CombinedShopPrice(List.of(
                new ItemShopPrice(ItemType.ARACHNE_FRAGMENT, 2),
                new ItemShopPrice(ItemType.ENCHANTED_SPIDER_EYE, 16),
                new ItemShopPrice(ItemType.ENCHANTED_STRING, 16)))));
    }
}
