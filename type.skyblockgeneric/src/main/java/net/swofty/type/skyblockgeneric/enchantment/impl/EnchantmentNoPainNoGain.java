package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.concurrent.ThreadLocalRandom;

public final class EnchantmentNoPainNoGain extends UltimateEnchantment {
    private static final int CHANCE_PER_LEVEL = 20;

    public EnchantmentNoPainNoGain() {
        super(29, LOWER_COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "You have <e>" + CHANCE_PER_LEVEL * level + "% <7>chance to gain <b>" + experienceOrbs(level)
                + " <7>experience orbs every time you take hits from mobs.";
    }

    public static void onHitTaken(SkyBlockPlayer player) {
        int orbs = UltimateEnchantments.wornLevels(player, EnchantmentType.NO_PAIN_NO_GAIN)
                .filter(level -> ThreadLocalRandom.current().nextInt(100) < CHANCE_PER_LEVEL * level)
                .map(EnchantmentNoPainNoGain::experienceOrbs)
                .sum();
        if (orbs > 0) player.addExperience(orbs);
    }

    private static int experienceOrbs(int level) {
        return level == 1 ? 2 : 10;
    }
}
