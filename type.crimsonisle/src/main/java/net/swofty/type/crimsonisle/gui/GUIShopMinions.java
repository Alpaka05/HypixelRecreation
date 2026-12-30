package net.swofty.type.crimsonisle.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.MinionShopPrice;

import java.util.List;

public class GUIShopMinions extends ShopView {
    private static final int SOLD_TIER = 12;
    private static final double UPGRADE_COST = 2_000_000;

    public GUIShopMinions(String merchant) {
        super(merchant, DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.GHAST_MINION, ItemType.SILVER_FANG, 1024);
        attach(ItemType.QUARTZ_MINION, ItemType.ENCHANTED_QUARTZ_BLOCK, 16);
        attach(ItemType.GLOWSTONE_MINION, ItemType.ENCHANTED_GLOWSTONE, 32);
        attach(ItemType.BLAZE_MINION, ItemType.ENCHANTED_BLAZE_ROD, 16);
        attach(ItemType.MAGMA_CUBE_MINION, ItemType.ENCHANTED_MAGMA_CREAM, 1024);
    }

    private void attach(ItemType minion, ItemType material, int amount) {
        SkyBlockItem upgraded = new SkyBlockItem(minion);
        upgraded.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(SOLD_TIER, 0));
        attachItem(ShopItem.Single(upgraded, 1, new CombinedShopPrice(List.of(
                new MinionShopPrice(minion, SOLD_TIER - 1),
                new ItemShopPrice(material, amount),
                new CoinShopPrice(UPGRADE_COST)
        ))));
    }
}
