package net.swofty.type.hub.gui;

import java.util.List;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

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
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.CLEAVER), 1, new CoinShopPrice(8_000)));
        attachUpgrade(ItemType.SUPER_CLEAVER, ItemType.CLEAVER, 80_000);
        attachUpgrade(ItemType.HYPER_CLEAVER, ItemType.SUPER_CLEAVER, 800_000);
        attachUpgrade(ItemType.GIANT_CLEAVER, ItemType.HYPER_CLEAVER, 5_000_000);
        attachItem(ShopItem.Single(new SkyBlockItem(ItemType.UNDEAD_BOW), 1, new CoinShopPrice(80_000)));
        attachUpgrade(ItemType.SUPER_UNDEAD_BOW, ItemType.UNDEAD_BOW, 800_000);
        attachUpgrade(ItemType.DEATH_BOW, ItemType.SUPER_UNDEAD_BOW, 5_000_000);
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.FLINT_ARROW), 1, new CoinShopPrice(5)));
        attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.SUPERBOOM_TNT), 1, new CoinShopPrice(3_000)));
        for (int level = 1; level <= DUNGEON_POTIONS.size(); level++) {
            attachItem(ShopItem.Stackable(new SkyBlockItem(DUNGEON_POTIONS.get(level - 1)), 1,
                    new CoinShopPrice(COINS_PER_LEVEL * level)));
        }
    }

    private void attachUpgrade(ItemType item, ItemType previous, int coins) {
        attachItem(ShopItem.Single(new SkyBlockItem(item), 1, new CombinedShopPrice(List.of(
                new CoinShopPrice(coins),
                new ItemShopPrice(previous, 1)))));
    }
}
