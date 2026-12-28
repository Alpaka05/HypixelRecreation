package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIShopOphelia extends ShopView {
    public GUIShopOphelia() {
        super("Ophelia", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.CLEAVER), 1, new CoinShopPrice(8_000)));
        attachUpgrade(ItemType.SUPER_CLEAVER, ItemType.CLEAVER, 80_000);
        attachUpgrade(ItemType.HYPER_CLEAVER, ItemType.SUPER_CLEAVER, 800_000);
        attachUpgrade(ItemType.GIANT_CLEAVER, ItemType.HYPER_CLEAVER, 5_000_000);
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.UNDEAD_BOW), 1, new CoinShopPrice(80_000)));
        attachUpgrade(ItemType.SUPER_UNDEAD_BOW, ItemType.UNDEAD_BOW, 800_000);
        attachUpgrade(ItemType.DEATH_BOW, ItemType.SUPER_UNDEAD_BOW, 5_000_000);
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.FLINT_ARROW), 1, new CoinShopPrice(5)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.SUPERBOOM_TNT), 1, new CoinShopPrice(3_000)));
    }

    private void attachUpgrade(ItemType item, ItemType previous, int coins) {
        attachItem(ShopItem.Single(new SkyBlockItem(item), 1, new CombinedShopPrice(List.of(
                new CoinShopPrice(coins),
                new ItemShopPrice(previous, 1)))));
    }
}
