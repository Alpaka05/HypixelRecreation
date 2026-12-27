package net.swofty.type.skyblockgeneric.fishing.bayou;

import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.swofty.type.skyblockgeneric.fishing.bayou.BayouTask.*;

@Getter
public enum BayouChapter {
    I(100, 5, List.of(LEARN_ABOUT_JUNK, APPLY_ROD_PART, LEARN_ABOUT_HOTSPOTS),
        rewards(ItemType.TREASURE_BAIT, 4)),
    II(250, 10, List.of(LILY_PAD_COLLECTION_1, CATCH_RUSTY_COIN, PURCHASE_TREASURE_BAIT, CATCH_TRASH_GOBBLER,
        CATCH_DUMPSTER_DIVER),
        rewards(ItemType.BAYOU_TRAVEL_SCROLL, 1, ItemType.RUSTY_COIN, 1, ItemType.TREASURE_BAIT, 8)),
    III(500, 15, List.of(LILY_PAD_COLLECTION_3, PURCHASE_JUNK_TALISMAN, PURCHASE_CHALLENGING_ROD,
        PURCHASE_BACKWATER_ARMOR, PURCHASE_HERMIT_CRAB, CATCH_HOTSPOT_SEA_CREATURE),
        rewards(ItemType.RUSTY_COIN, 4, ItemType.TREASURE_BAIT, 16)),
    IV(1_000, 20, List.of(LILY_PAD_COLLECTION_5, CATCH_BUSTED_BELT_BUCKLE, CATCH_BANSHEE, UNCOMMON_HERMIT_CRAB,
        APPLY_STINGY_SINKER, PURCHASE_JUNK_RING),
        rewards(ItemType.BUSTED_BELT_BUCKLE, 1, ItemType.RUSTY_COIN, 8, ItemType.TREASURE_BAIT, 32)),
    V(2_500, 25, List.of(LILY_PAD_COLLECTION_7, CATCH_BAYOU_SLUDGE, APPLY_BRONZE_SHIP_HELM, APPLY_BRONZE_SHIP_ENGINE,
        RARE_HERMIT_CRAB, APPLY_SPEEDY_LINE),
        rewards(ItemType.BUSTED_BELT_BUCKLE, 2, ItemType.RUSTY_COIN, 16, ItemType.TREASURE_BAIT, 64)),
    VI(5_000, 30, List.of(LILY_PAD_COLLECTION_8, CATCH_ALLIGATOR, CATCH_OLD_LEATHER_BOOT, APPLY_BRONZE_SHIP_HULL,
        EPIC_HERMIT_CRAB, PURCHASE_JUNK_ARTIFACT),
        rewards(ItemType.BUSTED_BELT_BUCKLE, 4, ItemType.RUSTY_COIN, 32, ItemType.TREASURE_BAIT, 128)),
    VII(10_000, 35, List.of(LILY_PAD_COLLECTION_9, CATCH_TITANOBOA, CRAFT_BAYOU_WATER_ORB, APPLY_TREASURE_HOOK,
        PURCHASE_GOLD_BOTTLE_CAP, LEGENDARY_HERMIT_CRAB),
        Map.of());

    private final int fishingXpPerTask;
    private final int skyBlockXp;
    private final List<BayouTask> tasks;
    private final Map<ItemType, Integer> itemRewards;

    BayouChapter(int fishingXpPerTask, int skyBlockXp, List<BayouTask> tasks, Map<ItemType, Integer> itemRewards) {
        this.fishingXpPerTask = fishingXpPerTask;
        this.skyBlockXp = skyBlockXp;
        this.tasks = tasks;
        this.itemRewards = itemRewards;
    }

    public static BayouChapter of(BayouTask task) {
        for (BayouChapter chapter : values()) {
            if (chapter.tasks.contains(task)) {
                return chapter;
            }
        }
        throw new IllegalArgumentException("Task without a chapter: " + task);
    }

    public String getDisplayName() {
        return "Chapter " + StringUtility.getAsRomanNumeral(ordinal() + 1);
    }

    private static Map<ItemType, Integer> rewards(Object... itemsAndAmounts) {
        Map<ItemType, Integer> rewards = new LinkedHashMap<>();
        for (int i = 0; i < itemsAndAmounts.length; i += 2) {
            rewards.put((ItemType) itemsAndAmounts[i], (Integer) itemsAndAmounts[i + 1]);
        }
        return rewards;
    }
}
