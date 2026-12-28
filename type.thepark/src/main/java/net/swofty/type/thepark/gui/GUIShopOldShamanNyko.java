package net.swofty.type.thepark.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopOldShamanNyko extends ShopView {
    public GUIShopOldShamanNyko() {
        super("Old Shaman Nyko", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        SkyBlockItem trueProtection = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        trueProtection.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.TRUE_PROTECTION, 1));
        attachItem(ShopItem.Single(trueProtection, 1, new CoinShopPrice(900_000)));
    }
}
