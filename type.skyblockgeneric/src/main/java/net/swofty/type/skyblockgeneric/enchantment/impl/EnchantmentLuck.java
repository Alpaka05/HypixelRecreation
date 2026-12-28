package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentLuck implements Ench {
    public static final int[] MULTIPLIERS = {5, 10, 15, 20, 25, 30, 35};

    @Override
    public String getDescription(int level) {
        return "Increases the chance for Monsters to drop their armor by <a>" + MULTIPLIERS[level - 1] + "%<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 75, 200)
                .discounted(player, CustomCollectionAward.LUCK_DISCOUNT);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 3;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }
}
