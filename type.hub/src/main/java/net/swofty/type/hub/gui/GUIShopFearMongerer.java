package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.potion.BrewingRecipes;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalShopView;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

public class GUIShopFearMongerer extends SeasonalShopView {

    public GUIShopFearMongerer() {
        super("Fear Mongerer");
    }

    @Override
    public void initializeShopItems() {
        attach(potion(PotionEffectType.SPIRIT), green(1));
        attach(ItemType.CANDY_TALISMAN, green(16));
        attach(potion(PotionEffectType.MAGIC_FIND), green(10));
        attachUpgrade(ItemType.BAT_RING, ItemType.BAT_TALISMAN, green(64));
        attachUpgrade(ItemType.CANDY_RING, ItemType.CANDY_TALISMAN, green(64));
        attach(ItemType.BAT_FIREWORK, green(100));
        attachUpgrade(ItemType.INTIMIDATION_RING, ItemType.INTIMIDATION_TALISMAN, green(100));
        attach(new SkyBlockEnchantment(EnchantmentType.SUGAR_RUSH, 1).asBook(), new CoinShopPrice(250_000), green(64));
        attach(ItemType.HORSEMAN_CANDLE, purple(32));
        attachUpgrade(ItemType.CANDY_ARTIFACT, ItemType.CANDY_RING, purple(32));
        attach(ItemType.SPOOKY_HELMET, purple(64));
        attach(ItemType.SPOOKY_CHESTPLATE, purple(64));
        attach(ItemType.SPOOKY_LEGGINGS, purple(64));
        attach(ItemType.SPOOKY_BOOTS, purple(64));
        attachUpgrade(ItemType.BAT_ARTIFACT, ItemType.BAT_RING, purple(64));
        attachUpgrade(ItemType.INTIMIDATION_ARTIFACT, ItemType.INTIMIDATION_RING, purple(100));
        attach(new SkyBlockEnchantment(EnchantmentType.LIFE_STEAL, 4).asBook(), new CoinShopPrice(1_500_000), purple(64));
        attachPet(ItemType.BLACK_CAT_PET, Rarity.LEGENDARY, purple(2000));
        attachUpgrade(ItemType.CANDY_RELIC, ItemType.CANDY_ARTIFACT, purple(1024));
    }

    private static SkyBlockItem potion(PotionEffectType effect) {
        SkyBlockItem potion = new SkyBlockItem(ItemType.WATER_BOTTLE);
        potion.getAttributeHandler().setPotionData(new PotionData(effect.name(), 1, effect.getBaseSecondsDuration()));
        potion.getAttributeHandler().setRarity(BrewingRecipes.rarity(1));
        return potion;
    }

    private static ShopPrice green(int amount) {
        return new ItemShopPrice(ItemType.GREEN_CANDY, amount);
    }

    private static ShopPrice purple(int amount) {
        return new ItemShopPrice(ItemType.PURPLE_CANDY, amount);
    }
}
