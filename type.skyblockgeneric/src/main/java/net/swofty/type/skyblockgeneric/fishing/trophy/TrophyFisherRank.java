package net.swofty.type.skyblockgeneric.fishing.trophy;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public enum TrophyFisherRank {
    NOVICE("Novice Trophy Fisher", Material.OAK_WOOD, TrophyTier.BRONZE, ItemType.MAGMAFISH, List.of(
            ItemType.BRONZE_HUNTER_HELMET, ItemType.BRONZE_HUNTER_CHESTPLATE, ItemType.BRONZE_HUNTER_LEGGINGS,
            ItemType.BRONZE_HUNTER_BOOTS, ItemType.ODGERS_BRONZE_TOOTH, ItemType.BRONZE_TROPHY_FISHING_SACK), "<6>Thunder"),
    ADEPT("Adept Trophy Fisher", Material.IRON_BLOCK, TrophyTier.SILVER, ItemType.SILVER_MAGMAFISH, List.of(
            ItemType.SILVER_TROPHY_FISHING_SACK, ItemType.SILVER_HUNTER_HELMET, ItemType.SILVER_HUNTER_CHESTPLATE,
            ItemType.SILVER_HUNTER_LEGGINGS, ItemType.SILVER_HUNTER_BOOTS, ItemType.ODGERS_SILVER_TOOTH), "<d>Lord Jawbus"),
    EXPERT("Expert Trophy Fisher", Material.GOLD_BLOCK, TrophyTier.GOLD, ItemType.GOLD_MAGMAFISH, List.of(
            ItemType.GOLD_HUNTER_HELMET, ItemType.GOLD_HUNTER_CHESTPLATE, ItemType.GOLD_HUNTER_LEGGINGS,
            ItemType.GOLD_HUNTER_BOOTS, ItemType.ODGERS_GOLD_TOOTH), null),
    MASTER("Master Trophy Fisher", Material.DIAMOND_BLOCK, TrophyTier.DIAMOND, ItemType.DIAMOND_MAGMAFISH, List.of(
            ItemType.DIAMOND_HUNTER_HELMET, ItemType.DIAMOND_HUNTER_CHESTPLATE, ItemType.DIAMOND_HUNTER_LEGGINGS,
            ItemType.DIAMOND_HUNTER_BOOTS, ItemType.ODGERS_DIAMOND_TOOTH, ItemType.DIAMOND_THE_FISH), null);

    public static final int MAGMAFISH_REWARD = 20;
    private static final int NOVICE_REQUIREMENT = 15;

    private final String displayName;
    private final Material icon;
    private final TrophyTier tier;
    private final ItemType magmafish;
    private final List<ItemType> items;
    private final String seaCreature;

    public int required() {
        return this == NOVICE ? NOVICE_REQUIREMENT : FishingRegistry.getTrophyFish().size();
    }

    public int caught(DatapointTrophyFish.TrophyFishData data) {
        return (int) FishingRegistry.getTrophyFish().stream()
                .map(TrophyFishDefinition::id)
                .filter(id -> counts(data.getProgress(id)))
                .count();
    }

    public boolean isReached(DatapointTrophyFish.TrophyFishData data) {
        return caught(data) >= required();
    }

    public Map<ItemType, Integer> rewards() {
        Map<ItemType, Integer> rewards = new LinkedHashMap<>();
        items.forEach(item -> rewards.put(item, 1));
        rewards.put(magmafish, MAGMAFISH_REWARD);
        return rewards;
    }

    private boolean counts(DatapointTrophyFish.FishProgress progress) {
        if (this == MASTER) {
            return Arrays.stream(TrophyTier.values()).allMatch(value -> progress.hasTier(value.name()));
        }
        return Arrays.stream(TrophyTier.values())
                .filter(value -> value.compareTo(tier) >= 0)
                .anyMatch(value -> progress.hasTier(value.name()));
    }
}
