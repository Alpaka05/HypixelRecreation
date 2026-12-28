package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

public final class EnchantmentTheOne extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static Map<ItemType, Integer> highestRequirements;

    public EnchantmentTheOne() {
        super(25, 4, new int[]{250, 300}, EnchantItemGroups.NECKLACE);
    }

    @Override
    public String getDescription(int level) {
        return "Grants <c>+" + format(health(level)) + " Health <7>and <c>+" + format(strength(level))
                + " Strength <7>per maxed out collection.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        long maxed = highestRequirements().entrySet().stream()
                .filter(collection -> player.getCollection().get(collection.getKey()) >= collection.getValue())
                .count();
        return base(ItemStatistic.HEALTH, health(level) * maxed).addBase(ItemStatistic.STRENGTH, strength(level) * maxed);
    }

    private static double health(int level) {
        return level == 4 ? 0.5 : 1;
    }

    private static double strength(int level) {
        return level == 4 ? 0.1 : 0.2;
    }

    private static synchronized Map<ItemType, Integer> highestRequirements() {
        if (highestRequirements == null) {
            Map<ItemType, Integer> requirements = new EnumMap<>(ItemType.class);
            for (CollectionCategory category : CollectionCategories.getCategories()) {
                for (CollectionCategory.ItemCollection collection : category.getCollections()) {
                    Arrays.stream(collection.rewards()).mapToInt(CollectionCategory.ItemCollectionReward::requirement).max()
                            .ifPresent(highest -> requirements.put(collection.type(), highest));
                }
            }
            highestRequirements = requirements;
        }
        return highestRequirements;
    }
}
