package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentScavenger implements Ench, EnchFromTable {
    private static final double[] COINS_PER_MOB_LEVEL = {0.3, 0.6, 0.9, 1.2, 1.5, 1.8};

    @Override
    public String getDescription(int level) {
        return "Scavenge <6>" + Ench.format(COINS_PER_MOB_LEVEL[level - 1]) + " Coins <7>per monster level on kill.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 0)
                .discounted(player, CustomCollectionAward.SCAVENGER_DISCOUNT);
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
    public int getRequiredEnchantingLevel() {
        return 1;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Einary's Shop", 4, 4),
                new EnchantmentSource("Experiments", 5, 5),
                new EnchantmentSource("Bazaar", 4, 5),
                new EnchantmentSource("Golden Bounty", 6, 6));
    }

    public static int coinsFor(int level, int mobLevel) {
        return (int) Math.round(COINS_PER_MOB_LEVEL[level - 1] * mobLevel);
    }
}
