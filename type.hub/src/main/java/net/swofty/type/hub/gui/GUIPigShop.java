package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalShopView;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

public class GUIPigShop extends SeasonalShopView {

    public GUIPigShop() {
        super("Pig Shop");
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.SHINY_ORB, new CoinShopPrice(5_000));
        attachPet(ItemType.PIG_PET, Rarity.COMMON, tokens(64), new ItemShopPrice(ItemType.ENCHANTED_PORK, 32));
        attach(ItemType.SMALL_PIG_EAR, tokens(32), new ItemShopPrice(ItemType.ENCHANTED_PORK, 16));
        attach(ItemType.MEDIUM_PIG_EAR, tokens(64), new ItemShopPrice(ItemType.ENCHANTED_PORK, 32));
        attach(ItemType.LARGE_PIG_EAR, tokens(128), new ItemShopPrice(ItemType.ENCHANTED_PORK, 64));
        attach(ItemType.GIANT_PIG_EAR, tokens(256), new ItemShopPrice(ItemType.ENCHANTED_GRILLED_PORK, 1));
        attach(ItemType.DANTE_RING, new CoinShopPrice(1_000_000), tokens(128));
        attach(ItemType.THE_ART_OF_WAR, new CoinShopPrice(5_000_000), tokens(256),
                new ItemShopPrice(ItemType.ENCHANTED_GRILLED_PORK, 1));
    }

    private static ShopPrice tokens(int amount) {
        return new ItemShopPrice(ItemType.SHINY_SHARD, amount);
    }
}
