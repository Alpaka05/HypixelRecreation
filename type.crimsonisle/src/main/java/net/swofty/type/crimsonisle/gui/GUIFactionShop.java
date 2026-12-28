package net.swofty.type.crimsonisle.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ReputationShopPrice;

import java.util.ArrayList;
import java.util.List;

public class GUIFactionShop extends ShopView {
    private final CrimsonFaction faction;
    private final ReputationTier tier;

    public GUIFactionShop(CrimsonFaction faction, ReputationTier tier) {
        super(faction.getDisplayName() + " Emissary", DEFAULT);
        this.faction = faction;
        this.tier = tier;
    }

    @Override
    public void initializeShopItems() {
        if (faction == CrimsonFaction.MAGE) {
            attachUnlimited(ItemType.SPORE_HARVESTER, coins(100_000));
            attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.GRAND_EXP_BOTTLE), 1, coins(5_000)));
            attachItem(ShopItem.Stackable(new SkyBlockItem(ItemType.TITANIC_EXP_BOTTLE), 1, coins(750_000)));
        } else {
            attachUnlimited(ItemType.THORNLEAF_SCYTHE, coins(100_000));
        }
        attachKey(ItemType.KUUDRA_TIER_KEY, 200_000, 2, ReputationTier.NEUTRAL);
        attachKey(ItemType.KUUDRA_HOT_TIER_KEY, 400_000, 4, ReputationTier.FRIENDLY);
        attachKey(ItemType.KUUDRA_BURNING_TIER_KEY, 750_000, 16, ReputationTier.TRUSTED);
        attachKey(ItemType.KUUDRA_FIERY_TIER_KEY, 1_500_000, 40, ReputationTier.HONORED);
        attachKey(ItemType.KUUDRA_INFERNAL_TIER_KEY, 3_000_000, 80, ReputationTier.HERO);
    }

    private void attachKey(ItemType key, int coins, int material, ReputationTier required) {
        ItemType factionMaterial = faction == CrimsonFaction.MAGE ? ItemType.ENCHANTED_MYCELIUM : ItemType.ENCHANTED_RED_SAND;
        List<ShopPrice> price = new ArrayList<>(List.of(
                coins(coins),
                new ItemShopPrice(factionMaterial, material),
                new ItemShopPrice(ItemType.NETHER_STAR, 2)));
        if (tier.compareTo(required) < 0) {
            price.addFirst(new ReputationShopPrice(faction, required.getRequiredReputation()));
        }
        attachUnlimited(key, new CombinedShopPrice(price));
    }

    private void attachUnlimited(ItemType item, ShopPrice price) {
        attachItem(new ShopItem(new SkyBlockItem(item), 1, price, false, false));
    }

    private CoinShopPrice coins(int amount) {
        return new CoinShopPrice(tier.applyDiscount(amount));
    }
}
