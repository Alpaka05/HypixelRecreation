package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopFishMerchant extends ShopView {
    public GUIShopFishMerchant() {
        super("Fishing Merchant", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        sell(ItemType.ANGLER_HELMET, 100);
        sell(ItemType.ANGLER_CHESTPLATE, 100);
        sell(ItemType.ANGLER_LEGGINGS, 100);
        sell(ItemType.ANGLER_BOOTS, 100);

        SkyBlockItem sword = new SkyBlockItem(ItemType.DIAMOND_SWORD);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.IMPALING, 5));
        attachItem(ShopItem.Single(sword, 1, new CoinShopPrice(50)));

        sell(ItemType.FISHING_ROD, 50);
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.MINNOW_BAIT), 1, new CoinShopPrice(15)));
        sell(ItemType.ANGLER_NECKLACE, 100);
        sell(ItemType.ANGLER_CLOAK, 100);
        sell(ItemType.ANGLER_BRACELET, 100);
        sell(ItemType.ANGLER_BELT, 100);
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.RAW_FISH), 1, new CoinShopPrice(10)));
    }

    private void sell(ItemType type, int coins) {
        attachItem(ShopItem.Single(new SkyBlockItem(type), 1, new CoinShopPrice(coins)));
    }
}
