package net.swofty.type.theend.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.shop.type.EssenceShopPrice;

public class GUIShopTyzzo extends ShopView {
    public GUIShopTyzzo() {
        super("Tyzzo", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DRAGON_SCALE), 1, new EssenceShopPrice(Essence.DRAGON, 5)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DRAGON_CLAW), 1, new EssenceShopPrice(Essence.DRAGON, 10)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DRAGON_HORN), 1, new EssenceShopPrice(Essence.DRAGON, 20)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.PEARLESCENT_DYE), 1, new EssenceShopPrice(Essence.DRAGON, 50)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.ENDERMAN_CORTEX_REWRITER), 1, new EssenceShopPrice(Essence.DRAGON, 100)));
    }
}
