package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentExperience implements Ench, EnchFromTable {
    @Override
    public String getDescription(int level) {
        return "Grants a <a>" + Ench.format(level * 12.5) + "% <7>chance for mobs and ores to drop double experience.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(15, 30, 45, 75, 0)
                .discounted(player, CustomCollectionAward.EXPERIENCE_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(3);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.PICKAXE,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.DRILL, EnchantItemGroups.GAUNTLET);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Joyful Viking", 4, 4),
                new EnchantmentSource("Bazaar", 4, 5),
                new EnchantmentSource("Frozen Alex", 5, 5));
    }

    public static boolean shouldDoubleExperience(int level) {
        return Math.random() * 100 < level * 12.5;
    }
}
