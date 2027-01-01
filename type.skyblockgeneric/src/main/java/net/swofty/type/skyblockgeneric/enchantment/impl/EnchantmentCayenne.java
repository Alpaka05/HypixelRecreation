package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentCayenne extends StandardEnchantment implements PlayerStatisticEnchant {
    public EnchantmentCayenne() {
        super(4, new int[]{100, 200}, List.of(EnchantItemGroups.EQUIPMENT),
                new EnchantmentSource("Chili Pepper Collection", 4, 4),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 4, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + format(level * 0.2) + " <stat:health> <7>and <a>+" + format(level * 0.1) + " <stat:true_defense> <7>per digit in your <6>Accessory Power<7>.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        int magicalPower = player.getStatistics().getAccessoryPower();
        int digits = magicalPower == 0 ? 0 : String.valueOf(magicalPower).length();
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, level * 0.2 * digits)
                .withBase(ItemStatistic.TRUE_DEFENSE, level * 0.1 * digits)
                .build();
    }
}
