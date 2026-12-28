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

        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.SHARPNESS), 1, new CoinShopPrice(30)));
        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.SCAVENGER), 1, new CoinShopPrice(40)));
        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.PROTECTION), 1, new CoinShopPrice(20)));
        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.EFFICIENCY), 1, new CoinShopPrice(20)));
        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.BANE_OF_ARTHROPODS), 1, new CoinShopPrice(20)));
        attachItem(ShopItem.Single(enchantedBook(EnchantmentType.SMITE), 1, new CoinShopPrice(20)));
    }

    private static SkyBlockItem enchantedBook(EnchantmentType type) {
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, 1));
        return book;
    }
}
