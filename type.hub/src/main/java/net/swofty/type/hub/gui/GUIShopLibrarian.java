package net.swofty.type.hub.gui;

import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopLibrarian extends ShopView {
    public GUIShopLibrarian() {
        super("Librarian", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Stackable(new SkyBlockItem(Material.EXPERIENCE_BOTTLE), 1, new CoinShopPrice(30)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.BOOK), 1, new CoinShopPrice(20)));

        attachItem(book(EnchantmentType.SHARPNESS, 30));
        attachItem(book(EnchantmentType.SCAVENGER, 40));
        attachItem(book(EnchantmentType.PROTECTION, 20));
        attachItem(book(EnchantmentType.FIRE_PROTECTION, 30));
        attachItem(book(EnchantmentType.PROJECTILE_PROTECTION, 25));
        attachItem(book(EnchantmentType.BANE_OF_ARTHROPODS, 20));
        attachItem(book(EnchantmentType.SMITE, 20));
        attachItem(book(EnchantmentType.EFFICIENCY, 30));
    }

    private static ShopItem book(EnchantmentType enchantment, int price) {
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment, 1));
        return ShopItem.Single(book, 1, new CoinShopPrice(price));
    }
}
