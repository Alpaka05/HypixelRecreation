package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.shop.type.EssenceShopPrice;

public class GUIEssenceShop extends ShopView {
    public GUIEssenceShop() {
        super("Malik", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.INFINIPOT), 1, new EssenceShopPrice(Essence.WITHER, 5_000)));
    }
}
