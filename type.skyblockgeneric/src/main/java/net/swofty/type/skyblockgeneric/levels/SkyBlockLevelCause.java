package net.swofty.type.skyblockgeneric.levels;

import lombok.NonNull;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.crimson.KuudraCollection;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapter;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.levels.causes.*;
import net.swofty.type.skyblockgeneric.levels.causes.BayouChapterLevelCause;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.museum.MuseumRewards;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerLevelReward;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoulExchangeLevels;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkyBlockLevelCause {
    private static final Map<String, SkyBlockLevelCauseAbstr> CAUSES = new HashMap<>();

    public static void initializeCauses() {
        // Register all Skill causes
        for (SkillCategories category : SkillCategories.values()) {
            for (int i = 1; i <= category.asCategory().getHighestLevel(); i++) {
                CAUSES.put("skill-" + category.name() + "-" + i, new SkillLevelCause(category, i));
            }
        }

        // Register all accessory causes
        for (ItemType itemTypeLinker : ItemType.values()) {
            if (new SkyBlockItem(itemTypeLinker).hasComponent(AccessoryComponent.class)) {
                CAUSES.put("accessory-" + itemTypeLinker.name(), new NewAccessoryLevelCause(itemTypeLinker));
            }
        }

        // Register all level causes up to 500
        for (int i = 0; i <= 500; i++) {
            CAUSES.put("level-" + i, new LevelCause(i));
        }

        for (int dose = 1; dose <= 3; dose++) {
            CAUSES.put("metaphysical-serum-" + dose, new MetaphysicalSerumLevelCause(dose));
        }

        for (int tier = 1; tier <= HotmService.definition().tiers().size(); tier++) {
            CAUSES.put("heart-of-the-mountain-" + tier,
                    new FixedLevelCause(HotmService.definition().tier(tier).skyBlockExperienceReward()));
        }
        double[] coreOfTheMountain = {25, 35, 50, 65, 75, 100, 125, 150, 175, 200};
        for (int level = 1; level <= coreOfTheMountain.length; level++) {
            CAUSES.put("core-of-the-mountain-" + level, new FixedLevelCause(coreOfTheMountain[level - 1]));
        }
        double[] commissionMilestones = {20, 30, 30, 50, 50, 75};
        for (int milestone = 1; milestone <= commissionMilestones.length; milestone++) {
            CAUSES.put("commission-milestone-" + milestone, new FixedLevelCause(commissionMilestones[milestone - 1]));
        }

        for (BayouChapter chapter : BayouChapter.values()) {
            CAUSES.put("bayou-chapter-" + chapter.name(), new BayouChapterLevelCause(chapter));
        }

        // Register the free tiers of the community shop's profile upgrades
        for (CommunityUpgrade upgrade : CommunityUpgrade.values()) {
            if (upgrade.getScope() != CommunityUpgrade.Scope.PROFILE) continue;
            for (int level = 1; level <= upgrade.getTiers().size(); level++) {
                if (upgrade.getTiers().get(level - 1).gems() > 0) continue;
                CAUSES.put(communityUpgradeKey(upgrade, level), new FixedLevelCause(10));
            }
        }

        // Register all collection causes
        for (ItemType itemTypeLinker : ItemType.values()) {
            CollectionCategory category = CollectionCategories.getCategory(itemTypeLinker);
            if (category == null) continue;

            for (CollectionCategory.ItemCollection collection : category.getCollections()) {
                for (CollectionCategory.ItemCollectionReward reward : collection.rewards()) {
                    CAUSES.put("collection-" + itemTypeLinker.name() + "-" + collection.getPlacementOf(reward),
                            new CollectionLevelCause(itemTypeLinker, collection.getPlacementOf(reward)));
                }
            }
        }

        // Register all Fairy Exchange rewards
        for (int i = 0; i <= FairySoulExchangeLevels.values().length; i++) {
            CAUSES.put("fairy-soul-exchange-" + i, new FairySoulExchangeLevelCause(i));
        }

        // Register all collected mob type rewards
        for (MobType mobType : MobType.values()) {
            CAUSES.put("mob-type-" + mobType.name(), new CollectedMobTypesCause(mobType.name()));
        }

        // Register all Mission rewards
        for (String missionID : MissionData.getAllMissionIDs()) {
            CAUSES.put("mission-" + missionID, new MissionLevelCause(missionID));
        }

        // Register all Trophy Fish tiers
        for (TrophyFishDefinition fish : FishingRegistry.getTrophyFish()) {
            for (TrophyTier tier : TrophyTier.values()) {
                CAUSES.put(TrophyFishLevelCause.key(fish.id(), tier), new TrophyFishLevelCause(tier));
            }
        }

        // Register all Slayer level rewards
        for (SlayerDefinition slayer : SlayerRegistry.all()) {
            for (SlayerLevelReward reward : slayer.levels()) {
                if (reward.skyblockXp() <= 0) continue;
                CAUSES.put(slayerKey(slayer.type(), reward.level()), new SlayerLevelCause(reward.skyblockXp()));
            }
        }

        // Register all Crimson Isle reputation tiers
        for (ReputationTier tier : ReputationTier.values()) {
            CAUSES.put("crimson-reputation-" + tier.name(), new CrimsonReputationLevelCause(tier));
        }

        // Register all Kuudra completions and collection tiers
        for (KuudraTier tier : KuudraTier.values()) {
            CAUSES.put("kuudra-" + tier.name(), new FixedLevelCause(tier.getSkyBlockXp()));
        }
        for (KuudraCollection tier : KuudraCollection.values()) {
            CAUSES.put("kuudra-collection-" + tier.name(), new FixedLevelCause(tier.getSkyBlockXp()));
        }

        // Register all Museum rewards
        for (MuseumRewards reward : MuseumRewards.values()) {
            CAUSES.put("museum-" + reward.name(), new MuseumLevelCause(reward));
        }
    }

    public static Map<String, SkyBlockLevelCauseAbstr> getCauses() {
        return CAUSES;
    }

    public static Double getTotalXP() {
        double total = 0;
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            total += cause.xpReward();
        }
        return total;
    }

    public static FairySoulExchangeLevelCause getFairySoulExchangeCause(int exchangeCount) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof FairySoulExchangeLevelCause exchangeCause) {
                if (exchangeCause.getExchangeCount() == exchangeCount) {
                    return exchangeCause;
                }
            }
        }
        return null;
    }

    public static MissionLevelCause getMissionCause(String missionKey) {
        for (String key : CAUSES.keySet()) {
            if (CAUSES.get(key) instanceof MissionLevelCause missionCause) {
                if (missionCause.getMissionKey().equals(missionKey)) {
                    return missionCause;
                }
            }
        }
        return null;
    }

    public static MuseumLevelCause getMuseumCause(MuseumRewards reward) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof MuseumLevelCause museumCause) {
                if (museumCause.getReward() == reward) {
                    return museumCause;
                }
            }
        }
        return null;
    }

    public static CollectionLevelCause getCollectionCause(ItemType itemTypeLinker, int level) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof CollectionLevelCause collectionCause) {
                if (collectionCause.getType() == itemTypeLinker && collectionCause.getLevel() == level) {
                    return collectionCause;
                }
            }
        }
        return null;
    }

    public static int getAmountOfCauses() {
        return CAUSES.size();
    }

    public static LevelCause getLevelCause(int level) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof LevelCause levelCause) {
                if (levelCause.getLevel() == level) {
                    return levelCause;
                }
            }
        }
        return null;
    }

    public static MetaphysicalSerumLevelCause getMetaphysicalSerumCause(int dose) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof MetaphysicalSerumLevelCause serumCause && serumCause.getDose() == dose) {
                return serumCause;
            }
        }
        return null;
    }

    public static SkyBlockLevelCauseAbstr getBayouChapterCause(BayouChapter chapter) {
        return CAUSES.get("bayou-chapter-" + chapter.name());
    }

    public static NewAccessoryLevelCause getAccessoryCause(ItemType itemTypeLinker) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof NewAccessoryLevelCause accessoryCause) {
                if (accessoryCause.itemTypeLinker == itemTypeLinker) {
                    return accessoryCause;
                }
            }
        }
        return null;
    }

    public static SkillLevelCause getSkillCause(SkillCategories category, int level) {
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof SkillLevelCause skillCause) {
                if (skillCause.getCategory() == category && skillCause.getLevel() == level) {
                    return skillCause;
                }
            }
        }
        return null;
    }

    public static @Nullable SkyBlockLevelCauseAbstr getSlayerCause(SlayerType type, int level) {
        return CAUSES.get(slayerKey(type, level));
    }

    private static String slayerKey(SlayerType type, int level) {
        return "slayer-" + type.name() + "-" + level;
    }

    public static @Nullable SkyBlockLevelCauseAbstr getCommunityUpgradeCause(CommunityUpgrade upgrade, int level) {
        return CAUSES.get(communityUpgradeKey(upgrade, level));
    }

    private static String communityUpgradeKey(CommunityUpgrade upgrade, int level) {
        return "community-upgrade-" + upgrade.name() + "-" + level;
    }

    public static @Nullable SkyBlockLevelCauseAbstr getCause(String key) {
        return CAUSES.get(key);
    }

    public static String getKey(@NonNull SkyBlockLevelCauseAbstr cause) {
        for (Map.Entry<String, SkyBlockLevelCauseAbstr> entry : CAUSES.entrySet()) {
            if (entry.getValue() == cause) {
                return entry.getKey();
            }
        }
        throw new IllegalArgumentException("Cause not found " + cause.getClass().getSimpleName());
    }

    public static List<SkyBlockLevelCauseAbstr> getSkillCauses(SkillCategories category, int levelUpToInclusive) {
        List<SkyBlockLevelCauseAbstr> causes = new ArrayList<>();
        for (SkyBlockLevelCauseAbstr cause : CAUSES.values()) {
            if (cause instanceof SkillLevelCause skillCause) {
                if (skillCause.getCategory() == category && skillCause.getLevel() <= levelUpToInclusive) {
                    causes.add(skillCause);
                }
            }
        }
        return causes;
    }
}
