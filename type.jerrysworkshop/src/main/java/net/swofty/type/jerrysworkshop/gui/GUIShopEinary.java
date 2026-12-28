package net.swofty.type.jerrysworkshop.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalShopView;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.NorthStarShopPrice;

public class GUIShopEinary extends SeasonalShopView {

    public GUIShopEinary() {
        super("Einary");
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.WHITE_GIFT_TALISMAN, new NorthStarShopPrice(20));
        attachUpgrade(ItemType.GREEN_GIFT_TALISMAN, ItemType.WHITE_GIFT_TALISMAN, new NorthStarShopPrice(40));
        attachUpgrade(ItemType.BLUE_GIFT_TALISMAN, ItemType.GREEN_GIFT_TALISMAN, new NorthStarShopPrice(60));
        attachUpgrade(ItemType.PURPLE_GIFT_TALISMAN, ItemType.BLUE_GIFT_TALISMAN, new NorthStarShopPrice(100));
        attachUpgrade(ItemType.GOLD_GIFT_TALISMAN, ItemType.PURPLE_GIFT_TALISMAN,
                new NorthStarShopPrice(200), new ItemShopPrice(ItemType.GOLD_GIFT, 1));
        attachPet(ItemType.REINDEER_PET, Rarity.LEGENDARY, new NorthStarShopPrice(60));
        attach(new SkyBlockEnchantment(EnchantmentType.SCAVENGER, 4).asBook(), new NorthStarShopPrice(10));
    }
}
