package net.swofty.type.garden.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.shop.PestShopPrice;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIPesthunterShop extends ShopView {
    public GUIPesthunterShop() {
        super("Pesthunter's Wares", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachUpgrade(ItemType.BIOHAZARD_HELMET, ItemType.MUSHROOM_HELMET, 50);
        attachUpgrade(ItemType.BIOHAZARD_SUIT, ItemType.MUSHROOM_CHESTPLATE, 80);
        attachUpgrade(ItemType.BIOHAZARD_LEGGINGS, ItemType.MUSHROOM_LEGGINGS, 70);
        attachUpgrade(ItemType.BIOHAZARD_BOOTS, ItemType.MUSHROOM_BOOTS, 40);
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.PESTHUNTER_BADGE), 1, new PestShopPrice(25)));
        attachUpgrade(ItemType.PESTHUNTER_RING, ItemType.PESTHUNTER_BADGE, 50);
        attachUpgrade(ItemType.PESTHUNTER_ARTIFACT, ItemType.PESTHUNTER_RING, 100);
        attachUpgrade(ItemType.PESTHUNTER_RELIC, ItemType.PESTHUNTER_ARTIFACT, 200);
    }

    private void attachUpgrade(ItemType item, ItemType from, int pests) {
        attachItem(ShopItem.Single(new SkyBlockItem(item), 1,
                new CombinedShopPrice(List.of(new ItemShopPrice(from, 1), new PestShopPrice(pests)))));
    }
}
