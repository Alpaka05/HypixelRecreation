package net.swofty.type.dwarvenmines.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIShopBubu extends ShopView {
    public GUIShopBubu() {
        super("Bubu", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.FRACTURED_MITHRIL_PICKAXE), 1, new CoinShopPrice(10_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.BANDAGED_MITHRIL_PICKAXE), 1, new CombinedShopPrice(List.of(
                new ItemShopPrice(ItemType.FRACTURED_MITHRIL_PICKAXE, 1),
                new ItemShopPrice(ItemType.ENCHANTED_MITHRIL, 2)))));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.RUSTY_TITANIUM_PICKAXE), 1, new CoinShopPrice(50_000)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.BIOFUEL), 1, new CoinShopPrice(20_000)));
    }
}
