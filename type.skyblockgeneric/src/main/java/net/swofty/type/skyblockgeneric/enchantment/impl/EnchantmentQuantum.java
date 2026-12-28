package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Random;

public final class EnchantmentQuantum extends StandardEnchantment {
    private static final ZoneId TIME_ZONE = ZoneId.of("America/New_York");

    public EnchantmentQuantum() {
        super(3, new int[]{50, 50, 100}, List.of(EnchantItemGroups.NECKLACE),
                new EnchantmentSource("Riftstalker Bloodfiend", 3, 3),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 3, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + (level - 2) + " <stat:vitality> <7>on weekdays and <3>+" + format(level * 0.4) + "☯ <7>of a random <3>Wisdom <7>stat on weekends.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return statisticsOn(LocalDate.now(TIME_ZONE), level);
    }

    /** The Wisdom of a weekend day is the same for everyone. */
    static ItemStatistics statisticsOn(LocalDate date, int level) {
        if (date.getDayOfWeek().compareTo(DayOfWeek.SATURDAY) < 0) {
            return base(ItemStatistic.VITALITY, level - 2);
        }
        List<ItemStatistic> wisdom = ItemStatistic.WISDOM_STATS;
        return base(wisdom.get(new Random(date.toEpochDay()).nextInt(wisdom.size())), level * 0.4);
    }
}
