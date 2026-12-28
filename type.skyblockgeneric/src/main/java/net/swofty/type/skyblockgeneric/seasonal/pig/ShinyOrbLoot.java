package net.swofty.type.skyblockgeneric.seasonal.pig;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward.Coins;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward.SkillExperience;

import java.util.List;

/** What a charged Shiny Orb holds besides the Shiny Token. */
@UtilityClass
public class ShinyOrbLoot {
    private static final LootTable<Void, SeasonalReward> LOOT = new LootTable<>(key("loot"), List.of(
            new LootPool<>(key("reward"), LootPool.Mode.WEIGHTED, List.of(
                    entry("coins_10k", new Coins(10_000), 19.2215),
                    entry("skill_xp_1k", new SkillExperience(1_000), 19.2215),
                    entry("enchanted_potato_16", SeasonalReward.item(ItemType.ENCHANTED_POTATO, 16), 9.6108),
                    entry("coins_25k", new Coins(25_000), 9.6108),
                    entry("enchanted_pork_8", SeasonalReward.item(ItemType.ENCHANTED_PORK, 8), 9.6108),
                    entry("coins_50k", new Coins(50_000), 4.8054),
                    entry("farming_for_dummies", SeasonalReward.item(ItemType.FARMING_FOR_DUMMIES, 1), 4.8054),
                    entry("enchanted_potato_32", SeasonalReward.item(ItemType.ENCHANTED_POTATO, 32), 4.8054),
                    entry("enchanted_pork_16", SeasonalReward.item(ItemType.ENCHANTED_PORK, 16), 4.8054),
                    entry("skill_xp_5k", new SkillExperience(5_000), 3.8443),
                    entry("coins_100k", new Coins(100_000), 2.4027),
                    entry("skill_xp_10k", new SkillExperience(10_000), 1.9222),
                    entry("coins_250k", new Coins(250_000), 0.9611),
                    entry("enchanted_baked_potato", SeasonalReward.item(ItemType.ENCHANTED_BAKED_POTATO, 1), 0.4805),
                    entry("coins_500k", new Coins(500_000), 0.4805),
                    entry("enchanted_grilled_pork", SeasonalReward.item(ItemType.ENCHANTED_GRILLED_PORK, 1), 0.4805),
                    entry("coins_1m", new Coins(1_000_000), 0.2403),
                    entry("blood_god_crest", SeasonalReward.item(ItemType.BLOOD_GOD_CREST, 1), 0.0961),
                    entry("potato_talisman", SeasonalReward.item(ItemType.POTATO_TALISMAN, 1), 0.0481)))));

    static SeasonalReward roll() {
        return LOOT.roll(null).getFirst().value();
    }

    private static LootEntry<Void, SeasonalReward> entry(String id, SeasonalReward reward, double weight) {
        return new LootEntry<>(key(id), reward, weight);
    }

    private static Key key(String value) {
        return Key.key("skyblock", "shiny_orb/" + value);
    }
}
