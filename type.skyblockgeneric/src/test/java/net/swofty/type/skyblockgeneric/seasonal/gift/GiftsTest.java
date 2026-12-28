package net.swofty.type.skyblockgeneric.seasonal.gift;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.NorthStarShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GiftsTest {
    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws Exception {
        BuffTestWorld.initialize();
        for (String file : List.of("seasonal", "jerrysworkshop", "armor/snow_suit", "minions", "pets")) {
            Map<String, Object> yaml = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + file + ".yml"));
            ((List<Map<String, Object>>) yaml.get("items")).forEach(ItemConfigParser::parseItem);
        }
    }

    @Test
    void onlyGiftsAreGifts() {
        assertEquals(GiftType.RED, GiftType.of(ItemType.RED_GIFT));
        assertNull(GiftType.of(ItemType.GOLD_GIFT));
        assertNull(GiftType.of(null));
    }

    @Test
    void everyRewardExists() {
        for (GiftType gift : GiftType.values()) {
            for (GiftType.Entry entry : gift.getEntries()) {
                if (entry.reward() instanceof SeasonalReward.Item item) {
                    assertFalse(item.item().get().isNA(), gift + " " + entry);
                }
            }
            for (int i = 0; i < 1_000; i++) gift.roll();
        }
    }

    @Test
    void talismansIncreaseCoinsAndSkillExperienceOnly() {
        assertEquals(1, Gifts.rewardMultiplier(Set.of()));
        assertEquals(1.05, Gifts.rewardMultiplier(Set.of(ItemType.WHITE_GIFT_TALISMAN)));
        assertEquals(1.25, Gifts.rewardMultiplier(Set.of(ItemType.WHITE_GIFT_TALISMAN, ItemType.GOLD_GIFT_TALISMAN)));
        assertEquals(new SeasonalReward.Coins(6_250), new SeasonalReward.Coins(5_000).multiply(1.25));
        assertEquals(new SeasonalReward.SkillExperience(625), new SeasonalReward.SkillExperience(500).multiply(1.25));
        SeasonalReward item = SeasonalReward.item(ItemType.GOLD_GIFT, 1);
        assertEquals(item, item.multiply(1.25));
    }

    @Test
    void northStarsPayForEinarysGoods() {
        SkyBlockPlayer player = BuffTestWorld.player(BuffTestWorld.instance(), Pos.ZERO);
        ShopPrice price = new NorthStarShopPrice(20);
        assertEquals(0, NorthStars.get(player));
        NorthStars.add(player, 19);
        assertFalse(price.canAfford(player));
        NorthStars.add(player, 5);
        assertTrue(price.canAfford(player));
        price.processPurchase(player);
        assertEquals(4, NorthStars.get(player));
    }
}
