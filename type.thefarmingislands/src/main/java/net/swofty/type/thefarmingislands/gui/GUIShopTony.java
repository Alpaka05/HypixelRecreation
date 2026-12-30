package net.swofty.type.thefarmingislands.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.MinionShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.PeltShopPrice;

import java.util.ArrayList;
import java.util.List;

public class GUIShopTony extends ShopView {
    private static final int SOLD_TIER = 12;
    private static final int PELTS = 75;

    public GUIShopTony() {
        super("Tony's Shop", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.COCOA_BEANS_MINION, new ItemShopPrice(ItemType.ENCHANTED_COOKIE, 16));
        attach(ItemType.PUMPKIN_MINION, new ItemShopPrice(ItemType.ENCHANTED_PUMPKIN, 1024));
        attach(ItemType.CHICKEN_MINION, new ItemShopPrice(ItemType.ENCHANTED_RAW_CHICKEN, 1024));
        attach(ItemType.MUSHROOM_MINION, new ItemShopPrice(ItemType.ENCHANTED_BROWN_MUSHROOM, 512),
                new ItemShopPrice(ItemType.ENCHANTED_RED_MUSHROOM, 512));
        attach(ItemType.CACTUS_MINION, new ItemShopPrice(ItemType.ENCHANTED_CACTUS, 32));
        attach(ItemType.PIG_MINION, new ItemShopPrice(ItemType.ENCHANTED_GRILLED_PORK, 16));
        attach(ItemType.WHEAT_MINION, new ItemShopPrice(ItemType.ENCHANTED_WHEAT, 1024));
        attach(ItemType.COW_MINION, new ItemShopPrice(ItemType.ENCHANTED_LEATHER, 1024));
        attach(ItemType.SUGAR_CANE_MINION, new ItemShopPrice(ItemType.ENCHANTED_SUGAR_CANE, 32));
        attach(ItemType.MELON_MINION, new ItemShopPrice(ItemType.ENCHANTED_MELON_BLOCK, 32));
        attach(ItemType.NETHER_WART_MINION, new ItemShopPrice(ItemType.ENCHANTED_NETHER_WART, 1024));
        attach(ItemType.CARROT_MINION, new ItemShopPrice(ItemType.ENCHANTED_GOLDEN_CARROT, 32));
        attach(ItemType.POTATO_MINION, new ItemShopPrice(ItemType.ENCHANTED_BAKED_POTATO, 32));
        attach(ItemType.SHEEP_MINION, new ItemShopPrice(ItemType.ENCHANTED_COOKED_MUTTON, 16));
        attach(ItemType.RABBIT_MINION, new ItemShopPrice(ItemType.ENCHANTED_COOKED_RABBIT, 16));
    }

    private void attach(ItemType minion, ShopPrice... materials) {
        SkyBlockItem upgraded = new SkyBlockItem(minion);
        upgraded.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(SOLD_TIER, 0));
        List<ShopPrice> price = new ArrayList<>(List.of(new MinionShopPrice(minion, SOLD_TIER - 1), new PeltShopPrice(PELTS)));
        price.addAll(List.of(materials));
        attachItem(ShopItem.Single(upgraded, 1, new CombinedShopPrice(price)));
    }
}
