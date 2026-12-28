package net.swofty.type.thepark.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.ArrayList;
import java.util.List;

public class GUIShopMasterTacticianFunk extends ShopView {
    public GUIShopMasterTacticianFunk() {
        super("Master Tactician Funk", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        List<ShopPrice> price = new ArrayList<>();
        for (ItemType log : List.of(ItemType.ENCHANTED_OAK_LOG, ItemType.ENCHANTED_SPRUCE_LOG, ItemType.ENCHANTED_BIRCH_LOG,
                ItemType.ENCHANTED_DARK_OAK_LOG, ItemType.ENCHANTED_ACACIA_LOG, ItemType.ENCHANTED_JUNGLE_LOG)) {
            price.add(new ItemShopPrice(log, 320));
        }
        price.add(new CoinShopPrice(1_464_000));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.WOOD_SINGULARITY), 1, new CombinedShopPrice(price)));
    }
}
