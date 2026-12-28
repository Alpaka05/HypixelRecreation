package net.swofty.type.hub.gui;

import java.util.List;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;

public class GUIShopOphelia extends ShopView {
    private static final int COINS_PER_LEVEL = 5_000;
    private static final List<ItemType> DUNGEON_POTIONS = List.of(ItemType.DUNGEON_POTION_1, ItemType.DUNGEON_POTION_2,
            ItemType.DUNGEON_POTION_3, ItemType.DUNGEON_POTION_4, ItemType.DUNGEON_POTION_5, ItemType.DUNGEON_POTION_6,
            ItemType.DUNGEON_POTION_7);

    public GUIShopOphelia() {
        super("Ophelia", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.DARK_GOGGLES), 1, new CoinShopPrice(80_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.MENDER_HELMET), 1, new CoinShopPrice(80_000)));
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.STONE_CHESTPLATE), 1, new CoinShopPrice(80_000)));
        for (int level = 1; level <= DUNGEON_POTIONS.size(); level++) {
            attachItem(ShopItem.Stackable(new SkyBlockItem(DUNGEON_POTIONS.get(level - 1)), 1,
                    new CoinShopPrice(COINS_PER_LEVEL * level)));
        }
    }
}
