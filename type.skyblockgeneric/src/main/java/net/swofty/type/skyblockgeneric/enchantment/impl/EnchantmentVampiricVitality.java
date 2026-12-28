package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentVampiricVitality extends StandardEnchantment {
    /** Rounded the way Hypixel shows it. */
    private static final String[] DISPLAYED_HEALTH = {"0.6", "0.6", "0.7", "0.7", "0.8", "0.8", "0.9", "0.9", "0.9", "1"};

    public EnchantmentVampiricVitality() {
        super(1, new int[]{30, 45, 60, 75, 90, 180, 240, 300, 360, 420}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource(EnchantmentSource.SourceType.KUUDRA, 1, 5),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 10));
    }

    @Override
    public String getDescription(int level) {
        return "Heal for <c>" + DISPLAYED_HEALTH[level - 1] + "❤ <7>per <stat:vitality> <7>used.";
    }

    public static double healthPerVitality(int level) {
        return (50 + level * 5) / 100D;
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.STRONG_VITALITY, EnchantmentType.HARDENED_VITALITY, EnchantmentType.VIVACIOUS_VITALITY);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 22;
    }
}
