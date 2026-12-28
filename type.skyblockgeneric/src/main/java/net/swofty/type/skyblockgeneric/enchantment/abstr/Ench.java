package net.swofty.type.skyblockgeneric.enchantment.abstr;

import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface Ench {

    String getDescription(int level);

    ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player);

    List<EnchantItemGroups> getGroups();

    /** Below this Enchanting level the enchantment can neither be applied nor has any effect. */
    default int getRequiredEnchantingLevel() {
        return 0;
    }

    /**
     * The highest level two equal books combine to in an anvil, 0 if they never do. An enchantment
     * from the table combines up to the highest level the table offers.
     */
    default int getMaximumCombinedLevel() {
        return this instanceof EnchFromTable ? 5 : 0;
    }

    default ItemStatistics getStatistics(int level) {
        return ItemStatistics.empty();
    }

    default List<EnchantmentSource> getSources(SkyBlockPlayer player) {
        List<EnchantmentSource> sources = new ArrayList<>(List.of());

        if (this instanceof EnchFromTable tableEnchant)
            sources.add(new EnchantmentSource(EnchantmentSource.SourceType.ENCHANTMENT_TABLE,
                    tableEnchant.getLevelsFromTableToApply(player).minimumLevel(),
                    tableEnchant.getLevelsFromTableToApply(player).maximumLevel()));
        sources.addAll(getSourcesBesidesTable());

        return sources;
    }

    default List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of();
    }

    static String format(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    record ApplyLevels(Map<Integer, Integer> levelsFromTableToApply) {
        public static ApplyLevels of(int... costs) {
            return startingAt(1, costs);
        }

        public static ApplyLevels startingAt(int firstLevel, int... costs) {
            Map<Integer, Integer> levels = new HashMap<>();
            for (int index = 0; index < costs.length; index++) levels.put(firstLevel + index, costs[index]);
            return new ApplyLevels(levels);
        }

        public ApplyLevels discounted(SkyBlockPlayer player, CustomCollectionAward award) {
            if (!player.hasCustomCollectionAward(award)) return this;
            Map<Integer, Integer> levels = new HashMap<>(levelsFromTableToApply);
            levels.replaceAll((_, cost) -> (int) (cost * 0.75));
            return new ApplyLevels(levels);
        }

        public EnchFromTable.TableLevels upTo(int highestTableLevel) {
            Map<Integer, Integer> levels = new HashMap<>(levelsFromTableToApply);
            levels.keySet().removeIf(level -> level > highestTableLevel);
            return new EnchFromTable.TableLevels(levels);
        }

        public int get(int level) {
            return levelsFromTableToApply.get(level);
        }

        public int minimumLevel() {
            return levelsFromTableToApply.keySet().stream().min(Integer::compareTo).orElseThrow();
        }

        public int maximumLevel() {
            return levelsFromTableToApply.keySet().stream().max(Integer::compareTo).orElseThrow();
        }
    }
}
