package net.swofty.type.thefarmingislands.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

import java.util.List;

public class GUIShopMoby extends ShopView {
    public GUIShopMoby() {
        super("Moby", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.EMPTY_CHUM_BUCKET), 1, new CombinedShopPrice(List.of(
                new CoinShopPrice(2_000), new ItemShopPrice(ItemType.GLOWING_MUSHROOM, 8)))));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.GLOWY_CHUM_BAIT), 16, buckets(1, 4)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.LUMINOUS_BRACELET), 1, buckets(2, 10)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.CHUM_SINKER), 1, buckets(4, 15)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.CHUMMING_TALISMAN), 1,
                new ItemShopPrice(ItemType.FULL_CHUM_BUCKET, 32)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MUSHED_MUSHROOM_MIXIN), 1, buckets(64, 80)));
    }

    private static ShopPrice buckets(int buckets, int mushrooms) {
        return new CombinedShopPrice(List.of(
                new ItemShopPrice(ItemType.FULL_CHUM_BUCKET, buckets),
                new ItemShopPrice(ItemType.GLOWING_MUSHROOM, mushrooms)));
    }
}
