package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

import java.util.List;

public class GUIShopBea extends ShopView {
    public GUIShopBea() {
        super("Pea", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachBeePet(Rarity.COMMON, new CoinShopPrice(50));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.SMALL_HONEY_DIPPER), 1, new CoinShopPrice(500)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MEDIUM_HONEY_DIPPER), 1, new CoinShopPrice(5_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.LARGE_HONEY_DIPPER), 1, new CoinShopPrice(50_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.GIANT_HONEY_DIPPER), 1, new CoinShopPrice(500_000)));
    }

    public void attachBeePet(Rarity rarity, ShopPrice price) {
        SkyBlockItem beeItem = new SkyBlockItem(ItemType.BEE_PET);
        beeItem.getAttributeHandler().setRarity(rarity);
        ShopItem bee = ShopItem.Single(beeItem,
                1,
                price);

        SkyBlockItem beeDisplayItem = new SkyBlockItem(ItemType.BEE_PET);
        beeDisplayItem.getAttributeHandler().setRarity(rarity);
        ItemAttributePetData.PetData petData = beeDisplayItem.getAttributeHandler().getPetData();
        petData.setLevel(100, rarity);
        beeDisplayItem.getAttributeHandler().setPetData(petData);

        List<Text> lore = beeDisplayItem.getLoreText();
        lore.add(Text.literal(" "));
        lore.add(Text.of("<c>This is a preview of Lvl 100"));
        lore.add(Text.of("<c>New pets are lowest level!"));

        bee.setLore(lore);
        bee.setDisplayName(beeDisplayItem.getDisplayName());
        attachItem(bee);
    }
}
