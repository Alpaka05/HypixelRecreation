package net.swofty.type.skyblockgeneric.levels;

import lombok.NonNull;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapter;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.levels.causes.LevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.MissionLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.MuseumLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.NewAccessoryLevelCause;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.museum.MuseumRewards;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class SkyBlockLevelCause {
    private static final Map<String, SkyBlockLevelCauseAbstr> CAUSES = new HashMap<>();
    private static final Map<SkyBlockLevelCauseAbstr, String> KEYS = new IdentityHashMap<>();
    private static final int HIGHEST_LEVEL_CAUSE = 500;

    public static void initializeCauses() {
        SkyBlockLevelTask.registerAll(SkyBlockLevelCause::register);

        for (ItemType itemTypeLinker : ItemType.values()) {
            if (new SkyBlockItem(itemTypeLinker).hasComponent(AccessoryComponent.class)) {
                register("accessory-" + itemTypeLinker.name(), new NewAccessoryLevelCause(itemTypeLinker));
            }
        }
        for (int i = 0; i <= HIGHEST_LEVEL_CAUSE; i++) {
            register("level-" + i, new LevelCause(i));
        }
        for (String missionID : MissionData.getAllMissionIDs()) {
            if (!CAUSES.containsKey("mission-" + missionID)) register("mission-" + missionID, new MissionLevelCause(missionID));
        }
        for (MuseumRewards reward : MuseumRewards.values()) {
            register("museum-" + reward.name(), new MuseumLevelCause(reward));
        }
    }

    private static void register(String key, SkyBlockLevelCauseAbstr cause) {
        CAUSES.put(key, cause);
        KEYS.put(cause, key);
    }

    public static Map<String, SkyBlockLevelCauseAbstr> getCauses() {
        return CAUSES;
    }

    /** @param exchange the number of the exchange, counting from zero */
    public static @Nullable SkyBlockLevelCauseAbstr getFairySoulExchangeCause(int exchange) {
        return CAUSES.get("fairy-soul-exchange-" + exchange);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getMissionCause(String missionKey) {
        return CAUSES.get("mission-" + missionKey);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getMuseumCause(MuseumRewards reward) {
        return CAUSES.get("museum-" + reward.name());
    }

    public static @Nullable SkyBlockLevelCauseAbstr getCollectionCause(ItemType itemTypeLinker, int level) {
        return CAUSES.get("collection-" + itemTypeLinker.name() + "-" + level);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getLevelCause(int level) {
        return CAUSES.get("level-" + level);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getMetaphysicalSerumCause(int dose) {
        return CAUSES.get("metaphysical-serum-" + dose);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getBayouChapterCause(BayouChapter chapter) {
        return CAUSES.get("bayou-chapter-" + chapter.name());
    }

    public static @Nullable NewAccessoryLevelCause getAccessoryCause(ItemType itemTypeLinker) {
        return (NewAccessoryLevelCause) CAUSES.get("accessory-" + itemTypeLinker.name());
    }

    public static @Nullable SkyBlockLevelCauseAbstr getSkillCause(SkillCategories category, int level) {
        return CAUSES.get("skill-" + category.name() + "-" + level);
    }

    public static @Nullable SkyBlockLevelCauseAbstr getSlayerCause(SlayerType type, int level) {
        return CAUSES.get(slayerKey(type, level));
    }

    static String slayerKey(SlayerType type, int level) {
        return "slayer-" + type.name() + "-" + level;
    }

    public static String trophyFishKey(String fishId, TrophyTier tier) {
        return "trophy-fish-" + fishId + "-" + tier.name();
    }

    /** @param variant the name of the dragon type, e.g. SUPERIOR */
    public static String dragonKey(String variant) {
        return "dragon-" + variant;
    }

    public static @Nullable SkyBlockLevelCauseAbstr getCommunityUpgradeCause(CommunityUpgrade upgrade, int level) {
        return CAUSES.get(communityUpgradeKey(upgrade, level));
    }

    static String communityUpgradeKey(CommunityUpgrade upgrade, int level) {
        return "community-upgrade-" + upgrade.name() + "-" + level;
    }

    public static @Nullable SkyBlockLevelCauseAbstr getCause(String key) {
        return CAUSES.get(key);
    }

    public static String getKey(@NonNull SkyBlockLevelCauseAbstr cause) {
        String key = KEYS.get(cause);
        if (key == null) throw new IllegalArgumentException("Cause not found " + cause.getClass().getSimpleName());
        return key;
    }
}
